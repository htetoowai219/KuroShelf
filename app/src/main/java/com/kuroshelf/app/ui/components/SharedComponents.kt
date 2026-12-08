package com.kuroshelf.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kuroshelf.app.domain.model.MascotState
import com.kuroshelf.app.domain.model.ProductCategory
import com.kuroshelf.app.domain.model.ProductStatus
import com.kuroshelf.app.ui.theme.JetBrainsMonoFamily
import com.kuroshelf.app.ui.theme.KuroColors

val PRESET_PAO_MONTHS = listOf(3, 6, 12, 24)
val KuroSheetShape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)

@Composable
fun KuroSheetDragHandle(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 12.dp, bottom = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(width = 40.dp, height = 4.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(KuroColors.OutlineVariant)
        )
    }
}

@Composable
fun KuroModalSheetHeader(
    title: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    eyebrow: String? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp)
        ) {
            if (!eyebrow.isNullOrBlank()) {
                Text(
                    text = eyebrow.uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = KuroColors.Primary,
                    letterSpacing = 0.8.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = KuroColors.TextPrimary
            )
        }
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(KuroColors.SurfaceContainerHigh)
                .border(1.dp, KuroColors.OutlineVariant, CircleShape)
                .clickable(onClick = onDismiss),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "Close",
                tint = KuroColors.TextSecondary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun KuroCircleIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showBadgeDot: Boolean = false,
    containerColor: Color = KuroColors.SurfaceContainerLowest,
    tint: Color = KuroColors.TextSecondary
) {
    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(containerColor)
                .border(1.dp, KuroColors.OutlineVariant, CircleShape)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(19.dp)
            )
        }
        if (showBadgeDot) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(1.dp)
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(KuroColors.Primary)
                    .border(1.5.dp, KuroColors.Surface, CircleShape)
            )
        }
    }
}

@Composable
fun KuroFlatCard(
    modifier: Modifier = Modifier,
    containerColor: Color = KuroColors.SurfaceContainerLowest,
    borderColor: Color = KuroColors.OutlineVariant,
    cornerRadius: Dp = 12.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clip(shape).clickable(onClick = onClick) else Modifier),
        shape = shape,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = 0.dp,
        tonalElevation = 0.dp
    ) {
        Column(content = content)
    }
}

@Composable
fun KuroChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    useMonoFont: Boolean = false
) {
    val shape = RoundedCornerShape(999.dp)
    val bgColor = if (selected) KuroColors.Primary else KuroColors.SurfaceContainerLowest
    val borderColor = if (selected) KuroColors.Primary else KuroColors.OutlineVariant
    val textColor = if (selected) KuroColors.OnPrimary else KuroColors.TextSecondary

    Box(
        modifier = modifier
            .clip(shape)
            .background(bgColor)
            .border(1.dp, borderColor, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = if (useMonoFont) {
                MaterialTheme.typography.labelLarge.copy(
                    fontFamily = JetBrainsMonoFamily,
                    fontFeatureSettings = "tnum"
                )
            } else {
                MaterialTheme.typography.labelLarge
            },
            color = textColor
        )
    }
}

@Composable
fun KuroPillBadge(
    text: String,
    backgroundColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier,
    useMonoFont: Boolean = false
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(backgroundColor)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = if (useMonoFont) {
                MaterialTheme.typography.labelSmall
            } else {
                MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
            },
            color = textColor
        )
    }
}

@Composable
fun ProductStatusBadge(
    status: ProductStatus,
    label: String,
    modifier: Modifier = Modifier
) {
    val (bg, fg) = when (status) {
        ProductStatus.ACTIVE -> KuroColors.StatusActiveBg to KuroColors.StatusActiveText
        ProductStatus.EXPIRING_SOON -> KuroColors.StatusExpiringBg to KuroColors.StatusExpiringText
        ProductStatus.EXPIRED -> KuroColors.StatusExpiredBg to KuroColors.StatusExpiredText
        ProductStatus.UNOPENED -> KuroColors.StatusUnopenedBg to KuroColors.StatusUnopenedText
        ProductStatus.FINISHED -> KuroColors.StatusFinishedBg to KuroColors.StatusFinishedText
    }
    KuroPillBadge(
        text = label,
        backgroundColor = bg,
        textColor = fg,
        modifier = modifier,
        useMonoFont = true
    )
}

@Composable
fun CategoryPickerRow(
    selected: ProductCategory,
    onSelect: (ProductCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ProductCategory.entries.forEach { category ->
            KuroChip(
                label = category.displayName,
                selected = category == selected,
                onClick = { onSelect(category) }
            )
        }
    }
}

@Composable
fun PaoQuickSelectSection(
    selectedPreset: Int?,
    isCustomMode: Boolean,
    customMonthsText: String,
    paoError: String?,
    onSelectPreset: (Int) -> Unit,
    onSelectCustom: () -> Unit,
    onCustomTextChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "PAO Duration (months after opening)",
            style = MaterialTheme.typography.labelLarge,
            color = KuroColors.TextPrimary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PRESET_PAO_MONTHS.forEach { months ->
                KuroChip(
                    label = "${months}M",
                    selected = !isCustomMode && selectedPreset == months,
                    onClick = { onSelectPreset(months) },
                    useMonoFont = true
                )
            }
            KuroChip(
                label = "Custom",
                selected = isCustomMode,
                onClick = onSelectCustom
            )
        }

        if (isCustomMode) {
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = customMonthsText,
                onValueChange = { input ->
                    if (input.all { it.isDigit() } && input.length <= 3) {
                        onCustomTextChange(input)
                    }
                },
                label = { Text("Custom months (1–120)") },
                singleLine = true,
                isError = paoError != null,
                supportingText = paoError?.let { msg ->
                    { Text(text = msg, color = KuroColors.StatusExpiredText) }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = kuroTextFieldColors(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun KuroEmptyState(
    title: String,
    subtitle: String,
    ctaLabel: String,
    onCtaClick: () -> Unit,
    modifier: Modifier = Modifier,
    mascotState: MascotState = MascotState.EMPTY_CURIOUS
) {
    KuroFlatCard(
        modifier = modifier.padding(vertical = 12.dp),
        containerColor = KuroColors.SurfaceContainerLow,
        borderColor = KuroColors.OutlineVariant
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            KuroMascot(state = mascotState, size = 84.dp)
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = KuroColors.TextPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = KuroColors.TextSecondary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(18.dp))
            KuroPrimaryButton(
                label = ctaLabel,
                onClick = onCtaClick
            )
        }
    }
}

@Composable
fun KuroPrimaryButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 13.dp),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp,
            disabledElevation = 0.dp
        ),
        colors = ButtonDefaults.buttonColors(
            containerColor = KuroColors.Primary,
            contentColor = KuroColors.OnPrimary,
            disabledContainerColor = KuroColors.SurfaceContainerHighest,
            disabledContentColor = KuroColors.TextMuted
        )
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = LocalContentColor.current
        )
    }
}

@Composable
fun KuroSecondaryButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(1.dp, KuroColors.OutlineVariant),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 11.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = KuroColors.SurfaceContainerLowest,
            contentColor = KuroColors.TextPrimary
        )
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = LocalContentColor.current
        )
    }
}

@Composable
fun kuroTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = KuroColors.TextPrimary,
    unfocusedTextColor = KuroColors.TextPrimary,
    focusedPlaceholderColor = KuroColors.TextMuted,
    unfocusedPlaceholderColor = KuroColors.TextMuted,
    focusedBorderColor = KuroColors.Primary,
    unfocusedBorderColor = KuroColors.OutlineVariant,
    errorBorderColor = KuroColors.StatusExpiredText,
    focusedLabelColor = KuroColors.Primary,
    unfocusedLabelColor = KuroColors.TextSecondary,
    errorLabelColor = KuroColors.StatusExpiredText,
    cursorColor = KuroColors.Primary,
    errorCursorColor = KuroColors.StatusExpiredText,
    focusedContainerColor = KuroColors.SurfaceContainerLowest,
    unfocusedContainerColor = KuroColors.SurfaceContainerLowest,
    errorContainerColor = KuroColors.SurfaceContainerLowest
)
