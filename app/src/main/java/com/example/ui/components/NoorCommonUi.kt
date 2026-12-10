package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioTrackKind
import com.example.audio.QuranAudioState
import com.example.data.repository.QuranRepository
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.GoldAntique
import com.example.ui.theme.GoldLuminous

@Composable
fun IslamicStarBadge(
    number: Int,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    accentColor: Color = MaterialTheme.colorScheme.secondary,
    textColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val side = this.size.minDimension * 0.68f
            val topLeft = Offset((this.size.width - side) / 2f, (this.size.height - side) / 2f)
            drawRect(
                color = accentColor.copy(alpha = 0.22f),
                topLeft = topLeft,
                size = Size(side, side)
            )
            drawRect(
                color = accentColor,
                topLeft = topLeft,
                size = Size(side, side),
                style = Stroke(width = 2.2f)
            )
            rotate(45f) {
                drawRect(
                    color = accentColor.copy(alpha = 0.22f),
                    topLeft = topLeft,
                    size = Size(side, side)
                )
                drawRect(
                    color = accentColor,
                    topLeft = topLeft,
                    size = Size(side, side),
                    style = Stroke(width = 2.2f)
                )
            }
        }
        Text(
            text = QuranRepository.toArabicDigits(number),
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            ),
            color = textColor
        )
    }
}

@Composable
fun AudioMiniPlayerBar(
    audioState: QuranAudioState,
    onTogglePlayPause: () -> Unit,
    onSeekTo: (Int) -> Unit,
    onSkipBy: (Int) -> Unit,
    onClose: () -> Unit,
    onOpenActiveTrack: (AudioTrackKind, Int?) -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = audioState.activeTrackId != null,
        enter = slideInVertically { it },
        exit = slideOutVertically { it },
        modifier = modifier
    ) {
        if (audioState.activeTrackId == null) return@AnimatedVisibility
        val titleText = audioState.trackTitle.ifBlank { "سورة ${audioState.surahName}" }
        val subtitleText = audioState.trackSubtitle.ifBlank { audioState.reciter.nameAr }
        Surface(
            color = EmeraldDeep,
            contentColor = Color.White,
            shape = RoundedCornerShape(20.dp),
            tonalElevation = 8.dp,
            shadowElevation = 10.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Column(
                modifier = Modifier
                    .clickable { onOpenActiveTrack(audioState.activeTrackKind, audioState.surahNumber) }
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(GoldLuminous.copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (audioState.isOfflinePlayback) {
                                Icons.Rounded.CloudDone
                            } else {
                                Icons.Rounded.Wifi
                            },
                            contentDescription = if (audioState.isOfflinePlayback) "تشغيل من الجهاز" else "تشغيل عبر الإنترنت",
                            tint = GoldLuminous,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = titleText,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = subtitleText,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.78f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    IconButton(
                        onClick = { onSkipBy(-10_000) },
                        modifier = Modifier.testTag("mini_player_rewind")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Replay10,
                            contentDescription = "تقديم ١٠ ثوانٍ",
                            tint = Color.White
                        )
                    }

                    if (audioState.isBuffering) {
                        CircularProgressIndicator(
                            color = GoldLuminous,
                            strokeWidth = 2.5.dp,
                            modifier = Modifier
                                .padding(horizontal = 8.dp)
                                .size(26.dp)
                        )
                    } else {
                        IconButton(
                            onClick = onTogglePlayPause,
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(GoldLuminous)
                                .testTag("mini_player_play_pause")
                        ) {
                            Icon(
                                imageVector = if (audioState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = if (audioState.isPlaying) "إيقاف مؤقت" else "تشغيل",
                                tint = EmeraldDeep
                            )
                        }
                    }

                    IconButton(
                        onClick = { onSkipBy(10_000) },
                        modifier = Modifier.testTag("mini_player_forward")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Forward10,
                            contentDescription = "ترجيع ١٠ ثوانٍ",
                            tint = Color.White
                        )
                    }

                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("mini_player_close")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "إغلاق المشغل",
                            tint = Color.White.copy(alpha = 0.8f)
                        )
                    }
                }

                if (audioState.durationMs > 0) {
                    val progress = (audioState.positionMs.toFloat() / audioState.durationMs.toFloat())
                        .coerceIn(0f, 1f)
                    Slider(
                        value = progress,
                        onValueChange = { frac -> onSeekTo((frac * audioState.durationMs).toInt()) },
                        colors = SliderDefaults.colors(
                            thumbColor = GoldLuminous,
                            activeTrackColor = GoldLuminous,
                            inactiveTrackColor = Color.White.copy(alpha = 0.25f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(24.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = formatAudioTime(audioState.positionMs),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.78f)
                        )
                        Text(
                            text = formatAudioTime(audioState.durationMs),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.78f)
                        )
                    }
                }

                audioState.errorMessage?.let { err ->
                    Text(
                        text = err,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFFFD5D5),
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }
    }
}

private fun formatAudioTime(ms: Int): String {
    val totalSec = (ms / 1000).coerceAtLeast(0)
    val min = totalSec / 60
    val sec = totalSec % 60
    return "${min.toString().padStart(2, '0')}:${sec.toString().padStart(2, '0')}"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DedicationAndSettingsSheet(
    currentThemeMode: AppThemeMode,
    onSelectTheme: (AppThemeMode) -> Unit,
    onShareApp: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "نور لا ينقطع",
                style = MaterialTheme.typography.displayLarge.copy(fontSize = 28.sp),
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "صدقة جارية عن روح",
                style = MaterialTheme.typography.titleMedium,
                color = GoldAntique
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "عمر رمضان وعمرو الجوهري",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "«اللَّهُمَّ اغْفِرْ لَهُمَا وَارْحَمْهُمَا، وَاجْعَلْ هَذَا التَّطْبِيقَ نُورًا لَا يَنْقَطِعُ فِي صَحِيفَتِهِمَا، وَصَدَقَةً جَارِيَةً لَهُمَا وَلِجَمِيعِ أَمْوَاتِ الْمُسْلِمِينَ».",
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontFamily = AmiriFontFamily,
                    fontSize = 18.sp,
                    lineHeight = 30.sp
                ),
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "مظهر التطبيق",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.align(Alignment.Start)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                AppThemeMode.entries.forEach { mode ->
                    FilterChip(
                        selected = currentThemeMode == mode,
                        onClick = { onSelectTheme(mode) },
                        label = { Text(mode.labelAr) },
                        leadingIcon = {
                            if (mode == AppThemeMode.DARK) {
                                Icon(Icons.Rounded.DarkMode, contentDescription = null, modifier = Modifier.size(16.dp))
                            } else if (mode == AppThemeMode.LIGHT) {
                                Icon(Icons.Rounded.LightMode, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = onShareApp,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("share_dedication_button")
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("مشاركة الصدقة الجارية")
            }
        }
    }
}
