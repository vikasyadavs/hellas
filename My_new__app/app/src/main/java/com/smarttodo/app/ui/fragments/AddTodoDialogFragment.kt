package com.smarttodo.app.ui.fragments

import android.app.DatePickerDialog
import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.setFragmentResult
import com.google.android.material.button.MaterialButton
import com.google.android.material.button.MaterialButtonToggleGroup
import com.google.android.material.textfield.TextInputEditText
import com.smarttodo.app.R
import com.smarttodo.app.data.models.Todo
import com.smarttodo.app.utils.DateUtils
import java.text.SimpleDateFormat
import java.util.*

class AddTodoDialogFragment : DialogFragment() {

    companion object {
        const val REQUEST_KEY = "AddTodoRequest"
        const val BUNDLE_TODO = "todo"
        const val BUNDLE_IS_EDIT = "is_edit"
    }

    private lateinit var etTitle: TextInputEditText
    private lateinit var etDescription: TextInputEditText
    private lateinit var tvSelectedDate: android.widget.TextView
    private lateinit var btnSetDate: MaterialButton
    private lateinit var btnClearDate: MaterialButton
    private lateinit var btnPriorityGroup: MaterialButtonToggleGroup
    private lateinit var btnSave: MaterialButton
    private lateinit var btnCancel: MaterialButton

    private var selectedDate: Date? = null
    private var selectedPriority: Int = 0
    private var editingTodo: Todo? = null

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        return dialog
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.dialog_add_todo, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initializeViews(view)
        setupClickListeners()

        // Check if we're editing an existing todo
        editingTodo = arguments?.getParcelable(BUNDLE_TODO)
        if (editingTodo != null) {
            populateFields()
        }
    }

    private fun initializeViews(view: View) {
        etTitle = view.findViewById(R.id.et_title)
        etDescription = view.findViewById(R.id.et_description)
        tvSelectedDate = view.findViewById(R.id.tv_selected_date)
        btnSetDate = view.findViewById(R.id.btn_set_date)
        btnClearDate = view.findViewById(R.id.btn_clear_date)
        btnPriorityGroup = view.findViewById(R.id.btn_priority_group)
        btnSave = view.findViewById(R.id.btn_save)
        btnCancel = view.findViewById(R.id.btn_cancel)

        btnPriorityGroup.check(R.id.btn_priority_low)
    }

    private fun setupClickListeners() {
        btnSetDate.setOnClickListener {
            showDatePicker()
        }

        btnClearDate.setOnClickListener {
            selectedDate = null
            tvSelectedDate.text = "No date selected"
            btnClearDate.visibility = View.GONE
        }

        btnPriorityGroup.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                selectedPriority = when (checkedId) {
                    R.id.btn_priority_low -> 0
                    R.id.btn_priority_medium -> 1
                    R.id.btn_priority_high -> 2
                    else -> 0
                }
            }
        }

        btnSave.setOnClickListener {
            saveTodo()
        }

        btnCancel.setOnClickListener {
            dismiss()
        }
    }

    private fun populateFields() {
        editingTodo?.let { todo ->
            etTitle.setText(todo.title)
            etDescription.setText(todo.description)
            todo.dueDate?.let {
                selectedDate = it
                tvSelectedDate.text = DateUtils.formatDate(it)
                btnClearDate.visibility = View.VISIBLE
            }
            selectedPriority = todo.priority
            when (todo.priority) {
                0 -> btnPriorityGroup.check(R.id.btn_priority_low)
                1 -> btnPriorityGroup.check(R.id.btn_priority_medium)
                2 -> btnPriorityGroup.check(R.id.btn_priority_high)
            }
        }
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        selectedDate?.let { calendar.time = it }

        val datePickerDialog = DatePickerDialog(
            requireContext(),
            { _, year, month, dayOfMonth ->
                calendar.set(year, month, dayOfMonth)
                val timePickerDialog = android.app.TimePickerDialog(
                    requireContext(),
                    { _, hourOfDay, minute ->
                        calendar.set(Calendar.HOUR_OF_DAY, hourOfDay)
                        calendar.set(Calendar.MINUTE, minute)
                        calendar.set(Calendar.SECOND, 0)
                        selectedDate = calendar.time
                        tvSelectedDate.text = DateUtils.formatDate(selectedDate!!)
                        btnClearDate.visibility = View.VISIBLE
                    },
                    calendar.get(Calendar.HOUR_OF_DAY),
                    calendar.get(Calendar.MINUTE),
                    false
                )
                timePickerDialog.show()
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
        datePickerDialog.show()
    }

    private fun saveTodo() {
        val title = etTitle.text?.toString()?.trim()
        val description = etDescription.text?.toString()?.trim()

        if (title.isNullOrEmpty()) {
            Toast.makeText(requireContext(), "Please enter a title", Toast.LENGTH_SHORT).show()
            return
        }

        val todo = if (editingTodo != null) {
            Todo(
                id = editingTodo!!.id,
                title = title,
                description = description ?: "",
                dueDate = selectedDate,
                priority = selectedPriority,
                phoneNumber = editingTodo!!.phoneNumber,
                phoneCallRecordingPath = editingTodo!!.phoneCallRecordingPath,
                calendarEventId = editingTodo!!.calendarEventId,
                driveFileId = editingTodo!!.driveFileId,
                isCompleted = editingTodo!!.isCompleted,
                createdAt = editingTodo!!.createdAt,
                updatedAt = Date(),
                syncedWithCalendar = editingTodo!!.syncedWithCalendar,
                syncedWithDrive = editingTodo!!.syncedWithDrive
            )
        } else {
            Todo(
                title = title,
                description = description ?: "",
                dueDate = selectedDate,
                priority = selectedPriority
            )
        }

        val result = Bundle().apply {
            putParcelable(BUNDLE_TODO, todo)
            putBoolean(BUNDLE_IS_EDIT, editingTodo != null)
        }

        setFragmentResult(REQUEST_KEY, result)
        dismiss()
    }
}
