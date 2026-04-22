package com.example.todo.todo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todo.todo.mvi.SideEffect
import com.example.todo.todo.mvi.State
import com.example.todo.todo.mvi.TodoActor
import com.example.todo.todo.mvi.TodoFeature
import com.example.todo.todo.mvi.ViewState
import com.example.todo.todo.mvi.Wish
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/**
 * ViewModel — мост между Fragment (UI) и TodoFeature (MVI логика).
 *
 * Как в production (ExpenseListViewModel):
 *   - Feature создаётся внутри ViewModel
 *   - UI получает ViewState (не сырой State) через getViewState()
 *   - ViewStateMapper переводит State в ViewState
 *
 * Аналог в iOS: ObservableObject, держащий Store и @Published viewState
 */
class TodoListViewModel : ViewModel() {

    private val feature = TodoFeature(
        initialState = State(
            tasks = emptyList(),
            inputText = "",
            showEmptyError = false,
        ),
        actor = TodoActor(),
        scope = viewModelScope,
    )

    // UI работает только с ViewState — не видит сырой State
    private val viewState: StateFlow<ViewState> = feature.state
        .map { TodoViewStateMapper.map(it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = TodoViewStateMapper.map(feature.state.value),
        )

    val sideEffects: Flow<SideEffect> = feature.sideEffects

    fun getViewState(): StateFlow<ViewState> = viewState

    fun sendWish(wish: Wish) = feature.postWish(wish)
}
