package dev.nova.launcher.core.storage

import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json
import java.io.File

/** Tek dosyalik, atomik yazimli JSON deposu. Repository'ler bunu kullanir. */
class JsonStore<T>(
    private val file: File,
    private val serializer: KSerializer<T>,
    private val default: T,
) {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun read(): T = runCatching { json.decodeFromString(serializer, file.readText()) }
        .getOrDefault(default)

    fun write(value: T) {
        file.parentFile?.mkdirs()
        val tmp = File(file.path + ".tmp")
        tmp.writeText(json.encodeToString(serializer, value))
        tmp.copyTo(file, overwrite = true)
        tmp.delete()
    }
}
