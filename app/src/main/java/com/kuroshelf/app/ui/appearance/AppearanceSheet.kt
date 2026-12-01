package com.kuroshelf.app.ui.appearance

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.kuroshelf.app.domain.model.ThemeMode
import com.kuroshelf.app.ui.components.KuroFlatCard
import com.kuroshelf.app.ui.theme.KuroColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppearanceSheet(
    selectedMode: ThemeMode,
    onSelectMode: (ThemeMode) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = KuroColors.Background
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Appearance",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "Choose how KuroShelf looks on this device.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            AppearanceOptionRow(
                title = "System",
                subtitle = "Matches your device light or dark setting",
                icon = Icons.Rounded.BrightnessAuto,
                selected = selectedMode == ThemeMode.SYSTEM,
                onClick = { onSelectMode(ThemeMode.SYSTEM) }
            )

            AppearanceOptionRow(
                title = "Light",
                subtitle = "Minimalist soft pink & white",
                icon = Icons.Rounded.LightMode,
                selected = selectedMode == ThemeMode.LIGHT,
                onClick = { onSelectMode(ThemeMode.LIGHT) }
            )

            AppearanceOptionRow(
                title = "Dark",
                subtitle = "Warm plum-charcoal & soft rose",
                icon = Icons.Rounded.DarkMode,
                selected = selectedMode == ThemeMode.DARK,
                onClick = { onSelectMode(ThemeMode.DARK) }
            )
        }
    }
}

@Composable
private fun AppearanceOptionRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    KuroFlatCard(
        containerColor = if (selected) KuroColors.BlushContainer else KuroColors.Surface,
        borderColor = if (selected) KuroColors.RoseAccent else KuroColors.Border,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(if (selected) KuroColors.BlushContainerStrong else KuroColors.BlushContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) KuroColors.RoseAccentDark else KuroColors.TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (selected) KuroColors.RoseAccentDark else KuroColors.TextPrimary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = KuroColors.TextSecondary
                )
            }

            if (selected) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(KuroColors.RoseAccent),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Selected",
                        tint = KuroColors.OnRoseAccent,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
