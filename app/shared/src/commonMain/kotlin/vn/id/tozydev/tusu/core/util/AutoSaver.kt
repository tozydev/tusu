package vn.id.tozydev.tusu.core.util

import com.github.michaelbull.result.Result
import com.github.michaelbull.result.fold
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Where the latest submitted value stands. */
sealed interface SaveState<out E> {
    /** Nothing has been submitted since the saver was created. */
    data object Idle : SaveState<Nothing>

    /** A value waits for the debounce or a flush. */
    data object Pending : SaveState<Nothing>

    /** The save function is running. */
    data object Saving : SaveState<Nothing>

    /** The latest submitted value is stored. */
    data object Saved : SaveState<Nothing>

    /** The latest save failed; the value is kept so it can be retried. */
    data class Failed<out E>(val error: E) : SaveState<E>
}

/**
 * Debounces submitted values and saves them one at a time. Values that keep arriving without a
 * pause are still saved every [maxWait].
 *
 * A single worker coroutine owns all bookkeeping and processes commands in order. Saves run inside
 * that worker, so they cannot overlap, and no lock is needed. Public calls only enqueue commands,
 * which makes them safe to call from any thread.
 */
class AutoSaver<T, E>(
    private val scope: CoroutineScope,
    private val debounce: Duration = 500.milliseconds,
    private val maxWait: Duration = 5.seconds,
    private val save: suspend (T) -> Result<Unit, E>,
) {
    private val _state = MutableStateFlow<SaveState<E>>(SaveState.Idle)
    val state: StateFlow<SaveState<E>> = _state.asStateFlow()

    private val commands = Channel<Command<T>>(Channel.UNLIMITED)

    // Submissions the worker has not taken yet, so a finished save never claims to be the latest.
    private val queuedSubmits = MutableStateFlow(0)

    // Only the worker reads or writes the fields below.
    private var latest: Latest<T>? = null
    private var pending = false
    private var debounceTimer: Job? = null
    private var maxWaitTimer: Job? = null
    private var timerGeneration = 0
    private var maxWaitGeneration = 0

    init {
        scope.launch { runWorker() }
    }

    /** Remembers [value] as the latest one and restarts the debounce timer. */
    fun submit(value: T) {
        queuedSubmits.update { it + 1 }
        // Fails only after the saver has stopped, when there is nothing left to save.
        commands.trySend(Command.Submit(value))
    }

    /** Saves the pending value now instead of waiting for to debounce. */
    fun flush() {
        commands.trySend(Command.Flush)
    }

    /** Saves the kept value again after a failed save. */
    fun retry() {
        commands.trySend(Command.Retry)
    }

    /**
     * Suspends until no value is pending and no save is running; pending values are saved first.
     */
    suspend fun awaitIdle() {
        val done = CompletableDeferred<Unit>()
        if (commands.trySend(Command.Await(done)).isFailure) return
        done.await()
    }

    private suspend fun runWorker() {
        try {
            while (true) handle(commands.receive())
        } finally {
            // Release callers still waiting in awaitIdle, since no worker will answer them now.
            commands.close()
            while (true) {
                val command = commands.tryReceive().getOrNull() ?: break
                if (command is Command.Await) command.done.complete(Unit)
            }
            cancelTimers()
        }
    }

    private suspend fun handle(command: Command<T>) {
        when (command) {
            is Command.Submit -> {
                queuedSubmits.update { it - 1 }
                accept(command.value)
            }
            is Command.TimerFired -> {
                if (pending && command.generation == timerGeneration) saveLatest()
            }
            is Command.MaxWaitElapsed -> {
                if (pending && command.generation == maxWaitGeneration) saveLatest()
            }
            Command.Flush -> if (pending) saveLatest()
            Command.Retry -> if (_state.value is SaveState.Failed) saveLatest()
            is Command.Await -> {
                if (pending) saveLatest()
                command.done.complete(Unit)
            }
        }
    }

    private fun accept(value: T) {
        latest = Latest(value)
        if (!pending) startMaxWaitTimer()
        pending = true
        startDebounceTimer()
        _state.value = SaveState.Pending
    }

    private suspend fun saveLatest() {
        val value = latest ?: return
        pending = false
        cancelTimers()
        _state.value = SaveState.Saving
        val result =
            try {
                save(value.value)
            } catch (e: CancellationException) {
                // Cancellation is not a failed save: the value is still unsaved, and the saver
                // stops.
                pending = true
                _state.value = SaveState.Pending
                throw e
            }
        _state.value =
            if (queuedSubmits.value > 0) {
                SaveState.Pending
            } else {
                result.fold(
                    success = { SaveState.Saved },
                    failure = { SaveState.Failed(it) },
                )
            }
    }

    private fun startDebounceTimer() {
        debounceTimer?.cancel()
        val generation = ++timerGeneration
        debounceTimer = scope.launch {
            delay(debounce)
            commands.trySend(Command.TimerFired(generation))
        }
    }

    private fun startMaxWaitTimer() {
        maxWaitTimer?.cancel()
        val generation = ++maxWaitGeneration
        maxWaitTimer = scope.launch {
            delay(maxWait)
            commands.trySend(Command.MaxWaitElapsed(generation))
        }
    }

    // Bumping the generations makes a timer that already queued its event harmless.
    private fun cancelTimers() {
        debounceTimer?.cancel()
        maxWaitTimer?.cancel()
        timerGeneration++
        maxWaitGeneration++
    }

    private class Latest<V>(val value: V)

    private sealed interface Command<out V> {
        data class Submit<V>(val value: V) : Command<V>

        data object Flush : Command<Nothing>

        data object Retry : Command<Nothing>

        class Await(val done: CompletableDeferred<Unit>) : Command<Nothing>

        data class TimerFired(val generation: Int) : Command<Nothing>

        data class MaxWaitElapsed(val generation: Int) : Command<Nothing>
    }
}
