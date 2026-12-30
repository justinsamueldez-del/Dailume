package com.dailume.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.dailume.app.MainActivity
import com.dailume.app.R
import com.dailume.app.data.DailumeRepository
import com.dailume.app.data.PRESENT
import java.time.LocalDate

class DailumeWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { render(context, manager, it) }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            ACTION_MARK_PRESENT -> {
                val today = LocalDate.now()
                val repository = DailumeRepository(context)
                val previous = repository.record(today)
                repository.save(com.dailume.app.data.DayRecord(today, PRESENT, previous?.note.orEmpty()))
                refresh(context)
            }
            Intent.ACTION_DATE_CHANGED, Intent.ACTION_TIME_CHANGED, Intent.ACTION_TIMEZONE_CHANGED -> refresh(context)
        }
    }

    companion object {
        const val ACTION_MARK_PRESENT = "com.dailume.app.ACTION_MARK_PRESENT"

        fun refresh(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val component = ComponentName(context, DailumeWidget::class.java)
            manager.getAppWidgetIds(component).forEach { render(context, manager, it) }
        }

        private fun render(context: Context, manager: AppWidgetManager, id: Int) {
            val views = RemoteViews(context.packageName, R.layout.dailume_widget)
            val today = DailumeRepository(context).record(LocalDate.now())
            val marked = today?.status == PRESENT
            views.setTextViewText(
                R.id.widget_status,
                if (marked) "You're marked present ✓" else "Not marked today"
            )
            views.setTextViewText(R.id.widget_mark, if (marked) "PRESENT ✓" else "MARK PRESENT")

            val markIntent = Intent(context, DailumeWidget::class.java).apply {
                action = ACTION_MARK_PRESENT
            }
            val markPending = PendingIntent.getBroadcast(
                context,
                401,
                markIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_mark, markPending)

            val openIntent = Intent(context, MainActivity::class.java)
            val openPending = PendingIntent.getActivity(
                context,
                402,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_status, openPending)
            manager.updateAppWidget(id, views)
        }
    }
}
