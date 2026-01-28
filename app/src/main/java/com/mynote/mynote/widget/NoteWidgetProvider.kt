package com.mynote.mynote.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.widget.RemoteViews
import com.mynote.mynote.MainActivity
import com.mynote.mynote.R
import com.mynote.mynote.data.Note
import com.mynote.mynote.data.NoteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class NoteWidgetProvider : AppWidgetProvider() {

    private val job = SupervisorJob()
    private val coroutineScope = CoroutineScope(Dispatchers.IO + job)

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onEnabled(context: Context) {
        // Widget ilk kez eklendiğinde
    }

    override fun onDisabled(context: Context) {
        // Son widget kaldırıldığında
        job.cancel()
    }

    companion object {
        private const val PREFS_NAME = "NoteWidgetPrefs"
        private const val PREF_NOTE_ID = "note_id_"

        fun updateAppWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val views = RemoteViews(context.packageName, R.layout.widget_note)

            // Widget'a tıklandığında ana uygulamayı aç
            val intent = Intent(context, MainActivity::class.java)
            val pendingIntent = PendingIntent.getActivity(
                context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_title, pendingIntent)

            // Widget için kaydedilmiş notu yükle
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val noteId = prefs.getInt(PREF_NOTE_ID + appWidgetId, -1)

            if (noteId != -1) {
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val database = NoteDatabase.getDatabase(context)
                        val note = database.noteDao().getNoteById(noteId)
                        
                        if (note != null) {
                            views.setTextViewText(
                                R.id.widget_title,
                                note.title.ifEmpty { "Başlıksız Not" }
                            )
                            views.setTextViewText(R.id.widget_content, note.content)
                        } else {
                            setDefaultText(views)
                        }
                    } catch (e: Exception) {
                        setDefaultText(views)
                    }
                    
                    appWidgetManager.updateAppWidget(appWidgetId, views)
                }
            } else {
                setDefaultText(views)
                appWidgetManager.updateAppWidget(appWidgetId, views)
            }
        }

        private fun setDefaultText(views: RemoteViews) {
            views.setTextViewText(R.id.widget_title, "Not Seçin")
            views.setTextViewText(
                R.id.widget_content,
                "Uygulamadan bir notu widget olarak ayarlayın"
            )
        }

        fun saveNoteIdForWidget(context: Context, appWidgetId: Int, noteId: Int) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit().putInt(PREF_NOTE_ID + appWidgetId, noteId).apply()
        }

        fun updateWidgetForNote(context: Context, noteId: Int) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val allPrefs = prefs.all
            
            val appWidgetManager = AppWidgetManager.getInstance(context)
            
            allPrefs.entries.forEach { entry ->
                if (entry.key.startsWith(PREF_NOTE_ID) && entry.value == noteId) {
                    val widgetId = entry.key.removePrefix(PREF_NOTE_ID).toIntOrNull()
                    widgetId?.let {
                        updateAppWidget(context, appWidgetManager, it)
                    }
                }
            }
        }
    }
}
