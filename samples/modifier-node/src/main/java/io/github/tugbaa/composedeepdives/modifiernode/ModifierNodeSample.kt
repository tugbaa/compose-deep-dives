package io.github.tugbaa.composedeepdives.modifiernode

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

/**
 * Compose Deep Dives #1 · Writing Custom Modifiers with Modifier.Node
 *
 * - [highlightOnAppear]: the article's running example. A node that flashes a color
 *   when it is attached and again whenever the color changes, using the node's own
 *   coroutineScope instead of `composed {}` + LaunchedEffect.
 * - [throttledClickable]: the "real example" section. A DelegatingNode that combines
 *   pointer input and semantics to ignore rapid repeated taps.
 */
@Composable
fun ModifierNodeSample(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        HighlightDemo()
        HorizontalDivider()
        ThrottledClickDemo()
    }
}

private val palette = listOf(Color(0xFFFF6B2C), Color(0xFF3D5AFE), Color(0xFF00897B))

@Composable
private fun HighlightDemo() {
    var colorIndex by remember { mutableIntStateOf(0) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("highlightOnAppear", style = MaterialTheme.typography.titleMedium)
        Text("The box flashes when it appears and every time the color changes.")
        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0x11000000))
                .highlightOnAppear(palette[colorIndex]),
        )
        Button(onClick = { colorIndex = (colorIndex + 1) % palette.size }) {
            Text("Change color")
        }
    }
}

@Composable
private fun ThrottledClickDemo() {
    var plainCount by remember { mutableIntStateOf(0) }
    var throttledCount by remember { mutableIntStateOf(0) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("throttledClickable", style = MaterialTheme.typography.titleMedium)
        Text("Tap both buttons as fast as you can. Only the right one ignores taps within 500 ms.")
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
private fun ModifierNodeSamplePreview() {
    ModifierNodeSample()
}
