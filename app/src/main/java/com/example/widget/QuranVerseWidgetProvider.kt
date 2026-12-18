package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.QuranVerseWidgetData

class QuranVerseWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val index = loadIndex(context)
        val verse = QuranVerseWidgetData.verses[index % QuranVerseWidgetData.verses.size]
        appWidgetIds.forEach { widgetId ->
            updateSingleWidget(context, appWidgetManager, widgetId, verse)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_NEXT_QURAN_VERSE) {
            val next = QuranVerseWidgetData.nextIndex(loadIndex(context))
            saveIndex(context, next)
            val manager = AppWidgetManager.getInstance(context)
            val component = ComponentName(context, QuranVerseWidgetProvider::class.java)
            val ids = manager.getAppWidgetIds(component)
            val verse = QuranVerseWidgetData.verses[next % QuranVerseWidgetData.verses.size]
            ids.forEach { widgetId ->
                updateSingleWidget(context, manager, widgetId, verse)
            }
        }
    }

    companion object {
        const val ACTION_NEXT_QURAN_VERSE = "com.example.ACTION_NEXT_QURAN_VERSE"
        private const val PREFS_NAME = "quran_verse_widget_prefs"
        private const val KEY_INDEX = "current_verse_index"

        private fun loadIndex(context: Context): Int {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            return prefs.getInt(KEY_INDEX, 0).coerceIn(0, QuranVerseWidgetData.verses.lastIndex)
        }

        private fun saveIndex(context: Context, index: Int) {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putInt(KEY_INDEX, index)
                .apply()
        }

        private fun updateSingleWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            widgetId: Int,
            verse: com.example.data.QuranWidgetVerse
        ) {
            val views = RemoteViews(context.packageName, R.layout.widget_quran_verse)
            views.setTextViewText(R.id.widget_arabic, verse.arabic)
            views.setTextViewText(R.id.widget_translation, "“${verse.translation}”")
            views.setTextViewText(R.id.widget_reference, verse.reference)

            val nextIntent = Intent(context, QuranVerseWidgetProvider::class.java).apply {
                action = ACTION_NEXT_QURAN_VERSE
            }
            val nextPending = PendingIntent.getBroadcast(
                context,
                9101,
                nextIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_next_button, nextPending)

            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val openPending = PendingIntent.getActivity(
                context,
                9102,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, openPending)

            appWidgetManager.updateAppWidget(widgetId, views)
        }
    }
}

object QuranVerseWidgetHelper {
    /**
     * Prompts the Android launcher to pin the Masjidul Umar Qur'an Verse widget on the home screen.
     * Returns true if the system pin request was launched, or false if the launcher doesn't support in-app pinning.
     */
    fun requestPinWidget(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
        val appWidgetManager = AppWidgetManager.getInstance(context)
        if (!appWidgetManager.isRequestPinAppWidgetSupported) return false
        val provider = ComponentName(context, QuranVerseWidgetProvider::class.java)
        return runCatching {
            appWidgetManager.requestPinAppWidget(provider, null, null)
        }.getOrDefault(false)
    }
}
