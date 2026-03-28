package com.smarttodo.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.guolindev.permissionx.PermissionX
import com.smarttodo.app.databinding.ActivityMainBinding
import com.smarttodo.app.ui.adapters.TodoAdapter
import com.smarttodo.app.ui.fragments.AddTodoDialogFragment
import com.smarttodo.app.ui.viewmodels.TodoViewModel
import com.smarttodo.app.utils.PhoneNumberUtils
import com.smarttodo.app.network.GoogleSignInHelper
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var viewModel: TodoViewModel
    private lateinit var adapter: TodoAdapter

    private val googleSignInHelper: GoogleSignInHelper by lazy {
        GoogleSignInHelper(this)
    }

    companion object {
        private val REQUIRED_PERMISSIONS = arrayOf(
            Manifest.permission.CALL_PHONE,
            Manifest.permission.RECORD_AUDIO,
            Manifest.permission.READ_CALENDAR,
            Manifest.permission.WRITE_CALENDAR,
            Manifest.permission.CAMERA,
            Manifest.permission.READ_EXTERNAL_STORAGE,
            Manifest.permission.WRITE_EXTERNAL_STORAGE,
            Manifest.permission.POST_NOTIFICATIONS
        )

        private const val REQUEST_CODE_PERMISSIONS = 1001
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupViewModel()
        setupRecyclerView()
        setupBottomNavigation()
        setupSwipeRefresh()
        setupFab()
        observeViewModel()

        checkPermissions()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
    }

    private fun setupViewModel() {
        viewModel = ViewModelProvider(this)[TodoViewModel::class.java]
    }

    private fun setupRecyclerView() {
        adapter = TodoAdapter(
            onTodoClick = { /* Show details dialog */ },
            onCallClick = { todo ->
                todo.phoneNumber?.let { number ->
                    // Launch phone call intent
                    val intent = Intent(Intent.ACTION_CALL).apply {
                        data = android.net.Uri.parse("tel:$number")
                    }
                    startActivity(intent)
                }
            },
            onRecordCallClick = { todo ->
                todo.phoneNumber?.let { number ->
                    // Start call recording service
                    val intent = Intent(this, com.smarttodo.app.service.CallRecordingService::class.java).apply {
                        putExtra("phone_number", number)
                        putExtra("todo_id", todo.id)
                    }
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                        startForegroundService(intent)
                    } else {
                        startService(intent)
                    }
                    Toast.makeText(this, "Starting call recording...", Toast.LENGTH_SHORT).show()
                }
            },
            onCalendarSyncClick = { todo ->
                syncTodoWithCalendar(todo)
            },
            onDriveSyncClick = { todo ->
                saveTodoToDrive(todo)
            },
            onDeleteClick = { todo ->
                confirmDelete(todo)
            },
            onCompleteClick = { todo ->
                viewModel.toggleTodoComplete(todo)
            }
        )

        binding.recyclerTodos.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = this@MainActivity.adapter
        }
    }

    private fun setupBottomNavigation() {
        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.navigation_todos -> {
                    // Already showing todos
                    true
                }
                R.id.navigation_calendar -> {
                    // TODO: Open calendar view
                    Toast.makeText(this, "Calendar view coming soon", Toast.LENGTH_SHORT).show()
                    true
                }
                R.id.navigation_drive -> {
                    // TODO: Open Drive view
                    Toast.makeText(this, "Drive view coming soon", Toast.LENGTH_SHORT).show()
                    true
                }
                R.id.navigation_settings -> {
                    // TODO: Open settings
                    Toast.makeText(this, "Settings coming soon", Toast.LENGTH_SHORT).show()
                    true
                }
                else -> false
            }
        }
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefresh.setOnRefreshListener {
            // Refresh data
            adapter.notifyDataSetChanged()
            binding.swipeRefresh.isRefreshing = false
        }
    }

    private fun setupFab() {
        binding.fabAddTodo.setOnClickListener {
            val addDialog = AddTodoDialogFragment()
            addDialog.setTargetFragment(null, 0)
            addDialog.show(supportFragmentManager, "AddTodoDialog")
        }
    }

    private fun observeViewModel() {
        viewModel.allTodos.observe(this) { todos ->
            adapter.submitList(todos)
            binding.tvEmptyState.visibility = if (todos.isEmpty()) View.VISIBLE else View.GONE
        }

        viewModel.operationSuccess.observe(this) { message ->
            message?.let {
                Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
                viewModel.operationHandled()
            }
        }

        viewModel.operationError.observe(this) { error ->
            error?.let {
                Toast.makeText(this, it, Toast.LENGTH_LONG).show()
                viewModel.operationHandled()
            }
        }

        // Handle AddTodoDialogFragment result
        supportFragmentManager.setFragmentResultListener(AddTodoDialogFragment.REQUEST_KEY, this) { _, bundle ->
            val todo = bundle.getParcelable<com.smarttodo.app.data.models.Todo>(AddTodoDialogFragment.BUNDLE_TODO)
            val isEdit = bundle.getBoolean(AddTodoDialogFragment.BUNDLE_IS_EDIT, false)

            todo?.let {
                if (isEdit) {
                    viewModel.updateTodo(it)
                } else {
                    viewModel.createTodo(it.title, it.description, it.dueDate, it.priority)

                    // Auto-detect phone numbers
                    val phoneNumbers = PhoneNumberUtils.extractPhoneNumbers(it.title + it.description)
                    if (phoneNumbers.isNotEmpty()) {
                        Toast.makeText(this, "Phone number detected: ${phoneNumbers.first()}", Toast.LENGTH_LONG).show()
                    }

                    // Optionally auto-sync with calendar if date is set
                    it.dueDate?.let { date ->
                        // Could auto-sync here
                    }
                }
            }
        }
    }

    private fun checkPermissions() {
        PermissionX.init(this)
            .permissions(*REQUIRED_PERMISSIONS)
            .explainReasonBeforeRequest { scope, deniedList ->
                val dialog = AlertDialog.Builder(this)
                    .setTitle("Permissions Required")
                    .setMessage("This app needs the following permissions to function properly:\n\n" +
                            "• Call and record calls\n" +
                            "• Access calendar\n" +
                            "• Read/write storage\n" +
                            "• Camera for attachments\n\n" +
                            "Please grant all permissions.")
                    .setPositiveButton("Continue") { _, _ ->
                        scope.forwardPermissionRequests()
                    }
                    .setNegativeButton("Cancel") { _, _ -> }
                    .build()
                dialog.show()
            }
            .onForwardToSettings { scope, deniedList ->
                Toast.makeText(this, "Please grant permissions in settings", Toast.LENGTH_SHORT).show()
                scope.forwardToSettings()
            }
            .request { allGranted, grantedList, deniedList ->
                if (!allGranted) {
                    Toast.makeText(this, "Some permissions denied. Some features may not work.", Toast.LENGTH_LONG).show()
                }
            }
    }

    private fun syncTodoWithCalendar(todo: com.smarttodo.app.data.models.Todo) {
        if (!googleSignInHelper.isSignedIn()) {
            googleSignInHelper.signIn()
            Toast.makeText(this, "Please sign in with Google to sync with Calendar", Toast.LENGTH_SHORT).show()
            return
        }

        todo.dueDate?.let { date ->
            // TODO: Implement actual calendar sync
            Toast.makeText(this, "Calendar sync initiated...", Toast.LENGTH_SHORT).show()

            // For now, just mark as synced
            viewModel.updateTodo(todo.copy(syncedWithCalendar = true, calendarEventId = "cal_${todo.id}"))
        } ?: run {
            Toast.makeText(this, "Set a due date to sync with Calendar", Toast.LENGTH_SHORT).show()
        }
    }

    private fun saveTodoToDrive(todo: com.smarttodo.app.data.models.Todo) {
        if (!googleSignInHelper.isSignedIn()) {
            googleSignInHelper.signIn()
            Toast.makeText(this, "Please sign in with Google to save to Drive", Toast.LENGTH_SHORT).show()
            return
        }

        // TODO: Implement actual Drive save
        Toast.makeText(this, "Saving to Drive...", Toast.LENGTH_SHORT).show()

        // For now, just mark as synced
        viewModel.updateTodo(todo.copy(syncedWithDrive = true, driveFileId = "drive_${todo.id}"))
    }

    private fun confirmDelete(todo: com.smarttodo.app.data.models.Todo) {
        AlertDialog.Builder(this)
            .setTitle("Delete Todo")
            .setMessage("Are you sure you want to delete \"${todo.title}\"?")
            .setPositiveButton("Delete") { _, _ ->
                viewModel.deleteTodo(todo)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        googleSignInHelper.onActivityResult(requestCode, resultCode, data)
    }

    override fun onDestroy() {
        super.onDestroy()
        // Clean up any recording services if needed
    }
}
