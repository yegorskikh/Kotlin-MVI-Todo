package com.example.todo.todo.mvi

/**
 * Reducer — чистая функция: (State, Effect) в новый State.
 *
 * Правила:
 *   1. Никаких side effects (сеть, логи, I/O)
 *   2. Детерминированный: одинаковый вход в всегда одинаковый результат
 *   3. Не мутирует State — создаёт новый через copy()
 *
 * Аналог в SwiftUI/TCA: reducer closure, принимающий &state и action.
 */
object TodoReducer {

    fun reduce(state: State, effect: Effect): State = when (effect) {

        is Effect.InputChanged ->
            state.copy(
                inputText = effect.text,
                showEmptyError = false,
            )

        is Effect.TaskAdded ->
            state.copy(tasks = state.tasks + effect.task)

        is Effect.TaskRemoved ->
            state.copy(tasks = state.tasks - effect.task)

        is Effect.InputCleared ->
            state.copy(inputText = "")

        is Effect.EmptyInputError ->
            state.copy(showEmptyError = true)

        is Effect.TaskDetailRequested ->
            // State не меняется — Effect нужен только чтобы newsPublisher
            // отправил SideEffect.ShowTaskDetail во Fragment.
            state
    }
}
