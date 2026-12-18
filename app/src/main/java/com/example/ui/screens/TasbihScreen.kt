package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.draw.shadow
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
import com.example.ui.components.IslamicGeometricOverlay
import com.example.ui.components.LuxuryCard
import com.example.ui.components.LuxurySectionHeader
import com.example.ui.components.LuxuryStatTile
import com.example.ui.components.LuxurySubScreenHeader
import com.example.ui.components.SanctuaryDarkCard
import com.example.ui.components.isLuxuryDarkTheme
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneHighlight
import com.example.ui.theme.DarkForestGreen
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MatteBlack
import com.example.ui.theme.SoftIvory
import com.example.ui.theme.WarmGold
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
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val strings = LocalNoorStrings.current
    val isBn = prefs.language == AppLanguage.BENGALI
    val isDark = isLuxuryDarkTheme()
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

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        if (onBack != null) {
            LuxurySubScreenHeader(
                title = strings.digitalTasbih,
                arabicTitle = "التسبيح والذكر",
                onBack = onBack
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(DarkForestGreen, MatteBlack)))
            ) {
                IslamicGeometricOverlay(
                    modifier = Modifier.matchParentSize(),
                    lineColor = ChampagneGold.copy(alpha = 0.06f),
                    cellSizeDp = 58.dp
                )
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp)) {
                    Text("التسبيح والذكر", fontFamily = AmiriFontFamily, fontSize = 20.sp, color = ChampagneHighlight)
                    Text(strings.digitalTasbih, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = SoftIvory)
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Dhikr pill selector
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(states, key = { it.dhikrId }) { item ->
                        val selected = active?.dhikrId == item.dhikrId
                        Surface(
                            shape = CircleShape,
                            color = if (selected) DeepEmerald else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, if (selected) ChampagneGold else ChampagneGold.copy(alpha = 0.28f)),
                            modifier = Modifier.clickable { selectedId = item.dhikrId }
                        ) {
                            Text(
                                text = if (isBn) item.titleBn else item.titleEn,
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) ChampagneHighlight else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                            )
                        }
                    }
                    item {
                        Surface(
                            shape = CircleShape,
                            color = ChampagneGold.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.5f)),
                            modifier = Modifier.clickable { showAddDhikrDialog = true }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp), tint = if (isDark) ChampagneHighlight else DeepEmerald)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(strings.customDhikr, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (isDark) ChampagneHighlight else DeepEmerald)
                            }
                        }
                    }
                }
            }

            if (active != null) {
                item {
                    AnimatedVisibility(visible = showCompletionBanner) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = DeepEmerald,
                            border = BorderStroke(1.dp, ChampagneGold)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(Icons.Rounded.Celebration, contentDescription = null, tint = ChampagneHighlight)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(strings.completedTarget, color = ChampagneHighlight, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Luxury Tactile Counter Sanctuary
                item {
                    val target = active.targetCount.coerceAtLeast(1)
                    val progress by animateFloatAsState(
                        targetValue = (active.currentCount.toFloat() / target.toFloat()).coerceIn(0f, 1f),
                        label = "tasbih_progress"
                    )
                    SanctuaryDarkCard(cornerRadius = 30.dp) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            IslamicGeometricOverlay(
                                modifier = Modifier.matchParentSize(),
                                lineColor = ChampagneGold.copy(alpha = 0.05f),
                                cellSizeDp = 62.dp
                            )
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = active.arabic,
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 36.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ChampagneHighlight,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = if (isBn) active.titleBn else active.titleEn,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = SoftIvory.copy(alpha = 0.78f)
                                )

                                Spacer(modifier = Modifier.height(24.dp))

                                Box(
                                    modifier = Modifier
                                        .size(240.dp)
                                        .shadow(20.dp, CircleShape, ambientColor = Color.Black, spotColor = ChampagneGold.copy(alpha = 0.4f))
                                        .clip(CircleShape)
                                        .background(
                                            Brush.radialGradient(listOf(DeepEmerald, MatteBlack))
                                        )
                                        .border(1.2.dp, ChampagneGold.copy(alpha = 0.4f), CircleShape)
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = androidx.compose.material3.ripple(color = ChampagneHighlight)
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
                                            color = SoftIvory.copy(alpha = 0.14f),
                                            startAngle = -90f,
                                            sweepAngle = 360f,
                                            useCenter = false,
                                            style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round)
                                        )
                                        drawArc(
                                            brush = Brush.sweepGradient(listOf(WarmGold, ChampagneHighlight, ChampagneGold)),
                                            startAngle = -90f,
                                            sweepAngle = (360f * progress).coerceAtLeast(3f),
                                            useCenter = false,
                                            style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round)
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = if (isBn) toBengaliDigits(active.currentCount) else active.currentCount.toString(),
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 54.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = SoftIvory
                                        )
                                        Text(
                                            text = "/ ${if (isBn) toBengaliDigits(target) else target}",
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 15.sp,
                                            color = ChampagneHighlight
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = strings.tapToCount.uppercase(),
                                            fontSize = 9.sp,
                                            letterSpacing = 1.6.sp,
                                            color = SoftIvory.copy(alpha = 0.65f)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(22.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { onUndo(active.dhikrId) },
                                        modifier = Modifier.weight(1f).testTag("tasbih_undo_button"),
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.45f)),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = SoftIvory)
                                    ) {
                                        Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(strings.undo)
                                    }
                                    OutlinedButton(
                                        onClick = { onReset(active.dhikrId) },
                                        modifier = Modifier.weight(1f).testTag("tasbih_reset_button"),
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.45f)),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = SoftIvory)
                                    ) {
                                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(strings.reset)
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(listOf(33, 99, 100, 1000)) { preset ->
                                        val activeTarget = active.targetCount == preset
                                        Surface(
                                            shape = CircleShape,
                                            color = if (activeTarget) ChampagneGold else MatteBlack.copy(alpha = 0.45f),
                                            border = BorderStroke(0.8.dp, ChampagneGold.copy(alpha = 0.4f)),
                                            modifier = Modifier.clickable { onSetTarget(active.dhikrId, preset) }
                                        ) {
                                            Text(
                                                text = if (isBn) toBengaliDigits(preset) else preset.toString(),
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (activeTarget) MatteBlack else SoftIvory,
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                                            )
                                        }
                                    }
                                    item {
                                        Surface(
                                            shape = CircleShape,
                                            color = if (active.targetCount !in listOf(33, 99, 100, 1000)) ChampagneGold else MatteBlack.copy(alpha = 0.45f),
                                            border = BorderStroke(0.8.dp, ChampagneGold.copy(alpha = 0.4f)),
                                            modifier = Modifier.clickable { showCustomTargetDialog = true }
                                        ) {
                                            Text(
                                                text = strings.customTarget,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (active.targetCount !in listOf(33, 99, 100, 1000)) MatteBlack else ChampagneHighlight,
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Daily & Lifetime Stat Tiles
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    LuxuryStatTile(
                        label = strings.todayTotal,
                        value = if (isBn) toBengaliDigits(todayTotal) else todayTotal.toString(),
                        modifier = Modifier.weight(1f)
                    )
                    LuxuryStatTile(
                        label = strings.lifetimeTotal,
                        value = if (isBn) toBengaliDigits(lifetimeAll.toInt()) else lifetimeAll.toString(),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (history.isNotEmpty()) {
                item {
                    LuxurySectionHeader(title = strings.history, arabicSubtitle = "السجل")
                }
                items(history.take(12), key = { it.id }) { h ->
                    val timeFmt = SimpleDateFormat("dd MMM · hh:mm a", Locale.ENGLISH)
                    LuxuryCard(cornerRadius = 18.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(if (isBn) h.titleBn else h.titleEn, fontWeight = FontWeight.SemiBold)
                            Text(
                                text = timeFmt.format(Date(h.timestamp)),
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                color = if (isDark) ChampagneGold else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(80.dp)) }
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
                    colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald, contentColor = ChampagneHighlight)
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
                Button(
                    onClick = {
                        val t = targetStr.toIntOrNull()?.coerceAtLeast(1) ?: 33
                        onSetTarget(active.dhikrId, t)
                        showCustomTargetDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald, contentColor = ChampagneHighlight)
                ) { Text("Apply") }
            },
            dismissButton = { TextButton(onClick = { showCustomTargetDialog = false }) { Text("Cancel") } }
        )
    }
}
