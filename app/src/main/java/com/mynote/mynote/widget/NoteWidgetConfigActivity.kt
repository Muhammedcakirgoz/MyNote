package com.mynote.mynote.widget

import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.mynote.mynote.R
import com.mynote.mynote.adapter.NoteAdapter
import com.mynote.mynote.viewmodel.NoteViewModel

class NoteWidgetConfigActivity : AppCompatActivity() {

    private var appWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
    private lateinit var noteViewModel: NoteViewModel
    private lateinit var noteAdapter: NoteAdapter
    private lateinit var recyclerView: RecyclerView
    private lateinit var tvEmpty: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_widget_config)

        // Sonuç olarak iptal ayarla (kullanıcı bir not seçmezse)
        setResult(RESULT_CANCELED)

        // Widget ID'yi al
        appWidgetId = intent?.extras?.getInt(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        // Geçersiz ID ise çık
        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }

        initViews()
        setupRecyclerView()
        setupViewModel()
    }

    private fun initViews() {
        recyclerView = findViewById(R.id.configRecyclerView)
        tvEmpty = findViewById(R.id.tvConfigEmpty)
    }

    private fun setupRecyclerView() {
        noteAdapter = NoteAdapter(
            onItemClick = { note ->
                // Seçilen notu widget için kaydet
                NoteWidgetProvider.saveNoteIdForWidget(this, appWidgetId, note.id)

                // Widget'ı güncelle
                val appWidgetManager = AppWidgetManager.getInstance(this)
                NoteWidgetProvider.updateAppWidget(this, appWidgetManager, appWidgetId)

                // Sonucu ayarla ve activity'yi kapat
                val resultValue = Intent().apply {
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
                }
                setResult(RESULT_OK, resultValue)
                finish()
            },
            onItemLongClick = { false }
        )

        recyclerView.apply {
            adapter = noteAdapter
            layoutManager = LinearLayoutManager(this@NoteWidgetConfigActivity)
        }
    }

    private fun setupViewModel() {
        noteViewModel = ViewModelProvider(this)[NoteViewModel::class.java]

        noteViewModel.allNotes.observe(this) { notes ->
            noteAdapter.submitList(notes)
            tvEmpty.visibility = if (notes.isEmpty()) View.VISIBLE else View.GONE
        }
    }
}
