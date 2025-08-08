package todo.domain

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.intOrNull
import kotlin.collections.mapValues

enum class JsonType {
	Null, String, Boolean, Number, Object, Array
}

fun JsonElement.jsonType(): JsonType = when (this) {
	is JsonNull -> JsonType.Null
	is JsonObject -> JsonType.Object
	is JsonArray -> JsonType.Array
	is JsonPrimitive -> when {
		this.isString -> JsonType.String
		this.booleanOrNull != null -> JsonType.Boolean
		this.intOrNull != null -> JsonType.Number
		this.doubleOrNull != null -> JsonType.Number
		else -> JsonType.String
	}
}

interface NavigationTarget

interface Shortcut

