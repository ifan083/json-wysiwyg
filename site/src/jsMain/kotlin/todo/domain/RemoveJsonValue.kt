package todo.domain

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject

fun removeJsonValue(
	element: JsonElement,
	path: List<String>
): JsonElement {
	if (path.isEmpty()) return element

	val key = path.first()
	val rest = path.drop(1)

	return when (element) {
		is JsonObject -> {
			val map = element.toMutableMap()
			if (rest.isEmpty()) {
				map.remove(key)
			} else {
				val updatedChild = removeJsonValue(map[key] ?: JsonNull, rest)
				map[key] = updatedChild
			}
			JsonObject(map)
		}

		is JsonArray -> {
			val index = key.toInt()
			if (rest.isEmpty()) {
				val list = element.toMutableList()
				if (index in list.indices) list.removeAt(index)
				JsonArray(list)
			} else {
				val list = element.mapIndexed { i, child ->
					if (i == index) removeJsonValue(child, rest) else child
				}
				JsonArray(list)
			}
		}

		else -> element
	}
}