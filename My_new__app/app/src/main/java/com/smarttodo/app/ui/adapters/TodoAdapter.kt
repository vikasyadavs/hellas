package com.smarttodo.app.ui.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.smarttodo.app.R
import com.smarttodo.app.data.models.Todo
import com.smarttodo.app.utils.DateUtils
import com.smarttodo.app.utils.PhoneNumberUtils
import com.smarttodo.app.databinding.ItemTodoBinding
import java.util.Date

class TodoAdapter(
    private val onTodoClick: (Todo) -> Unit,
    private val onCallClick: (Todo) -> Unit,
    private val onRecordCallClick: (Todo) -> Unit,
    private val onCalendarSyncClick: (Todo) -> Unit,
    private val onDriveSyncClick: (Todo) -> Unit,
    private val onDeleteClick: (Todo) -> Unit,
    private val onCompleteClick: (Todo) -> Unit
) : ListAdapter<Todo, TodoAdapter.TodoViewHolder>(TodoDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TodoViewHolder {
        val binding = ItemTodoBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TodoViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TodoViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class TodoViewHolder(
        private val binding: ItemTodoBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(todo: Todo) {
            binding.apply {
                tvTodoTitle.text = todo.title
                tvTodoDescription.text = todo.description.ifBlank { "No description" }
                tvTodoDate.text = todo.dueDate?.let {
                    DateUtils.formatDate(it)
                } ?: "No due date"

                // Priority indicator
                if (todo.priority > 0) {
                    ivPriority.visibility = View.VISIBLE
                    when (todo.priority) {
                        1 -> ivPriority.setImageResource(R.drawable.ic_priority_medium)
                        2 -> ivPriority.setImageResource(R.drawable.ic_priority_high)
                        else -> ivPriority.visibility = View.GONE
                    }
                } else {
                    ivPriority.visibility = View.GONE
                }

                // Phone number indicator
                if (!todo.phoneNumber.isNullOrBlank()) {
                    tvPhoneIndicator.visibility = View.VISIBLE
                    val formattedNumber = PhoneNumberUtils.formatPhoneNumber(todo.phoneNumber)
                    tvPhoneIndicator.text = "📞 $formattedNumber"
                } else {
                    tvPhoneIndicator.visibility = View.GONE
                }

                // Sync status
                if (todo.syncedWithCalendar) {
                    tvSyncStatus.visibility = View.VISIBLE
                    tvSyncStatus.text = "📅"
                    tvSyncStatus.setBackgroundResource(R.drawable.bg_sync_indicator)
                } else if (todo.syncedWithDrive) {
                    tvSyncStatus.visibility = View.VISIBLE
                    tvSyncStatus.text = "☁️"
                    tvSyncStatus.setBackgroundResource(R.drawable.bg_sync_indicator)
                } else {
                    tvSyncStatus.visibility = View.GONE
                }

                // Action buttons
                btnCall.visibility = if (!todo.phoneNumber.isNullOrBlank()) View.VISIBLE else View.GONE
                btnRecordCall.visibility = if (!todo.phoneNumber.isNullOrBlank()) View.VISIBLE else View.GONE

                // Click listeners
                root.setOnClickListener {
                    onTodoClick(todo)
                }

                btnCall.setOnClickListener {
                    onCallClick(todo)
                }

                btnRecordCall.setOnClickListener {
                    onRecordCallClick(todo)
                }

                btnCalendar.setOnClickListener {
                    onCalendarSyncClick(todo)
                }

                btnDrive.setOnClickListener {
                    onDriveSyncClick(todo)
                }

                btnDelete.setOnClickListener {
                    onDeleteClick(todo)
                }

                root.setOnLongClickListener {
                    onCompleteClick(todo)
                    true
                }
            }
        }
    }

    private class TodoDiffCallback : DiffUtil.ItemCallback<Todo>() {
        override fun areItemsTheSame(oldItem: Todo, newItem: Todo): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Todo, newItem: Todo): Boolean {
            return oldItem == newItem
        }
    }
}
