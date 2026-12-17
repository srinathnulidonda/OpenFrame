// core/designsystem/src/main/kotlin/app/openframe/core/designsystem/component/OpenFrameNavigationBar.kt
package app.openframe.core.designsystem.component

import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import app.openframe.core.designsystem.glass.FrameGlassBox
import app.openframe.core.designsystem.glass.FrameGlassVariant
import app.openframe.core.designsystem.theme.OpenFrameTheme

private val BarHeight = 64.dp
private val BarHorizontalMargin = 16.dp
private val BarVerticalMargin = 12.dp
private val IndicatorInset = 4.dp
private val IndicatorRadius = 24.dp
private val IndicatorShape = RoundedCornerShape(IndicatorRadius)
private val IconSize = 22.dp
private val LabelGap = 8.dp
private val LabelSidePadding = 8.dp
private val IconItemWidth = 64.dp
private val SelectedBaseWidth = 40.dp
private val SelectedLabelWidth = 88.dp
private val SelectedMaxWidth = 152.dp
private const val LeadingStiffness = 700f
private const val TrailingStiffness = 300f
private const val EdgeDamping = 0.85f
private const val EdgeThreshold = 0.1f
private const val ItemStiffness = 450f
private const val ItemDamping = 1f
private const val ItemThreshold = 0.001f
private const val PressStiffness = 900f
private const val PressedScale = 0.9f
private const val LabelFadeStart = 0.35f
private const val IndicatorBorderAlpha = 0.35f

val OpenFrameNavigationBarClearance = BarHeight + BarVerticalMargin * 2

@Composable
fun OpenFrameNavigationBar(
    selectedIndex: Int,
    itemCount: Int,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    val colors = OpenFrameTheme.colors
    val reduceEffects = OpenFrameTheme.reduceEffects
    val selectedWidth = selectedItemWidth()
    val barWidth = IconItemWidth * (itemCount - 1) + selectedWidth + IndicatorInset * 2
    val previousIndex = remember { intArrayOf(selectedIndex) }
    val movingForward = remember(selectedIndex) {
        (selectedIndex >= previousIndex[0]).also { previousIndex[0] = selectedIndex }
    }
    val startTarget = IconItemWidth.value * selectedIndex
    val startEdge = animateFloatAsState(
        targetValue = startTarget,
        animationSpec = motion(
            reduceEffects,
            EdgeDamping,
            if (movingForward) TrailingStiffness else LeadingStiffness,
            EdgeThreshold,
        ),
        label = "indicatorStart",
    )
    val endEdge = animateFloatAsState(
        targetValue = startTarget + selectedWidth.value,
        animationSpec = motion(
            reduceEffects,
            EdgeDamping,
            if (movingForward) LeadingStiffness else TrailingStiffness,
            EdgeThreshold,
        ),
        label = "indicatorEnd",
    )
    FrameGlassBox(
        variant = FrameGlassVariant.Navigation,
        modifier = modifier
            .padding(horizontal = BarHorizontalMargin, vertical = BarVerticalMargin)
            .width(barWidth)
            .height(BarHeight),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(IndicatorInset)
                .drawBehind {
                    val start = startEdge.value.dp.toPx()
                    val end = endEdge.value.dp.toPx()
                    val indicatorWidth = end - start
                    val left = if (layoutDirection == LayoutDirection.Rtl) size.width - end else start
                    val radius = IndicatorRadius.toPx()
                    val stroke = 1.dp.toPx()
                    drawRoundRect(
                        color = colors.blueContainer,
                        topLeft = Offset(left, 0f),
                        size = Size(indicatorWidth, size.height),
                        cornerRadius = CornerRadius(radius),
                    )
                    drawRoundRect(
                        color = colors.blueBright.copy(alpha = IndicatorBorderAlpha),
                        topLeft = Offset(left + stroke / 2, stroke / 2),
                        size = Size(indicatorWidth - stroke, size.height - stroke),
                        cornerRadius = CornerRadius(radius - stroke / 2),
                        style = Stroke(stroke),
                    )
                }
                .selectableGroup(),
            content = content,
        )
    }
}

@Composable
fun RowScope.OpenFrameNavigationBarItem(
    selected: Boolean,
    onClick: () -> Unit,
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
) {
    val colors = OpenFrameTheme.colors
    val reduceEffects = OpenFrameTheme.reduceEffects
    val view = LocalView.current
    val expandedWidth = selectedItemWidth()
    val painter = rememberVectorPainter(icon)
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val focused by interactionSource.collectIsFocusedAsState()
    val fraction = animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = motion(reduceEffects, ItemDamping, ItemStiffness, ItemThreshold),
        label = "itemSelection",
    )
    val scale = animateFloatAsState(
        targetValue = if (pressed && !reduceEffects) PressedScale else 1f,
        animationSpec = motion(reduceEffects, ItemDamping, PressStiffness, ItemThreshold),
        label = "itemPress",
    )
    Layout(
        content = {
            Box(
                Modifier
                    .size(IconSize)
                    .drawBehind {
                        val tint = lerp(colors.textSecondary, colors.blueBright, fraction.value.coerceIn(0f, 1f))
                        with(painter) { draw(size, colorFilter = ColorFilter.tint(tint)) }
                    },
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = colors.text,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        },
        modifier = modifier
            .fillMaxHeight()
            .selectable(
                selected = selected,
                interactionSource = interactionSource,
                indication = null,
                role = Role.Tab,
                onClick = {
                    if (!selected) view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                    onClick()
                },
            )
            .then(if (focused) Modifier.border(2.dp, colors.blueBright, IndicatorShape) else Modifier)
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
            }
            .clipToBounds(),
    ) { measurables, constraints ->
        val progress = fraction.value.coerceIn(0f, 1f)
        val width = (IconItemWidth + (expandedWidth - IconItemWidth) * fraction.value)
            .roundToPx()
            .coerceIn(0, constraints.maxWidth)
        val height = constraints.maxHeight
        val gap = LabelGap.roundToPx()
        val iconPlaceable = measurables[0].measure(Constraints())
        val labelMaxWidth =
            (expandedWidth.roundToPx() - iconPlaceable.width - gap - LabelSidePadding.roundToPx() * 2)
                .coerceAtLeast(0)
        val labelPlaceable = measurables[1].measure(Constraints(maxWidth = labelMaxWidth))
        val contentWidth = iconPlaceable.width + (gap + labelPlaceable.width) * progress
        val contentStart = ((width - contentWidth) / 2f).toInt()
        layout(width, height) {
            iconPlaceable.placeRelative(contentStart, (height - iconPlaceable.height) / 2)
            labelPlaceable.placeRelativeWithLayer(
                x = contentStart + iconPlaceable.width + gap,
                y = (height - labelPlaceable.height) / 2,
            ) {
                alpha = ((progress - LabelFadeStart) / (1f - LabelFadeStart)).coerceIn(0f, 1f)
            }
        }
    }
}

@Composable
private fun selectedItemWidth(): Dp =
    (SelectedBaseWidth + SelectedLabelWidth * LocalDensity.current.fontScale).coerceAtMost(SelectedMaxWidth)

private fun motion(
    reduceEffects: Boolean,
    damping: Float,
    stiffness: Float,
    threshold: Float,
): FiniteAnimationSpec<Float> =
    if (reduceEffects) snap() else spring(damping, stiffness, threshold)