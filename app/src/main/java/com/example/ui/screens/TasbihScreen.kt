package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.TasbihHistoryEntity
import com.example.data.local.TasbihStateEntity
import com.example.data.local.UserPreferences
import com.example.domain.prayer.toBengaliDigits
import com.example.i18n.AppLanguage
import com.example.i18n.LocalNoorStrings
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MatteDarkGreen
import com.example.ui.theme.SoftGold
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TasbihScreen(
    prefs: UserPreferences,
    states: List<TasbihStateEntity>,
    history: List<TasbihHistoryEntity>,
    todayTotal: Int,
    onIncrement: (String, () -> Unit) -> Unit,
    onUndo: (String) -> Unit,
    onReset: (String) -> Unit,
    onSetTarget: (String, Int) -> Unit,
    onAddCustomDhikr: (String, String, Int, (String) -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalNoorStrings.current
    val isBn = prefs.language == AppLanguage.BENGALI
    val haptic = LocalHapticFeedback.current

    var selectedId by remember { mutableStateOf("subhanallah") }
    val active = states.firstOrNull { it.dhikrId == selectedId } ?: states.firstOrNull()

    var showCompletionBanner by remember { mutableStateOf(false) }
    var showAddDhikrDialog by remember { mutableStateOf(false) }
    var showCustomTargetDialog by remember { mutableStateOf(false) }

    LaunchedEffect(showCompletionBanner) {
        if (showCompletionBanner) {
            delay(2800)
            showCompletionBanner = false
        }
    }

    val lifetimeAll = remember(states) { states.sumOf { it.totalLifetime } }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = strings.digitalTasbih,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
        }

        // Dhikr selector chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(states, key = { it.dhikrId }) { item ->
                    FilterChip(
                        selected = active?.dhikrId == item.dhikrId,
                        onClick = { selectedId = item.dhikrId },
                        label = { Text(if (isBn) item.titleBn else item.titleEn) }
                    )
                }
                item {
                    FilterChip(
                        selected = false,
                        onClick = { showAddDhikrDialog = true },
                        leadingIcon = { Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text(strings.customDhikr) }
                    )
                }
            }
        }

        if (active != null) {
            // Completion toast/banner
            item {
                AnimatedVisibility(visible = showCompletionBanner) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = DeepEmerald
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Rounded.Celebration, contentDescription = null, tint = SoftGold)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(strings.completedTarget, color = SoftGold, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Large Circular Counter
            item {
                val target = active.targetCount.coerceAtLeast(1)
                val progress by animateFloatAsState(
                    targetValue = (active.currentCount.toFloat() / target.toFloat()).coerceIn(0f, 1f),
                    label = "tasbih_progress"
                )

                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = active.arabic,
                            fontFamily = AmiriFontFamily,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = if (isBn) active.titleBn else active.titleEn,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        Box(
                            modifier = Modifier
                                .size(230.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(listOf(DeepEmerald, MatteDarkGreen))
                                )
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = androidx.compose.material3.ripple(color = SoftGold)
                                ) {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onIncrement(active.dhikrId) {
                                        showCompletionBanner = true
                                    }
                                }
                                .testTag("tasbih_counter_circle"),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize().padding(14.dp)) {
                                drawArc(
                                    color = Color.White.copy(alpha = 0.16f),
                                    startAngle = -90f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
                                )
                                drawArc(
                                    color = SoftGold,
                                    startAngle = -90f,
                                    sweepAngle = 360f * progress,
                                    useCenter = false,
                                    style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = if (isBn) toBengaliDigits(active.currentCount) else active.currentCount.toString(),
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 52.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = "/ ${if (isBn) toBengaliDigits(target) else target}",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 16.sp,
                                    color = SoftGold
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = strings.tapToCount,
                                    fontSize = 11.sp,
                                    color = Color.White.copy(alpha = 0.72f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onUndo(active.dhikrId) },
                                modifier = Modifier.weight(1f).testTag("tasbih_undo_button")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.undo)
                            }
                            OutlinedButton(
                                onClick = { onReset(active.dhikrId) },
                                modifier = Modifier.weight(1f).testTag("tasbih_reset_button")
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.reset)
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Text(strings.target, style = MaterialTheme.typography.labelLarge)
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(listOf(33, 99, 100, 1000)) { preset ->
                                FilterChip(
                                    selected = active.targetCount == preset,
                                    onClick = { onSetTarget(active.dhikrId, preset) },
                                    label = { Text(if (isBn) toBengaliDigits(preset) else preset.toString()) }
                                )
                            }
                            item {
                                FilterChip(
                                    selected = active.targetCount !in listOf(33, 99, 100, 1000),
                                    onClick = { showCustomTargetDialog = true },
                                    label = { Text(strings.customTarget) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Daily & Lifetime Statistics
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(strings.todayTotal, style = MaterialTheme.typography.labelLarge)
                        Text(
                            text = if (isBn) toBengaliDigits(todayTotal) else todayTotal.toString(),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(strings.lifetimeTotal, style = MaterialTheme.typography.labelLarge)
                        Text(
                            text = if (isBn) toBengaliDigits(lifetimeAll.toInt()) else lifetimeAll.toString(),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
        }

        // Recent Dhikr History
        if (history.isNotEmpty()) {
            item {
                Text(strings.history, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            items(history.take(12), key = { it.id }) { h ->
                val timeFmt = SimpleDateFormat("dd MMM • hh:mm a", Locale.ENGLISH)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(if (isBn) h.titleBn else h.titleEn, fontWeight = FontWeight.Medium)
                    Text(timeFmt.format(Date(h.timestamp)), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }

    if (showAddDhikrDialog) {
        var name by remember { mutableStateOf("") }
        var arabic by remember { mutableStateOf("") }
        var targetStr by remember { mutableStateOf("33") }
        AlertDialog(
            onDismissRequest = { showAddDhikrDialog = false },
            title = { Text(strings.addCustomDhikr) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Dhikr Name") }, singleLine = true)
                    OutlinedTextField(value = arabic, onValueChange = { arabic = it }, label = { Text("Arabic (Optional)") }, singleLine = true)
                    OutlinedTextField(
                        value = targetStr,
                        onValueChange = { targetStr = it.filter { ch -> ch.isDigit() } },
                        label = { Text(strings.target) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val t = targetStr.toIntOrNull()?.coerceAtLeast(1) ?: 33
                        if (name.isNotBlank()) {
                            onAddCustomDhikr(name.trim(), arabic.trim(), t) { newId ->
                                selectedId = newId
                            }
                            showAddDhikrDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald)
                ) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAddDhikrDialog = false }) { Text("Cancel") } }
        )
    }

    if (showCustomTargetDialog && active != null) {
        var targetStr by remember { mutableStateOf(active.targetCount.toString()) }
        AlertDialog(
            onDismissRequest = { showCustomTargetDialog = false },
            title = { Text(strings.customTarget) },
            text = {
                OutlinedTextField(
                    value = targetStr,
                    onValueChange = { targetStr = it.filter { ch -> ch.isDigit() } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    val t = targetStr.toIntOrNull()?.coerceAtLeast(1) ?: 33
                    onSetTarget(active.dhikrId, t)
                    showCustomTargetDialog = false
                }) { Text("Apply") }
            },
            dismissButton = { TextButton(onClick = { showCustomTargetDialog = false }) { Text("Cancel") } }
        )
    }
}
