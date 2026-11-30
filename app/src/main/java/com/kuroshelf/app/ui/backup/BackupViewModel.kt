package com.kuroshelf.app.ui.backup

import android.content.ContentResolver
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.kuroshelf.app.data.repository.KuroShelfRepository
import com.kuroshelf.app.domain.BackupParseResult
import com.kuroshelf.app.domain.BackupSerializer
import com.kuroshelf.app.domain.KuroBackupSnapshot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class BackupUiState(
    val shelfCount: Int = 0,
    val routineCount: Int = 0,
    val wishlistCount: Int = 0,
    val isBusy: Boolean = false,
    val statusMessage: String? = null,
    val errorMessage: String? = null,
    val pendingRestore: KuroBackupSnapshot? = null
)

private data class BackupActionState(
    val isBusy: Boolean = false,
    val statusMessage: String? = null,
    val errorMessage: String? = null,
    val pendingRestore: KuroBackupSnapshot? = null
)

class BackupViewModel(
    private val repository: KuroShelfRepository
) : ViewModel() {

    private val actionState = MutableStateFlow(BackupActionState())

    val uiState: StateFlow<BackupUiState> = combine(
        repository.observeShelfProducts(),
        repository.observeRoutineSteps(),
        repository.observeWishlistItems(),
        actionState
    ) { shelf, routines, wishlist, action ->
        BackupUiState(
            shelfCount = shelf.size,
            routineCount = routines.size,
            wishlistCount = wishlist.size,
            isBusy = action.isBusy,
            statusMessage = action.statusMessage,
            errorMessage = action.errorMessage,
            pendingRestore = action.pendingRestore
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = BackupUiState()
    )

    fun exportToUri(contentResolver: ContentResolver, uri: Uri) {
        viewModelScope.launch {
            actionState.value = BackupActionState(isBusy = true)
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val snapshot = repository.exportBackupSnapshot()
                    val json = BackupSerializer.encode(snapshot)
                    val stream = contentResolver.openOutputStream(uri, "wt")
                        ?: contentResolver.openOutputStream(uri)
                        ?: error("Could not open destination file for writing.")
                    stream.bufferedWriter(Charsets.UTF_8).use { writer ->
                        writer.write(json)
                    }
                    snapshot
                }
            }
            actionState.value = result.fold(
                onSuccess = { snapshot ->
                    BackupActionState(
                        statusMessage = "Exported ${snapshot.shelfProducts.size} bottles, " +
                            "${snapshot.routineSteps.size} steps, and ${snapshot.wishlistItems.size} wishlist items."
                    )
                },
                onFailure = { error ->
                    BackupActionState(
                        errorMessage = error.message ?: "Failed to write backup file."
                    )
                }
            )
        }
    }

    fun previewImportFromUri(contentResolver: ContentResolver, uri: Uri) {
        viewModelScope.launch {
            actionState.value = BackupActionState(isBusy = true)
            val parseResult = withContext(Dispatchers.IO) {
                runCatching {
                    val stream = contentResolver.openInputStream(uri)
                        ?: error("Could not open selected file.")
                    val rawJson = stream.use { input ->
                        val buffer = ByteArray(8 * 1024)
                        val out = java.io.ByteArrayOutputStream()
                        var totalBytes = 0
                        while (true) {
                            val read = input.read(buffer)
                            if (read == -1) break
                            totalBytes += read
                            if (totalBytes > MAX_BACKUP_BYTES) {
                                error("Backup file is too large (max 5 MB).")
                            }
                            out.write(buffer, 0, read)
                        }
                        out.toString(Charsets.UTF_8.name())
                    }
                    BackupSerializer.decode(rawJson)
                }
            }

            actionState.value = parseResult.fold(
                onSuccess = { parsed ->
                    when (parsed) {
                        is BackupParseResult.Success -> BackupActionState(pendingRestore = parsed.snapshot)
                        is BackupParseResult.Error -> BackupActionState(errorMessage = parsed.message)
                    }
                },
                onFailure = { error ->
                    BackupActionState(
                        errorMessage = error.message ?: "Failed to read selected file."
                    )
                }
            )
        }
    }

    fun confirmRestore() {
        val snapshot = actionState.value.pendingRestore ?: return
        viewModelScope.launch {
            actionState.value = BackupActionState(isBusy = true)
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    repository.replaceAllFromBackup(snapshot)
                }
            }
            actionState.value = result.fold(
                onSuccess = {
                    BackupActionState(
                        statusMessage = "Restored ${snapshot.shelfProducts.size} bottles, " +
                            "${snapshot.routineSteps.size} steps, and ${snapshot.wishlistItems.size} wishlist items."
                    )
                },
                onFailure = { error ->
                    BackupActionState(
                        errorMessage = error.message ?: "Failed to restore backup."
                    )
                }
            )
        }
    }

    fun cancelRestore() {
        actionState.value = actionState.value.copy(pendingRestore = null)
    }

    fun clearMessages() {
        actionState.value = actionState.value.copy(
            statusMessage = null,
            errorMessage = null
        )
    }

    class Factory(private val repository: KuroShelfRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return BackupViewModel(repository) as T
        }
    }

    companion object {
        private const val MAX_BACKUP_BYTES: Int = 5 * 1024 * 1024
    }
}
