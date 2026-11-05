package io.github.tugbaa.composedeepdives.modifiernode

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.platform.InspectorInfo
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

// 1) Factory
fun Modifier.highlightOnAppear(color: Color): Modifier =
    this then HighlightElement(color)

// 2) Element: a data class, so equals() compares by value.
private data class HighlightElement(
    val color: Color,
) : ModifierNodeElement<HighlightNode>() {

    override fun create() = HighlightNode(color)

    override fun update(node: HighlightNode) {
        node.updateColor(color)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "highlightOnAppear"
        properties["color"] = color
    }
}

// 3) Node: lives as long as the modifier stays in the tree.
private class HighlightNode(
    private var color: Color,
) : Modifier.Node(), DrawModifierNode {

    private val alpha = Animatable(0f)
    private var animationJob: Job? = null

    override fun onAttach() {
        startHighlight()
    }

    fun updateColor(newColor: Color) {
        if (color != newColor) {
            color = newColor
            startHighlight()
        }
    }

    private fun startHighlight() {
        animationJob?.cancel()
        // coroutineScope is tied to the node: it is cancelled automatically on detach.
        animationJob = coroutineScope.launch {
            alpha.snapTo(1f)
            alpha.animateTo(0f, tween(durationMillis = 600))
        }
    }

    override fun ContentDrawScope.draw() {
        // alpha.value is snapshot state, so reading it here re-runs draw on every frame.
        drawRect(color.copy(alpha = alpha.value))
        drawContent()
    }
}
