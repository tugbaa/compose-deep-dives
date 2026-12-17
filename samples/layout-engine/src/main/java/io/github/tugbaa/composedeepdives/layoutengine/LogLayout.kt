package io.github.tugbaa.composedeepdives.layoutengine

import android.util.Log
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.node.LayoutModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.unit.Constraints

/**
 * A measuring microscope · logLayout
 *
 * Logs the constraints a node receives, the size it reports back, and the moment it is placed.
 * Put it between other modifiers to see how a modifier chain is measured:
 * constraints travel down, sizes come back up, placement travels down again.
 *
 * [onLog] mirrors the Logcat output on screen so the sample works without a debugger.
 */
fun Modifier.logLayout(
    tag: String,
    onLog: (line: String) -> Unit = {},
): Modifier = this then LogLayoutElement(tag, onLog)

private data class LogLayoutElement(
    val tag: String,
    val onLog: (String) -> Unit,
) : ModifierNodeElement<LogLayoutNode>() {
    override fun create() = LogLayoutNode(tag, onLog)
    override fun update(node: LogLayoutNode) {
        node.tag = tag
        node.onLog = onLog
    }
    override fun InspectorInfo.inspectableProperties() {
        name = "logLayout"
        properties["tag"] = tag
    }
}

private class LogLayoutNode(
    var tag: String,
    var onLog: (String) -> Unit,
) : Modifier.Node(), LayoutModifierNode {
    override fun MeasureScope.measure(
        measurable: Measurable,
        constraints: Constraints,
    ): MeasureResult {
        val placeable = measurable.measure(constraints)
        log("$tag  in: $constraints  ->  size: ${placeable.width}x${placeable.height}")
        return layout(placeable.width, placeable.height) {
            log("$tag  place")
            placeable.place(0, 0)
        }
    }

    private fun log(line: String) {
        Log.d("Layout", line)
        onLog(line)
    }
}
