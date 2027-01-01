package vn.id.tozydev.tusu.ui.entry

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun EntryRoute(onBack: () -> Unit, onEdit: () -> Unit, modifier: Modifier = Modifier) {
    EntryScreen(onBack = onBack, onEdit = onEdit, modifier = modifier)
}
