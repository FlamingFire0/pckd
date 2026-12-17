package me.flamingo.pckd.frontend.components.tree

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material.Icon
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import me.flamingo.pckd.backend.key.Key
import me.flamingo.pckd.frontend.components.FocusBox
import me.flamingo.pckd.frontend.components.RowButton
import me.flamingo.pckd.frontend.components.contextmenu.ContextAction
import me.flamingo.pckd.frontend.components.contextmenu.ContextMenu
import me.flamingo.pckd.frontend.resources.Res
import me.flamingo.pckd.frontend.resources.cube
import me.flamingo.pckd.frontend.theming.Mocha
import me.flamingo.pckd.frontend.theming.Theme
import org.jetbrains.compose.resources.painterResource

class TreeEntry(
    val name: String,
    override val key: Key,
    override var parent: TreeGroup?,
    selected: Boolean = false,
    val contextActions: MutableList<ContextAction>.(TreeEntry) -> Unit = {},
    var onClick: (TreeEntry) -> Unit = {},
) : TreeElement() {
    override var selected by mutableStateOf(selected)

    override fun name(): String = name

    override fun matchesQuery(search: String): Boolean = key.toString().contains(search, ignoreCase = true)

    @Composable
    override fun content(depth: Int, search: String?) {
        if (search != null && !matchesQuery(search)) return

        val color = if (selected) Mocha.blue else Color.Unspecified
        val backgroundColor = if (selected) Mocha.surface0 else Color.Transparent


        ContextMenu(mutableListOf<ContextAction>().apply { contextActions(this@TreeEntry) }) {
            FocusBox(
                left  = FocusBox::moveUp,
                right = FocusBox::moveDown,
            ) {
                Surface(Modifier.clip(Theme.Shapes.small), color = backgroundColor) {
                    RowButton({ onClick(this@TreeEntry) }, Modifier.clip(Theme.Shapes.small)) {
                        Spacer(Modifier.width((depth * 20).dp))

                        Icon(painterResource(Res.drawable.cube), "Element", tint = color)

                        Spacer(Modifier.width(6.dp))

                        Text(name, color = color)
                    }
                }
            }
        }
        
        Spacer(Modifier.height(2.dp))
    }
}