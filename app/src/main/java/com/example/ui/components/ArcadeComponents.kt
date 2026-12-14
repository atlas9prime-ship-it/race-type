package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.AppStrings
import com.example.model.TypingLanguage
import com.example.ui.theme.ArcadeBorderSubtle
import com.example.ui.theme.ArcadeSurface
import com.example.ui.theme.ArcadeSurfaceElevated
import com.example.ui.theme.ArcadeTextPrimary
import com.example.ui.theme.ArcadeTextSecondary
import com.example.ui.theme.ArcadeViolet
import com.example.ui.theme.ArcadeVoid
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.NeonGreen

@Composable
fun ArcadeBackground(
    crtEffectsEnabled: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        ArcadeVoid,
                        Color(0xFF0A0F1A),
                        ArcadeVoid
                    )
                )
            )
    ) {
        content()
        if (crtEffectsEnabled) {
            CrtScanlineOverlay(modifier = Modifier.fillMaxSize())
        }
    }
}

@Composable
fun CrtScanlineOverlay(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "crt_pulse")
    val beamOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "crt_beam"
    )

    Canvas(modifier = modifier) {
        val lineSpacing = 6.dp.toPx()
        var y = 0f
        while (y < size.height) {
            drawLine(
                color = Color.Black.copy(alpha = 0.16f),
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 1.dp.toPx()
            )
            y += lineSpacing
        }
        // Subtle travelling phosphor sweep
        val sweepY = size.height * beamOffset
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.Transparent,
                    NeonGreen.copy(alpha = 0.03f),
                    Color.Transparent
                ),
                startY = sweepY - 40.dp.toPx(),
                endY = sweepY + 40.dp.toPx()
            )
        )
    }
}

@Composable
fun NeonCard(
    modifier: Modifier = Modifier,
    glowColor: Color = NeonGreen,
    borderAlpha: Float = 0.55f,
    backgroundColor: Color = ArcadeSurface,
    cornerRadius: Dp = 14.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(cornerRadius),
        color = backgroundColor.copy(alpha = 0.94f),
        border = BorderStroke(
            width = 1.5.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    glowColor.copy(alpha = borderAlpha),
                    ArcadeViolet.copy(alpha = borderAlpha * 0.7f),
                    glowColor.copy(alpha = borderAlpha * 0.85f)
                )
            )
        ),
        tonalElevation = 4.dp
    ) {
        Column(content = content)
    }
}

@Composable
fun ArcadeActionButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    accentColor: Color = NeonGreen,
    filled: Boolean = false,
    enabled: Boolean = true,
    testTag: String? = null
) {
    val shape = RoundedCornerShape(12.dp)
    val bgColor = when {
        !enabled -> ArcadeSurfaceElevated.copy(alpha = 0.5f)
        filled -> accentColor
        else -> ArcadeSurfaceElevated
    }
    val contentColor = when {
        !enabled -> ArcadeTextSecondary
        filled -> ArcadeVoid
        else -> ArcadeTextPrimary
    }
    val borderColor = if (enabled) accentColor.copy(alpha = 0.85f) else ArcadeBorderSubtle

    Surface(
        modifier = modifier
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .fillMaxWidth()
            .height(54.dp)
            .clip(shape)
            .clickable(
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            ),
        shape = shape,
        color = bgColor,
        border = BorderStroke(1.5.dp, borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (filled) ArcadeVoid else accentColor,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun TypingLanguagePillSelector(
    selectedLanguage: TypingLanguage,
    strings: AppStrings,
    onSelect: (TypingLanguage) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(ArcadeSurfaceElevated)
            .border(1.dp, ArcadeBorderSubtle, RoundedCornerShape(10.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LanguageChipOption(
            label = strings.persianBadge,
            selected = selectedLanguage == TypingLanguage.PERSIAN,
            accent = ElectricPurple,
            onClick = { onSelect(TypingLanguage.PERSIAN) },
            modifier = Modifier
                .weight(1f)
                .testTag("typing_lang_persian_chip")
        )
        LanguageChipOption(
            label = strings.englishBadge,
            selected = selectedLanguage == TypingLanguage.ENGLISH,
            accent = NeonGreen,
            onClick = { onSelect(TypingLanguage.ENGLISH) },
            modifier = Modifier
                .weight(1f)
                .testTag("typing_lang_english_chip")
        )
    }
}

@Composable
fun LanguageChipOption(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg by animateColorAsState(
        targetValue = if (selected) accent.copy(alpha = 0.22f) else Color.Transparent,
        label = "chip_bg"
    )
    val border by animateColorAsState(
        targetValue = if (selected) accent else Color.Transparent,
        label = "chip_border"
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) accent else ArcadeTextSecondary,
        label = "chip_text"
    )

    Box(
        modifier = modifier
            .height(40.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(8.dp))
            .clickable(role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
