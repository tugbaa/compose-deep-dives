package io.github.tugbaa.composedeepdives.inputsystem

import android.util.Log
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput

/**
 * Section 2 · Hit test and the three passes
 *
 * The same pointer event is awaited three times in a row: once per pass.
 * Nest three boxes with this modifier and the order is
 * outer → middle → inner (Initial), inner → middle → outer (Main),
 * outer → middle → inner (Final).
 *
 * [onLog] mirrors the Logcat output on screen so the sample works without a debugger.
 */
fun Modifier.logPasses(
    name: String,
    onLog: (line: String) -> Unit = {},
): Modifier = pointerInput(name) {
    awaitPointerEventScope {
        while (true) {
            val initial = awaitPointerEvent(PointerEventPass.Initial)
            log(name, "Initial", initial.type, onLog)
            val main = awaitPointerEvent(PointerEventPass.Main)
            log(name, "Main", main.type, onLog)
            val final = awaitPointerEvent(PointerEventPass.Final)
            log(name, "Final", final.type, onLog)
        }
    }
}

private fun log(name: String, pass: String, type: PointerEventType, onLog: (String) -> Unit) {
    val line = "$name $pass · $type"
    Log.d("Input", line)
    onLog(line)
}
