package me.flamingo.pckd.frontend.components.tree

import androidx.compose.foundation.layout.*
import androidx.compose.material.Icon
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.*
import androidx.compose.ui.unit.dp
import me.flamingo.pckd.frontend.components.FocusBox
import me.flamingo.pckd.frontend.components.FocusBox.focusManager
import me.flamingo.pckd.frontend.components.RowButton
import me.flamingo.pckd.frontend.components.contextmenu.ContextAction
import me.flamingo.pckd.frontend.components.contextmenu.ContextMenu
import me.flamingo.pckd.frontend.theming.Mocha
import me.flamingo.pckd.frontend.theming.Theme

class TreeGroup(
    val name: String,
    override var parent: TreeGroup? = null,
    override val key: me.flamingo.pckd.backend.key.Key? = null,
    selected: Boolean = false,
    val contextActions: MutableList<ContextAction>.(TreeGroup) -> Unit = {},
    val mergeable: Boolean = true,
    children: List<TreeElement> = emptyList(),
    var onClick: (TreeGroup) -> Unit = {
        it.expanded = !it.expanded
    }
) : TreeElement() {
    val children = mutableStateListOf<TreeElement>().also { it.addAll(children) }

    override var selected by mutableStateOf(selected)

    var expanded by mutableStateOf(true)
    
    override fun name(): String {
        ifMergeable { child ->
            return "$name/${child.name()}"
        }
        
        return name
    }
    
    @Composable
    private fun Elements(depth: Int, search: String?) {
        ifMergeable { child ->
            child.Elements(depth, search)
            return
        }

        children.forEach { child ->
            child.content(depth + 1, search)
        }
    }

    @Composable
    override fun content(depth: Int, search: String?) {
        if (search != null && !matchesQuery(search)) return
        val actions = remember { mutableListOf<ContextAction>().apply { contextActions(this@TreeGroup) } }

        val color = if (selected) Mocha.blue else Color.Unspecified
        val iconColor = if (selected) Mocha.blue else Mocha.yellow
        val backgroundColor = if (selected) Mocha.surface0 else Color.Transparent

        Column(Modifier.fillMaxWidth()) {
            ContextMenu(actions) {
                FocusBox(
                    left = {
                        if (expanded) expanded = false
                        else FocusBox.moveUp()
                        true
                    },
                    right = {
                        if (!expanded) expanded = true
                        else FocusBox.moveDown()
                        true
                    }
                ) {
                    Surface(Modifier.clip(Theme.Shapes.small), color = backgroundColor) {
                        RowButton(
                            onClick = { onClick(this@TreeGroup) },
                            Modifier.clip(Theme.Shapes.small)
                        ) {
                            Spacer(Modifier.width((depth * 20).dp))

                            Icon(
                                if (expanded) Icons.Rounded.FolderOpen
                                else Icons.Rounded.Folder,
                                "Group",
                                tint = iconColor
                            )

                            Spacer(Modifier.width(6.dp))
                            Text(name(), color = color)
                        }
                    }
                }

                Box(
                    Modifier.onKeyEvent { event ->
                        if (event.type != KeyEventType.KeyDown)
                            return@onKeyEvent false

                        when (event.key) {
                            Key.DirectionDown -> focusManager.moveFocus(FocusDirection.Down)
                            Key.DirectionUp -> focusManager.moveFocus(FocusDirection.Up)
                            else -> false
                        }
                    }
                )
            }

            Spacer(Modifier.height(2.dp))

            if (expanded) Elements(depth, search)
        }
    }

    override fun matchesQuery(search: String): Boolean =
        children.any { it.matchesQuery(search) }

    private inline fun ifMergeable(block: (child: TreeGroup) -> Unit) {
        if(children.size == 1 && mergeable) {
            val child = children.first()
            
            if(child !is TreeGroup) return
            
            block(child)
        }
    }
}