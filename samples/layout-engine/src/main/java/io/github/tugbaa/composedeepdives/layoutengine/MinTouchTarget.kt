package io.github.tugbaa.composedeepdives.layoutengine

import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.IntrinsicMeasurable
import androidx.compose.ui.layout.IntrinsicMeasureScope
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.node.LayoutModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.invalidateMeasurement
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.dp

/**
 * A real example · making room for the touch target
 *
 * Keeps the content at its own size, but reports at least [size] in both directions
 * and centers the content inside that area. The extra room is touchable,
 * so a 24 dp icon gets a 48 dp touch target without changing how it looks.
 *
 * Order matters: put the click modifier before this one, so the click area
 * is the enlarged one.
 */
fun Modifier.minTouchTarget(size: Dp = 48.dp): Modifier = this then MinTouchTargetElement(size)

private data class MinTouchTargetElement(val size: Dp) : ModifierNodeElement<MinTouchTargetNode>() {
    override fun create() = MinTouchTargetNode(size)
    override fun update(node: MinTouchTargetNode) = node.update(size)
    override fun InspectorInfo.inspectableProperties() {
        name = "minTouchTarget"
        properties["size"] = size
    }
}

private class MinTouchTargetNode(private var size: Dp) : Modifier.Node(), LayoutModifierNode {

    fun update(newSize: Dp) {
        if (newSize != size) {
            size = newSize
            invalidateMeasurement()
        }
    }

    override fun MeasureScope.measure(
        measurable: Measurable,
        constraints: Constraints,
    ): MeasureResult {
        val placeable = measurable.measure(constraints)
        val minPx = size.roundToPx()
        val width = constraints.constrainWidth(maxOf(placeable.width, minPx))
        val height = constraints.constrainHeight(maxOf(placeable.height, minPx))
        return layout(width, height) {
            placeable.place(
                x = (width - placeable.width) / 2,
                y = (height - placeable.height) / 2,
            )
        }
    }

    override fun IntrinsicMeasureScope.minIntrinsicWidth(measurable: IntrinsicMeasurable, height: Int) =
        maxOf(measurable.minIntrinsicWidth(height), size.roundToPx())

    override fun IntrinsicMeasureScope.maxIntrinsicWidth(measurable: IntrinsicMeasurable, height: Int) =
        maxOf(measurable.maxIntrinsicWidth(height), size.roundToPx())

    override fun IntrinsicMeasureScope.minIntrinsicHeight(measurable: IntrinsicMeasurable, width: Int) =
        maxOf(measurable.minIntrinsicHeight(width), size.roundToPx())

    override fun IntrinsicMeasureScope.maxIntrinsicHeight(measurable: IntrinsicMeasurable, width: Int) =
        maxOf(measurable.maxIntrinsicHeight(width), size.roundToPx())
}
