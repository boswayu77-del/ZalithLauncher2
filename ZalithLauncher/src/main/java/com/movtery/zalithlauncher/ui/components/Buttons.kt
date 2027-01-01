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

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonElevation
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RichTooltip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.TooltipScope
import androidx.compose.material3.rememberTooltipState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.ui.screens.content.elements.DisabledAlpha
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/** [shape] null = bentuk pil yang berubah jadi kotak membulat saat ditekan */
@Composable
fun ScalingActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape? = null,
    colors: ButtonColors = ButtonDefaults.buttonColors(),
    elevation: ButtonElevation? = ButtonDefaults.buttonElevation(),
    border: BorderStroke? = null,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    content: @Composable RowScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val press = rememberButtonPress(interactionSource)

    Button(
        onClick = onClick,
        modifier = modifier
            .buttonPressScale(press, 0.05f)
            .animateContentSize(MaterialTheme.motionScheme.defaultSpatialSpec()),
        enabled = enabled,
        shape = shape ?: buttonMorphShape(press.value),
        colors = animatedButtonColors(colors, enabled),
        elevation = elevation,
        border = border,
        contentPadding = contentPadding,
        interactionSource = interactionSource,
        content = content
    )
}

@Composable
fun ScalingIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    size: Dp = 40.dp,
    colors: ButtonColors = ButtonDefaults.buttonColors(),
    elevation: ButtonElevation? = ButtonDefaults.buttonElevation(),
    border: BorderStroke? = null,
    content: @Composable () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val press = rememberButtonPress(interactionSource)

    Button(
        onClick = onClick,
        modifier = modifier
            .size(size)
            .buttonPressScale(press, 0.08f),
        enabled = enabled,
        shape = buttonMorphShape(press.value),
        colors = animatedButtonColors(colors, enabled),
        elevation = elevation,
        border = border,
        contentPadding = PaddingValues(0.dp),
        interactionSource = interactionSource,
        content = { content() }
    )
}

@Composable
fun IconTextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.large,
    iconSize: Dp = 24.dp,
    painter: Painter,
    text: String,
    contentDescription: String? = text,
    style: TextStyle = MaterialTheme.typography.labelMedium,
    enabled: Boolean = true,
    onLongClick: () -> Unit = {},
) {
    BaseIconTextButton(
        onClick = onClick,
        modifier = modifier,
        shape = shape,
        icon = { modifier1 ->
            Icon(
                modifier = modifier1.size(iconSize),
                painter = painter,
                contentDescription = contentDescription
            )
        },
        text = text,
        style = style,
        enabled = enabled,
        onLongClick = onLongClick
    )
}

@Composable
fun IconTextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.large,
    iconSize: Dp = 24.dp,
    imageVector: ImageVector,
    text: String,
    contentDescription: String? = text,
    style: TextStyle = MaterialTheme.typography.labelMedium,
    enabled: Boolean = true,
    onLongClick: () -> Unit = {},
) {
    BaseIconTextButton(
        onClick = onClick,
        modifier = modifier,
        shape = shape,
        icon = { modifier1 ->
            Icon(
                modifier = modifier1.size(iconSize),
                imageVector = imageVector,
                contentDescription = contentDescription
            )
        },
        text = text,
        style = style,
        enabled = enabled,
        onLongClick = onLongClick
    )
}

@Composable
fun BaseIconTextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.large,
    icon: @Composable (Modifier) -> Unit,
    text: String,
    style: TextStyle = MaterialTheme.typography.labelMedium,
    enabled: Boolean = true,
    onLongClick: () -> Unit = {},
) {
    val interactionSource = remember { MutableInteractionSource() }
    val press = rememberButtonPress(interactionSource)
    val contentAlpha by animateFloatAsState(
        targetValue = if (enabled) 1f else DisabledAlpha,
        label = "iconTextAlpha"
    )

    Row(
        modifier = modifier
            .graphicsLayer {
                val scale = 1f - 0.04f * press.value
                scaleX = scale
                scaleY = scale
                alpha = contentAlpha
            }
            .clip(shape)
            .combinedClickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
                onLongClick = onLongClick
            )
            .defaultMinSize(minHeight = 40.dp)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Ikon mengecil dan miring sedikit saat ditekan, lalu membal balik
        icon(
            Modifier.graphicsLayer {
                val scale = 1f - 0.16f * press.value
                scaleX = scale
                scaleY = scale
                rotationZ = -8f * press.value
            }
        )
        // Teks baru masuk dari bawah saat label berubah
        AnimatedContent(
            targetState = text,
            modifier = Modifier.padding(end = 4.dp),
            transitionSpec = {
                (fadeIn() + slideInVertically { it / 2 }) togetherWith
                        (fadeOut() + slideOutVertically { -it / 2 }) using
                        SizeTransform(clip = false)
            },
            label = "iconTextLabel"
        ) { value ->
            Text(text = value, style = style)
        }
    }
}

@Composable
fun TouchableButton(
    modifier: Modifier = Modifier,
    onTouch: (isPressed: Boolean) -> Unit = {},
    text: String
) {
    val interactionSource = remember { MutableInteractionSource() }
    val press = rememberButtonPress(interactionSource)
    val currentOnTouch by rememberUpdatedState(onTouch)
    val colors = ButtonDefaults.buttonColors()

    Surface(
        shape = buttonMorphShape(press.value),
        color = colors.containerColor,
        contentColor = colors.contentColor,
        modifier = modifier
            .buttonPressScale(press, 0.06f)
            .semantics { role = Role.Button }
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    val pressed = PressInteraction.Press(down.position)
                    interactionSource.tryEmit(pressed)
                    currentOnTouch(true)

                    try {
                        do {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id }
                        } while (change != null && change.pressed)
                    } finally {
                        // Tetap dilepas walau gesture dibatalkan, supaya tombol tidak nyangkut
                        currentOnTouch(false)
                        interactionSource.tryEmit(PressInteraction.Release(pressed))
                    }
                }
            }
    ) {
        val mergedStyle = LocalTextStyle.current.merge(MaterialTheme.typography.labelLarge)
        CompositionLocalProvider(
            LocalContentColor provides colors.contentColor,
            LocalTextStyle provides mergedStyle,
        ) {
            Row(
                Modifier
                    .indication(interactionSource, ripple())
                    .defaultMinSize(
                        minWidth = ButtonDefaults.MinWidth,
                        minHeight = ButtonDefaults.MinHeight
                    )
                    .padding(ButtonDefaults.ContentPadding),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(text = text)
            }
        }
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun TooltipIconButton(
    modifier: Modifier = Modifier,
    tooltipTitle: String,
    tooltipMessage: String,
    content: @Composable () -> Unit
) {
    TooltipIconButton(
        modifier = modifier,
        tooltip = {
            RichTooltip(
                modifier = Modifier.padding(all = 3.dp),
                title = { Text(text = tooltipTitle) },
                shape = MaterialTheme.shapes.large,
                shadowElevation = 3.dp
            ) {
                Text(text = tooltipMessage)
            }
        },
        content = content
    )
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun TooltipIconButton(
    modifier: Modifier = Modifier,
    tooltip: @Composable (TooltipScope.() -> Unit),
    content: @Composable () -> Unit
) {
    val tooltipState = rememberTooltipState(isPersistent = true)
    val coroutineScope = rememberCoroutineScope()
    val interactionSource = remember { MutableInteractionSource() }
    val press = rememberButtonPress(interactionSource)

    // Tombol diberi latar selama tooltip-nya terbuka
    val isOpen = tooltipState.isVisible
    val containerColor by animateColorAsState(
        targetValue = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = if (isOpen) 1f else 0f),
        label = "tooltipContainer"
    )
    val contentColor by animateColorAsState(
        targetValue = if (isOpen) MaterialTheme.colorScheme.onSecondaryContainer else LocalContentColor.current,
        label = "tooltipContent"
    )

    TooltipBox(
        modifier = modifier,
        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(
            positioning = TooltipAnchorPosition.Below
        ),
        tooltip = tooltip,
        state = tooltipState,
        enableUserInput = false
    ) {
        IconButton(
            onClick = {
                coroutineScope.launch {
                    if (tooltipState.isVisible) {
                        tooltipState.dismiss()
                    } else {
                        tooltipState.show()
                    }
                }
            },
            modifier = Modifier.buttonPressScale(press, 0.12f),
            colors = IconButtonDefaults.iconButtonColors(
                containerColor = containerColor,
                contentColor = contentColor
            ),
            interactionSource = interactionSource
        ) {
            content()
        }
    }
}

/** 0f = lepas, 1f = ditekan. Ketukan yang sangat cepat pun tetap sempat terlihat */
@Composable
private fun rememberButtonPress(interactionSource: InteractionSource): State<Float> {
    val progress = remember { Animatable(0f) }

    LaunchedEffect(interactionSource) {
        var pressJob: Job? = null
        interactionSource.interactions.collect { interaction ->
            when (interaction) {
                is PressInteraction.Press -> {
                    pressJob = launch { progress.animateTo(1f, tween(90)) }
                }

                is PressInteraction.Release, is PressInteraction.Cancel -> {
                    val press = pressJob
                    launch {
                        press?.join()
                        progress.animateTo(0f, spring(dampingRatio = 0.5f, stiffness = 500f))
                    }
                }
            }
        }
    }
    return progress.asState()
}

private fun Modifier.buttonPressScale(press: State<Float>, depth: Float) = graphicsLayer {
    val scale = 1f - depth * press.value
    scaleX = scale
    scaleY = scale
}

/** Sudut 50% (pil / lingkaran) menuju 26% saat ditekan */
private fun buttonMorphShape(press: Float): Shape =
    RoundedCornerShape(percent = (50 - 24 * press).roundToInt().coerceIn(0, 50))

/** Warna aktif / nonaktif berpindah dengan transisi, tidak loncat */
@Composable
private fun animatedButtonColors(colors: ButtonColors, enabled: Boolean): ButtonColors {
    val container by animateColorAsState(
        targetValue = if (enabled) colors.containerColor else colors.disabledContainerColor,
        label = "buttonContainer"
    )
    val content by animateColorAsState(
        targetValue = if (enabled) colors.contentColor else colors.disabledContentColor,
        label = "buttonContent"
    )
    return colors.copy(
        containerColor = container,
        contentColor = content,
        disabledContainerColor = container,
        disabledContentColor = content
    )
}
