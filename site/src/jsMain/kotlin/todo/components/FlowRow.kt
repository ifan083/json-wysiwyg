package todo.components

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.dom.ElementRefScope
import com.varabyte.kobweb.compose.dom.registerRefScope
import com.varabyte.kobweb.compose.foundation.layout.Arrangement
import com.varabyte.kobweb.compose.style.toClassName
import com.varabyte.kobweb.compose.style.toClassNames
import com.varabyte.kobweb.compose.ui.Alignment
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.toAttrs
import org.jetbrains.compose.web.css.AlignItems
import org.jetbrains.compose.web.css.DisplayStyle
import org.jetbrains.compose.web.css.FlexDirection
import org.jetbrains.compose.web.css.FlexWrap
import org.jetbrains.compose.web.css.JustifyContent
import org.jetbrains.compose.web.css.alignItems
import org.jetbrains.compose.web.css.display
import org.jetbrains.compose.web.css.flexFlow
import org.jetbrains.compose.web.css.justifyContent
import org.jetbrains.compose.web.dom.Div
import org.w3c.dom.HTMLElement

@Composable
fun FlowRow(
	modifier: Modifier = Modifier,
	centerVertically: Boolean = false,
	centerHorizontally: Boolean = true,
	horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
	verticalAlignment: Alignment.Vertical = Alignment.Top,
	ref: ElementRefScope<HTMLElement>? = null,
	content: @Composable () -> Unit
) {
	Div(modifier.toAttrs {
		style {
			display(DisplayStyle.Flex)
			flexFlow(FlexDirection.Row, FlexWrap.Wrap)
			if (centerVertically) {
				alignItems(AlignItems.Center)

			}
			if (centerHorizontally) {
				justifyContent(JustifyContent.Center)
			}
		}
		classes(*horizontalArrangement.toClassNames(), verticalAlignment.toClassName())
	}) {
		registerRefScope(ref)
		content()
	}
}