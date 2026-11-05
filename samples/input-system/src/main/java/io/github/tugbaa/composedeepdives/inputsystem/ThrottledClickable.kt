package io.github.tugbaa.composedeepdives.inputsystem

import android.os.SystemClock
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusTargetModifierNode
import androidx.compose.ui.focus.Focusability
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.KeyInputModifierNode
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.SuspendingPointerInputModifierNode
import androidx.compose.ui.node.DelegatingNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.SemanticsModifierNode
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsPropertyReceiver
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role

/**
 * Section 8 · Keyboard support for throttledClickable
 *
 * Same factory and element as article #1 (see samples/modifier-node).
 * The node gains the two things clickable has and the original version lacked:
 * a focus target and a KeyInputModifierNode.
 */
fun Modifier.throttledClickable(
    intervalMillis: Long = 500L,
    onClick: () -> Unit,
): Modifier = this then ThrottledClickElement(intervalMillis, onClick)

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

private class ThrottledClickNode(
    var intervalMillis: Long,
    var onClick: () -> Unit,
) : DelegatingNode(), SemanticsModifierNode, KeyInputModifierNode {

    private var lastClickTime = 0L
    private var pressedKey: Key? = null

    // Touch: same as article #1
    @Suppress("unused")
    private val pointerInputNode = delegate(
        SuspendingPointerInputModifierNode {
            detectTapGestures(onTap = { handleClick() })
        },
    )

    // New: focus target. SystemDefined like clickable:
    // no focus in touch mode, focusable in keyboard mode.
    @Suppress("unused")
    private val focusTargetNode = delegate(
        FocusTargetModifierNode(focusability = Focusability.SystemDefined),
    )

    // New: keyboard. Remember the key on KeyDown, click on the matching KeyUp,
    // so holding a key (repeated KeyDowns) doesn't produce many clicks.
    override fun onKeyEvent(event: KeyEvent): Boolean {
        if (!event.isClickKey) return false
        return when (event.type) {
            KeyEventType.KeyDown -> {
                pressedKey = event.key
                true
            }
            KeyEventType.KeyUp -> {
                val wasPressed = pressedKey == event.key
                pressedKey = null
                if (wasPressed) handleClick()
                wasPressed
            }
            else -> false
        }
    }

    override fun onPreKeyEvent(event: KeyEvent): Boolean = false

    // Touch, TalkBack and keyboard all go through the same throttle.
    private fun handleClick() {
        val now = SystemClock.uptimeMillis()
        if (now - lastClickTime >= intervalMillis) {
            lastClickTime = now
            onClick()
        }
    }

    override val shouldMergeDescendantSemantics: Boolean
        get() = true

    override fun SemanticsPropertyReceiver.applySemantics() {
        role = Role.Button
        onClick {
            handleClick()
            true
        }
    }
}

private val KeyEvent.isClickKey: Boolean
    get() = key == Key.Enter || key == Key.NumPadEnter ||
        key == Key.DirectionCenter || key == Key.Spacebar
