package com.example.todo.todo.mvi

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf

/**
 * Actor — обрабатывает Wish и возвращает Flow<Effect>.
 *
 * Почему Flow, а не List?
 *   Flow позволяет эмитить эффекты асинхронно и со временем:
 *   например, сначала Effect.Loading, потом Effect.TaskLoaded (после сетевого запроса).
 *   List — только синхронный результат здесь и сейчас.
 *
 * В production (feature-expense): ExpenseListActor.act() тоже возвращает Flow<Effect>.
 *
 * Actor не хранит состояние — читает его из State.
 * Аналог в iOS: side-effect в TCA reduce closure (эффекты как Effect<Action>).
 */
class TodoActor {

    fun act(state: State, wish: Wish): Flow<Effect> = when (wish) {

        is Wish.ChangeInput ->
            flowOf(Effect.InputChanged(wish.text))

        is Wish.AddTask ->
            if (state.inputText.isBlank()) {
                flowOf(Effect.EmptyInputError)
            } else {
                flow {
                    emit(Effect.TaskAdded(state.inputText))
                    emit(Effect.InputCleared)
                }
            }

        is Wish.RemoveTask ->
            flowOf(Effect.TaskRemoved(wish.task))

        is Wish.OpenTaskDetail ->
            flowOf(Effect.TaskDetailRequested(wish.task))
    }
}
