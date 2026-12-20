/*
 * Copyright (c) 2026 Composable Horizons
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */
package com.composeunstyled

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.dp
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isLessThan
import com.composeunstyled.test.runComposeRecompositionTest
import kotlin.test.Test

class DropdownMenuPanelWidthTest {
  @Test
  fun incomingWidthKeepsEachChildAtItsOwnWidth() = runComposeUiTest {
    setContent {
      TestPanel {
        DropdownMenuPanel(modifier = Modifier.testTag("panel")) {
          SizedItem(tag = "short", width = 40.dp)
          SizedItem(tag = "long", width = 80.dp)
        }
      }
    }

    onNodeWithTag("short").assertWidthIsEqualTo(40.dp)
    onNodeWithTag("long").assertWidthIsEqualTo(80.dp)
    onNodeWithTag("panel").assertWidthIsEqualTo(80.dp)
  }

  @Test
  fun widestItemWidthMatchesTheWidestChildAndStretchesSiblings() = runComposeUiTest {
    setContent {
      TestPanel {
        DropdownMenuPanel(
          modifier = Modifier.testTag("panel"),
          width = DropdownMenuPanelWidth.WidestItem,
        ) {
          SizedItem(tag = "short", width = 40.dp)
          SizedItem(tag = "long", width = 80.dp)
        }
      }
    }

    onNodeWithTag("short").assertWidthIsEqualTo(80.dp)
    onNodeWithTag("long").assertWidthIsEqualTo(80.dp)
    onNodeWithTag("panel").assertWidthIsEqualTo(80.dp)
  }

  @Test
  fun widestItemWidthIncludesPaddingAndIcons() = runComposeUiTest {
    setContent {
      TestPanel {
        DropdownMenuPanel(
          modifier = Modifier.testTag("panel"),
          width = DropdownMenuPanelWidth.WidestItem,
        ) {
          UnstyledDropdownMenuItem(
            onClick = {},
            modifier = Modifier.testTag("padded"),
          ) {
            Row(Modifier.padding(8.dp)) {
              Box(Modifier.size(16.dp))
              Spacer(Modifier.width(8.dp))
              Box(Modifier.size(width = 40.dp, height = 16.dp))
            }
          }
          SizedItem(tag = "short", width = 20.dp)
        }
      }
    }

    onNodeWithTag("padded").assertWidthIsEqualTo(80.dp)
    onNodeWithTag("short").assertWidthIsEqualTo(80.dp)
    onNodeWithTag("panel").assertWidthIsEqualTo(80.dp)
  }

  @Test
  fun widestItemWidthLetsFillMaxWidthChildrenShareTheWidestContentWidth() = runComposeUiTest {
    setContent {
      TestPanel {
        DropdownMenuPanel(
          modifier = Modifier.testTag("panel"),
          width = DropdownMenuPanelWidth.WidestItem,
        ) {
          UnstyledDropdownMenuItem(
            onClick = {},
            modifier = Modifier
              .testTag("short")
              .fillMaxWidth(),
          ) {
            Box(Modifier.size(width = 40.dp, height = 16.dp))
          }
          UnstyledDropdownMenuItem(
            onClick = {},
            modifier = Modifier
              .testTag("long")
              .fillMaxWidth(),
          ) {
            Box(Modifier.size(width = 90.dp, height = 16.dp))
          }
        }
      }
    }

    onNodeWithTag("short").assertWidthIsEqualTo(90.dp)
    onNodeWithTag("long").assertWidthIsEqualTo(90.dp)
    onNodeWithTag("panel").assertWidthIsEqualTo(90.dp)
  }

  @Test
  fun widestItemWidthIsCappedAtTheWindowWidth() = runComposeUiTest {
    var windowWidthPx = 0
    var wideDesiredPx = 0
    var panelWidthPx = 0

    setContent {
      val density = LocalDensity.current
      windowWidthPx = with(density) {
        LocalWindowInfo.current.containerDpSize.width.roundToPx()
      }
      wideDesiredPx = with(density) { 10_000.dp.roundToPx() }
      UnstyledDropdownMenu(
        expanded = true,
        onExpandedChange = {},
        panel = {
          DropdownMenuPanel(
            modifier = Modifier.testTag("panel"),
            width = DropdownMenuPanelWidth.WidestItem,
            enter = EnterTransition.None,
            exit = ExitTransition.None,
          ) {
            Box(
              Modifier
                .size(width = 10_000.dp, height = 16.dp)
                .testTag("wide"),
            )
          }
        },
        anchor = {
          BasicText(
            text = "Anchor",
            modifier = Modifier.size(width = 40.dp, height = 24.dp),
          )
        },
      )
    }

    waitUntil { windowWidthPx > 0 }
    waitUntil {
      onNodeWithTag("panel").fetchSemanticsNode().size.width > 0
    }
    panelWidthPx = onNodeWithTag("panel").fetchSemanticsNode().size.width

    assertThat(windowWidthPx).isLessThan(wideDesiredPx)
    assertThat(panelWidthPx).isEqualTo(windowWidthPx)
  }

  @Test
  fun matchAnchorWidthRaisesAShortPanelToTheAnchorWidth() = runComposeUiTest {
    setContent {
      UnstyledDropdownMenu(
        expanded = true,
        onExpandedChange = {},
        panel = {
          DropdownMenuPanel(
            modifier = Modifier.testTag("panel"),
            matchAnchorWidth = true,
            enter = EnterTransition.None,
            exit = ExitTransition.None,
          ) {
            SizedItem(tag = "short", width = 40.dp)
          }
        },
        anchor = {
          BasicText(
            text = "Anchor",
            modifier = Modifier.size(width = 120.dp, height = 24.dp),
          )
        },
      )
    }

    onNodeWithTag("panel").assertWidthIsEqualTo(120.dp)
    onNodeWithTag("short").assertWidthIsEqualTo(120.dp)
  }

  @Test
  fun explicitPanelWidthWinsOverWidestItem() = runComposeUiTest {
    setContent {
      TestPanel(modifier = Modifier.width(100.dp)) {
        DropdownMenuPanel(
          modifier = Modifier
            .testTag("panel")
            .width(100.dp),
          width = DropdownMenuPanelWidth.WidestItem,
        ) {
          SizedItem(tag = "long", width = 180.dp)
        }
      }
    }

    onNodeWithTag("panel").assertWidthIsEqualTo(100.dp)
    onNodeWithTag("long").assertWidthIsEqualTo(100.dp)
  }

  @Test
  fun changingTheWidestLabelRecomposesThePanelContent() = runComposeRecompositionTest {
    var label by mutableStateOf("Short")

    setContent {
      TestPanel {
        DropdownMenuPanel(width = DropdownMenuPanelWidth.WidestItem) {
          UnstyledDropdownMenuItem(onClick = {}) {
            RecompositionCount("panel-content")
            BasicText(label)
          }
        }
      }
    }

    waitUntil { recompositionCount("panel-content") > 0 }
    resetRecompositionCounts("panel-content")

    label = "A much longer label"
    waitForIdle()

    assertThat(recompositionCount("panel-content")).isEqualTo(1)
  }
}

@Composable
private fun TestPanel(
  modifier: Modifier = Modifier,
  content: @Composable DropdownMenuScope.() -> Unit,
) {
  with(WidthTestDropdownMenuScope) {
    CompositionLocalProvider(
      LocalDropdownMenuState provides DropdownMenuState(
        onExpandedChange = {},
        transitionState = MutableTransitionState(true),
      ),
    ) {
      Box(modifier) {
        WidthTestDropdownMenuScope.content()
      }
    }
  }
}

@Composable
private fun DropdownMenuScope.SizedItem(tag: String, width: androidx.compose.ui.unit.Dp) {
  UnstyledDropdownMenuItem(
    onClick = {},
    modifier = Modifier.testTag(tag),
  ) {
    Box(Modifier.size(width = width, height = 16.dp))
  }
}

private object WidthTestDropdownMenuScope : DropdownMenuScope
