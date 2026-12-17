package io.github.tugbaa.composedeepdives

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import io.github.tugbaa.composedeepdives.inputsystem.InputSystemSample
import io.github.tugbaa.composedeepdives.layoutengine.LayoutEngineSample
import io.github.tugbaa.composedeepdives.modifiernode.ModifierNodeSample

/** One entry per article in the series. Add new samples here, in series order. */
private data class Sample(
    val number: Int,
    val title: String,
    val content: @Composable () -> Unit,
)

private val samples = listOf(
    Sample(1, "Modifier.Node") { ModifierNodeSample() },
    Sample(2, "Input System") { InputSystemSample() },
    Sample(3, "Layout Engine") { LayoutEngineSample() },
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                SampleCatalog()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SampleCatalog() {
    var selected by rememberSaveable { mutableStateOf<Int?>(null) }
    val current = samples.firstOrNull { it.number == selected }

    BackHandler(enabled = current != null) { selected = null }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(current?.let { "%02d · %s".format(it.number, it.title) } ?: "Compose Deep Dives")
                },
            )
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            if (current != null) {
                current.content()
            } else {
                LazyColumn {
                    items(samples, key = { it.number }) { sample ->
                        ListItem(
                            headlineContent = { Text(sample.title) },
                            overlineContent = { Text("%02d".format(sample.number)) },
                            modifier = Modifier.clickable { selected = sample.number },
                        )
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}
