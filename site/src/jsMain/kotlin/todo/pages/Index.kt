package todo.pages

import androidx.compose.runtime.*
import com.stevdza.san.kotlinbs.components.BSDropdown
import com.stevdza.san.kotlinbs.forms.BSInput
import com.stevdza.san.kotlinbs.forms.BSSwitch
import com.stevdza.san.kotlinbs.models.InputSize
import com.stevdza.san.kotlinbs.models.button.ButtonSize
import com.varabyte.kobweb.compose.css.FontWeight
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.foundation.layout.Row
import com.varabyte.kobweb.compose.ui.Alignment
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.fillMaxWidth
import com.varabyte.kobweb.compose.ui.modifiers.fontWeight
import com.varabyte.kobweb.compose.ui.modifiers.margin
import com.varabyte.kobweb.compose.ui.modifiers.size
import com.varabyte.kobweb.core.Page
import com.varabyte.kobweb.silk.components.text.SpanText
import kotlinx.serialization.json.*
import org.jetbrains.compose.web.css.percent
import org.jetbrains.compose.web.css.px
import todo.components.FlowRow
import todo.components.widgets.BSInputNumber
import todo.components.widgets.Buttons
import todo.components.widgets.asNumber
import todo.domain.JsonType
import todo.domain.addJsonValue
import todo.domain.jsonType
import todo.domain.removeJsonValue
import todo.domain.renameJsonKey
import todo.domain.updateJsonValue

val pretty = Json { prettyPrint = true }


val initialJson = """
	{
		"keyString" : "keyValue",
		"keyArray" : [ "arr1", "arr2" ],
		"keyObject" : {
			"innerKey1" : true,
			"innerKey2" : 2,
			"innerKey3" : [1,2,3,4]
		}
	}
""".trimIndent()

@Page
@Composable
fun HomePage() {
	var root by remember { mutableStateOf<JsonElement>(pretty.parseToJsonElement(initialJson)) }
	Row(modifier = Modifier.fillMaxWidth()) {
		Row(modifier = Modifier.fillMaxWidth(60.percent)) {
			JsonNode(
				jsonElement = root,
				breadCrumbs = emptyList(),
				onUpdateKey = { breadCrumbs, newKey ->
					root = renameJsonKey(
						element = root,
						targetList = breadCrumbs,
						newKey = newKey
					)
				},
				onUpdateValue = { breadCrumbs, newValue ->
					root = updateJsonValue(
						element = root,
						targetList = breadCrumbs,
						newValue = newValue
					)
				},
				onAdd = { breadcrumbs, newValue ->
					root = addJsonValue(
						element = root,
						fullPath = breadcrumbs,
						newValue = newValue
					)
				},
				onRemove = { breadCrumbs -> root = removeJsonValue(root, breadCrumbs) }
			)
		}
		Row(modifier = Modifier.fillMaxWidth(40.percent)) {
			SpanText(pretty.encodeToString(root))
		}
	}

}

@Composable
fun JsonNode(
	jsonElement: JsonElement,
	breadCrumbs: List<String> = emptyList(), //last element is the key of the property or the index in the array
	onUpdateKey: (List<String>, String) -> Unit, //breadcrumbs + new key value
	onUpdateValue: (List<String>, JsonElement) -> Unit, //breadcrumbs + new value
	onAdd: (List<String>, JsonElement) -> Unit, //breadcrumbs + new key + new value
	onRemove: (List<String>) -> Unit //breadcrumbs
) {
	//indent = breadcrumbs.size
	val indent = (breadCrumbs.size * 4).px
	//key, value, update, path?
	Column(modifier = Modifier.margin(left = indent)) {
		when (jsonElement) {
			is JsonNull -> JsonNullUi()
			is JsonPrimitive -> JsonPrimitiveUi(jsonElement, breadCrumbs, onUpdateValue)
			is JsonObject -> {
				Column {
					SpanText("{", modifier = Modifier.size(20.px).fontWeight(FontWeight.Bold))
					jsonElement.entries.forEach { (key, value) ->
						val deeperLevelBreadCrumbs = breadCrumbs + key
						Row {
							Row(verticalAlignment = Alignment.CenterVertically) {
								KeyUi(
									breadCrumbs = deeperLevelBreadCrumbs, onKeyUpdate = onUpdateKey,
									selectedType = value.jsonType(),
									onTypeUpdate = onUpdateValue,
									onRemove = { onRemove(breadCrumbs + key) }
								)
								SpanText(":", modifier = Modifier.margin(leftRight = 4.px))
							}
							JsonNode(
								jsonElement = value,
								breadCrumbs = deeperLevelBreadCrumbs,
								onUpdateKey = onUpdateKey,
								onUpdateValue = onUpdateValue,
								onAdd = onAdd,
								onRemove = onRemove
							)
						}
					}
					Buttons.Add {
						onAdd(breadCrumbs + "new-key", JsonPrimitive(""))
					}
					SpanText("}", modifier = Modifier.size(20.px).fontWeight(FontWeight.Bold))
				}
			}

			is JsonArray -> {
				FlowRow(centerVertically = true) {
					SpanText("[", modifier = Modifier.size(20.px).fontWeight(FontWeight.Bold))
					jsonElement.forEachIndexed { idx, value ->
						JsonNode(
							jsonElement = value,
							breadCrumbs = breadCrumbs + idx.toString(),
							onUpdateKey = onUpdateKey,
							onUpdateValue = onUpdateValue,
							onAdd = onAdd,
							onRemove = onRemove
						)
						Buttons.Delete { onRemove(breadCrumbs + idx.toString()) }
					}
					SpanText("]", modifier = Modifier.size(20.px).fontWeight(FontWeight.Bold))

					//add new item
					Buttons.Add {
						val new = jsonElement.firstOrNull() ?: JsonPrimitive("")
						val idx = if (jsonElement.isEmpty()) 0 else jsonElement.size + 1
						onAdd(breadCrumbs + idx.toString(), new)
					}
				}
			}
		}
	}
}

@Composable
fun KeyUi(
	breadCrumbs: List<String>,
	onKeyUpdate: (List<String>, String) -> Unit,
	selectedType: JsonType,
	onTypeUpdate: (List<String>, JsonElement) -> Unit,
	onRemove: () -> Unit
) {
	//todo handle empty key string as error
	val key = breadCrumbs.last()
	var isEditing by remember { mutableStateOf(false) }
	var currentKeyValue by remember { mutableStateOf(key) }

	Row(verticalAlignment = Alignment.CenterVertically) {
		//key
		if (isEditing) {
			BSInput(
				placeholder = "Key",
				size = InputSize.Small,
				value = currentKeyValue,
				onValueChange = { currentKeyValue = it }
			)
			Buttons.Save(enabled = currentKeyValue.isNotEmpty() && currentKeyValue.toIntOrNull() == null) {
				onKeyUpdate(breadCrumbs, currentKeyValue)
				isEditing = false
			}
			Buttons.Cancel {
				currentKeyValue = key
				isEditing = false
			}
		} else {
			SpanText("\"$key\"")
			Buttons.Edit {
				isEditing = true
			}
			Buttons.Delete { onRemove() }
		}
		//type
		BSDropdown(
			size = ButtonSize.Small,
			selectedItem = selectedType.name,
			items = JsonType.entries.map { it.name },
			onItemSelect = { _, value ->
				val newSelection = JsonType.valueOf(value)
				if (newSelection == selectedType) return@BSDropdown

				val jsonElement = when (newSelection) {
					JsonType.Boolean -> JsonPrimitive(false)
					JsonType.Number -> JsonPrimitive(0)
					JsonType.String -> JsonPrimitive("")
					JsonType.Array -> JsonArray(emptyList())
					JsonType.Object -> JsonObject(emptyMap())
					JsonType.Null -> JsonNull
				}
				onTypeUpdate(breadCrumbs, jsonElement)
			}
		)
	}
}


@Composable
fun JsonNullUi() {
	SpanText("null")
}

@Composable
fun JsonPrimitiveUi(
	jsonPrimitive: JsonPrimitive,
	breadCrumbs: List<String>,
	onUpdateValue: (List<String>, JsonElement) -> Unit
) {
	var isEditing by remember { mutableStateOf(false) }
	var currentValue by remember { mutableStateOf(jsonPrimitive) }
	val selectedType = jsonPrimitive.jsonType()

	Row(verticalAlignment = Alignment.CenterVertically) {
		if (!isEditing) {
			val shouldHaveHyphens = jsonPrimitive.isString
			val value = if (shouldHaveHyphens) "\"${jsonPrimitive.content}\"" else jsonPrimitive.content
			SpanText(value)
			Buttons.Edit { isEditing = true }
			return@Row
		}

		when (selectedType) {
			JsonType.Boolean -> BSSwitch(
				label = "",
				checked = currentValue.booleanOrNull ?: false,
				onClick = { currentValue = JsonPrimitive(it) }
			)

			JsonType.String -> BSInput(
				size = InputSize.Small,
				value = currentValue.content,
				onValueChange = { currentValue = JsonPrimitive(it) }
			)

			JsonType.Number -> BSInputNumber(
				size = InputSize.Small,
				value = currentValue.asNumber() ?: 0,
				onValueChange = { currentValue = JsonPrimitive(it) }
			)

			else -> {}
		}

		Buttons.Save {
			onUpdateValue(breadCrumbs, currentValue)
			isEditing = false
		}

		Buttons.Cancel {
			currentValue = jsonPrimitive
			isEditing = false
		}
	}
}
