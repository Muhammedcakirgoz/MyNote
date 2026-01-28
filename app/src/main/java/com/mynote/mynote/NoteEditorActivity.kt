package com.mynote.mynote

import android.Manifest
import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.text.Editable
import android.text.TextWatcher
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.mynote.mynote.data.Note
import com.mynote.mynote.utils.ColorHelper
import com.mynote.mynote.utils.MarkdownHelper
import com.mynote.mynote.utils.OCRHelper
import com.mynote.mynote.viewmodel.NoteViewModel
import com.mynote.mynote.widget.NoteWidgetProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class NoteEditorActivity : AppCompatActivity() {
    
    private lateinit var noteViewModel: NoteViewModel
    private lateinit var toolbar: MaterialToolbar
    private lateinit var etTitle: EditText
    private lateinit var etContent: EditText
    private lateinit var etTags: EditText
    private lateinit var fabSave: FloatingActionButton
    private lateinit var btnAddImage: MaterialButton
    private lateinit var btnColorPicker: MaterialButton
    private lateinit var cardNote: MaterialCardView
    private lateinit var tvMarkdownPreview: TextView
    
    private var noteId: Int? = null
    private var currentNote: Note? = null
    private var selectedColor: String = "#FFFFFF"
    private var selectedImageUri: Uri? = null
    private var showPreview = false
    
    private val imagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it
            processImageWithOCR(it)
        }
    }
    
    private val cameraPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            imagePickerLauncher.launch("image/*")
        } else {
            Toast.makeText(this, "Kamera izni gerekli", Toast.LENGTH_SHORT).show()
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_note_editor)
        
        initViews()
        setupToolbar()
        setupViewModel()
        loadNoteIfEditing()
        setupButtons()
        setupMarkdownPreview()
    }
    
    private fun initViews() {
        toolbar = findViewById(R.id.toolbar)
        etTitle = findViewById(R.id.etTitle)
        etContent = findViewById(R.id.etContent)
        etTags = findViewById(R.id.etTags)
        fabSave = findViewById(R.id.fabSave)
        btnAddImage = findViewById(R.id.btnAddImage)
        btnColorPicker = findViewById(R.id.btnColorPicker)
        cardNote = findViewById(R.id.cardNote)
        tvMarkdownPreview = findViewById(R.id.tvMarkdownPreview)
    }
    
    private fun setupToolbar() {
        setSupportActionBar(toolbar)
        toolbar.setNavigationOnClickListener {
            finish()
        }
    }
    
    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        if (noteId != null) {
            menuInflater.inflate(R.menu.note_menu, menu)
        }
        menu.add("Markdown Önizleme")
        return true
    }
    
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_add_to_widget -> {
                currentNote?.let { showWidgetDialog(it) }
                true
            }
            else -> {
                if (item.title == "Markdown Önizleme") {
                    toggleMarkdownPreview()
                    true
                } else {
                    super.onOptionsItemSelected(item)
                }
            }
        }
    }
    
    private fun setupViewModel() {
        noteViewModel = ViewModelProvider(this)[NoteViewModel::class.java]
    }
    
    private fun loadNoteIfEditing() {
        noteId = intent.getIntExtra("NOTE_ID", -1).takeIf { it != -1 }
        
        noteId?.let { id ->
            toolbar.title = "Not Düzenle"
            lifecycleScope.launch {
                val note = withContext(Dispatchers.IO) {
                    noteViewModel.getNoteById(id)
                }
                note?.let {
                    currentNote = it
                    etTitle.setText(it.title)
                    etContent.setText(it.content)
                    etTags.setText(it.tags)
                    selectedColor = it.color
                    cardNote.setCardBackgroundColor(ColorHelper.getColorInt(selectedColor))
                    
                    if (it.hasImage && it.imagePath.isNotEmpty()) {
                        selectedImageUri = Uri.parse(it.imagePath)
                    }
                }
            }
        } ?: run {
            toolbar.title = "Yeni Not"
        }
    }
    
    private fun setupButtons() {
        fabSave.setOnClickListener {
            saveNote()
        }
        
        btnAddImage.setOnClickListener {
            requestImagePicker()
        }
        
        btnColorPicker.setOnClickListener {
            showColorPicker()
        }
    }
    
    private fun setupMarkdownPreview() {
        etContent.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                if (showPreview) {
                    updateMarkdownPreview()
                }
            }
        })
    }
    
    private fun toggleMarkdownPreview() {
        showPreview = !showPreview
        if (showPreview) {
            etContent.visibility = View.GONE
            tvMarkdownPreview.visibility = View.VISIBLE
            updateMarkdownPreview()
        } else {
            etContent.visibility = View.VISIBLE
            tvMarkdownPreview.visibility = View.GONE
        }
    }
    
    private fun updateMarkdownPreview() {
        val content = etContent.text.toString()
        MarkdownHelper.renderMarkdown(this, tvMarkdownPreview, content)
    }
    
    private fun requestImagePicker() {
        when {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED -> {
                imagePickerLauncher.launch("image/*")
            }
            else -> {
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }
    
    private fun processImageWithOCR(imageUri: Uri) {
        lifecycleScope.launch {
            try {
                val extractedText = withContext(Dispatchers.IO) {
                    OCRHelper.extractTextFromImage(this@NoteEditorActivity, imageUri)
                }
                
                if (extractedText.isNotEmpty()) {
                    val currentContent = etContent.text.toString()
                    val newContent = if (currentContent.isEmpty()) {
                        extractedText
                    } else {
                        "$currentContent\n\n$extractedText"
                    }
                    etContent.setText(newContent)
                    Toast.makeText(
                        this@NoteEditorActivity,
                        "Metin çıkarıldı!",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    Toast.makeText(
                        this@NoteEditorActivity,
                        "Metincikar bulunamadı",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@NoteEditorActivity,
                    "OCR hatası: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
    
    private fun showColorPicker() {
        val colors = ColorHelper.NOTE_COLORS
        val colorNames = colors.map { it.second }.toTypedArray()
        
        AlertDialog.Builder(this)
            .setTitle("Renk Seç")
            .setItems(colorNames) { _, which ->
                selectedColor = colors[which].first
                cardNote.setCardBackgroundColor(ColorHelper.getColorInt(selectedColor))
            }
            .show()
    }
    
    private fun saveNote() {
        val title = etTitle.text.toString().trim()
        val content = etContent.text.toString().trim()
        val tags = etTags.text.toString().trim()
        
        if (title.isEmpty() && content.isEmpty()) {
            Toast.makeText(this, "Not boş olamaz!", Toast.LENGTH_SHORT).show()
            return
        }
        
        // Extract wiki-links
        val wikiLinks = MarkdownHelper.parseWikiLinks(content)
        val linkedNoteIds = "" // TODO: Resolve note names to IDs
        
        // Extract hashtags from content
        val hashtagsFromContent = MarkdownHelper.extractTags(content)
        val allTags = (tags.split(",").map { it.trim() } + hashtagsFromContent)
            .filter { it.isNotEmpty() }
            .distinct()
            .joinToString(",")
        
        val note = if (currentNote != null) {
            currentNote!!.copy(
                title = title,
                content = content,
                updatedAt = System.currentTimeMillis(),
                color = selectedColor,
                tags = allTags,
                linkedNoteIds = linkedNoteIds,
                hasImage = selectedImageUri != null,
                imagePath = selectedImageUri?.toString() ?: "",
                ocrText = "" // OCR text is already in content
            )
        } else {
            Note(
                title = title,
                content = content,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis(),
                color = selectedColor,
                tags = allTags,
                linkedNoteIds = linkedNoteIds,
                hasImage = selectedImageUri != null,
                imagePath = selectedImageUri?.toString() ?: ""
            )
        }
        
        if (currentNote != null) {
            noteViewModel.updateNote(note)
            Toast.makeText(this, "Not güncellendi!", Toast.LENGTH_SHORT).show()
        } else {
            noteViewModel.insertNote(note)
            Toast.makeText(this, "Not kaydedildi!", Toast.LENGTH_SHORT).show()
        }
        
        finish()
    }
    
    private fun showWidgetDialog(note: Note) {
        val appWidgetManager = AppWidgetManager.getInstance(this)
        val widgetProvider = ComponentName(this, NoteWidgetProvider::class.java)
        val widgetIds = appWidgetManager.getAppWidgetIds(widgetProvider)
        
        if (widgetIds.isEmpty()) {
            Toast.makeText(
                this,
                "Önce ana ekrana widget ekleyin",
                Toast.LENGTH_LONG
            ).show()
            return
        }
        
        val widgetItems = widgetIds.map { "Widget #$it" }.toTypedArray()
        
        AlertDialog.Builder(this)
            .setTitle("Widget Seç")
            .setItems(widgetItems) { _, which ->
                val selectedWidgetId = widgetIds[which]
                NoteWidgetProvider.saveNoteIdForWidget(this, selectedWidgetId, note.id)
                NoteWidgetProvider.updateAppWidget(this, appWidgetManager, selectedWidgetId)
                Toast.makeText(this, "Widget güncellendi!", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("İptal", null)
            .show()
    }
    
    override fun onBackPressed() {
        finish()
        super.onBackPressed()
    }
}
