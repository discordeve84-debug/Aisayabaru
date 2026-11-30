package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.KafkaModelSheet
import com.example.data.personality.PersonalityTrait
import com.example.data.personality.SpeechStyle
import com.example.ui.components.GothicAtmosphereBackdrop
import com.example.ui.components.MagentaPillButton
import com.example.ui.components.WingOrnamentMode
import com.example.ui.theme.MagentaAccentText
import com.example.ui.theme.MagentaBannerBg
import com.example.ui.theme.MagentaBg
import com.example.ui.theme.MagentaCard
import com.example.ui.theme.MagentaInputBg
import com.example.ui.theme.MagentaPrimaryBright
import com.example.ui.theme.MagentaSecurityBorder
import com.example.ui.theme.MagentaText
import com.example.ui.theme.MagentaTextMuted

@Composable
fun PersonalityScreen(
    activeTrait: PersonalityTrait,
    activeSpeechStyle: SpeechStyle,
    kafkaExpressionId: String,
    onApplyPersonality: (PersonalityTrait, SpeechStyle) -> Unit,
    onResetToNeutral: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val avatarRes = KafkaModelSheet.expressionDrawable(kafkaExpressionId)
    var draftTrait by remember(activeTrait) { mutableStateOf(activeTrait) }
    var draftStyle by remember(activeTrait, activeSpeechStyle) { mutableStateOf(activeSpeechStyle) }
    val traits = remember { PersonalityTrait.selectableTraits }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MagentaBg),
    ) {
        GothicAtmosphereBackdrop(
            wingMode = WingOrnamentMode.TOP_RIGHT_ONLY,
            modifier = Modifier.fillMaxSize(),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.Center)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            // Header: tombol kembali, avatar Kafka, judul "Personality", subjudul "Kafka • AI Saya"
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.testTag("personality_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Kembali",
                        tint = MagentaText,
                    )
                }

                Image(
                    painter = painterResource(id = avatarRes),
                    contentDescription = "Avatar Kafka",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, MagentaPrimaryBright, CircleShape),
                )

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Personality",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MagentaText,
                    )
                    Text(
                        text = "${KafkaModelSheet.CHARACTER_NAME} • AI Saya",
                        style = MaterialTheme.typography.bodySmall,
                        color = MagentaTextMuted,
                    )
                }

                if (activeTrait != PersonalityTrait.NORMAL) {
                    Surface(
                        shape = CircleShape,
                        color = MagentaBannerBg.copy(alpha = 0.72f),
                        border = BorderStroke(1.dp, MagentaPrimaryBright.copy(alpha = 0.65f)),
                    ) {
                        Text(
                            text = "Aktif: ${activeTrait.displayName}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MagentaAccentText,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Grid 2 kolom berisi 8 kartu sifat
            val rows = remember(traits) { traits.chunked(2) }
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                rows.forEach { pair ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                    ) {
                        pair.forEach { trait ->
                            PersonalityGridCard(
                                trait = trait,
                                selected = draftTrait == trait,
                                onClick = {
                                    draftTrait = trait
                                    draftStyle = trait.defaultSpeechStyle
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Image(
                painter = painterResource(id = R.drawable.pembatas),
                contentDescription = null,
                contentScale = ContentScale.FillWidth,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Pilihan "Bahasa omongan": Manusia, Robot, Imut
            Text(
                text = "Bahasa omongan",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MagentaText,
            )

            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MagentaCard.copy(alpha = 0.94f),
                border = BorderStroke(1.dp, MagentaSecurityBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(5.dp),
                ) {
                    SpeechStyle.entries.forEach { style ->
                        SpeechStyleSegmentButton(
                            style = style,
                            selected = draftStyle == style,
                            onClick = { draftStyle = style },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Kotak "Contoh ucapan [nama sifat]" dengan avatar
            val previewTitle = if (draftTrait == PersonalityTrait.NORMAL) {
                "Contoh ucapan Netral"
            } else {
                "Contoh ucapan ${draftTrait.displayName}"
            }
            Text(
                text = previewTitle,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MagentaText,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MagentaCard.copy(alpha = 0.92f),
                border = BorderStroke(1.dp, MagentaSecurityBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("personality_preview_box"),
            ) {
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                ) {
                    Image(
                        painter = painterResource(id = avatarRes),
                        contentDescription = "Avatar Kafka",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .border(1.2.dp, MagentaPrimaryBright, CircleShape),
                    )
                    Text(
                        text = draftTrait.previewExample(draftStyle),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = if (draftStyle == SpeechStyle.ROBOT) {
                                FontFamily.Monospace
                            } else {
                                FontFamily.Default
                            },
                            lineHeight = 20.sp,
                        ),
                        color = MagentaText,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Tombol "Pakai sifat ini"
            MagentaPillButton(
                text = "Pakai sifat ini",
                onClick = { onApplyPersonality(draftTrait, draftStyle) },
                enabled = draftTrait != PersonalityTrait.NORMAL,
                icon = Icons.Rounded.Check,
                testTag = "personality_apply_button",
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Tombol teks "Kembali ke netral"
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxWidth(),
            ) {
                TextButton(
                    onClick = {
                        draftTrait = PersonalityTrait.NORMAL
                        draftStyle = SpeechStyle.MANUSIA
                        onResetToNeutral()
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MagentaAccentText,
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("personality_reset_neutral_button"),
                ) {
                    Text(
                        text = "Kembali ke netral",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun PersonalityGridCard(
    trait: PersonalityTrait,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cardShape = RoundedCornerShape(16.dp)
    val bgDrawable = if (selected) R.drawable.kartu_terpilih else R.drawable.kartu_normal

    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 82.dp)
            .minimumInteractiveComponentSize()
            .then(
                if (selected) {
                    Modifier.shadow(
                        elevation = 10.dp,
                        shape = cardShape,
                        ambientColor = MagentaPrimaryBright,
                        spotColor = MagentaPrimaryBright,
                    )
                } else {
                    Modifier
                },
            )
            .clip(cardShape)
            .border(
                width = if (selected) 1.8.dp else 1.dp,
                color = if (selected) MagentaPrimaryBright else MagentaSecurityBorder,
                shape = cardShape,
            )
            .clickable(onClick = onClick)
            .testTag("personality_card_${trait.id}"),
    ) {
        Image(
            painter = painterResource(id = bgDrawable),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.matchParentSize(),
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 12.dp),
        ) {
            if (trait.iconRes != null) {
                Image(
                    painter = painterResource(id = trait.iconRes),
                    contentDescription = trait.displayName,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(38.dp),
                )
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = trait.displayName,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                    ),
                    color = MagentaText,
                )
                Text(
                    text = trait.description,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 11.5.sp,
                        lineHeight = 15.sp,
                    ),
                    color = MagentaTextMuted,
                )
            }
        }
    }
}

@Composable
private fun SpeechStyleSegmentButton(
    style: SpeechStyle,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .defaultMinSize(minHeight = 46.dp)
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(20.dp))
            .then(
                if (selected) {
                    Modifier
                } else {
                    Modifier.background(MagentaInputBg.copy(alpha = 0.55f))
                },
            )
            .clickable(onClick = onClick)
            .testTag("personality_style_${style.id}"),
    ) {
        if (selected) {
            Image(
                painter = painterResource(id = R.drawable.tombol_pill),
                contentDescription = null,
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.matchParentSize(),
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 8.dp),
        ) {
            Image(
                painter = painterResource(id = style.iconRes),
                contentDescription = style.label,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(26.dp),
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = style.label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 12.sp,
                ),
                color = if (selected) Color.White else MagentaText,
                textAlign = TextAlign.Center,
            )
        }
    }
}
