package io.github.tugbaa.composedeepdives.layoutengine

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp

/**
 * Compose'un Derinlikleri #3 · Layout Motoru, Measure ve Placement
 * (Compose Deep Dives #3 · The Layout Engine, Measure and Placement)
 *
 * One demo per key idea of the article:
 *  - logLayout and the modifier order experiment: size(100.dp).size(50.dp)
 *  - The single-pass rule: measuring a child once, with an intrinsics question first
 *  - Intrinsics: Row(Modifier.height(IntrinsicSize.Min)) with a VerticalDivider
 *  - Deferred reads: offset(dp) vs offset { } and how often each recomposes
 *  - A real example: minTouchTarget on a 24 dp icon
 *
 * The logLayout lines also go to Logcat under the "Layout" tag.
 */
@Composable
fun LayoutEngineSample(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        ModifierOrderDemo()
        HorizontalDivider()
        SinglePassDemo()
        HorizontalDivider()
        IntrinsicsDemo()
        HorizontalDivider()
        DeferredReadDemo()
        HorizontalDivider()
        MinTouchTargetDemo()
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium)
}

@Composable
private fun LogLines(lines: List<String>) {
    Column {
        lines.forEach {
            Text(it, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodySmall)
        }
    }
}

// logLayout and the modifier order experiment -------------------------------

@Composable
private fun ModifierOrderDemo() {
    // Filled during layout, read on screen. Each measure pass clears it first.
    val log = remember { mutableStateListOf<String>() }
    val onLog: (String) -> Unit = { line ->
        if (line.startsWith("C  in")) log.clear()
        log.add(line)
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionTitle("size(100.dp).size(50.dp)")
        Text("You might expect 50 dp. The first size fixes the constraints, so the second one can only fit inside them.")
        Box(
            Modifier
                .logLayout("A", onLog)
                .size(100.dp)
                .logLayout("B", onLog)
                .size(50.dp)
                .logLayout("C", onLog)
                .background(Color(0xFFFF6B2C)),
        )
        LogLines(log)
    }
}

// The single-pass rule ---------------------------------------------------------

/**
 * Makes its child a square as wide as the child wants to be.
 *
 * Measuring the child twice (once to learn its width, once as a square) throws
 * "measure() may not be called multiple times on the same Measurable".
 * So we ask an intrinsics question first, then measure exactly once.
 */
@Composable
private fun SquareByWidth(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Layout(content, modifier) { measurables, constraints ->
        val child = measurables.first()
        val width = child.maxIntrinsicWidth(constraints.maxHeight)
            .coerceIn(constraints.minWidth, constraints.maxWidth)
        val placeable = child.measure(Constraints.fixed(width, width))
        layout(placeable.width, placeable.height) { placeable.place(0, 0) }
    }
}

@Composable
private fun SinglePassDemo() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionTitle("One measure per child")
        Text("The box below asks its child how wide it wants to be, then measures it once as a square.")
        SquareByWidth {
            Box(
                Modifier.background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Text("Measured once", Modifier.padding(8.dp))
            }
        }
    }
}

// Intrinsics ------------------------------------------------------------------------

@Composable
private fun IntrinsicsDemo() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionTitle("IntrinsicSize.Min")
        Text("Without it, fillMaxHeight has no height to fill. With it, the Row asks its children first.")
        DividerRow("Without", Modifier)
        DividerRow("With IntrinsicSize.Min", Modifier.height(IntrinsicSize.Min))
    }
}

@Composable
private fun DividerRow(label: String, rowModifier: Modifier) {
    Row(
        rowModifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Text(label, Modifier.weight(1f).padding(8.dp))
        VerticalDivider(Modifier.fillMaxHeight(), thickness = 2.dp, color = MaterialTheme.colorScheme.primary)
        Text("Right\ntwo lines", Modifier.weight(1f).padding(8.dp))
    }
}

// Deferred reads ------------------------------------------------------------------

/** A plain counter, not state: reading it never causes a recomposition. */
private class CompositionCounter {
    var count = 0
}

@Composable
private fun DeferredReadDemo() {
    var position by remember { mutableFloatStateOf(0f) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionTitle("offset(dp) vs offset { }")
        Text("Drag the slider. The first box reads the value during composition, the second during placement.")
        Slider(value = position, onValueChange = { position = it }, valueRange = 0f..200f)
        CompositionReadBox { position }
        PlacementReadBox { position }
    }
}

/** Reads the value in composition: this whole function runs again on every change. */
@Composable
private fun CompositionReadBox(position: () -> Float) {
    val counter = remember { CompositionCounter() }
    counter.count++
    MovingBox(
        label = "offset(x = …dp) · compositions: ${counter.count}",
        modifier = Modifier.offset(x = position().dp),
    )
}

/** Reads the value inside the lambda: only placement runs again, composition stays at 1. */
@Composable
private fun PlacementReadBox(position: () -> Float) {
    val counter = remember { CompositionCounter() }
    counter.count++
    MovingBox(
        label = "offset { } · compositions: ${counter.count}",
        modifier = Modifier.offset { IntOffset(position().dp.roundToPx(), 0) },
    )
}

@Composable
private fun MovingBox(label: String, modifier: Modifier) {
    Box(
        modifier
            .background(MaterialTheme.colorScheme.tertiaryContainer)
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall)
    }
}

// A real example: minTouchTarget --------------------------------------------------

@Composable
private fun MinTouchTargetDemo() {
    var plainTaps by remember { mutableIntStateOf(0) }
    var targetTaps by remember { mutableIntStateOf(0) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionTitle("minTouchTarget")
        Text("Both icons are 24 dp. The outline shows the area you can tap.")
        Row(
            horizontalArrangement = Arrangement.spacedBy(32.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                SmallIcon(
                    Modifier
                        .border(1.dp, MaterialTheme.colorScheme.outline)
                        .clickable { plainTaps++ }
                        .size(24.dp),
                )
                Text("plain: $plainTaps", style = MaterialTheme.typography.bodySmall)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                SmallIcon(
                    Modifier
                        .border(1.dp, MaterialTheme.colorScheme.outline)
                        .clickable { targetTaps++ }
                        .minTouchTarget()
                        .size(24.dp),
                )
                Text("minTouchTarget: $targetTaps", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

/** A 24 dp stand-in for an icon, so the module needs no icon library. */
@Composable
private fun SmallIcon(modifier: Modifier) {
    Box(modifier, contentAlignment = Alignment.Center) {
        Box(
            Modifier
                .size(16.dp)
                .background(MaterialTheme.colorScheme.primary),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun LayoutEngineSamplePreview() {
    LayoutEngineSample()
}
