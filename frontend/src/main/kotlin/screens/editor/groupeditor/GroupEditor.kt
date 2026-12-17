package me.flamingo.pckd.frontend.screens.editor.groupeditor

import androidx.compose.foundation.layout.*
import androidx.compose.material.Surface
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardDoubleArrowLeft
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import me.flamingo.pckd.frontend.components.SearchBar
import me.flamingo.pckd.frontend.components.tree.TreeGroup
import me.flamingo.pckd.frontend.components.tree.toTree
import me.flamingo.pckd.frontend.screens.Screen
import me.flamingo.pckd.frontend.screens.editor.Editor
import me.flamingo.pckd.frontend.theming.Mocha
import me.flamingo.pckd.frontend.utilities.ComposeStateFlow
import me.flamingo.pckd.frontend.utilities.DefaultScope

class GroupEditor(val editor: Editor) : Screen {

    val searchQuery = mutableStateOf("")

    var treeRoot: TreeGroup? by ComposeStateFlow(null)

    init {
        DefaultScope.launch(Dispatchers.Default) {
            treeRoot = loadTree()
        }
    }

    fun loadTree() = TreeGroup(
        editor.rootDirectory.name,
        mergeable = false,
        children = editor.rootDirectory.allKey.toTree(
            { it in editor.keys },
            mergeable = false,
            onGroupClick = {
                selected = !selected

                val key = key ?: return@toTree
                if (selected) editor.addKey(key)
                else editor.removeKey(key)
            }
        ) {
            selected = !selected

            if (selected) editor.addKey(key)
            else editor.removeKey(key)
        }
    )


    fun reload(): GroupEditor {
        Screen.back()
        return editor.reload().openGroupEditor()
    }
    
    @Composable
    fun TopBar() = Row(Modifier.fillMaxWidth().padding(vertical = 5.dp).height(40.dp), verticalAlignment = Alignment.CenterVertically) {
        
        Spacer(Modifier.width(5.dp))
        editor.TopBarButton("Back", Icons.Rounded.KeyboardDoubleArrowLeft, Screen::back)
        Spacer(Modifier.width(7.dp))
        editor.TopBarButton("Reload", Icons.Rounded.Refresh, ::reload)
        Spacer(Modifier.width(7.dp))
        SearchBar(searchQuery)
        Spacer(Modifier.width(5.dp))
    }
    
    @Composable
    fun GroupsPane() = editor.EditorPane {
        Column(Modifier.padding(end = 16.dp)) {
            treeRoot?.content(search = searchQuery.value)
        }
    }
    
    @Composable
    override fun Content() = Surface(color = Mocha.crust) {
        Column(Modifier.fillMaxSize().padding(5.5.dp)) {
            TopBar()

            GroupsPane()
        }
    }
}