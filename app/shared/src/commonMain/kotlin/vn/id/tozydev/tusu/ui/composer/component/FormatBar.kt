package vn.id.tozydev.tusu.ui.composer.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.FilledTonalToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.ToggleButtonShapes
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mohamedrejeb.richeditor.annotation.ExperimentalRichTextApi
import com.mohamedrejeb.richeditor.model.HeadingStyle
import com.mohamedrejeb.richeditor.model.RichTextState
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import vn.id.tozydev.tusu.core.designsystem.theme.AppTheme
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.format_bold
import vn.id.tozydev.tusu.generated.resources.format_bullet_list
import vn.id.tozydev.tusu.generated.resources.format_heading
import vn.id.tozydev.tusu.generated.resources.format_italic
import vn.id.tozydev.tusu.generated.resources.format_numbered_list
import vn.id.tozydev.tusu.generated.resources.format_quote
import vn.id.tozydev.tusu.generated.resources.format_strikethrough
import vn.id.tozydev.tusu.generated.resources.format_task_list
import vn.id.tozydev.tusu.generated.resources.ic_checklist_24px
import vn.id.tozydev.tusu.generated.resources.ic_format_bold_24px
import vn.id.tozydev.tusu.generated.resources.ic_format_h2_24px
import vn.id.tozydev.tusu.generated.resources.ic_format_italic_24px
import vn.id.tozydev.tusu.generated.resources.ic_format_list_bulleted_24px
import vn.id.tozydev.tusu.generated.resources.ic_format_list_numbered_rtl_24px
import vn.id.tozydev.tusu.generated.resources.ic_format_quote_24px
import vn.id.tozydev.tusu.generated.resources.ic_format_strikethrough_24px

private val Bold = SpanStyle(fontWeight = FontWeight.Bold)
private val Italic = SpanStyle(fontStyle = FontStyle.Italic)
private val Strikethrough = SpanStyle(textDecoration = TextDecoration.LineThrough)

@OptIn(ExperimentalRichTextApi::class)
@Composable
fun FormatBar(state: RichTextState, modifier: Modifier = Modifier) {
    val span = state.currentSpanStyle
    val isHeading = state.currentHeadingStyle != HeadingStyle.Normal
    Surface(color = MaterialTheme.colorScheme.surfaceContainer, modifier = modifier) {
        Row(
            modifier =
                Modifier.fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ButtonRow {
                FormatButton(
                    icon = Res.drawable.ic_format_bold_24px,
                    label = Res.string.format_bold,
                    shapes = ButtonGroupDefaults.connectedLeadingButtonShapes(),
                    // A heading is bold by its own style, so there is no bold of the writer to
                    // toggle.
                    checked = !isHeading && span.fontWeight == FontWeight.Bold,
                    enabled = !isHeading,
                    onClick = { state.toggleSpanStyle(Bold) },
                )
                FormatButton(
                    icon = Res.drawable.ic_format_italic_24px,
                    label = Res.string.format_italic,
                    checked = span.fontStyle == FontStyle.Italic,
                    onClick = { state.toggleSpanStyle(Italic) },
                )
                FormatButton(
                    icon = Res.drawable.ic_format_strikethrough_24px,
                    label = Res.string.format_strikethrough,
                    checked = span.textDecoration?.contains(TextDecoration.LineThrough) == true,
                    onClick = { state.toggleSpanStyle(Strikethrough) },
                )
                FormatButton(
                    icon = Res.drawable.ic_format_h2_24px,
                    label = Res.string.format_heading,
                    shapes = ButtonGroupDefaults.connectedTrailingButtonShapes(),
                    checked = isHeading,
                    onClick = {
                        state.setHeadingStyle(
                            if (isHeading) HeadingStyle.Normal else HeadingStyle.H2,
                        )
                    },
                )
            }
            ButtonRow {
                FormatButton(
                    icon = Res.drawable.ic_format_list_bulleted_24px,
                    label = Res.string.format_bullet_list,
                    shapes = ButtonGroupDefaults.connectedLeadingButtonShapes(),
                    checked = state.isUnorderedList && !state.isTaskList,
                    onClick = { state.toggleUnorderedList() },
                )
                FormatButton(
                    icon = Res.drawable.ic_format_list_numbered_rtl_24px,
                    label = Res.string.format_numbered_list,
                    checked = state.isOrderedList && !state.isTaskList,
                    onClick = { state.toggleOrderedList() },
                )
                FormatButton(
                    icon = Res.drawable.ic_checklist_24px,
                    label = Res.string.format_task_list,
                    checked = state.isTaskList,
                    onClick = { state.toggleTaskList() },
                )
                FormatButton(
                    icon = Res.drawable.ic_format_quote_24px,
                    label = Res.string.format_quote,
                    shapes = ButtonGroupDefaults.connectedTrailingButtonShapes(),
                    checked = state.isQuote,
                    onClick = { state.toggleQuote() },
                )
            }
        }
    }
}

/** Half of the bar: four formats as one connected button group. */
@Composable
private fun RowScope.ButtonRow(content: @Composable RowScope.() -> Unit) {
    Row(
        modifier = Modifier.weight(1f),
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
        content = content,
    )
}

/** Never takes focus, so pressing it keeps the keyboard and the selection. */
@Composable
private fun RowScope.FormatButton(
    icon: DrawableResource,
    label: StringResource,
    checked: Boolean,
    onClick: () -> Unit,
    enabled: Boolean = true,
    shapes: ToggleButtonShapes = ButtonGroupDefaults.connectedMiddleButtonShapes(),
) {
    FilledTonalToggleButton(
        checked = checked,
        onCheckedChange = { onClick() },
        modifier = Modifier.weight(1f).height(48.dp).focusProperties { canFocus = false },
        enabled = enabled,
        shapes = shapes,
        contentPadding = PaddingValues(0.dp),
    ) {
        Icon(painterResource(icon), contentDescription = stringResource(label))
    }
}

@Preview
@Composable
private fun FormatBarPreview() {
    AppTheme { FormatBar(RichTextState()) }
}
