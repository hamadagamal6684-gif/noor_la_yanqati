package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.TasbihPresetEntity
import com.example.data.repository.QuranRepository
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldRich
import com.example.ui.theme.GoldLuminous

@Composable
fun TasbihScreen(
    presets: List<TasbihPresetEntity>,
    selectedPresetId: Long?,
    hapticEnabled: Boolean,
    lifetimeTotal: Long,
    onSelectPreset: (Long) -> Unit,
    onIncrement: (TasbihPresetEntity) -> Unit,
    onResetCurrent: (TasbihPresetEntity) -> Unit,
    onAddCustomPreset: (String, Int) -> Unit,
    onDeleteCustomPreset: (Long) -> Unit,
    onToggleHaptic: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val activePreset = presets.firstOrNull { it.id == selectedPresetId } ?: presets.firstOrNull()
    val haptics = LocalHapticFeedback.current
    var showAddDialog by remember { mutableStateOf(false) }
    var pressedBeat by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (pressedBeat) 0.94f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        finishedListener = { pressedBeat = false },
        label = "tasbihScale"
    )

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 110.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "المسبحة الإلكترونية",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = "إجمالي التسبيحات: ${QuranRepository.toArabicDigits(lifetimeTotal.toInt())}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }

                OutlinedButton(
                    onClick = { showAddDialog = true },
                    modifier = Modifier.testTag("tasbih_add_custom_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("إضافة ذكر")
                }
            }

            // Presets row
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(presets, key = { it.id }) { preset ->
                    FilterChip(
                        selected = activePreset?.id == preset.id,
                        onClick = { onSelectPreset(preset.id) },
                        label = { Text(preset.phrase) },
                        trailingIcon = if (!preset.isDefault) {
                            {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "حذف الذكر",
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clickable { onDeleteCustomPreset(preset.id) }
                                )
                            }
                        } else null
                    )
                }
            }

            if (activePreset != null) {
                val target = activePreset.targetCount.coerceAtLeast(1)
                val inRound = activePreset.currentCount % target
                val rounds = activePreset.currentCount / target
                val sweep = (inRound.toFloat() / target.toFloat()).coerceIn(0f, 1f) * 360f
                val trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                val arcColor = MaterialTheme.colorScheme.secondary

                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = activePreset.phrase,
                            style = MaterialTheme.typography.displayLarge.copy(fontSize = 26.sp),
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "الهدف: ${QuranRepository.toArabicDigits(target)} • الدورات: ${QuranRepository.toArabicDigits(rounds)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Glowing Interactive Tasbih Orb
                val interactionSource = remember { MutableInteractionSource() }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(250.dp)
                        .scale(scale)
                        .clip(CircleShape)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = ripple(bounded = true, color = GoldLuminous),
                            onClick = {
                                pressedBeat = true
                                if (hapticEnabled) {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                }
                                onIncrement(activePreset)
                            }
                        )
                        .testTag("tasbih_counter_orb")
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeWidth = 14.dp.toPx()
                        drawArc(
                            color = trackColor,
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = arcColor,
                            startAngle = -90f,
                            sweepAngle = if (activePreset.currentCount > 0 && inRound == 0) 360f else sweep,
                            useCenter = false,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(204.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(EmeraldRich, EmeraldDeep)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = QuranRepository.toArabicDigits(activePreset.currentCount),
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontSize = 54.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Color.White
                            )
                            Text(
                                text = "اضغط للتسبيح",
                                style = MaterialTheme.typography.labelLarge,
                                color = GoldLuminous
                            )
                            Text(
                                text = "الإجمالي للذكر: ${QuranRepository.toArabicDigits(activePreset.totalCount.toInt())}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.78f)
                            )
                        }
                    }
                }

                // Controls Card
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Vibration, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("اهتزاز عند التسبيح", style = MaterialTheme.typography.bodyLarge)
                        }
                        Switch(
                            checked = hapticEnabled,
                            onCheckedChange = onToggleHaptic,
                            modifier = Modifier.testTag("tasbih_haptic_switch")
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    OutlinedButton(
                        onClick = { onResetCurrent(activePreset) },
                        modifier = Modifier.testTag("tasbih_reset_button")
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("تصفير العداد الحالي")
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var newPhrase by remember { mutableStateOf("") }
        var selectedTarget by remember { mutableStateOf(33) }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("إضافة ذكر جديد") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = newPhrase,
                        onValueChange = { newPhrase = it },
                        label = { Text("نص الذكر") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tasbih_custom_phrase_input")
                    )
                    Text("العدد المستهدف:", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(33, 99, 100, 1000).forEach { targetVal ->
                            FilterChip(
                                selected = selectedTarget == targetVal,
                                onClick = { selectedTarget = targetVal },
                                label = { Text(QuranRepository.toArabicDigits(targetVal)) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddCustomPreset(newPhrase, selectedTarget)
                        showAddDialog = false
                    },
                    enabled = newPhrase.isNotBlank()
                ) {
                    Text("حفظ")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("إلغاء")
                }
            }
        )
    }
}
