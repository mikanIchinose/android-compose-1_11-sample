package com.example.compose1_11.debug

import androidx.compose.animation.ExperimentalLookaheadAnimationVisualDebugApi
import androidx.compose.animation.LookaheadAnimationVisualDebugging
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

private enum class DebugMode(val short: String, private val detail: String) {
  OFF("OFF", "off"),
  ON("ON", "on"),
  ON_WITH_KEY("ON+K", "on with key labels");

  val description: String get() = "Visual debug: $detail"

  fun next(): DebugMode = entries[(ordinal + 1) % entries.size]
}

@Suppress("DisallowLookaheadAnimationVisualDebug")
@OptIn(ExperimentalLookaheadAnimationVisualDebugApi::class)
@Composable
fun LookaheadDebugScaffold(
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit,
) {
  var mode by remember { mutableStateOf(DebugMode.ON_WITH_KEY) }

  Box(modifier = modifier.fillMaxSize()) {
    LookaheadAnimationVisualDebugging(
      isEnabled = mode != DebugMode.OFF,
      isShowKeyLabelEnabled = mode == DebugMode.ON_WITH_KEY,
      content = content,
    )

    SmallFloatingActionButton(
      onClick = { mode = mode.next() },
      modifier = Modifier
        .align(Alignment.BottomEnd)
        .navigationBarsPadding()
        .padding(16.dp)
        .semantics { contentDescription = mode.description },
    ) {
      Text(mode.short)
    }
  }
}
