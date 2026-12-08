package com.kuroshelf.app.ui.backup

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kuroshelf.app.ui.components.KuroFlatCard
import com.kuroshelf.app.ui.components.KuroModalSheetHeader
import com.kuroshelf.app.ui.components.KuroPrimaryButton
import com.kuroshelf.app.ui.components.KuroSecondaryButton
import com.kuroshelf.app.ui.components.KuroSheetDragHandle
import com.kuroshelf.app.ui.components.KuroSheetShape
import com.kuroshelf.app.ui.theme.KuroColors
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackupSheet(
    viewModel: BackupViewModel,
    onDismiss: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val createDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            viewModel.exportToUri(context.contentResolver, uri)
        }
    }

    val openDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.previewImportFromUri(context.contentResolver, uri)
        }
    }

    ModalBottomSheet(
        onDismissRequest = {
            viewModel.clearMessages()
            onDismiss()
        },
        sheetState = sheetState,
        shape = KuroSheetShape,
        containerColor = KuroColors.Surface,
        dragHandle = { KuroSheetDragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            KuroModalSheetHeader(
                eyebrow = "Local Data",
                title = "Backup & Restore",
                onDismiss = {
                    viewModel.clearMessages()
                    onDismiss()
                }
            )

            Text(
                text = "Save or restore your entire KuroShelf as a local JSON file. Everything stays offline on your device.",
                style = MaterialTheme.typography.bodyMedium,
                color = KuroColors.TextSecondary
            )

            KuroFlatCard(
                containerColor = KuroColors.SurfaceContainerLow,
                borderColor = KuroColors.OutlineVariant,
                cornerRadius = 12.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "On this device",
                        style = MaterialTheme.typography.labelLarge,
                        color = KuroColors.Primary,
                        modifier = Modifier.padding(end = 12.dp)
                    )
                    Text(
                        text = "${uiState.shelfCount} bottles · ${uiState.routineCount} steps · ${uiState.wishlistCount} wishlist",
                        style = MaterialTheme.typography.labelSmall,
                        color = KuroColors.TextPrimary,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (uiState.isBusy) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = KuroColors.Primary
                    )
                    Spacer(modifier = Modifier.padding(horizontal = 6.dp))
                    Text(
                        text = "Processing backup…",
                        style = MaterialTheme.typography.labelMedium,
                        color = KuroColors.TextSecondary
                    )
                }
            }

            uiState.statusMessage?.let { message ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(KuroColors.StatusActiveBg)
                        .border(
                            1.dp,
                            KuroColors.StatusActiveText.copy(alpha = 0.25f),
                            RoundedCornerShape(12.dp)
                        )
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = KuroColors.StatusActiveText
                    )
                }
            }

            uiState.errorMessage?.let { error ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(KuroColors.StatusExpiredBg)
                        .border(
                            1.dp,
                            KuroColors.StatusExpiredText.copy(alpha = 0.25f),
                            RoundedCornerShape(12.dp)
                        )
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = error,
                        style = MaterialTheme.typography.bodyMedium,
                        color = KuroColors.StatusExpiredText
                    )
                }
            }

            KuroFlatCard(
                containerColor = KuroColors.SurfaceContainerLowest,
                borderColor = KuroColors.OutlineVariant,
                cornerRadius = 12.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Export Backup",
                        style = MaterialTheme.typography.titleMedium,
                        color = KuroColors.TextPrimary
                    )
                    Text(
                        text = "Creates a portable JSON file containing your PAO shelf, empty reviews, routine schedules, and wishlist.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = KuroColors.TextSecondary
                    )
                    KuroPrimaryButton(
                        label = "Export JSON Backup",
                        enabled = !uiState.isBusy,
                        onClick = {
                            val defaultName = "kuroshelf-backup-${LocalDate.now()}.json"
                            createDocumentLauncher.launch(defaultName)
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            KuroFlatCard(
                containerColor = KuroColors.SurfaceContainerLowest,
                borderColor = KuroColors.OutlineVariant,
                cornerRadius = 12.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Restore Backup",
                        style = MaterialTheme.typography.titleMedium,
                        color = KuroColors.TextPrimary
                    )
                    Text(
                        text = "Pick a previously exported KuroShelf JSON file. You will see its item counts before replacing local data.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = KuroColors.TextSecondary
                    )
                    KuroSecondaryButton(
                        label = "Choose Backup File",
                        enabled = !uiState.isBusy,
                        onClick = {
                            openDocumentLauncher.launch(
                                arrayOf("application/json", "text/plain", "*/*")
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.height(2.dp))
        }
    }

    val pending = uiState.pendingRestore
    if (pending != null) {
        AlertDialog(
            onDismissRequest = { viewModel.cancelRestore() },
            containerColor = KuroColors.Surface,
            title = {
                Text(
                    text = "Restore this backup?",
                    style = MaterialTheme.typography.titleLarge,
                    color = KuroColors.TextPrimary
                )
            },
            text = {
                Text(
                    text = "Found ${pending.shelfProducts.size} shelf bottle${if (pending.shelfProducts.size == 1) "" else "s"}, " +
                        "${pending.routineSteps.size} routine step${if (pending.routineSteps.size == 1) "" else "s"}, and " +
                        "${pending.wishlistItems.size} wishlist item${if (pending.wishlistItems.size == 1) "" else "s"}.\n\n" +
                        "Restoring will replace all current data on this device.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = KuroColors.TextSecondary
                )
            },
            confirmButton = {
                KuroPrimaryButton(
                    label = "Restore Backup",
                    onClick = { viewModel.confirmRestore() }
                )
            },
            dismissButton = {
                TextButton(onClick = { viewModel.cancelRestore() }) {
                    Text(
                        text = "Cancel",
                        color = KuroColors.TextSecondary,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        )
    }
}
