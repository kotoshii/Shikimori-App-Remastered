package com.gnoemes.shikimori.data.local.home

import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParseException
import com.google.gson.JsonSerializationContext
import com.google.gson.JsonSerializer
import java.lang.reflect.Type

/**
 * Lets Gson read back a value whose class is one of several: the JSON keeps the class under its name in [classes], next to
 * the value. Gson alone would look only at the class that the field is declared with.
 */
internal class SubclassJsonAdapter<T : Any>(
        private val classes: Map<String, Class<out T>>
) : JsonSerializer<T>, JsonDeserializer<T> {

    override fun serialize(src: T, typeOfSrc: Type, context: JsonSerializationContext): JsonElement {
        val name = classes.entries.firstOrNull { it.value == src.javaClass }?.key
                ?: throw JsonParseException("${src.javaClass} has no name here")
        return JsonObject().apply {
            addProperty(CLASS, name)
            add(VALUE, context.serialize(src, src.javaClass))
        }
    }

    override fun deserialize(json: JsonElement, typeOfT: Type, context: JsonDeserializationContext): T {
        val name = json.asJsonObject[CLASS]?.asString
        val type = classes[name] ?: throw JsonParseException("no class is named $name here")
        return context.deserialize(json.asJsonObject[VALUE], type)
    }

    private companion object {
        const val CLASS = "class"
        const val VALUE = "value"
    }
}
