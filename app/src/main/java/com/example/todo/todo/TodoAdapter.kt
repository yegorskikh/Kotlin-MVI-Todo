package com.example.todo.todo

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.todo.databinding.ItemTodoBinding

/**
 * ListAdapter — умный адаптер для RecyclerView.
 *
 * Автоматически вычисляет diff между старым и новым списком (DiffUtil)
 * и анимирует только изменившиеся элементы — эффективнее notifyDataSetChanged.
 *
 * @param onItemClick   — тап на задачу (открывает детали)
 * @param onRemoveClick — тап на ✕ (удаляет задачу)
 */
class TodoAdapter(
    private val onItemClick: (task: String) -> Unit,
    private val onRemoveClick: (task: String) -> Unit,
) : ListAdapter<String, TodoAdapter.ViewHolder>(DiffCallback) {

    // region ViewHolder

    inner class ViewHolder(
        private val binding: ItemTodoBinding,
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(task: String) {
            binding.textViewTask.text = task
            binding.root.setOnClickListener { onItemClick(task) }
            binding.textViewRemove.setOnClickListener { onRemoveClick(task) }
        }
    }

    // endregion

    // region RecyclerView.Adapter

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemTodoBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false,
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    // endregion

    // region DiffCallback

    companion object {
        private val DiffCallback = object : DiffUtil.ItemCallback<String>() {
            override fun areItemsTheSame(oldItem: String, newItem: String) = oldItem == newItem
            override fun areContentsTheSame(oldItem: String, newItem: String) = oldItem == newItem
        }
    }

    // endregion
}
