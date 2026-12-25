package com.example.design.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.design.core.LocalAppBackdrop
import com.example.design.core.LocalRendererTier
import com.example.design.core.RendererTier
import com.example.design.renderer.liquidglass.bayganRealBackdropGlass
import com.example.design.tokens.NavDockVariant
import com.example.engine.LiquidGlassConfig
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.LocalUltimateProfile
import com.kyant.backdrop.Backdrop

data class BayganNavItem(
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

/**
 * Component Registry: 8 genuinely distinct Navigation Bar / Dock variants.
 * Floating Glass Dock uses real Backdrop refraction/blur on supported devices!
 */
@Composable
fun BayganNavigationBar(
    items: List<BayganNavItem>,
    activeTab: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    variant: NavDockVariant = LocalUltimateProfile.current.components.navDockVariant,
    applyBottomInsets: Boolean = true,
    explicitBackdrop: Backdrop? = null
) {
    val profile = LocalUltimateProfile.current
    val colors = MaterialTheme.colorScheme
    val isDark = LocalIsDarkTheme.current
    val backdrop = explicitBackdrop ?: LocalAppBackdrop.current
    val tier = LocalRendererTier.current
    val insetMod = if (applyBottomInsets) Modifier.navigationBarsPadding() else Modifier

    when (variant) {
        NavDockVariant.MATERIAL_BAR, NavDockVariant.ADAPTIVE_RAIL -> {
            NavigationBar(
                modifier = modifier,
                containerColor = colors.surfaceContainer.copy(alpha = 0.94f)
            ) {
                items.forEachIndexed { idx, item ->
                    NavigationBarItem(
                        selected = activeTab == idx,
                        onClick = { onSelect(idx) },
                        icon = {
                            Icon(
                                if (activeTab == idx) item.selectedIcon else item.unselectedIcon,
                                contentDescription = item.title
                            )
                        },
                        label = { Text(item.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        modifier = Modifier.testTag(item.tag)
                    )
                }
            }
        }

        NavDockVariant.FLOATING_GLASS_DOCK -> {
            val dockShape = RoundedCornerShape(34.dp)
            val glassMod = if (backdrop != null && tier != RendererTier.COMPAT_FROSTED_FALLBACK) {
                Modifier.bayganRealBackdropGlass(
                    shape = dockShape,
                    config = profile.liquidGlass.copy(
                        enabled = true,
                        blurIntensity = profile.liquidGlass.blurIntensity.coerceAtLeast(18f),
                        refractionStrength = profile.liquidGlass.refractionStrength.coerceAtLeast(0.55f),
                        lensEffect = profile.liquidGlass.lensEffect.coerceAtLeast(0.45f)
                    ),
                    isDark = isDark,
                    tintColor = colors.surface,
                    explicitBackdrop = backdrop,
                    explicitTier = tier,
                    elevatedShadow = true
                )
            } else {
                Modifier
                    .shadow(12.dp, dockShape, ambientColor = colors.primary.copy(0.28f))
                    .background(colors.surface.copy(alpha = 0.84f), dockShape)
            }

            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .then(insetMod)
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(glassMod)
                        .clip(dockShape)
                        .border(
                            1.2.dp,
                            Brush.linearGradient(
                                listOf(
                                    Color.White.copy(alpha = if (isDark) 0.55f else 0.94f),
                                    colors.primary.copy(alpha = 0.45f),
                                    Color.White.copy(alpha = if (isDark) 0.22f else 0.72f)
                                )
                            ),
                            dockShape
                        )
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items.forEachIndexed { idx, item ->
                        val selected = idx == activeTab
                        val scale by animateFloatAsState(
                            if (selected) 1.06f else 1f,
                            spring(dampingRatio = 0.55f, stiffness = 400f),
                            label = "fgd_s"
                        )
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .graphicsLayer { scaleX = scale; scaleY = scale }
                                .clip(RoundedCornerShape(26.dp))
                                .background(if (selected) colors.primaryContainer.copy(alpha = 0.72f) else Color.Transparent)
                                .clickable { onSelect(idx) }
                                .padding(vertical = 6.dp)
                                .testTag(item.tag),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                if (selected) item.selectedIcon else item.unselectedIcon,
                                contentDescription = item.title,
                                tint = if (selected) colors.primary else colors.onSurfaceVariant,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                item.title,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) colors.onPrimaryContainer else colors.onSurfaceVariant,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        NavDockVariant.CAPSULE_NAVIGATION, NavDockVariant.ELASTIC_INDICATOR, NavDockVariant.MORPHING_INDICATOR -> {
            val isElastic = variant == NavDockVariant.ELASTIC_INDICATOR
            val isMorph = variant == NavDockVariant.MORPHING_INDICATOR
            val containerShape = RoundedCornerShape(if (isMorph) 20.dp else 50.dp)
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .then(insetMod)
                    .padding(horizontal = 24.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .shadow(8.dp, containerShape, ambientColor = colors.primary.copy(0.20f))
                        .clip(containerShape)
                        .background(colors.surfaceContainerHigh.copy(alpha = 0.94f))
                        .border(1.dp, colors.outlineVariant.copy(0.6f), containerShape)
                        .padding(5.dp)
                ) {
                    val slotW = maxWidth / items.size.coerceAtLeast(1)
                    val indicatorOffset by animateDpAsState(
                        targetValue = slotW * activeTab,
                        animationSpec = when {
                            isElastic -> spring(dampingRatio = 0.42f, stiffness = Spring.StiffnessMediumLow)
                            isMorph -> spring(dampingRatio = 0.65f, stiffness = 360f)
                            else -> tween(220)
                        },
                        label = "nav_ind_x"
                    )
                    val indicatorCorner by animateDpAsState(
                        targetValue = if (isMorph) (if (activeTab % 2 == 0) 16.dp else 28.dp) else 50.dp,
                        animationSpec = spring(dampingRatio = 0.7f, stiffness = 340f),
                        label = "nav_ind_r"
                    )
                    Box(
                        modifier = Modifier
                            .offset(x = indicatorOffset)
                            .width(slotW)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(indicatorCorner))
                            .background(colors.primaryContainer)
                    )
                    Row(modifier = Modifier.fillMaxWidth().fillMaxHeight()) {
                        items.forEachIndexed { idx, item ->
                            val selected = idx == activeTab
                            val iconTint by animateColorAsState(
                                if (selected) colors.onPrimaryContainer else colors.onSurfaceVariant,
                                tween(180),
                                label = "nav_tint"
                            )
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) { onSelect(idx) }
                                    .testTag(item.tag),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    if (selected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.title,
                                    tint = iconTint,
                                    modifier = Modifier.size(21.dp)
                                )
                                if (selected || !isMorph) {
                                    Text(
                                        item.title,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = iconTint,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(start = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        NavDockVariant.SEGMENTED_NAVIGATION -> {
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .then(insetMod)
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.surface.copy(alpha = 0.96f))
                        .border(1.4.dp, colors.outline, RoundedCornerShape(10.dp))
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    items.forEachIndexed { idx, item ->
                        val selected = idx == activeTab
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(7.dp))
                                .background(if (selected) colors.primary else Color.Transparent)
                                .clickable { onSelect(idx) }
                                .padding(horizontal = 6.dp)
                                .testTag(item.tag),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                if (selected) item.selectedIcon else item.unselectedIcon,
                                contentDescription = item.title,
                                tint = if (selected) colors.onPrimary else colors.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                item.title,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) colors.onPrimary else colors.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(start = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        NavDockVariant.MINIMAL_TAB_BAR -> {
            Row(
                modifier = modifier
                    .fillMaxWidth()
                    .background(colors.surface.copy(alpha = if (isDark) 0.98f else 0.99f))
                    .border(0.6.dp, colors.outlineVariant.copy(alpha = 0.55f))
                    .then(insetMod)
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                items.forEachIndexed { idx, item ->
                    val selected = idx == activeTab
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 50.dp)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { onSelect(idx) }
                            .testTag(item.tag),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .width(26.dp)
                                .height(2.5.dp)
                                .clip(CircleShape)
                                .background(if (selected) colors.primary else Color.Transparent)
                        )
                        Icon(
                            if (selected) item.selectedIcon else item.unselectedIcon,
                            contentDescription = item.title,
                            tint = if (selected) colors.primary else colors.onSurfaceVariant,
                            modifier = Modifier.padding(top = 6.dp).size(22.dp)
                        )
                        Text(
                            item.title,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            color = if (selected) colors.primary else colors.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
