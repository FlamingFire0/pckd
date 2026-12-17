package me.flamingo.pckd.frontend.components.tree

import androidx.compose.runtime.MutableState
import me.flamingo.pckd.backend.key.Key
import me.flamingo.pckd.frontend.components.contextmenu.ContextAction

private class TreeNode(val name: String, val key: Key?) {
    val children = linkedMapOf<String, TreeNode>()
}

fun Iterable<Key>.toTree(
    selectIf: ((Key) -> Boolean) = { false },
    selectedVariable: MutableState<TreeEntry?>? = null,

    mergeable: Boolean = true,

    entryContextActions: MutableList<ContextAction>.(TreeEntry) -> Unit = {},
    groupContextActions: MutableList<ContextAction>.(TreeGroup) -> Unit = {},

    onGroupClick: (TreeGroup.() -> Unit)? = null,
    onEntryClick: TreeEntry.(Key) -> Unit = {},
): List<TreeElement> {
    val roots = linkedMapOf<String, TreeNode>()

    for ((namespace, value) in this) {
        val parts = value
            .split(Key.PATH_DELIMITER)
            .filter { it.isNotBlank() }

        if (parts.isEmpty()) continue

        var node = roots.getOrPut(namespace) {
            TreeNode(namespace, null)
        }

        var path = ""
        for (part in parts) {
            path = if (path.isEmpty()) part else "$path${Key.PATH_DELIMITER}$part"
            val groupKey = Key(namespace, path)

            node = node.children.getOrPut(part) { TreeNode(part, groupKey) }
        }
    }

    fun build(node: TreeNode, parent: TreeGroup?): TreeElement {
        val selected = node.key?.let { selectIf(it) } ?: false

        if (node.children.isEmpty()) {
            val key = requireNotNull(node.key) { "Leaf node '${node.name}' has no key" }

            val entry = TreeEntry(
                name = node.name,
                key = key,
                parent = parent,
                selected = selected,
                contextActions = entryContextActions,
                onClick = { it.onEntryClick(key) },
            )

            if (selected) {
                selectedVariable?.value?.selected = false
                selectedVariable?.value = entry
            }

            return entry
        }

        val group = TreeGroup(
            name = node.name,
            parent = parent,
            key = node.key,
            selected = selected,
            contextActions = groupContextActions,
            mergeable = mergeable,
        )

        if(node.key != null && onGroupClick != null)
            group.onClick = onGroupClick

        node.children.values.mapTo(group.children) { build(it, group) }

        return group
    }

    return roots.values.map { build(it, null) }
}