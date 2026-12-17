package me.flamingo.pckd.frontend.components.tree

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import me.flamingo.pckd.backend.key.Key

abstract class TreeElement {
    abstract fun name(): String

    abstract val key: Key?

    open var selected: Boolean by mutableStateOf(false)
    abstract var parent: TreeGroup?
    
    fun addParents(parents: List<TreeGroup>) {
        parents.fold(this) { acc, group -> acc.parent = group; group }
    }

    @Composable
    abstract fun content(depth: Int = 0, search: String? = null)

    abstract fun matchesQuery(search: String): Boolean
}