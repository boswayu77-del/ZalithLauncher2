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

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CardElevation
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.UiComposable
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.setting.LauncherSettings
import com.movtery.zalithlauncher.ui.screens.content.elements.backgroundGlass
import com.movtery.zalithlauncher.ui.theme.cardColor
import com.movtery.zalithlauncher.ui.theme.cardTitleColor
import com.movtery.zalithlauncher.ui.theme.onCardColor
import com.movtery.zalithlauncher.utils.animation.EaseOutFluent
import com.movtery.zalithlauncher.utils.animation.EnterTranslateEasing
import com.movtery.zalithlauncher.utils.animation.SwapTimeline
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/*
 * Bahasa desain: "lempeng balok".
 * - Kartu yang bisa ditekan punya bibir bawah tebal dan amblas saat ditekan.
 * - Kartu informasi hanya punya bibir tipis. Jadi: tebal = bisa ditekan.
 * - Sudut sempit (tumpukan pengaturan) membuka saat ditekan, item terpilih "lepas" dari tumpukan.
 * - Semua durasi mengikuti pengaturan kecepatan animasi launcher.
 */
private val CardShape = RoundedCornerShape(12.dp)
private val RaisedDepth = 3.dp
private val FlatDepth = 1.dp
private val PressedCorner = 14.dp
private val EnterOffset = 14.dp
private val LineWidth = 1.dp
private const val PressMillis = 70
private const val ColorMillis = 180
private const val GrooveMillis = 420

private fun shadeColor(dark: Boolean) = Color.Black.copy(alpha = if (dark) 0.30f else 0.14f)
private fun highlightColor(dark: Boolean) = Color.White.copy(alpha = if (dark) 0.08f else 0.55f)

@Composable
private fun flatCardElevation() = CardDefaults.cardElevation(
    defaultElevation = 0.dp,
    pressedElevation = 0.dp,
    focusedElevation = 0.dp,
    hoveredElevation = 0.dp,
    draggedElevation = 0.dp,
    disabledElevation = 0.dp
)

/**
 * 背景卡片组件，
 * 使用方式与原本的[Card]无异，但[BackgroundCard]配置了更舒适的背景颜色
 *
 * @param animateEntrance animasi masuk, sekali saja saat kartu pertama tampil
 * @param enterDelayMillis jeda tambahan di luar antrean otomatis
 * @param animateSize haluskan perubahan ukuran. Jangan dipakai kalau isinya sudah
 * punya animasi buka/tutup sendiri (mis. ExpandableCard)
 */
@Composable
fun BackgroundCard(
    modifier: Modifier = Modifier,
    influencedByBackground: Boolean = true,
    shape: Shape = CardShape,
    colors: CardColors = CardDefaults.cardColors(
        containerColor = cardColor(influencedByBackground),
        contentColor = onCardColor()
    ),
    elevation: CardElevation = flatCardElevation(),
    blur: Int = LauncherSettings.backgroundBlur.state,
    border: BorderStroke? = null,
    animateEntrance: Boolean = true,
    enterDelayMillis: Int = 0,
    animateSize: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    val entrance = rememberCardEntrance(animateEntrance, enterDelayMillis)
    val dark = colors.contentColor.luminance() > 0.5f

    Card(
        modifier = modifier
            .cardMotion(entrance)
            .slabEdges(
                shape = shape,
                dark = dark,
                edgeColor = { shadeColor(dark) },
                depth = { FlatDepth * entrance.value }
            ),
        shape = shape,
        colors = colors,
        elevation = elevation,
        border = border,
    ) {
        CardBody(blur, colors.containerColor, influencedByBackground, animateSize, content)
    }
}

/**
 * 背景卡片组件，
 * 使用方式与原本的[Card]无异，但[BackgroundCard]配置了更舒适的背景颜色
 *
 * Versi yang bisa diklik: amblas seperti tombol fisik, sudutnya membuka,
 * dan bibirnya menyala warna utama saat disorot mouse/kontroler.
 */
@Composable
fun BackgroundCard(
    modifier: Modifier = Modifier,
    influencedByBackground: Boolean = true,
    shape: Shape = CardShape,
    colors: CardColors = CardDefaults.cardColors(
        containerColor = cardColor(influencedByBackground),
        contentColor = onCardColor(),
        disabledContainerColor = cardColor(influencedByBackground)
    ),
    elevation: CardElevation = flatCardElevation(),
    blur: Int = LauncherSettings.backgroundBlur.state,
    border: BorderStroke? = null,
    onClick: () -> Unit,
    enabled: Boolean = true,
    animateEntrance: Boolean = true,
    enterDelayMillis: Int = 0,
    animateSize: Boolean = false,
    content: @Composable @UiComposable ColumnScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val entrance = rememberCardEntrance(animateEntrance, enterDelayMillis)
    val press = rememberPress(interactionSource)
    val morphShape = remember(shape, press) {
        if (shape is CornerBasedShape) MorphShape(shape, press) else shape
    }
    val dark = colors.contentColor.luminance() > 0.5f

    val hovered by interactionSource.collectIsHoveredAsState()
    val focused by interactionSource.collectIsFocusedAsState()
    val edgeColor = animateColorAsState(
        targetValue = if (enabled && (hovered || focused)) {
            MaterialTheme.colorScheme.primary
        } else {
            shadeColor(dark)
        },
        animationSpec = tween(SwapTimeline.time(ColorMillis)),
        label = "cardEdge"
    )
    // Kartu nonaktif jadi rata, supaya tidak terlihat bisa ditekan
    val restDepth = animateDpAsState(
        targetValue = if (enabled) RaisedDepth else FlatDepth,
        animationSpec = tween(SwapTimeline.time(ColorMillis)),
        label = "cardDepth"
    )

    Card(
        modifier = modifier
            .cardMotion(entrance, press)
            .slabEdges(
                shape = morphShape,
                dark = dark,
                edgeColor = { edgeColor.value },
                depth = {
                    val rest = restDepth.value
                    (rest - (rest - FlatDepth) * press.value) * entrance.value
                }
            ),
        shape = morphShape,
        colors = colors,
        elevation = elevation,
        border = border,
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
    ) {
        CardBody(blur, colors.containerColor, influencedByBackground, animateSize, content)
    }
}

/**
 * 适合在背景卡片组件顶部使用的标题栏Layout
 * @param alpha 组件背景颜色不透明度
 *
 * Pembatasnya berupa alur ukiran yang terbuka dari tengah.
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
    val animatedColor by animateColorAsState(
        targetValue = color,
        animationSpec = tween(SwapTimeline.time(ColorMillis)),
        label = "cardTitleColor"
    )
    val groove = remember { Animatable(0f) }
    LaunchedEffect(showDivider) {
        groove.animateTo(
            targetValue = if (showDivider) 1f else 0f,
            animationSpec = tween(
                durationMillis = SwapTimeline.swapTime(GrooveMillis),
                easing = EaseOutFluent(3)
            )
        )
    }
    val dark = contentColor.luminance() > 0.5f

    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = animatedColor,
            contentColor = contentColor,
        ) {
            Column(
                modifier = Modifier
                    .backgroundGlass(blur, animatedColor, influencedByBackground)
                    .groove(dark) { groove.value },
                content = content
            )
        }
    }
}

@Composable
private fun CardBody(
    blur: Int,
    color: Color,
    influencedByBackground: Boolean,
    animateSize: Boolean,
    content: @Composable ColumnScope.() -> Unit
) {
    val base = if (animateSize) {
        Modifier.animateContentSize(spring(stiffness = Spring.StiffnessMediumLow))
    } else {
        Modifier
    }
    Column(
        modifier = base.backgroundGlass(blur, color, influencedByBackground),
        content = content
    )
}

/** Kartu yang tampil di frame yang sama antre satu per satu, tanpa diatur pemanggil */
private object EntranceQueue {
    private var frame = -1L
    private var next = 0

    fun claim(frameNanos: Long): Int {
        if (frameNanos != frame) {
            frame = frameNanos
            next = 0
        }
        return next++
    }
}

/** Progres linear 0f..1f, tidak diulang saat item di-scroll keluar lalu masuk lagi */
@Composable
private fun rememberCardEntrance(animate: Boolean, delayMillis: Int): State<Float> {
    var played by rememberSaveable { mutableStateOf(false) }
    val progress = remember { Animatable(if (animate && !played) 0f else 1f) }

    LaunchedEffect(Unit) {
        played = true
        if (progress.value == 1f) return@LaunchedEffect

        val order = withFrameNanos { EntranceQueue.claim(it) }
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = SwapTimeline.swapTime(SwapTimeline.ENTER_ITEM),
                delayMillis = SwapTimeline.enterStagger(order) +
                        SwapTimeline.swapTime(delayMillis),
                easing = LinearEasing
            )
        )
    }
    return progress.asState()
}

/** 0f = diam, 1f = ditekan penuh. Saat dilepas membal sedikit melewati 0f */
@Composable
private fun rememberPress(interactionSource: MutableInteractionSource): State<Float> {
    val press = remember { Animatable(0f) }

    LaunchedEffect(interactionSource) {
        var job: Job? = null
        interactionSource.interactions.collect { interaction ->
            when (interaction) {
                is PressInteraction.Press -> {
                    job?.cancel()
                    job = launch { press.animateTo(1f, tween(SwapTimeline.time(PressMillis))) }
                }

                is PressInteraction.Release, is PressInteraction.Cancel -> {
                    val down = job
                    job = launch {
                        down?.join() // ketukan secepat apa pun tetap terlihat amblas
                        val speed = SwapTimeline.speedScale()
                        press.animateTo(
                            targetValue = 0f,
                            animationSpec = spring(
                                dampingRatio = 0.45f,
                                stiffness = 600f * speed * speed
                            )
                        )
                    }
                }
            }
        }
    }
    return press.asState()
}

/** Dibaca di graphicsLayer, jadi tidak memicu recomposition tiap frame */
private fun Modifier.cardMotion(
    entrance: State<Float>,
    press: State<Float>? = null
): Modifier = graphicsLayer {
    val progress = entrance.value
    alpha = (progress * SwapTimeline.ENTER_ITEM / SwapTimeline.ENTER_ALPHA).coerceAtMost(1f)

    // Kurva masuk yang sama dengan transisi layar launcher
    val rise = (1f - EnterTranslateEasing.transform(progress)) * EnterOffset.toPx()
    val sink = (press?.value ?: 0f) * (RaisedDepth - FlatDepth).toPx()
    translationY = rise + sink
}

/** Garis terang di tepi atas dan bibir gelap di tepi bawah, mengikuti bentuk kartu */
private fun Modifier.slabEdges(
    shape: Shape,
    dark: Boolean,
    edgeColor: () -> Color,
    depth: () -> Dp
): Modifier = drawWithCache {
    val full = Path()
    val moved = Path()
    val rim = Path()

    onDrawWithContent {
        drawContent()

        val outline: Outline = shape.createOutline(size, layoutDirection, this)
        full.reset()
        full.addOutline(outline)

        fun drawRim(shift: Float, color: Color) {
            moved.reset()
            moved.addPath(full, Offset(0f, shift))
            rim.reset()
            rim.op(full, moved, PathOperation.Difference)
            drawPath(rim, color)
        }

        drawRim(LineWidth.toPx(), highlightColor(dark))
        drawRim(-depth().toPx(), edgeColor())
    }
}

/** Alur ukiran: satu garis gelap dan satu garis terang, tanpa menambah tinggi layout */
private fun Modifier.groove(
    dark: Boolean,
    progress: () -> Float
): Modifier = drawWithContent {
    drawContent()

    val width = size.width * progress()
    if (width <= 0f) return@drawWithContent

    val line = LineWidth.toPx()
    val left = (size.width - width) / 2f
    drawRect(shadeColor(dark), Offset(left, size.height - line * 2), Size(width, line))
    drawRect(highlightColor(dark), Offset(left, size.height - line), Size(width, line))
}

/** Sudut yang lebih sempit dari [PressedCorner] membuka mengikuti tekanan */
private class MorphShape(
    private val base: CornerBasedShape,
    private val press: State<Float>
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val amount = press.value.coerceIn(0f, 1f)
        if (amount == 0f) return base.createOutline(size, layoutDirection, density)

        val open = with(density) { PressedCorner.toPx() }
        fun CornerSize.opened(): CornerSize {
            val from = toPx(size, density)
            return CornerSize(from + (maxOf(from, open) - from) * amount)
        }

        return base.copy(
            topStart = base.topStart.opened(),
            topEnd = base.topEnd.opened(),
            bottomEnd = base.bottomEnd.opened(),
            bottomStart = base.bottomStart.opened()
        ).createOutline(size, layoutDirection, density)
    }
}
