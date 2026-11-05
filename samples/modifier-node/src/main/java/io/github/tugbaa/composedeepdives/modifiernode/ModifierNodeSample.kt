package io.github.tugbaa.composedeepdives.modifiernode

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

/**
 * Article 01 · Modifier.Node
 *
 * The three pieces of a node-based modifier:
 *  1. A public factory function: what callers see.
 *  2. A [ModifierNodeElement]: an immutable, cheap description that is
 *     re-created on every recomposition and compared with equals().
 *  3. A [Modifier.Node]: the long-lived object that does the actual work.
 *
 * Changing the color re-creates the element, but Compose calls [HighlightElement.update]
 * on the existing node instead of creating a new one. The "nodes created" counter
 * on screen makes that visible.
 */
fun Modifier.highlight(color: Color): Modifier = this then HighlightElement(color)

// A data class gives us equals()/hashCode() for free. Compose uses them to decide
// whether update() needs to run at all.
private data class HighlightElement(val color: Color) : ModifierNodeElement<HighlightNode>() {

    override fun create(): HighlightNode = HighlightNode(color)

    override fun update(node: HighlightNode) {
        node.color = color
        // The node is reused, so we must tell Compose its drawing is now stale.
        node.invalidateDraw()
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "highlight"
        properties["color"] = color
    }
}

private class HighlightNode(var color: Color) : Modifier.Node(), DrawModifierNode {

    override fun onAttach() {
        NodeStats.created++
    }

    override fun ContentDrawScope.draw() {
        drawContent()
        drawRect(color = color, style = Stroke(width = 4.dp.toPx()))
    }
}

/** Snapshot state so the screen recomposes when a node is created. */
private object NodeStats {
    var created by mutableIntStateOf(0)
}

private val palette = listOf(Color(0xFFFF6B2C), Color(0xFF3D5AFE), Color(0xFF00897B))

@Composable
fun ModifierNodeSample(modifier: Modifier = Modifier) {
    var colorIndex by remember { mutableStateOf(0) }

    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier
                .size(160.dp)
                .background(Color(0x11000000))
                .highlight(palette[colorIndex]),
        )
        Button(onClick = { colorIndex = (colorIndex + 1) % palette.size }) {
            Text("Change color")
        }
        Text("Nodes created: ${NodeStats.created}")
        Text("Tap the button: the color changes, the counter doesn't move.")
    }
}

@Preview(showBackground = true)
@Composable
private fun ModifierNodeSamplePreview() {
    ModifierNodeSample()
}
