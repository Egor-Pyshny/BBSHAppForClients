package com.example.bbshapp.utils

import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

fun Map<String, Any?>.toKotlinxJsonElement(): JsonElement {
    return buildJsonObject {
        this@toKotlinxJsonElement.forEach { (key, value) ->
            when (value) {
                null -> put(key, null)
                is String -> put(key, value)
                is Boolean -> put(key, value)
                is Number -> put(key, value)
                is Map<*, *> -> put(key, (value as Map<String, Any?>).toKotlinxJsonElement())
                is List<*> -> put(key, buildJsonArray {
                    value.forEach { item ->
                        when (item) {
                            is Map<*, *> -> add((item as Map<String, Any?>).toKotlinxJsonElement())
                            is String -> add(JsonPrimitive(item))
                            is Boolean -> add(JsonPrimitive(item))
                            is Number -> add(JsonPrimitive(item))
                            else -> throw IllegalArgumentException("Unsupported list item type: ${item?.javaClass?.name}")
                        }
                    }
                })
                else -> throw IllegalArgumentException("Unsupported type: ${value.javaClass.name}")
            }
        }
    }
}
