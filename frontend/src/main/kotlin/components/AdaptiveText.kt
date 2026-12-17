
package me.flamingo.pckd.frontend.components

import androidx.compose.material.LocalTextStyle
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import kotlinx.coroutines.flow.Flow

@Composable
fun AdaptiveText(
    text: Flow<String>,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    maxLines: Int = 1,
) {
    val candidates by produceState(
        initialValue = emptyList(),
        key1 = text
    ) {
        val collected = mutableListOf<String>()

        text.collect { candidate ->
            collected.add(candidate)
            value = collected.toList()
        }
    }

    val textMeasurer = rememberTextMeasurer()

    BoxWithConstraints(modifier = modifier) {
        val selected = remember(
            candidates,
            constraints.maxWidth,
            style,
            maxLines
        ) {
            val availableWidth = constraints.maxWidth

            candidates.indexOfFirst { candidate ->
                val result = textMeasurer.measure(
                    text = candidate,
                    style = style,
                    maxLines = maxLines,
                    softWrap = false,
                    constraints = Constraints(
                        maxWidth = availableWidth
                    )
                )

                !result.hasVisualOverflow
            }.takeIf { it >= 0 } ?: (candidates.lastIndex)
        }

        Text(
            text = candidates.getOrNull(selected) ?: "",
            modifier = Modifier,
            style = style,
            maxLines = maxLines,
            softWrap = false
        )
    }
}
