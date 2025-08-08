package todo.domain

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlin.collections.component1
import kotlin.collections.component2

fun updateJsonValue(
	element: JsonElement,
	targetList: List<String>,
	visitedList: List<String> = emptyList(),
	newValue: JsonElement
): JsonElement {

	val shouldContinue = (element is JsonObject || element is JsonArray)
	if (!shouldContinue) return element

	val oldKey = targetList.last()
	val parentList = targetList.dropLast(1)

	console.log("Should update $oldKey with ${newValue.jsonType()}")

	if (element is JsonObject) {
		return if (parentList != visitedList) {
			JsonObject(
				element.mapValues { (key, value) ->
					updateJsonValue(
						element = value,
						targetList = targetList,
						visitedList = visitedList + key,
						newValue = newValue
					)
				}
			)
		} else {
			JsonObject(element.mapValues { (key, value) -> if (key == oldKey) newValue else value })
		}
	}

	if (element is JsonArray) {
		val desiredIdx = oldKey.toInt()
		return if (parentList != visitedList) {
			JsonArray(
				element.mapIndexed { idx, elem ->
					updateJsonValue(
						element = elem,
						targetList = targetList,
						visitedList = visitedList + idx.toString(),
						newValue = newValue
					)
				}
			)
		} else {
			JsonArray(element.mapIndexed { idx, elem -> if (idx == desiredIdx) newValue else elem })
		}
	}
	return JsonNull
}