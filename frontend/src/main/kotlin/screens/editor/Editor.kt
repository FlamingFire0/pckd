package me.flamingo.pckd.frontend.screens.editor

import androidx.compose.foundation.layout.*
import androidx.compose.material.Icon
import androidx.compose.material.Surface
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DataObject
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.KeyboardDoubleArrowLeft
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import me.flamingo.pckd.backend.ResourceGroup
import me.flamingo.pckd.backend.RootDirectory
import me.flamingo.pckd.backend.key.Key
import me.flamingo.pckd.frontend.components.*
import me.flamingo.pckd.frontend.components.contextmenu.ContextAction
import me.flamingo.pckd.frontend.components.tooltip.Tooltip
import me.flamingo.pckd.frontend.components.tree.TreeEntry
import me.flamingo.pckd.frontend.components.tree.TreeGroup
import me.flamingo.pckd.frontend.components.tree.toTree
import me.flamingo.pckd.frontend.config.Configs
import me.flamingo.pckd.frontend.config.Preferences
import me.flamingo.pckd.frontend.screens.Screen
import me.flamingo.pckd.frontend.screens.editor.groupeditor.GroupEditor
import me.flamingo.pckd.frontend.theming.Mocha
import me.flamingo.pckd.frontend.theming.Theme
import me.flamingo.pckd.frontend.utilities.ComposeStateFlow
import me.flamingo.pckd.frontend.utilities.DefaultScope
import me.flamingo.pckd.frontend.utilities.ObservableList

class Editor(
    val rootDirectory: RootDirectory,
    selected: Key? = null
) : Screen {

    @Serializable
    class EditorPreferences(
        val panesState: PanesState = PanesState(350.dp)
    )

    override fun onBack() {
        rootDirectory.groupsConfig.save()
        Preferences.save()
    }
    
    val keys = ObservableList(rootDirectory.groups)
    var selected: Key? by mutableStateOf(selected.takeIf { it in keys })
    val selectedEntry = mutableStateOf<TreeEntry?>(null)

    var treeRoot: TreeGroup? by ComposeStateFlow(null)

    init {
        loadTree()
    }

    fun loadTree() {
        DefaultScope.launch {
            treeRoot = TreeGroup(
                rootDirectory.name,
                mergeable = false,
                children = keys.toTree(
                    { it == selected },
                    selectedEntry,
                    entryContextActions =  {
                        add(ContextAction("Remove") {
                            removeKey(it.key)
                        })
                    }
                ) {
                    if (this@Editor.selected == it) {
                        this@Editor.selected = null
                        selected = false

                        selectedEntry.value = null
                        return@toTree
                    }

                    selectedEntry.value?.selected = false
                    selected = true
                    selectedEntry.value = this
                    this@Editor.selected = it
                }
            )
        }
    }

    fun addKey(key: Key) {
        keys.add(key)
        updateKeys()
    }

    fun removeKey(key: Key) {
        keys.remove(key)
        if(selected == key) selected = null
        updateKeys()
    }

    private fun updateKeys() {
        rootDirectory.groupsConfig.save()

        keys.invalidate()
        loadTree() // TODO: Optimize
    }
    
    fun reload(): Editor {
        val newEditor = Editor(RootDirectory(rootDirectory.path), selected)
        Screen.replace(newEditor)
        return newEditor
    }
    
    fun openGroupEditor() = GroupEditor(this).also { Screen.open(it) }

    @Composable
    fun TopBarButton(name: String, icon: ImageVector, onClick: () -> Unit) {
        Tooltip(name) {
            SmallButton(
                onClick,
                Modifier.size(40.dp).aspectRatio(1f),
            ) {
                Icon(icon, it, Modifier.size(25.dp))
            }
        }
    }
    
    @Composable
    fun TopBar() = Row(
        Modifier
            .fillMaxWidth()
            .padding(5.dp)
            .height(40.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TopBarButton("Back", Icons.Rounded.KeyboardDoubleArrowLeft, Screen::back)
        Spacer(Modifier.width(7.dp))
        TopBarButton("Reload", Icons.Rounded.Refresh, ::reload)
        Spacer(Modifier.width(7.dp))
        TopBarButton("Modify Groups", Icons.Rounded.Edit, ::openGroupEditor)
        Spacer(Modifier.width(7.dp))
        TopBarButton("Groups (JSON)", Icons.Rounded.DataObject) { 
            rootDirectory.groupsConfig.open(rootDirectory)
        }
        
        Spacer(Modifier.weight(1f))

        val selected = selected ?: return@Row
        
        Surface(
            shape = Theme.Shapes.medium,
            color = Mocha.mantle
        ) {

            AdaptiveText(
                selected.collapse(),
                Modifier.padding(10.dp)
            )
        }
    }
    
    @Composable
    fun EditorPane(scroll: Pair<Boolean, Boolean>? = Pair(true, true), content: @Composable () -> Unit) = Surface(
        color = Mocha.mantle,
        modifier = Modifier.fillMaxSize().padding(5.dp),
        shape = Theme.Shapes.small
    ) {
        if(scroll != null)
            ScrollPane(Modifier.padding(10.dp), scroll) {
                content()
            }
        else content()
    }


    @Composable
    fun SelectorPane() = EditorPane(scroll = null) {
        val searchQuery = remember { mutableStateOf("") }

        Column(Modifier.fillMaxSize()) {
            Row(Modifier.fillMaxWidth()) {
                SearchBar(searchQuery)
            }

            Spacer(Modifier.height(7.dp))

            ScrollPane(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    treeRoot?.content(search = searchQuery.value.ifBlank { null })
                }
            }

            Spacer(Modifier.height(7.dp))
        }
    }


    @Composable
    fun EditorPane() = EditorPane {
        FlowRow(Modifier.padding(20.dp)) {
            val group = ResourceGroup(rootDirectory, selected ?: return@FlowRow)

            GroupResourceView.Textures(group.textures)
            Spacer(Modifier.width(20.dp))
            GroupResourceView.Models(group.models)
            Spacer(Modifier.width(20.dp))
            GroupResourceView.Items(group.items)
        }
    }

    @Composable
    override fun Content() = Box() {
        Column(Modifier.fillMaxSize().padding(5.5.dp)) {
            TopBar()

            Panes(
                state = Configs.preferences.editor.panesState,
                left  = ::SelectorPane,
                right = ::EditorPane,
            )
        }
    }
}
