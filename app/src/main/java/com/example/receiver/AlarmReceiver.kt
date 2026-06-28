package com.example.receiver

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.TaskReactorApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val itemId = intent.getIntExtra("ITEM_ID", -1)
        val title = intent.getStringExtra("TITLE") ?: "Task Reminder"
        val message = intent.getStringExtra("MESSAGE") ?: "Your productivity scheduled session has begun."

        val channelId = "task_reactor_reminders"
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Goal & Task Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifies scheduled tasks and custom life-manager target goals."
            }
            notificationManager.createNotificationChannel(channel)
        }

        // Action intents for Snooze / Complete
        val completeIntent = Intent(context, ActionReceiver::class.java).apply {
            action = "MARK_COMPLETE"
            putExtra("ITEM_ID", itemId)
        }
        val completePendingIntent = android.app.PendingIntent.getBroadcast(
            context,
            itemId + 100000,
            completeIntent,
            android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .addAction(android.R.drawable.checkbox_on_background, "Mark Done", completePendingIntent)
            .build()

        notificationManager.notify(itemId, notification)
    }
}

class ActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val itemId = intent.getIntExtra("ITEM_ID", -1)
        if (itemId == -1) return

        if (intent.action == "MARK_COMPLETE") {
            val app = context.applicationContext as TaskReactorApplication
            val repository = app.container.taskRepository
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            notificationManager.cancel(itemId)

            CoroutineScope(Dispatchers.IO).launch {
                val item = repository.getItemById(itemId)
                if (item != null) {
                    val completedItem = item.copy(
                        status = "Completed",
                        progressCurrent = item.progressTarget,
                        progressPercent = 100f
                    )
                    repository.update(completedItem)
                }
            }
        }
    }
}
