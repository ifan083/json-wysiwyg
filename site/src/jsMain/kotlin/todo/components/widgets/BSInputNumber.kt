package todo.components.widgets

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.stevdza.san.kotlinbs.models.InputSize
import com.stevdza.san.kotlinbs.models.InputValidation
import com.stevdza.san.kotlinbs.util.UniqueIdGenerator
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.classNames
import com.varabyte.kobweb.compose.ui.modifiers.id
import com.varabyte.kobweb.compose.ui.thenIf
import com.varabyte.kobweb.compose.ui.toAttrs
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.longOrNull
import org.jetbrains.compose.web.attributes.InputType
import org.jetbrains.compose.web.attributes.disabled
import org.jetbrains.compose.web.attributes.readOnly
import org.jetbrains.compose.web.attributes.required
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Input
import org.jetbrains.compose.web.dom.Label
import org.jetbrains.compose.web.dom.Text

fun JsonPrimitive.asNumber(): Number? =
	intOrNull ?: longOrNull ?: doubleOrNull

@Composable
fun BSInputNumber(
	modifier: Modifier = Modifier,
	id: String? = null,
	label: String? = null,
	size: InputSize = InputSize.Default,
	disabled: Boolean = false,
	readOnly: Boolean = false,
	plainText: Boolean = false,
	floating: Boolean = false,
	required: Boolean = false,
	validation: InputValidation = InputValidation(),
	value: Number,
	onValueChange: (Number) -> Unit,
	onEnterClick: (() -> Unit)? = null
) {
	val randomId = remember {
		id ?: UniqueIdGenerator.generateUniqueId("input")
	}
	Div(
		attrs = modifier
			.thenIf(
				condition = floating,
				other = Modifier.classNames("form-floating")
			)
			.toAttrs()
	) {
		if (!floating && label != null) {
			Label(
				attrs = Modifier
					.classNames("form-label")
					.toAttrs(),
				forId = randomId
			)
			{
				Text(value = label)
			}
		}
		Input(
			attrs = Modifier
				.id(randomId)
				.classNames(if (plainText) "form-control-plaintext" else "form-control")
				.thenIf(
					condition = validation.isValid,
					other = Modifier.classNames("is-valid")
				)
				.thenIf(
					condition = validation.isInvalid,
					other = Modifier.classNames("is-invalid")
				)
				.thenIf(
					condition = size != InputSize.Default,
					other = Modifier.classNames(size.value)
				)
				.toAttrs {
					value(value)
					onInput { it.value?.let { num -> onValueChange(num) } }
					onKeyUp {
						if (onEnterClick != null) {
							it.preventDefault()
							if (it.key == "Enter") {
								onEnterClick()
							}
						}
					}
					if (disabled) disabled()
					if (readOnly) readOnly()
					if (required) required()
				},
			type = InputType.Number
		)
		if (validation.isValid) {
			Div(
				attrs = Modifier
					.classNames("valid-feedback")
					.toAttrs()
			) {
				Text(value = validation.validFeedback)
			}
		}
		if (validation.isInvalid) {
			Div(
				attrs = Modifier
					.classNames("invalid-feedback")
					.toAttrs()
			) {
				Text(value = validation.invalidFeedback)
			}
		}
		if (floating && label != null) {
			Label(
				attrs = Modifier
					.classNames("form-label")
					.toAttrs(),
				forId = randomId
			)
			{
				Text(value = label)
			}
		}
	}
}