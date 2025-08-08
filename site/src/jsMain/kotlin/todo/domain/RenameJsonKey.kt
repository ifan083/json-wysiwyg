package todo.domain

import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlin.collections.component1
import kotlin.collections.component2

fun renameJsonKey(
	element: JsonElement,
	targetList: List<String>,
	visitedList: List<String> = emptyList(),
	newKey: String
): JsonElement {
	if (element !is JsonObject) return element
	val oldKey = targetList.last()
	val parentList = targetList.dropLast(1)

	return if (parentList != visitedList) {
		JsonObject(
			element.mapValues { (currentKey, value) ->
				renameJsonKey(
					element = value,
					targetList = targetList,
					newKey = newKey,
					visitedList = visitedList + currentKey
				)
			}
		)
	} else {
		JsonObject(
			element.map { (currentKey, value) ->
				if (oldKey == currentKey) newKey to value
				else currentKey to value
			}.toMap()
		)
	}
}