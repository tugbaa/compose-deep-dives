package io.github.tugbaa.composedeepdives.inputsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

/**
 * Compose'un Derinlikleri #2 · Dokunma, Focus ve Klavye
 *
 * One demo per key idea of the article:
 *  - Section 2: the three pointer passes, on three nested boxes
 *  - Section 4: the pointerInput key trap and its two fixes
 *  - Section 6: moving focus out of a TextField with onPreviewKeyEvent
 *  - Section 8: throttledClickable with keyboard support
 *
 * Sections 6 and 8 need a physical keyboard. On the emulator, use your computer's keyboard.
 */
@Composable
fun InputSystemSample(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        PointerPassesDemo()
        HorizontalDivider()
        PointerInputKeyTrapDemo()
        HorizontalDivider()
        TabOutOfTextFieldDemo()
        HorizontalDivider()
        KeyboardThrottledClickDemo()
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium)
}

// Section 2 ----------------------------------------------------------------

@Composable
private fun PointerPassesDemo() {
    val log = remember { mutableStateListOf<String>() }
    val onLog: (String) -> Unit = { line ->
        if (line.startsWith("Outer Initial · Press")) log.clear()
        log.add(line)
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionTitle("Three passes")
        Text("Tap the inner box.")
        Box(
            Modifier
                .fillMaxWidth()
                .height(200.dp)
                .background(Color(0x1A000000))
                .logPasses("Outer", onLog)
                .padding(24.dp),
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .background(Color(0x33FF6B2C))
                    .logPasses("Middle", onLog)
                    .padding(24.dp),
            ) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .background(Color(0x88FF6B2C))
                        .logPasses("Inner", onLog),
                )
            }
        }
        Column {
            log.forEach { Text(it, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodySmall) }
        }
    }
}

// Section 4 ----------------------------------------------------------------

@Composable
private fun PointerInputKeyTrapDemo() {
    var target by remember { mutableStateOf("A") }
    var result by remember { mutableStateOf("–") }

    // Captured as a plain value, like a parameter would be.
    val current = target

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionTitle("The pointerInput key trap")
        Text("Switch the target, then tap both boxes.")
        Button(onClick = { target = if (target == "A") "B" else "A" }) {
            Text("Target: $target")
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StaleTapBox(onTap = { result = "pointerInput(Unit) → $current" })
            FixedTapBox(onTap = { result = "rememberUpdatedState → $current" })
        }
        Text("Last tap: $result")
    }
}

/** The bug: key = Unit, so the block keeps the first onTap forever. */
@Composable
private fun StaleTapBox(onTap: () -> Unit) {
    TapBoxContent(
        label = "Unit key",
        modifier = Modifier.pointerInput(Unit) {
            detectTapGestures { onTap() }
        },
    )
}

/** Fix 2: the gesture keeps running, but always calls the latest onTap. */
@Composable
private fun FixedTapBox(onTap: () -> Unit) {
    val currentOnTap by rememberUpdatedState(onTap)
    TapBoxContent(
        label = "rememberUpdatedState",
        modifier = Modifier.pointerInput(Unit) {
            detectTapGestures { currentOnTap() }
        },
    )
}

@Composable
private fun TapBoxContent(label: String, modifier: Modifier) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .then(modifier)
            .padding(16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(label)
    }
}

// Section 6 ----------------------------------------------------------------

@Composable
private fun TabOutOfTextFieldDemo() {
    val focusManager = LocalFocusManager.current
    var plain by remember { mutableStateOf("") }
    var fixed by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionTitle("Tab out of a TextField")
        Text("Press Tab in each field. The first one inserts a tab character, the second one moves focus.")
        OutlinedTextField(
            value = plain,
            onValueChange = { plain = it },
            label = { Text("Default: Tab is consumed") },
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = fixed,
            onValueChange = { fixed = it },
            label = { Text("onPreviewKeyEvent: Tab moves focus") },
            modifier = Modifier
                .fillMaxWidth()
                .onPreviewKeyEvent { event ->
                    if (event.key == Key.Tab && event.type == KeyEventType.KeyDown) {
                        focusManager.moveFocus(FocusDirection.Next)
                        true
                    } else {
                        false
                    }
                },
        )
    }
}

// Section 8 ----------------------------------------------------------------

@Composable
private fun KeyboardThrottledClickDemo() {
    var plainCount by remember { mutableIntStateOf(0) }
    var throttledCount by remember { mutableIntStateOf(0) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionTitle("throttledClickable with keyboard")
        Text("Tab to each button and press Enter repeatedly. Both now receive focus; only the right one is throttled.")
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            DemoButton("clickable: $plainCount", Modifier.clickable { plainCount++ })
            DemoButton("throttled: $throttledCount", Modifier.throttledClickable { throttledCount++ })
        }
    }
}

@Composable
private fun DemoButton(label: String, clickModifier: Modifier) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.primaryContainer)
            .then(clickModifier)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(label)
    }
}

@Preview(showBackground = true)
@Composable
private fun InputSystemSamplePreview() {
    InputSystemSample()
}
