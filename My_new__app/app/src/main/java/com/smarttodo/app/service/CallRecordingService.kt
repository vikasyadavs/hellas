package com.smarttodo.app.service

import android.app.Service
import android.content.Intent
import android.media.MediaRecorder
import android.os.Build
import android.os.Environment
import android.os.IBinder
import android.telephony.PhoneStateListener
import android.telephony.TelephonyManager
import android.util.Log
import androidx.core.app.NotificationCompat
import com.smarttodo.app.R
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.*

class CallRecordingService : Service() {

    companion object {
        private const val TAG = "CallRecordingService"
        const val NOTIFICATION_ID = 1001
        const val CHANNEL_ID = "call_recording_channel"
    }

    private var mediaRecorder: MediaRecorder? = null
    private var recordingFile: File? = null
    private var currentPhoneNumber: String? = null
    private var todoId: Long = 0
    private var isRecording = false

    private lateinit var telephonyManager: TelephonyManager
    private lateinit var phoneStateListener: PhoneStateListener

    private val sdf = SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.US)

    override fun onCreate() {
        super.onCreate()
        CallNotificationHelper.createNotificationChannel(this)
        telephonyManager = getSystemService(TELEPHONY_SERVICE) as TelephonyManager
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        intent?.let {
            currentPhoneNumber = it.getStringExtra("phone_number")
            todoId = it.getLongExtra("todo_id", 0)
        }

        startForeground(NOTIFICATION_ID, createNotification())

        setupPhoneStateListener()

        return START_STICKY
    }

    private fun createNotification(): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Call Recording")
            .setContentText("Recording call with ${currentPhoneNumber ?: "Unknown"}")
            .setSmallIcon(R.drawable.ic_mic)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)
            .build()
    }

    private fun setupPhoneStateListener() {
        phoneStateListener = object : PhoneStateListener() {
            override fun onCallStateChanged(state: Int, phoneNumber: String?) {
                when (state) {
                    TelephonyManager.CALL_STATE_OFFHOOK -> {
                        Log.d(TAG, "Call started, starting recording")
                        startRecording()
                    }
                    TelephonyManager.CALL_STATE_IDLE -> {
                        Log.d(TAG, "Call ended, stopping recording")
                        stopRecording()
                    }
                    TelephonyManager.CALL_STATE_RINGING -> {
                        Log.d(TAG, "Phone ringing")
                    }
                }
            }
        }

        telephonyManager.listen(phoneStateListener, PhoneStateListener.LISTEN_CALL_STATE)
    }

    private fun startRecording() {
        if (isRecording) return

        try {
            val dir = getExternalFilesDir(Environment.DIRECTORY_MUSIC)
            val timestamp = sdf.format(Date())
            val filename = "call_${currentPhoneNumber ?: "unknown"}_$timestamp.m4a"
            recordingFile = File(dir, filename)

            mediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(applicationContext)
            } else {
                MediaRecorder()
            }

            mediaRecorder?.apply {
                setAudioSource(MediaRecorder.AudioSource.VOICE_COMMUNICATION)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioEncodingBitRate(128000)
                setAudioSamplingRate(44100)
                setOutputFile(recordingFile?.absolutePath)

                try {
                    prepare()
                    start()
                    isRecording = true
                    Log.i(TAG, "Call recording started: ${recordingFile?.absolutePath}")
                } catch (e: IOException) {
                    Log.e(TAG, "Failed to start recording", e)
                } catch (e: IllegalStateException) {
                    Log.e(TAG, "Illegal state for recording", e)
                }
            }

        } catch (e: Exception) {
            Log.e(TAG, "Error setting up recording", e)
        }
    }

    private fun stopRecording() {
        if (!isRecording) return

        try {
            mediaRecorder?.apply {
                try {
                    stop()
                } catch (e: RuntimeException) {
                    Log.e(TAG, "Failed to stop recorder", e)
                }
                release()
            }
            mediaRecorder = null
            isRecording = false

            Log.i(TAG, "Call recording stopped: ${recordingFile?.absolutePath}")

            // Save recording path to todo in database
            recordingFile?.absolutePath?.let { path ->
                saveRecordingPathToTodo(todoId, path)
            }

        } catch (e: Exception) {
            Log.e(TAG, "Error stopping recording", e)
        }
    }

    private fun saveRecordingPathToTodo(todoId: Long, path: String) {
        try {
            val prefs = getSharedPreferences("todo_recordings", MODE_PRIVATE)
            prefs.edit()
                .putString("todo_$todoId", path)
                .apply()

            // TODO: Update database with recording path
        } catch (e: Exception) {
            Log.e(TAG, "Failed to save recording path", e)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        telephonyManager.listen(phoneStateListener, PhoneStateListener.LISTEN_NONE)
        stopRecording()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
