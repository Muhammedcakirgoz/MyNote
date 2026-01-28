package com.mynote.mynote

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.EditText
import android.widget.HorizontalScrollView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.floatingactionbutton.FloatingActionButton
import androidx.recyclerview.widget.RecyclerView
import com.mynote.mynote.adapter.NoteAdapter
import com.mynote.mynote.data.Note
import com.mynote.mynote.viewmodel.NoteViewModel

class MainActivity : AppCompatActivity() {
    
    private lateinit var noteViewModel: NoteViewModel
    private lateinit var noteAdapter: NoteAdapter
    private lateinit var recyclerView: RecyclerView
    private lateinit var tvEmptyState: TextView
    private lateinit var fabAddNote: FloatingActionButton
    private lateinit var searchBar: EditText
    private lateinit var chipGroupFilters: ChipGroup
    private lateinit var tagScrollView: HorizontalScrollView
    
    private var currentFilter: String? = null
    private var showFavoritesOnly = false
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        // Toolbar setup
        val toolbar = findViewById<com.google.android.material.appbar.MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        
        initViews()
        setupRecyclerView()
        setupViewModel()
        setupFab()
        setupSearch()
        loadTags()
    }
    
    private fun initViews() {
        recyclerView = findViewById(R.id.recyclerView)
        tvEmptyState = findViewById(R.id.tvEmptyState)
        fabAddNote = findViewById(R.id.fabAddNote)
        searchBar = findViewById(R.id.searchBar)
        chipGroupFilters = findViewById(R.id.chipGroupFilters)
        tagScrollView = findViewById(R.id.tagScrollView)
    }
    
    private fun setupRecyclerView() {
        noteAdapter = NoteAdapter(
            onItemClick = { note ->
                openNoteEditor(note.id)
            },
            onItemLongClick = { note ->
                showNoteOptionsDialog(note)
                true
            },
            onFavoriteClick = { note ->
                noteViewModel.toggleFavorite(note)
            },
            onTagClick = { tag ->
                filterByTag(tag)
            }
        )
        
        recyclerView.apply {
            adapter = noteAdapter
            layoutManager = StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL)
        }
    }
    
    private fun setupViewModel() {
        noteViewModel = ViewModelProvider(this)[NoteViewModel::class.java]
        
        noteViewModel.allNotes.observe(this) { notes ->
            if (currentFilter == null && !showFavoritesOnly && searchBar.text.isEmpty()) {
                noteAdapter.submitList(notes)
                tvEmptyState.visibility = if (notes.isEmpty()) View.VISIBLE else View.GONE
            }
        }
    }
    
    private fun setupFab() {
        fabAddNote.setOnClickListener {
            openNoteEditor()
        }
    }
    
    private fun setupSearch() {
        searchBar.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val query = s.toString()
                if (query.isNotEmpty()) {
                    noteViewModel.searchNotes(query).observe(this@MainActivity) { notes ->
                        noteAdapter.submitList(notes)
                        tvEmptyState.visibility = if (notes.isEmpty()) View.VISIBLE else View.GONE
                    }
                } else {
                    currentFilter = null
                    showFavoritesOnly = false
                    noteViewModel.allNotes.observe(this@MainActivity) { notes ->
                        noteAdapter.submitList(notes)
                        tvEmptyState.visibility = if (notes.isEmpty()) View.VISIBLE else View.GONE
                    }
                }
            }
        })
    }
    
    private fun loadTags() {
        noteViewModel.getAllTags { tags ->
            runOnUiThread {
                chipGroupFilters.removeAllViews()
                
                if (tags.isNotEmpty()) {
                    tagScrollView.visibility = View.VISIBLE
                    
                    // "Tümü" chip'i
                    val allChip = Chip(this).apply {
                        text = "Tümü"
                        isCheckable = true
                        isChecked = currentFilter == null
                        setOnClickListener {
                            currentFilter = null
                            showFavoritesOnly = false
                            noteViewModel.allNotes.observe(this@MainActivity) { notes ->
                                noteAdapter.submitList(notes)
                            }
                            loadTags()
                        }
                    }
                    chipGroupFilters.addView(allChip)
                    
                    // "Favoriler" chip'i
                    val favChip = Chip(this).apply {
                        text = "⭐ Favoriler"
                        isCheckable = true
                        isChecked = showFavoritesOnly
                        setOnClickListener {
                            showFavoritesOnly = true
                            currentFilter = null
                            noteViewModel.favoriteNotes.observe(this@MainActivity) { notes ->
                                noteAdapter.submitList(notes)
                            }
                            loadTags()
                        }
                    }
                    chipGroupFilters.addView(favChip)
                    
                    tags.forEach { tag ->
                        val chip = Chip(this).apply {
                            text = "#$tag"
                            isCheckable = true
                            isChecked = currentFilter == tag
                            setOnClickListener {
                                filterByTag(tag)
                            }
                        }
                        chipGroupFilters.addView(chip)
                    }
                } else {
                    tagScrollView.visibility = View.GONE
                }
            }
        }
    }
    
    private fun filterByTag(tag: String) {
        currentFilter = tag
        showFavoritesOnly = false
        noteViewModel.getNotesByTag(tag).observe(this) { notes ->
            noteAdapter.submitList(notes)
            tvEmptyState.visibility = if (notes.isEmpty()) View.VISIBLE else View.GONE
        }
        loadTags()
    }
    
    override fun onResume() {
        super.onResume()
        loadTags()
    }
    
    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }
    
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_voice_note -> {
                startActivity(Intent(this, VoiceNoteActivity::class.java))
                true
            }
            R.id.action_encrypted_note -> {
                startActivity(Intent(this, EncryptedNoteActivity::class.java))
                true
            }
            R.id.action_settings -> {
                showAboutDialog()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
    
    private fun showAboutDialog() {
        AlertDialog.Builder(this)
            .setTitle("MyNote v1.0")
            .setMessage("""
                Modern Not Alma Uygulaması
                
                ✨ Özellikler:
                • Markdown desteği
                • OCR (Fotoğraftan metin)
                • Sesli not kaydetme
                • Akıllı arama
                • Etiket sistemi
                • Favoriler
                • Renk seçimi
                • Widget desteği
                • Şifreli notlar
                • Wiki-style linkler
                
                Local-First: Tüm veriler cihazınızda!
            """.trimIndent())
            .setPositiveButton("Tamam", null)
            .show()
    }
    
    private fun openNoteEditor(noteId: Int? = null) {
        val intent = Intent(this, NoteEditorActivity::class.java)
        noteId?.let { intent.putExtra("NOTE_ID", it) }
        startActivity(intent)
    }
    
    private fun showNoteOptionsDialog(note: Note) {
        val options = arrayOf("Düzenle", "Sil", if (note.isFavorite) "Favorilerden Çıkar" else "Favorilere Ekle")
        
        AlertDialog.Builder(this)
            .setTitle(note.title.ifEmpty { "Not Seçenekleri" })
            .setItems(options) { _, which ->
                when (which) {
                    0 -> openNoteEditor(note.id)
                    1 -> showDeleteDialog(note)
                    2 -> noteViewModel.toggleFavorite(note)
                }
            }
            .show()
    }
    
    private fun showDeleteDialog(note: Note) {
        AlertDialog.Builder(this)
            .setTitle("Not Sil")
            .setMessage("Bu notu silmek istediğinizden emin misiniz?")
            .setPositiveButton("Sil") { _, _ ->
                noteViewModel.deleteNote(note)
            }
            .setNegativeButton("İptal", null)
            .show()
    }
}