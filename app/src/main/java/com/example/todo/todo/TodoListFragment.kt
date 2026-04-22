package com.example.todo.todo

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.setFragmentResultListener
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.todo.databinding.FragmentTodoListBinding
import com.example.todo.todo.mvi.SideEffect
import com.example.todo.todo.mvi.ViewState
import com.example.todo.todo.mvi.Wish
import kotlinx.coroutines.launch

/**
 * TodoListFragment — UI-слой.
 *
 * Обязанности:
 *   1. Рендерить ViewState (не сырой State!)
 *   2. Переводить действия пользователя в Wish
 *   3. Реагировать на SideEffect'ы
 *
 * Как в production (ExpenseListScreen):
 *   viewModel.getViewState().collectAsState() в render
 *   viewModel.sendWish(...)                   в действия
 *   viewModel.observeSideEffects<T>()         в навигация
 */
class TodoListFragment : Fragment() {

    private var _binding: FragmentTodoListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: TodoListViewModel by viewModels()

    private lateinit var adapter: TodoAdapter

    // region Lifecycle

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentTodoListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupInputListener()
        setupAddButton()
        setupFragmentResultListener()
        observeViewState()
        observeSideEffects()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    // endregion

    // region Setup

    private fun setupRecyclerView() {
        adapter = TodoAdapter(
            onItemClick = { task -> viewModel.sendWish(Wish.OpenTaskDetail(task)) },
            onRemoveClick = { task -> viewModel.sendWish(Wish.RemoveTask(task)) },
        )
        binding.recyclerViewTasks.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerViewTasks.adapter = adapter
    }

    private fun setupInputListener() {
        binding.editTextTask.addTextChangedListener { editable ->
            val newText = editable?.toString().orEmpty()
            // Отправляем Wish только если текст изменил пользователь.
            if (newText != viewModel.getViewState().value.inputText) {
                viewModel.sendWish(Wish.ChangeInput(newText))
            }
        }
    }

    private fun setupAddButton() {
        binding.buttonAdd.setOnClickListener {
            viewModel.sendWish(Wish.AddTask)
        }
    }

    private fun setupFragmentResultListener() {
        setFragmentResultListener(TaskDetailBottomSheet.RESULT_KEY) { _, bundle ->
            val doneTask = bundle.getString(TaskDetailBottomSheet.ARG_DONE_TASK)
            val removedTask = bundle.getString(TaskDetailBottomSheet.ARG_REMOVE_TASK)
            when {
                doneTask != null -> {
                    viewModel.sendWish(Wish.RemoveTask(doneTask))
                    showToast("Successful done")
                }
                removedTask != null -> {
                    viewModel.sendWish(Wish.RemoveTask(removedTask))
                    showToast("Successful remove")
                }
            }
        }
    }

    // endregion

    // region Observe

    private fun observeViewState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                // UI подписывается на ViewState — не на сырой State
                viewModel.getViewState().collect(::render)
            }
        }
    }

    private fun observeSideEffects() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.sideEffects.collect { sideEffect ->
                    when (sideEffect) {
                        is SideEffect.HideKeyboard -> hideKeyboard()
                        is SideEffect.ShowError -> showToast(sideEffect.message)
                        is SideEffect.ShowTaskDetail -> showTaskDetail(sideEffect.task)
                    }
                }
            }
        }
    }

    // endregion

    // region Render

    private fun render(viewState: ViewState) {
        adapter.submitList(viewState.tasks)

        if (binding.editTextTask.text.toString() != viewState.inputText) {
            binding.editTextTask.setText(viewState.inputText)
            binding.editTextTask.setSelection(viewState.inputText.length)
        }

        binding.textViewError.visibility =
            if (viewState.errorMessage != null) View.VISIBLE else View.GONE
        binding.textViewError.text = viewState.errorMessage

        binding.textViewEmpty.visibility =
            if (viewState.tasks.isEmpty()) View.VISIBLE else View.GONE
    }

    // endregion

    // region SideEffect handlers

    private fun showTaskDetail(task: String) {
        TaskDetailBottomSheet
            .newInstance(task)
            .show(parentFragmentManager, TaskDetailBottomSheet.TAG)
    }

    private fun hideKeyboard() {
        val imm = requireContext()
            .getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(binding.root.windowToken, 0)
    }

    private fun showToast(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

    // endregion
}
