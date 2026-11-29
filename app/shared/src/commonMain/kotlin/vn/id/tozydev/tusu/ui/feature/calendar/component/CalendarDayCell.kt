package vn.id.tozydev.tusu.ui.feature.calendar.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import vn.id.tozydev.tusu.ui.theme.AppTheme

/** Shown for a day with entries but no emoji, so the tile still says something was written. */
private const val NoEmojiMark = "•"

/**
 * One day of the month grid as a tile: the day number over the emoji of its latest entry. Days with
 * entries sit on a tonal tile, today on a warm one, and the selected day turns into a filled pill.
 * Future days are dimmed.
 */
@Composable
fun CalendarDayCell(
    day: Int,
    emoji: String?,
    entryCount: Int,
    isSelected: Boolean,
    isToday: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isFuture: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme
    val hasEntries = entryCount > 0
    val container by
        animateColorAsState(
            when {
                isSelected -> colors.primary
                isToday -> colors.tertiaryContainer
                hasEntries -> colors.surfaceContainerHighest
                else -> Color.Transparent
            },
        )
    val corner by animateDpAsState(if (isSelected) 25.dp else 14.dp)
    val content =
        when {
            isSelected -> colors.onPrimary
            isToday -> colors.onTertiaryContainer
            isFuture -> colors.outline
            else -> colors.onSurface
        }
    Box(
        modifier =
            modifier
                .height(50.dp)
                .clip(RoundedCornerShape(corner))
                .background(container)
                .semantics { selected = isSelected }
                .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(1.dp),
        ) {
            Text(
                text = day.toString(),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (isToday || isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                color = content,
            )
            // Always reserve the emoji line, so numbers line up across the row.
            Text(
                text = if (hasEntries) emoji ?: NoEmojiMark else "",
                fontSize = 19.sp,
                lineHeight = 19.sp,
                color = content,
                modifier = Modifier.height(19.dp),
            )
        }
    }
}

@Preview
@Composable
private fun CalendarDayCellPreview() {
    AppTheme {
        Surface {
            Row(Modifier.padding(8.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                val cell = Modifier.size(width = 48.dp, height = 50.dp)
                CalendarDayCell(4, null, 0, false, false, {}, cell)
                CalendarDayCell(5, "🌙", 2, false, false, {}, cell)
                CalendarDayCell(6, null, 1, false, false, {}, cell)
                CalendarDayCell(7, "☀️", 1, false, true, {}, cell)
                CalendarDayCell(8, "😌", 2, true, false, {}, cell)
                CalendarDayCell(9, null, 0, false, false, {}, cell, isFuture = true)
            }
        }
    }
}
