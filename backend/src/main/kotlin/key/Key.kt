package me.flamingo.pckd.backend.key

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import me.flamingo.pckd.backend.RootDirectory
import me.flamingo.pckd.backend.resources.ResourceInfo
import java.nio.file.Path
import kotlin.io.path.div
import kotlin.io.path.relativeTo

@Serializable(with = Key.Companion::class)
data class Key(
    val namespace: String,
    val value: String,
) {
    companion object : KSerializer<Key> {
        const val NAMESPACE_DELIMITER = ':'
        const val PATH_DELIMITER = '/'
        const val DEFAULT_NAMESPACE = "minecraft"
        
        override val descriptor: SerialDescriptor = 
            SerialDescriptor(Key::class.qualifiedName!!, String.serializer().descriptor)
        
        override fun serialize(encoder: Encoder, value: Key) = 
            encoder.encodeString(value.toString())

        override fun deserialize(decoder: Decoder): Key =
            Key(decoder.decodeString())
        
        fun isValid(string: String): Boolean {
            if (string.isBlank()) return false
            if (!string.contains(NAMESPACE_DELIMITER)) return true
            if (string.substringBefore(NAMESPACE_DELIMITER, "").trim().isBlank()) return false
            if (string.substringAfter(NAMESPACE_DELIMITER, "").trim().isBlank()) return false
            return true
        }
    }

    constructor(string: String): this(
        string.substringBefore(NAMESPACE_DELIMITER, DEFAULT_NAMESPACE),
        string.substringAfter(NAMESPACE_DELIMITER),
    )

    constructor(pair: Pair<String, String>) : this(pair.first, pair.second)

    constructor(
        path: Path,
        root: RootDirectory,
        generalize: (String) -> String = { it }
    ) : this(
        path.relativeTo(root.assets.path).let {
            it.first().toString() to it.drop(2).joinToString("/").substringBeforeLast('.')
        }.let { (namespace, value) ->
            namespace to generalize(value)
        }
    )
        
    //constructor(path: Path, rootDirectory: RootDirectory) : this(
    //    path.toAbsolutePath().relativeTo(rootDirectory.path)
    //)
    
    fun toPath(root: RootDirectory, resource: ResourceInfo<*, *>, addExtension: Boolean = true): Path =
        root.assets / namespace / resource.directory / value.run {
            if(addExtension) (this + ".${resource.extension}") else this
        }

    fun getLeaf() = value.substringAfterLast('/')
    
    override fun toString(): String = toString(false)
    fun toString(short: Boolean) = if(short) value.substringAfterLast("/") else "$namespace:$value"
    
    fun resolve(text: String): Key {
        val text = text.trimStart(PATH_DELIMITER)
        return Key(namespace, "$value$PATH_DELIMITER$text")
    }

    fun collapse(): Flow<String> = flow {
        val segments = value.split(PATH_DELIMITER)
        val directories = segments.dropLast(1)
        val last = segments.last()

        fun build(namespaceText: String, k: Int, lastText: String): String {
            val path = (directories.mapIndexed { i, d ->
                if (i < k) d.take(1) else d
            } + lastText).joinToString(PATH_DELIMITER.toString())

            return "$namespaceText$NAMESPACE_DELIMITER$path"
        }

        // 1. Collapse directories
        for (index in 0..directories.size) {
            emit(build(namespace, index, last))
        }

        // 2. Collapse namespace
        val namespaceShort = namespace.take(1)
        emit(build(namespaceShort, directories.size, last))

        // 3. Collapse filename progressively
        for (kept in last.length - 1 downTo 0) {
            val shortened = last.take((kept + 1) / 2) +
                    "…" +
                    last.takeLast(kept / 2)

            emit(build(namespaceShort, directories.size, shortened))
        }
    }
}