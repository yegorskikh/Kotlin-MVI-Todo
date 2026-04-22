package com.example.todo.todo.mvi

/**
 * Все типы данных MVI-цикла для экрана Todo.
 *
 * Цикл:
 *   Wish - Actor - Effect - Reducer - State - ViewStateMapper - ViewState в UI
 *                                           /
 *                                      SideEffect (навигация, тост)
 */

// WISH — намерение пользователя (аналог Action в Redux / TCA)

sealed class Wish {
    data class ChangeInput(val text: String) : Wish()
    data object AddTask : Wish()
    data class RemoveTask(val task: String) : Wish()
    data class OpenTaskDetail(val task: String) : Wish()
}

// EFFECT — результат работы Actor'а, то что реально меняет State

sealed class Effect {
    data class InputChanged(val text: String) : Effect()
    data class TaskAdded(val task: String) : Effect()
    data class TaskRemoved(val task: String) : Effect()
    data object InputCleared : Effect()
    data object EmptyInputError : Effect()
    data class TaskDetailRequested(val task: String) : Effect()
}

// STATE — внутреннее состояние MVI-цикла (бизнес-данные, не UI)
// UI никогда не работает напрямую с State — только через ViewState.

data class State(
    val tasks: List<String>,
    val inputText: String,
    val showEmptyError: Boolean,
)

// VIEW STATE — UI-представление State.
// Маппер переводит State в ViewState. Разделение нужно потому что:
//   State — бизнес-логика ("есть ли ошибка?")
//   ViewState — что показать пользователю ("текст ошибки или null?")

data class ViewState(
    val tasks: List<String>,
    val inputText: String,
    val errorMessage: String?,
)

// SIDE EFFECT — одноразовые события, не меняют State
// Аналог: навигация, показ текста, скрытие клавиатуры.

sealed class SideEffect {
    data object HideKeyboard : SideEffect()
    data class ShowError(val message: String) : SideEffect()
    data class ShowTaskDetail(val task: String) : SideEffect()
}
