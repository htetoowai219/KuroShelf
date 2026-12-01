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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kuroshelf.app.domain.model.MascotState
import com.kuroshelf.app.domain.model.ProductCategory
import com.kuroshelf.app.domain.model.ProductStatus
import com.kuroshelf.app.ui.theme.KuroColors

val PRESET_PAO_MONTHS = listOf(3, 6, 12, 24)

@Composable
fun KuroFlatCard(
    modifier: Modifier = Modifier,
    containerColor: Color = KuroColors.Surface,
    borderColor: Color = KuroColors.Border,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(16.dp)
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
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(999.dp)
    val bgColor = if (selected) KuroColors.BlushContainer else KuroColors.Surface
    val borderColor = if (selected) KuroColors.RoseAccent else KuroColors.Border
    val textColor = if (selected) KuroColors.RoseAccentDark else KuroColors.TextSecondary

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
            style = MaterialTheme.typography.labelLarge,
            color = textColor
        )
    }
}

@Composable
fun KuroPillBadge(
    text: String,
    backgroundColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier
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
            style = MaterialTheme.typography.labelSmall,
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
    KuroPillBadge(text = label, backgroundColor = bg, textColor = fg, modifier = modifier)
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
                    onClick = { onSelectPreset(months) }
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
        containerColor = KuroColors.Surface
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
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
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
        shape = RoundedCornerShape(12.dp),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp,
            disabledElevation = 0.dp
        ),
        colors = ButtonDefaults.buttonColors(
            containerColor = KuroColors.RoseAccent,
            contentColor = KuroColors.OnRoseAccent,
            disabledContainerColor = KuroColors.Border,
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
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, KuroColors.Border),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = KuroColors.Surface,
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
    focusedBorderColor = KuroColors.RoseAccent,
    unfocusedBorderColor = KuroColors.Border,
    focusedLabelColor = KuroColors.RoseAccentDark,
    unfocusedLabelColor = KuroColors.TextSecondary,
    cursorColor = KuroColors.RoseAccent,
    focusedContainerColor = KuroColors.Surface,
    unfocusedContainerColor = KuroColors.Surface
)
