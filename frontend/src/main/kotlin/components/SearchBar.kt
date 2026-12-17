package me.flamingo.pckd.frontend.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.LocalTextStyle
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.TextFieldDefaults
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import me.flamingo.pckd.frontend.theming.Mocha
import me.flamingo.pckd.frontend.theming.Theme

@Composable
fun RowScope.SearchBar(state: MutableState<String>) {
    val interactionSource = remember { MutableInteractionSource() }
    val textStyle = LocalTextStyle.current.copy(color = Mocha.text)

    BasicTextField(
        value = state.value,
        onValueChange = { state.value = it },
        modifier = Modifier.weight(1f).height(40.dp),
        singleLine = true,
        textStyle = textStyle,
        cursorBrush = SolidColor(MaterialTheme.colors.primary),
        interactionSource = interactionSource,
        decorationBox = { innerTextField ->
            TextFieldDefaults.OutlinedTextFieldDecorationBox(
                value = state.value,
                innerTextField = innerTextField,
                enabled = true,
                singleLine = true,
                visualTransformation = VisualTransformation.None,
                interactionSource = interactionSource,
                shape = Theme.Shapes.medium,
                placeholder = { Text("Search Groups") },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, "Search", Modifier.size(18.dp))
                },
                trailingIcon = {
                    IconButton({ state.value = "" }, Modifier.size(32.dp)) {
                        Icon(Icons.Rounded.Close, "Clear", Modifier.size(18.dp))
                    }
                },
                // zero vertical padding so the 40.dp height fits the text
                contentPadding = TextFieldDefaults.outlinedTextFieldPadding(
                    top = 0.dp, bottom = 0.dp
                )
            )
        }
    )
}