/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */

package com.movtery.zalithlauncher.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CardElevation
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.UiComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.setting.LauncherSettings
import com.movtery.zalithlauncher.ui.screens.content.elements.backgroundGlass
import com.movtery.zalithlauncher.ui.theme.cardColor
import com.movtery.zalithlauncher.ui.theme.cardTitleColor
import com.movtery.zalithlauncher.ui.theme.onCardColor
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

// Semua angka tampilan & gerak dikumpulkan di sini supaya gampang diatur
private val BackgroundCardShape = RoundedCornerShape(16.dp)
private const val CardLineAlpha = 0.08f
private val CardEnterOffset = 8.dp
private const val CardEnterMillis = 280
private val CardEnterEasing = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)
private const val CardPressedScale = 0.975f
private val CardResizeSpring = spring(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = Spring.StiffnessMediumLow,
    visibilityThreshold = IntSize.VisibilityThreshold
)

@Composable
private fun flatCardElevation() = CardDefaults.cardElevation(
    defaultElevation = 0.dp,
    pressedElevation = 0.dp,
    focusedElevation = 0.dp,
    hoveredElevation = 0.dp,
    draggedElevation = 0.dp,
    disabledElevation = 0.dp
)

/** Garis tepi tipis agar batas kartu tetap terbaca di atas background */
@Composable
private fun cardHairline() = BorderStroke(1.dp, onCardColor().copy(alpha = CardLineAlpha))

/**
 * 背景卡片组件，
 * 使用方式与原本的[Card]无异，但[BackgroundCard]配置了更舒适的背景颜色
 *
 * @param animateEntrance animasi muncul sekali saat kartu pertama tampil
 * @param enterDelayMillis jeda sebelum muncul, untuk efek berurutan
 */
@Composable
fun BackgroundCard(
    modifier: Modifier = Modifier,
    influencedByBackground: Boolean = true,
    shape: Shape = BackgroundCardShape,
    colors: CardColors = CardDefaults.cardColors(
        containerColor = cardColor(influencedByBackground),
        contentColor = onCardColor()
    ),
    elevation: CardElevation = flatCardElevation(),
    blur: Int = LauncherSettings.backgroundBlur.state,
    border: BorderStroke? = cardHairline(),
    animateEntrance: Boolean = true,
    enterDelayMillis: Int = 0,
    content: @Composable ColumnScope.() -> Unit
) {
    val entrance = rememberCardEntrance(animateEntrance, enterDelayMillis)

    Card(
        modifier = modifier.cardMotion(entrance),
        shape = shape,
        colors = colors,
        elevation = elevation,
        border = border,
    ) {
        CardBody(blur, colors.containerColor, influencedByBackground, content)
    }
}

/**
 * 背景卡片组件，
 * 使用方式与原本的[Card]无异，但[BackgroundCard]配置了更舒适的背景颜色
 *
 * Versi yang bisa diklik: mengecil sedikit saat ditekan, lalu membal halus.
 */
@Composable
fun BackgroundCard(
    modifier: Modifier = Modifier,
    influencedByBackground: Boolean = true,
    shape: Shape = BackgroundCardShape,
    colors: CardColors = CardDefaults.cardColors(
        containerColor = cardColor(influencedByBackground),
        contentColor = onCardColor(),
        disabledContainerColor = cardColor(influencedByBackground)
    ),
    elevation: CardElevation = flatCardElevation(),
    blur: Int = LauncherSettings.backgroundBlur.state,
    border: BorderStroke? = cardHairline(),
    onClick: () -> Unit,
    enabled: Boolean = true,
    animateEntrance: Boolean = true,
    enterDelayMillis: Int = 0,
    content: @Composable @UiComposable ColumnScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val entrance = rememberCardEntrance(animateEntrance, enterDelayMillis)
    val pressScale = rememberPressScale(interactionSource)

    Card(
        modifier = modifier.cardMotion(entrance, pressScale),
        shape = shape,
        colors = colors,
        elevation = elevation,
        border = border,
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
    ) {
        CardBody(blur, colors.containerColor, influencedByBackground, content)
    }
}

/**
 * 适合在背景卡片组件顶部使用的标题栏Layout
 * @param alpha 组件背景颜色不透明度
 */
@Composable
fun CardTitleLayout(
    modifier: Modifier = Modifier,
    influencedByBackground: Boolean = true,
    alpha: Float = 0.5f,
    color: Color = influencedByBackgroundColor(
        color = cardTitleColor(alpha),
        enabled = influencedByBackground
    ),
    contentColor: Color = onCardColor(),
    blur: Int = LauncherSettings.backgroundBlur.state,
    showDivider: Boolean = true,
    content: @Composable @UiComposable ColumnScope.() -> Unit
) {
    // Pergantian tema / transparansi tidak lagi "loncat"
    val animatedColor by animateColorAsState(
        targetValue = color,
        animationSpec = tween(durationMillis = 250),
        label = "cardTitleColor"
    )

    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = animatedColor,
            contentColor = contentColor,
        ) {
            Column(
                modifier = Modifier.backgroundGlass(blur, animatedColor, influencedByBackground),
                content = content
            )
        }
        AnimatedVisibility(visible = showDivider) {
            HorizontalDivider(
                modifier = Modifier.fillMaxWidth(),
                color = contentColor.copy(alpha = CardLineAlpha)
            )
        }
    }
}

/** Isi kartu: tinggi/lebarnya berubah dengan mulus saat konten bertambah atau berkurang */
@Composable
private fun CardBody(
    blur: Int,
    color: Color,
    influencedByBackground: Boolean,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .animateContentSize(animationSpec = CardResizeSpring)
            .backgroundGlass(blur, color, influencedByBackground),
        content = content
    )
}

/** Progres muncul 0f..1f, tidak diulang saat item di-scroll keluar lalu masuk lagi */
@Composable
private fun rememberCardEntrance(animate: Boolean, delayMillis: Int): State<Float> {
    var played by rememberSaveable { mutableStateOf(false) }
    val progress = remember { Animatable(if (animate && !played) 0f else 1f) }

    LaunchedEffect(Unit) {
        played = true
        progress.animateTo(1f, tween(CardEnterMillis, delayMillis, CardEnterEasing))
    }
    return progress.asState()
}

/** Skala saat ditekan. Ketukan yang sangat cepat pun tetap kelihatan animasinya */
@Composable
private fun rememberPressScale(interactionSource: MutableInteractionSource): State<Float> {
    val scale = remember { Animatable(1f) }

    LaunchedEffect(interactionSource) {
        var pressJob: Job? = null
        interactionSource.interactions.collect { interaction ->
            when (interaction) {
                is PressInteraction.Press -> {
                    pressJob = launch { scale.animateTo(CardPressedScale, tween(90)) }
                }

                is PressInteraction.Release, is PressInteraction.Cancel -> {
                    val press = pressJob
                    launch {
                        press?.join()
                        scale.animateTo(1f, spring(dampingRatio = 0.6f, stiffness = 500f))
                    }
                }
            }
        }
    }
    return scale.asState()
}

/** Nilai animasi dibaca di graphicsLayer, jadi tidak memicu recomposition tiap frame */
private fun Modifier.cardMotion(
    entrance: State<Float>,
    pressScale: State<Float>? = null
): Modifier = graphicsLayer {
    val progress = entrance.value
    alpha = progress
    translationY = (1f - progress) * CardEnterOffset.toPx()

    val scale = pressScale?.value ?: 1f
    scaleX = scale
    scaleY = scale
}
