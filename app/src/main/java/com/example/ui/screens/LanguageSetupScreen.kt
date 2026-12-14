package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.BilingualStrings
import com.example.model.UiLanguage
import com.example.ui.components.ArcadeBackground
import com.example.ui.components.NeonCard
import com.example.ui.theme.ArcadeSurfaceElevated
import com.example.ui.theme.ArcadeTextPrimary
import com.example.ui.theme.ArcadeTextSecondary
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.VazirmatnFamily

@Composable
fun LanguageSetupScreen(
    onLanguageSelected: (UiLanguage) -> Unit
) {
    val en = BilingualStrings.English
    val fa = BilingualStrings.Persian

    ArcadeBackground(crtEffectsEnabled = true) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp, vertical = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Retro Arcade Badge + Hero Accent
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(16.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_arcade_hero_1797278936085),
                        contentDescription = "Race Type retro arcade grid",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .alpha(0.65f)
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Bolt,
                                contentDescription = null,
                                tint = NeonGreen,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "RACE TYPE",
                                style = MaterialTheme.typography.displayMedium,
                                color = NeonGreen
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "سرعت تایپ",
                            fontFamily = VazirmatnFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            color = ElectricPurple
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Icon(
                    imageVector = Icons.Filled.Language,
                    contentDescription = null,
                    tint = NeonGreen,
                    modifier = Modifier.size(34.dp)
                )

                Text(
                    text = en.chooseLanguageTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = ArcadeTextPrimary,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = fa.chooseLanguageSubtitle,
                    fontFamily = VazirmatnFamily,
                    fontSize = 15.sp,
                    color = ArcadeTextSecondary,
                    textAlign = TextAlign.Center
                )

                // Option 1: Persian (فارسی)
                LanguageChoiceCard(
                    title = "فارسی (Persian)",
                    subtitle = "رابط کاربری فارسی • چیدمان راست‌به‌چپ",
                    accentColor = ElectricPurple,
                    isPersianText = true,
                    onClick = { onLanguageSelected(UiLanguage.PERSIAN) },
                    modifier = Modifier.testTag("choose_ui_persian")
                )

                // Option 2: English
                LanguageChoiceCard(
                    title = "English",
                    subtitle = "English Interface • Left-to-Right Layout",
                    accentColor = NeonGreen,
                    isPersianText = false,
                    onClick = { onLanguageSelected(UiLanguage.ENGLISH) },
                    modifier = Modifier.testTag("choose_ui_english")
                )

                NeonCard(
                    glowColor = ElectricPurple,
                    borderAlpha = 0.35f,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Keyboard,
                            contentDescription = null,
                            tint = NeonGreen,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = en.chooseLanguageNote,
                                style = MaterialTheme.typography.bodyMedium,
                                color = ArcadeTextSecondary
                            )
                            Text(
                                text = fa.chooseLanguageNote,
                                fontFamily = VazirmatnFamily,
                                fontSize = 13.sp,
                                color = ArcadeTextSecondary.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LanguageChoiceCard(
    title: String,
    subtitle: String,
    accentColor: Color,
    isPersianText: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(14.dp)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(role = Role.Button, onClick = onClick),
        shape = shape,
        color = ArcadeSurfaceElevated,
        border = BorderStroke(2.dp, accentColor.copy(alpha = 0.85f)),
        tonalElevation = 6.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontFamily = if (isPersianText) VazirmatnFamily else MaterialTheme.typography.titleLarge.fontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = accentColor
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    fontFamily = if (isPersianText) VazirmatnFamily else MaterialTheme.typography.bodyMedium.fontFamily,
                    fontSize = 13.sp,
                    color = ArcadeTextSecondary
                )
            }
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = accentColor.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.55f))
            ) {
                Text(
                    text = if (isPersianText) "FA" else "EN",
                    style = MaterialTheme.typography.labelLarge,
                    color = accentColor,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }
    }
}
