package com.aiclicker.game.ui

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.aiclicker.game.model.GameState
import com.aiclicker.game.model.UpgradeDefinition
import com.aiclicker.game.model.UpgradeEffectType
import com.aiclicker.game.ui.theme.NeonCyan
import com.aiclicker.game.ui.theme.NeonGreen
import com.aiclicker.game.ui.theme.TerminalBg
import com.aiclicker.game.ui.theme.TerminalBorder
import com.aiclicker.game.ui.theme.TerminalSurface
import com.aiclicker.game.ui.theme.TextPrimary
import com.aiclicker.game.ui.theme.TextSecondary
import com.aiclicker.game.util.NumberFormatter
import com.aiclicker.game.viewmodel.GameViewModel
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Composable
fun GameScreen(viewModel: GameViewModel = viewModel()) {
    val state by viewModel.state.collectAsState()
    val upgrades = remember { viewModel.getUpgrades() }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = TerminalBg
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
        ) {
            HeaderSection(state = state)

            Spacer(modifier = Modifier.height(12.dp))

            CoreTapSection(
                flopsPerTap = state.flopsPerTap,
                nodeCount = min(state.totalUpgradeLevels, 24),
                onTap = { viewModel.onCoreTap() }
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "> МОДУЛИ И АЛГОРИТМЫ",
                    color = NeonCyan,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                Text(
                    text = "v0.1 MVP",
                    color = TextSecondary,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = TerminalBorder)
            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(upgrades, key = { it.id }) { upgrade ->
                    val level = state.upgradeLevels[upgrade.id] ?: 0
                    val cost = upgrade.costForLevel(level)
                    val canAfford = state.flops >= cost
                    UpgradeCard(
                        upgrade = upgrade,
                        level = level,
                        cost = cost,
                        canAfford = canAfford,
                        onBuy = { viewModel.buyUpgrade(upgrade) }
                    )
                }
            }
        }
    }
}

@Composable
private fun HeaderSection(state: GameState) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .background(TerminalSurface, RoundedCornerShape(999.dp))
                .border(1.dp, NeonGreen.copy(alpha = 0.5f), RoundedCornerShape(999.dp))
                .padding(horizontal = 14.dp, vertical = 4.dp)
        ) {
            Text(
                text = state.eraTitle,
                color = NeonGreen,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "${NumberFormatter.format(state.flops)} FLOPS",
            color = TextPrimary,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 34.sp
        )

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatBadge(
                label = "ПАССИВ",
                value = "+${NumberFormatter.format(state.flopsPerSecond, decimalsForSmall = 1)}/с",
                accent = NeonGreen
            )
            StatBadge(
                label = "ТАП",
                value = "+${NumberFormatter.format(state.flopsPerTap)}",
                accent = NeonCyan
            )
        }
    }
}

@Composable
private fun StatBadge(label: String, value: String, accent: Color) {
    Row(
        modifier = Modifier
            .background(TerminalSurface, RoundedCornerShape(8.dp))
            .border(1.dp, TerminalBorder, RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = TextSecondary,
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp
        )
        Text(
            text = value,
            color = accent,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
        )
    }
}

@Composable
private fun CoreTapSection(
    flopsPerTap: Double,
    nodeCount: Int,
    onTap: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var isPressed by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "core_scale"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(210.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(196.dp)
                .scale(scale)
                .pointerInput(Unit) {
                    detectTapGestures(
                        onPress = {
                            isPressed = true
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onTap()
                            tryAwaitRelease()
                            isPressed = false
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val outerRadius = size.minDimension * 0.44f
                val coreRadius = size.minDimension * 0.28f

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            NeonGreen.copy(alpha = if (isPressed) 0.35f else 0.18f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = size.minDimension * 0.5f
                    ),
                    radius = size.minDimension * 0.5f,
                    center = center
                )

                drawCircle(
                    color = TerminalBorder,
                    radius = outerRadius,
                    center = center,
                    style = Stroke(width = 2.dp.toPx())
                )

                for (i in 0 until nodeCount) {
                    val angle = (2.0 * PI * i / nodeCount.coerceAtLeast(1)) - PI / 2.0
                    val nodeOffset = Offset(
                        x = center.x + (outerRadius * cos(angle)).toFloat(),
                        y = center.y + (outerRadius * sin(angle)).toFloat()
                    )
                    drawLine(
                        color = NeonCyan.copy(alpha = if (isPressed) 0.7f else 0.3f),
                        start = center,
                        end = nodeOffset,
                        strokeWidth = 1.5.dp.toPx()
                    )
                    drawCircle(
                        color = NeonCyan,
                        radius = 4.dp.toPx(),
                        center = nodeOffset
                    )
                }

                drawCircle(
                    color = TerminalSurface,
                    radius = coreRadius,
                    center = center
                )
                drawCircle(
                    color = if (isPressed) NeonCyan else NeonGreen,
                    radius = coreRadius,
                    center = center,
                    style = Stroke(width = 3.dp.toPx())
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "TRAIN()",
                    color = if (isPressed) NeonCyan else NeonGreen,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp
                )
                Text(
                    text = "+${NumberFormatter.format(flopsPerTap)}",
                    color = TextSecondary,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
private fun UpgradeCard(
    upgrade: UpgradeDefinition,
    level: Int,
    cost: Double,
    canAfford: Boolean,
    onBuy: () -> Unit
) {
    val effectText = when (upgrade.effectType) {
        UpgradeEffectType.TAP_POWER -> "+${NumberFormatter.format(upgrade.baseEffect)} / тап"
        UpgradeEffectType.PASSIVE_DPS -> "+${NumberFormatter.format(upgrade.baseEffect, decimalsForSmall = 1)} FLOPS/с"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = TerminalSurface),
        border = BorderStroke(
            width = 1.dp,
            color = if (canAfford) NeonGreen.copy(alpha = 0.55f) else TerminalBorder
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = upgrade.name,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = "LVL $level",
                        color = NeonCyan,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp
                    )
                }

                Spacer(modifier = Modifier.height(3.dp))

                Text(
                    text = upgrade.description,
                    color = TextSecondary,
                    fontSize = 12.sp,
                    lineHeight = 15.sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = effectText,
                    color = NeonGreen,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.size(10.dp))

            Button(
                onClick = onBuy,
                enabled = canAfford,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonGreen,
                    contentColor = TerminalBg,
                    disabledContainerColor = Color(0xFF1A2430),
                    disabledContentColor = TextSecondary
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text(
                    text = NumberFormatter.format(cost),
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
        }
    }
}
