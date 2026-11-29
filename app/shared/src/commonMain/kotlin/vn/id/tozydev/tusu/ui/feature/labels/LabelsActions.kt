package vn.id.tozydev.tusu.ui.feature.labels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import kotlin.uuid.Uuid
import vn.id.tozydev.tusu.domain.model.Label
import vn.id.tozydev.tusu.domain.model.LabelGroup
import vn.id.tozydev.tusu.domain.model.LabelSelection

/** Everything the label screen can ask for. */
class LabelsActions(
    val onBack: () -> Unit,
    val onCreateGroup: (name: String, color: Int, selection: LabelSelection) -> Unit,
    val onUpdateGroup: (LabelGroup) -> Unit,
    val onDeleteGroup: (Uuid) -> Unit,
    val onCreateLabel: (name: String, groupId: Uuid?) -> Unit,
    val onUpdateLabel: (Label) -> Unit,
    val onDeleteLabel: (Uuid) -> Unit,
    val onReorderLabels: (groupId: Uuid?, orderedIds: List<Uuid>) -> Unit = { _, _ -> },
)
