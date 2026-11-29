package vn.id.tozydev.tusu.ui.feature.composer.session

import kotlin.uuid.Uuid
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import vn.id.tozydev.tusu.domain.error.Outcome
import vn.id.tozydev.tusu.domain.model.toggledLabels
import vn.id.tozydev.tusu.domain.repository.EntryRepository
import vn.id.tozydev.tusu.domain.repository.LabelRepository
import vn.id.tozydev.tusu.text.matchLabelHashtags
import vn.id.tozydev.tusu.ui.format.toUiText

/** The labels of the entry: picked in the sheet, created there, or attached by a #hashtag. */
internal class ComposerLabels(
    private val session: ComposerSession,
    private val labelRepository: LabelRepository,
    private val entryRepository: EntryRepository,
    private val recordStep: () -> Unit,
) {
    /** Labels a #hashtag has already attached in this session. */
    private val hashtagLabelIds = mutableSetOf<Uuid>()

    /** Keeps the groups and labels the label sheet offers in step with the database. */
    fun observe() {
        session.scope.launch {
            combine(labelRepository.observeGroups(), labelRepository.observeLabels()) {
                    groups,
                    labels ->
                    groups to labels
                }
                .collect { (groups, labels) ->
                    session.update { it.copy(labelGroups = groups, labels = labels) }
                }
        }
    }

    /**
     * Adds or removes a label, following the selection kind of its group. A new entry is written
     * first, because labels need its row; the work is tracked so closing waits for it.
     */
    fun toggle(labelId: Uuid) {
        val target = session.editableTarget() ?: return
        val state = session.uiState.value
        val label = state.labels.firstOrNull { it.id == labelId } ?: return
        recordStep()
        val next = toggledLabels(target.labelIds, label, state.labelGroups, state.labels)
        select(target, next)
    }

    /** Creates a label in [groupId] (null for "Khác") and attaches it to this entry. */
    fun create(name: String, groupId: Uuid?) {
        val target = session.editableTarget() ?: return
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        recordStep()
        session.track {
            when (val outcome = labelRepository.createLabel(trimmed, groupId)) {
                is Outcome.Failure -> session.post(outcome.error.toUiText())
                is Outcome.Success -> {
                    val created = outcome.value
                    session.update { state ->
                        if (state.labels.any { it.id == created.id }) state
                        else state.copy(labels = state.labels + created)
                    }
                    val state = session.uiState.value
                    val next =
                        toggledLabels(target.labelIds, created, state.labelGroups, state.labels)
                    select(target, next)
                }
            }
        }
    }

    /**
     * Attaches the labels that the text mentions as `#name`, in any group. Each label is attached
     * by a hashtag only once per session, so removing its chip is not undone by the next keystroke.
     */
    fun applyHashtags(target: EntryTarget) {
        val state = session.uiState.value
        val live = state.labels.filter { it.deletedAt == null }
        if (live.isEmpty()) return
        val text = session.richTextState.annotatedString.text
        val names = matchLabelHashtags(text, live.map { it.name })
        val fresh = live.filter { it.name in names && it.id !in hashtagLabelIds }
        if (fresh.isEmpty()) return
        var next = target.labelIds
        for (label in fresh) {
            hashtagLabelIds += label.id
            if (label.id !in next) next = toggledLabels(next, label, state.labelGroups, live)
        }
        if (next == target.labelIds) return
        select(target, next)
    }

    /** Writes [labelIds] as the entry's labels; the selection shown is already up to date. */
    fun write(target: EntryTarget, labelIds: Set<Uuid>) {
        session.claimRow(target)
        session.track {
            // A new entry's row may still be waiting in the debounce; labels need it written.
            if (target.original == null && !session.awaitEntryWritten()) return@track
            val outcome = entryRepository.setLabels(target.id, labelIds)
            if (outcome is Outcome.Failure) session.post(outcome.error.toUiText())
        }
    }

    private fun select(target: EntryTarget, labelIds: Set<Uuid>) {
        target.labelIds = labelIds
        session.update { it.copy(selectedLabelIds = labelIds) }
        write(target, labelIds)
    }
}
