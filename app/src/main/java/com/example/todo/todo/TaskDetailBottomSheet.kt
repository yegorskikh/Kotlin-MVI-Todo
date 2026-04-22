package com.example.todo.todo

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.os.bundleOf
import androidx.fragment.app.setFragmentResult
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

/**
 * Модальный BottomSheet для просмотра деталей задачи.
 *
 * Использует Compose для UI — демонстрирует как смешивать Compose и традиционные Fragment'ы.
 * Общение с родительским Fragment'ом — через Fragment Result API
 * (современная альтернатива интерфейсам и callback'ам).
 */
class TaskDetailBottomSheet : BottomSheetDialogFragment() {

    companion object {
        const val TAG = "TaskDetailBottomSheet"
        const val RESULT_KEY = "task_detail_result"
        const val ARG_DONE_TASK = "done_task"
        const val ARG_REMOVE_TASK = "remove_task"
        private const val ARG_TASK = "arg_task"

        fun newInstance(task: String): TaskDetailBottomSheet =
            TaskDetailBottomSheet().apply {
                arguments = bundleOf(ARG_TASK to task)
            }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        val task = arguments?.getString(ARG_TASK).orEmpty()

        return ComposeView(requireContext()).apply {
            setContent {
                TaskDetailContent(
                    task = task,
                    onDone = {
                        setFragmentResult(RESULT_KEY, bundleOf(ARG_DONE_TASK to task))
                        dismiss()
                    },
                    onRemove = {
                        setFragmentResult(RESULT_KEY, bundleOf(ARG_REMOVE_TASK to task))
                        dismiss()
                    },
                )
            }
        }
    }
}

// region Compose UI

@Composable
private fun TaskDetailContent(
    task: String,
    onDone: () -> Unit,
    onRemove: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "Task Details",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = task,
            fontSize = 16.sp,
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onDone,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF44B36A)),
        ) {
            Text(text = "Done", color = Color.White)
        }

        Button(
            onClick = onRemove,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935)),
        ) {
            Text(text = "Remove", color = Color.White)
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

// endregion
