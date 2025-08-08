package todo.domain

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlin.collections.component1
import kotlin.collections.component2

fun addJsonValue(
	element: JsonElement,
	fullPath: List<String>, // includes the new key or array index
	newValue: JsonElement,
	visitedList: List<String> = emptyList()
): JsonElement {
	val parentPath = fullPath.dropLast(1)
	val insertKey = fullPath.last()

	return when (element) {
		is JsonObject -> {
			if (visitedList == parentPath) {
				JsonObject(element.toMutableMap().apply {
					put(insertKey, newValue)
				})
			} else {
				val nextKey = fullPath.getOrNull(visitedList.size)
				JsonObject(
					element.mapValues { (key, value) ->
						if (key == nextKey) {
							addJsonValue(value, fullPath, newValue, visitedList + key)
						} else value
					}
				)
			}
		}

		is JsonArray -> {
			if (visitedList == parentPath) {
				JsonArray(element + newValue)
			} else {
				val nextIndex = fullPath.getOrNull(visitedList.size)?.toIntOrNull()
				JsonArray(
					element.mapIndexed { idx, child ->
						if (idx == nextIndex) {
							addJsonValue(child, fullPath, newValue, visitedList + idx.toString())
						} else child
					}
				)
			}
		}

		else -> element
	}
}