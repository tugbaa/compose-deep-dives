package io.github.tugbaa.composedeepdives.modifiernode

import android.os.SystemClock
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.SuspendingPointerInputModifierNode
import androidx.compose.ui.node.DelegatingNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.SemanticsModifierNode
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsPropertyReceiver
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role

// 1) Factory
fun Modifier.throttledClickable(
    intervalMillis: Long = 500L,
    onClick: () -> Unit,
): Modifier = this then ThrottledClickElement(intervalMillis, onClick)

// 2) Element
private data class ThrottledClickElement(
    val intervalMillis: Long,
    val onClick: () -> Unit,
) : ModifierNodeElement<ThrottledClickNode>() {

    override fun create() = ThrottledClickNode(intervalMillis, onClick)

    override fun update(node: ThrottledClickNode) {
        node.intervalMillis = intervalMillis
        node.onClick = onClick
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "throttledClickable"
        properties["intervalMillis"] = intervalMillis
    }
}

// 3) Node: a DelegatingNode that owns a pointer-input node and adds semantics itself.
private class ThrottledClickNode(
    var intervalMillis: Long,
    var onClick: () -> Unit,
) : DelegatingNode(), SemanticsModifierNode {

    private var lastClickTime = 0L

    @Suppress("unused")
    private val pointerInputNode = delegate(
        SuspendingPointerInputModifierNode {
            detectTapGestures(onTap = { handleClick() })
        },
    )

    private fun handleClick() {
        val now = SystemClock.uptimeMillis()
        if (now - lastClickTime >= intervalMillis) {
            lastClickTime = now
            onClick()
        }
    }

    override val shouldMergeDescendantSemantics: Boolean
        get() = true

    // Accessibility services click through semantics, not pointer input,
    // so the same throttling has to apply here too.
    override fun SemanticsPropertyReceiver.applySemantics() {
        role = Role.Button
        onClick {
            handleClick()
            true
        }
    }
}
