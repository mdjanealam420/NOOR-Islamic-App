package com.example.ui.components

import com.example.domain.prayer.PrayerName
import com.example.i18n.NoorStrings
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneHighlight
import com.example.ui.theme.DarkForestGreen
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.DeepGold
import com.example.ui.theme.ForestEmerald
import com.example.ui.theme.MatteBlack
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.SoftIvory
import com.example.ui.theme.WarmGold

/**
 * Helper to detect active dark mode from current MaterialTheme surface luminance.
 */
@Composable
fun isLuxuryDarkTheme(): Boolean = MaterialTheme.colorScheme.background.luminance() < 0.35f

/**
 * Luxury rounded card with hairline champagne gold border and subtle layered shadow.
 */
@Composable
fun LuxuryCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    goldBorderAlpha: Float = 0.28f,
    containerBrush: Brush? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val isDark = isLuxuryDarkTheme()
    val shape = RoundedCornerShape(cornerRadius)
    val borderColor = if (isDark) {
        ChampagneGold.copy(alpha = goldBorderAlpha)
    } else {
        WarmGold.copy(alpha = (goldBorderAlpha * 1.15f).coerceAtMost(0.55f))
    }
    val baseColor = if (isDark) ObsidianSurface else MaterialTheme.colorScheme.surface
    val clickMod = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier

    Surface(
        modifier = modifier
            .shadow(
                elevation = if (isDark) 10.dp else 6.dp,
                shape = shape,
                ambientColor = if (isDark) Color.Black else DeepEmerald.copy(alpha = 0.14f),
                spotColor = if (isDark) Color.Black else DeepEmerald.copy(alpha = 0.16f)
            )
            .clip(shape)
            .then(clickMod),
        shape = shape,
        color = if (containerBrush != null) Color.Transparent else baseColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        if (containerBrush != null) {
            Column(
                modifier = Modifier.background(containerBrush),
                content = content
            )
        } else {
            Column(content = content)
        }
    }
}

/**
 * Dramatic dark emerald -> matte black luxury sanctuary card (always dark contrast with champagne gold ink).
 */
@Composable
fun SanctuaryDarkCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 28.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val brush = Brush.linearGradient(
        colors = listOf(DeepEmerald, DarkForestGreen, MatteBlack),
        start = Offset(0f, 0f),
        end = Offset(900f, 900f)
    )
    val clickMod = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
    Surface(
        modifier = modifier
            .shadow(16.dp, shape, ambientColor = Color.Black, spotColor = DeepEmerald.copy(alpha = 0.45f))
            .clip(shape)
            .then(clickMod),
        shape = shape,
        color = Color.Transparent,
        border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.36f))
    ) {
        Column(modifier = Modifier.background(brush), content = content)
    }
}

/**
 * Refined section header with champagne gold diamond ornament + optional action link.
 */
@Composable
fun LuxurySectionHeader(
    title: String,
    arabicSubtitle: String? = null,
    actionText: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val isDark = isLuxuryDarkTheme()
    val accent = if (isDark) ChampagneGold else DeepGold
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .background(accent, shape = RoundedCornerShape(1.5.dp))
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = title.uppercase(),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.6.sp,
                    color = if (isDark) SoftIvory else DeepEmerald,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!arabicSubtitle.isNullOrBlank()) {
                    Text(
                        text = arabicSubtitle,
                        fontFamily = AmiriFontFamily,
                        fontSize = 14.sp,
                        color = accent
                    )
                }
            }
        }
        if (actionText != null && onActionClick != null) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = actionText,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = accent,
                    letterSpacing = 0.6.sp
                )
            }
        }
    }
}

/**
 * Unified luxury sub-screen header with deep emerald / matte black elegance and back navigation.
 */
@Composable
fun LuxurySubScreenHeader(
    title: String,
    arabicTitle: String? = null,
    subtitle: String? = null,
    onBack: () -> Unit,
    actions: @Composable RowScope.() -> Unit = {}
) {
    val isDark = isLuxuryDarkTheme()
    val headerBrush = if (isDark) {
        Brush.verticalGradient(listOf(DarkForestGreen, MatteBlack))
    } else {
        Brush.verticalGradient(listOf(DeepEmerald, ForestEmerald))
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(headerBrush)
    ) {
        IslamicGeometricOverlay(
            modifier = Modifier.matchParentSize(),
            lineColor = ChampagneGold.copy(alpha = 0.08f),
            cellSizeDp = 58.dp
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("luxury_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = ChampagneGold
                )
            }
            Column(modifier = Modifier.weight(1f).padding(horizontal = 4.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = SoftIvory,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!arabicTitle.isNullOrBlank()) {
                    Text(
                        text = arabicTitle,
                        fontFamily = AmiriFontFamily,
                        fontSize = 15.sp,
                        color = ChampagneHighlight,
                        maxLines = 1
                    )
                } else if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = SoftIvory.copy(alpha = 0.72f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, content = actions)
        }
        // Bottom champagne hairline divider
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(Color.Transparent, ChampagneGold.copy(alpha = 0.55f), Color.Transparent)
                    )
                )
        )
    }
}

/**
 * Circular champagne-gold progress ring used on the Next Prayer hero sanctuary card & Salah Tracker.
 */
@Composable
fun ChampagneRadialProgress(
    progress: Float,
    modifier: Modifier = Modifier,
    size: Dp = 116.dp,
    strokeWidth: Dp = 6.dp,
    trackColor: Color = SoftIvory.copy(alpha = 0.14f),
    content: @Composable () -> Unit
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 600),
        label = "radial_progress"
    )
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f
            val arcSize = androidx.compose.ui.geometry.Size(this.size.width - strokePx, this.size.height - strokePx)
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            // Delicate outer tick marks
            drawArc(
                brush = Brush.sweepGradient(
                    listOf(WarmGold, ChampagneHighlight, ChampagneGold, WarmGold)
                ),
                startAngle = -90f,
                sweepAngle = (animatedProgress * 360f).coerceAtLeast(4f),
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }
        content()
    }
}

/**
 * Luxury floating capsule bottom navigation bar with custom vector icons:
 * Home | Prayer | Quran | Qibla | More
 */
data class LuxuryNavItem(
    val route: String,
    val label: String
)

@Composable
fun LuxuryBottomNavigationBar(
    items: List<LuxuryNavItem>,
    currentRoute: String?,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = isLuxuryDarkTheme()
    val containerColor = if (isDark) MatteBlack.copy(alpha = 0.96f) else DarkForestGreen
    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 18.dp,
                    shape = RoundedCornerShape(30.dp),
                    ambientColor = Color.Black.copy(alpha = 0.55f),
                    spotColor = Color.Black.copy(alpha = 0.55f)
                ),
            shape = RoundedCornerShape(30.dp),
            color = containerColor,
            border = BorderStroke(1.dp, ChampagneGold.copy(alpha = if (isDark) 0.34f else 0.42f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { item ->
                    val selected = currentRoute == item.route
                    val tint by animateColorAsState(
                        targetValue = if (selected) ChampagneHighlight else SoftIvory.copy(alpha = 0.55f),
                        animationSpec = tween(220),
                        label = "nav_tint"
                    )
                    val scale by animateFloatAsState(
                        targetValue = if (selected) 1.06f else 1.0f,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "nav_scale"
                    )
                    val pillHeight by animateDpAsState(
                        targetValue = if (selected) 2.dp else 0.dp,
                        animationSpec = tween(220),
                        label = "nav_pill"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(22.dp))
                            .background(
                                if (selected) {
                                    Brush.verticalGradient(
                                        listOf(
                                            ChampagneGold.copy(alpha = 0.22f),
                                            DeepEmerald.copy(alpha = 0.55f)
                                        )
                                    )
                                } else {
                                    Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                                }
                            )
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { onSelect(item.route) }
                            .padding(vertical = 8.dp)
                            .testTag("bottom_tab_${item.route}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.scale(scale)
                        ) {
                            when (item.route) {
                                "home" -> LuxuryHomeNavIcon(selected = selected, color = tint)
                                "prayer" -> LuxuryPrayerNavIcon(selected = selected, color = tint)
                                "quran" -> LuxuryQuranNavIcon(selected = selected, color = tint)
                                "qibla" -> LuxuryQiblaNavIcon(selected = selected, color = tint)
                                else -> LuxuryMoreNavIcon(selected = selected, color = tint)
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = item.label,
                                fontSize = 10.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = tint,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                letterSpacing = 0.3.sp
                            )
                            if (selected) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Box(
                                    modifier = Modifier
                                        .width(16.dp)
                                        .height(pillHeight)
                                        .background(ChampagneGold, CircleShape)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Refined champagne gold pill badge.
 */
@Composable
fun GoldPillBadge(
    text: String,
    modifier: Modifier = Modifier,
    darkBg: Boolean = true
) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = if (darkBg) ChampagneGold.copy(alpha = 0.16f) else ChampagneGold.copy(alpha = 0.22f),
        border = BorderStroke(0.8.dp, ChampagneGold.copy(alpha = 0.55f))
    ) {
        Text(
            text = text,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp,
            color = if (darkBg) ChampagneHighlight else DeepGold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            maxLines = 1
        )
    }
}

/**
 * Subtle matte dark/ivory container for small stat chips.
 */
@Composable
fun LuxuryStatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    onDarkSurface: Boolean = false
) {
    val isDark = onDarkSurface || isLuxuryDarkTheme()
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (isDark) ObsidianElevated.copy(alpha = 0.85f) else SoftIvory)
            .border(
                1.dp,
                if (isDark) ChampagneGold.copy(alpha = 0.22f) else WarmGold.copy(alpha = 0.28f),
                RoundedCornerShape(16.dp)
            )
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Column {
            Text(
                text = label.uppercase(),
                fontSize = 9.sp,
                letterSpacing = 1.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isDark) ChampagneGold.copy(alpha = 0.82f) else DeepGold
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (isDark) SoftIvory else DeepEmerald,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
