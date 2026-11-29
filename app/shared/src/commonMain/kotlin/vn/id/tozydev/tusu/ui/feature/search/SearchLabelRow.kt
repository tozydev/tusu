package vn.id.tozydev.tusu.ui.feature.search

import kotlin.uuid.Uuid
import vn.id.tozydev.tusu.domain.model.Label
import vn.id.tozydev.tusu.domain.model.LabelGroup

/** The labels of one group ([group] null is "Khác"), offered as filter chips. */
data class SearchLabelRow(val groupId: Uuid?, val group: LabelGroup?, val labels: List<Label>)
