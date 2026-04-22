package com.example.todo.todo

import com.example.todo.todo.mvi.State
import com.example.todo.todo.mvi.ViewState

/**
 * ViewStateMapper — переводит бизнес-State в UI-готовый ViewState.
 *
 * Зачем нужен?
 *   State хранит бизнес-данные: "showEmptyError = true"
 *   ViewState хранит то что видит UI: "errorMessage = "Task can't be empty""
 *
 * Это разделение позволяет:
 *   - менять тексты/форматирование не трогая MVI логику
 *   - тестировать маппинг отдельно от бизнес-логики
 *
 * Аналог в iOS: computed property на @Observable / ViewModel
 * Аналог в production (feature-expense): ExpenseListViewStateMapper
 */
object TodoViewStateMapper {
    fun map(state: State): ViewState = ViewState(
        tasks = state.tasks,
        inputText = state.inputText,
        errorMessage = if (state.showEmptyError) "Task can't be empty" else null,
    )
}
