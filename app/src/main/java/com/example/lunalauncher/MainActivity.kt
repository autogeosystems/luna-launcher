package com.example.lunalauncher

import android.app.AlertDialog
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationCompat

class MainActivity : AppCompatActivity() {

    companion object {
        private const val WHATSAPP_PACKAGE = "com.whatsapp"
        private const val PARENT_PIN = "1234" // Change this!
        private const val UNLOCK_DURATION_MINUTES = 15
        private const val NOTIFICATION_ID = 1
        private const val CHANNEL_ID = "kiosk_unlock"
    }

    private var isUnlocked = false
    private val handler = Handler(Looper.getMainLooper())
    private var relockRunnable: Runnable? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Check if we're in unlock mode
        val prefs = getSharedPreferences("kiosk", Context.MODE_PRIVATE)
        isUnlocked = prefs.getBoolean("unlocked", false)

        if (isUnlocked) {
            // Show unlock status and go to normal launcher
            showUnlockStatus()
            launchNormalHome()
            return
        }

        // Normal kiosk mode
        setContentView(R.layout.activity_main)
        hideSystemUI()
        setupButtons()
    }

    private fun setupButtons() {
        findViewById<Button>(R.id.whatsapp_button).setOnClickListener {
            launchWhatsApp()
        }

        findViewById<Button>(R.id.unlock_button).setOnClickListener {
            showUnlockDialog()
        }
    }

    private fun showUnlockDialog() {
        val builder = AlertDialog.Builder(this)
        val input = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD
        }

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 40, 50, 10)
        }

        val timeInfo = TextView(this).apply {
            text = "Unlock for $UNLOCK_DURATION_MINUTES minutes"
            textSize = 12f
            gravity = Gravity.CENTER
        }

        layout.addView(timeInfo)
        layout.addView(input)

        builder.apply {
            setView(layout)
            setTitle("Parent PIN")
            setPositiveButton("Unlock") { _, _ ->
                if (PARENT_PIN == input.text.toString()) {
                    startTemporaryUnlock()
                } else {
                    Toast.makeText(this@MainActivity, "Wrong PIN", Toast.LENGTH_SHORT).show()
                }
            }
            setNegativeButton("Cancel") { dialog, _ ->
                dialog.cancel()
            }
            show()
        }
    }

    private fun startTemporaryUnlock() {
        // Set unlock status
        getSharedPreferences("kiosk", Context.MODE_PRIVATE)
            .edit()
            .putBoolean("unlocked", true)
            .putLong("unlock_time", System.currentTimeMillis())
            .apply()

        // Show persistent notification
        showUnlockNotification()

        // Go to normal launcher
        launchNormalHome()

        // Schedule auto-relock
        scheduleAutoRelock()
    }

    private fun showUnlockNotification() {
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Create notification channel (Android 8+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Kiosk Unlock",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Shows when kiosk mode is temporarily unlocked"
            }
            notificationManager.createNotificationChannel(channel)
        }

        // Create lock-now intent
        val lockIntent = Intent(this, MainActivity::class.java).apply {
            putExtra("action", "relock_now")
        }
        val lockPendingIntent = PendingIntent.getActivity(
            this, 0, lockIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Build notification
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_power_off)
            .setContentTitle("Kiosk Unlocked")
            .setContentText("Tap to lock immediately • Auto-lock in ${UNLOCK_DURATION_MINUTES}min")
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .addAction(
                android.R.drawable.ic_lock_power_off,
                "Lock Now",
                lockPendingIntent
            )
            .build()

        notificationManager.notify(NOTIFICATION_ID, notification)
    }

    private fun scheduleAutoRelock() {
        relockRunnable = Runnable {
            // Clear unlock status
            getSharedPreferences("kiosk", Context.MODE_PRIVATE)
                .edit()
                .putBoolean("unlocked", false)
                .apply()

            // Clear notification
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.cancel(NOTIFICATION_ID)

            // Return to kiosk mode
            val intent = Intent(this@MainActivity, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            startActivity(intent)
        }

        handler.postDelayed(relockRunnable!!, (UNLOCK_DURATION_MINUTES * 60 * 1000).toLong())
    }

    private fun launchNormalHome() {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }

        // Find the default launcher (not our app)
        val defaultLauncher: ResolveInfo? = packageManager.resolveActivity(
            intent,
            PackageManager.MATCH_DEFAULT_ONLY
        )

        defaultLauncher?.let { launcher ->
            if (launcher.activityInfo.packageName != packageName) {
                intent.setClassName(
                    launcher.activityInfo.packageName,
                    launcher.activityInfo.name
                )
                startActivity(intent)
            }
        }

        finish()
    }

    private fun launchWhatsApp() {
        val intent = packageManager.getLaunchIntentForPackage(WHATSAPP_PACKAGE)
        if (intent != null) {
            startActivity(intent)
        } else {
            Toast.makeText(this, "WhatsApp not installed", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showUnlockStatus() {
        Toast.makeText(
            this,
            "Phone unlocked for $UNLOCK_DURATION_MINUTES minutes",
            Toast.LENGTH_LONG
        ).show()
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)

        // Handle immediate relock request
        if ("relock_now" == intent?.getStringExtra("action")) {
            // Cancel auto-relock timer
            relockRunnable?.let { handler.removeCallbacks(it) }

            // Clear unlock status
            getSharedPreferences("kiosk", Context.MODE_PRIVATE)
                .edit()
                .putBoolean("unlocked", false)
                .apply()

            // Clear notification
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.cancel(NOTIFICATION_ID)

            // Restart in kiosk mode
            recreate()
        }
    }

    private fun hideSystemUI() {
        window.decorView.systemUiVisibility = (
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        or View.SYSTEM_UI_FLAG_FULLSCREEN
                )
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        // Disable back button - stay in kiosk mode
        // Don't call super.onBackPressed()
    }

    override fun onResume() {
        super.onResume()
        if (!isUnlocked) {
            hideSystemUI()
        }
    }
}