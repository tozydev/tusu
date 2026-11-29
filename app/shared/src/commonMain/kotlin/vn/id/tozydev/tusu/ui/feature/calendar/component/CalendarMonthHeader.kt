package vn.id.tozydev.tusu.ui.feature.calendar.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.calendar_jump_open
import vn.id.tozydev.tusu.generated.resources.calendar_next_month
import vn.id.tozydev.tusu.generated.resources.calendar_previous_month
import vn.id.tozydev.tusu.generated.resources.ic_chevron_left_24px
import vn.id.tozydev.tusu.generated.resources.ic_chevron_right_24px
import vn.id.tozydev.tusu.ui.component.TonalIconButton
import vn.id.tozydev.tusu.ui.theme.AppTheme

/**
 * The [year] in small type over the big [month] name, and the previous and next buttons joined
 * as one group. Tapping the title opens the month picker.
 */
@Composable
fun CalendarMonthHeader(
    year: String,
    month: String,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
    onTitleClick: (() -> Unit)? = null,
) {
    val jumpLabel = stringResource(Res.string.calendar_jump_open)
    Row(
        modifier = modifier.fillMaxWidth().padding(start = 20.dp, end = 16.dp, top = 18.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        Column(
            modifier =
                Modifier.weight(1f)
                    .then(
                        if (onTitleClick != null) {
                            Modifier.clickable(onClickLabel = jumpLabel, onClick = onTitleClick)
                        } else {
                            Modifier
                        },
                    )
                    .semantics(mergeDescendants = true) { heading() },
        ) {
            Text(
                text = year,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = month,
                style = MaterialTheme.typography.headlineLarge,
                fontSize = 34.sp,
                letterSpacing = (-0.8).sp,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            TonalIconButton(
                icon = painterResource(Res.drawable.ic_chevron_left_24px),
                contentDescription = stringResource(Res.string.calendar_previous_month),
                onClick = onPrevious,
                shape = RoundedCornerShape(24.dp, 8.dp, 8.dp, 24.dp),
            )
            TonalIconButton(
                icon = painterResource(Res.drawable.ic_chevron_right_24px),
                contentDescription = stringResource(Res.string.calendar_next_month),
                onClick = onNext,
                shape = RoundedCornerShape(8.dp, 24.dp, 24.dp, 8.dp),
            )
        }
    }
}

@Preview
@Composable
private fun CalendarMonthHeaderPreview() {
    AppTheme {
        Surface {
            CalendarMonthHeader(year = "2026", month = "Tháng 11", onPrevious = {}, onNext = {})
        }
    }
}
