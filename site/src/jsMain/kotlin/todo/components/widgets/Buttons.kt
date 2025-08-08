package todo.components.widgets

import androidx.compose.runtime.Composable
import com.stevdza.san.kotlinbs.components.BSIconButton
import com.stevdza.san.kotlinbs.icons.BSIcons
import com.stevdza.san.kotlinbs.models.button.ButtonSize
import com.stevdza.san.kotlinbs.models.button.ButtonVariant
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.margin
import org.jetbrains.compose.web.css.px

object Buttons {

	@Composable
	fun Save(enabled : Boolean = true, onClick: () -> Unit) {
		BSIconButton(
			modifier = Modifier.margin(leftRight = 2.px),
			disabled = !enabled,
			size = ButtonSize.Small,
			icon = BSIcons.FLOPPY,
			variant = ButtonVariant.Primary,
			onClick = onClick
		)
	}

	@Composable
	fun Edit(onClick: () -> Unit) {
		BSIconButton(
			modifier = Modifier.margin(leftRight = 2.px),
			size = ButtonSize.Small,
			variant = ButtonVariant.Primary,
			icon = BSIcons.PENCIL,
			onClick = onClick
		)
	}

	@Composable
	fun Cancel(onClick: () -> Unit) {
		BSIconButton(
			modifier = Modifier.margin(leftRight = 2.px),
			size = ButtonSize.Small,
			variant = ButtonVariant.SecondaryOutline,
			icon = BSIcons.X,
			onClick = onClick
		)
	}

	@Composable
	fun Add(onClick: () -> Unit) {
		BSIconButton(
			modifier = Modifier.margin(leftRight = 2.px),
			size = ButtonSize.Small,
			variant = ButtonVariant.Primary,
			icon = BSIcons.PLUS,
			onClick = onClick
		)
	}

	@Composable
	fun Delete(onClick: () -> Unit) {
		BSIconButton(
			modifier = Modifier.margin(leftRight = 2.px),
			size = ButtonSize.Small,
			variant = ButtonVariant.SecondaryOutline,
			icon = BSIcons.TRASH,
			onClick = onClick
		)
	}
}