package io.github.tugbaa.composedeepdives.inputsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

/**
 * Article 02 · Input System
 *
 * Part 1 (pointer): the same touch is observed twice.
 *  - The outer box listens on [PointerEventPass.Initial] (parent → child).
 *  - The inner box uses detectTapGestures, which listens on the Main pass (child → parent).
 * The log shows that the parent sees the event first, before the child's gesture detector.
 *
 * Part 2 (focus & keyboard): IME actions move focus with [LocalFocusManager]
 * instead of hard-coded FocusRequesters.
 */
@Composable
fun InputSystemSample(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        PointerPassesDemo()
        FocusTraversalDemo()
    }
}

@Composable
private fun PointerPassesDemo() {
    val log = remember { mutableStateListOf<String>() }
    fun record(line: String) {
        log.add(0, line)
        if (log.size > 6) log.removeAt(log.lastIndex)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .background(Color(0x14000000))
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        record("Parent · Initial pass · ${event.type}")
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .fillMaxWidth(0.6f)
                .height(100.dp)
                .background(Color(0x55FF6B2C))
                .pointerInput(Unit) {
                    detectTapGestures(
                        onTap = { record("Child · Main pass · tap") },
                        onDoubleTap = { record("Child · Main pass · double tap") },
                        onLongPress = { record("Child · Main pass · long press") },
                    )
                },
            contentAlignment = Alignment.Center,
        ) {
            Text("Tap me")
        }
    }

    Column {
        log.forEach { Text(it) }
    }
}

@Composable
private fun FocusTraversalDemo() {
    val focusManager = LocalFocusManager.current
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Name") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun InputSystemSamplePreview() {
    InputSystemSample()
}
