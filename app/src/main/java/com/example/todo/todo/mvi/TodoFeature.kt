package com.example.todo.todo.mvi

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

/**
 * Feature — "движок" MVI-цикла (аналог Store в Redux / TCA).
 *
 * В production это WishFeatureDelegate + FeatureDelegate (core-mvibase).
 * Здесь — упрощённая версия той же логики:
 *
 *   postWish(wish)
 *       ↓
 *   actor.act(state, wish) в Flow<Effect>
 *       ↓ для каждого effect:
 *   reducer.reduce(state, effect) в newState
 *       ↓
 *   newsPublisher(wish, effect, old, new) в List<SideEffect>
 */
class TodoFeature(
    initialState: State,
    private val actor: TodoActor,
    private val scope: CoroutineScope,
) {
    private val _state = MutableStateFlow(initialState)
    val state: StateFlow<State> = _state.asStateFlow()

    // SharedFlow с буфером — одноразовые события (навигация, тосты).
    // Буфер гарантирует что события не теряются, если подписчик не успел.
    private val _sideEffects = MutableSharedFlow<SideEffect>(extraBufferCapacity = 64)
    val sideEffects: Flow<SideEffect> = _sideEffects.asSharedFlow()

    private val wishChannel = Channel<Wish>(Channel.UNLIMITED)

    init {
        scope.launch {
            wishChannel.receiveAsFlow().collect { wish ->
                // actor.act() возвращает Flow<Effect> — собираем все эффекты
                actor.act(_state.value, wish).collect { effect ->
                    val old = _state.value
                    _state.value = TodoReducer.reduce(old, effect)
                    val new = _state.value

                    newsPublisher(wish, effect, old, new).forEach { sideEffect ->
                        _sideEffects.emit(sideEffect)
                    }
                }
            }
        }
    }

    fun postWish(wish: Wish) {
        wishChannel.trySend(wish)
    }

    /**
     * NewsPublisher — переводит Effect в SideEffect для UI.
     *
     * Сигнатура как в production WishFeatureDelegate:
     *   (wish, effect, old, new) — принимает полный контекст события.
     * Это позволяет принимать решения на основе того, что изменилось в State.
     */
    private fun newsPublisher(
        wish: Wish,
        effect: Effect,
        old: State,
        new: State,
    ): List<SideEffect> = when (effect) {
        is Effect.InputCleared -> listOf(SideEffect.HideKeyboard)
        is Effect.EmptyInputError -> listOf(SideEffect.ShowError("Task can't be empty"))
        is Effect.TaskDetailRequested -> listOf(SideEffect.ShowTaskDetail(effect.task))
        else -> emptyList()
    }
}
