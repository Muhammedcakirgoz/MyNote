package com.mynote.mynote

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.mynote.mynote.data.Note
import com.mynote.mynote.viewmodel.NoteViewModel
import kotlinx.coroutines.launch
import java.util.*

class VoiceNoteActivity : AppCompatActivity() {
    
    private lateinit var noteViewModel: NoteViewModel
    private lateinit var fabRecord: FloatingActionButton
    private lateinit var tvVoiceText: TextView
    private lateinit var btnSave: Button
    
    private var speechRecognizer: SpeechRecognizer? = null
    private var isRecording = false
    private val recognizedText = StringBuilder()
    
    private val audioPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            startVoiceRecognition()
        } else {
            Toast.makeText(this, "Mikrofon izni gerekli", Toast.LENGTH_SHORT).show()
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_voice_note)
        
        noteViewModel = ViewModelProvider(this)[NoteViewModel::class.java]
        
        // Toolbar setup
        val toolbar = findViewById<com.google.android.material.appbar.MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        toolbar.setNavigationOnClickListener { finish() }
        
        fabRecord = findViewById(R.id.fabVoiceRecord)
        tvVoiceText = findViewById(R.id.tvVoiceText)
        btnSave = findViewById(R.id.btnVoiceSave)
        
        setupSpeechRecognizer()
        
        fabRecord.setOnClickListener {
            if (isRecording) {
                stopVoiceRecognition()
            } else {
                requestVoiceRecognition()
            }
        }
        
        btnSave.setOnClickListener {
            saveVoiceNote()
        }
    }
    
    private fun setupSpeechRecognizer() {
        if (SpeechRecognizer.isRecognitionAvailable(this)) {
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this)
            speechRecognizer?.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    tvVoiceText.text = "Dinleniyor..."
                }
                
                override fun onBeginningOfSpeech() {
                    tvVoiceText.text = "Konuşun..."
                }
                
                override fun onRmsChanged(rmsdB: Float) {}
                
                override fun onBufferReceived(buffer: ByteArray?) {}
                
                override fun onEndOfSpeech() {
                    isRecording = false
                    fabRecord.setImageResource(android.R.drawable.ic_btn_speak_now)
                }
                
                override fun onError(error: Int) {
                    isRecording = false
                    fabRecord.setImageResource(android.R.drawable.ic_btn_speak_now)
                    tvVoiceText.text = "Hata: $error"
                }
                
                override fun onResults(results: Bundle?) {
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    if (!matches.isNullOrEmpty()) {
                        val text = matches[0]
                        recognizedText.append(text).append(" ")
                        tvVoiceText.text = recognizedText.toString()
                    }
                }
                
                override fun onPartialResults(partialResults: Bundle?) {}
                
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
        }
    }
    
    private fun requestVoiceRecognition() {
        when {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED -> {
                startVoiceRecognition()
            }
            else -> {
                audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    }
    
    private fun startVoiceRecognition() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }
        
        isRecording = true
        fabRecord.setImageResource(android.R.drawable.ic_media_pause)
        speechRecognizer?.startListening(intent)
    }
    
    private fun stopVoiceRecognition() {
        isRecording = false
        fabRecord.setImageResource(android.R.drawable.ic_btn_speak_now)
        speechRecognizer?.stopListening()
    }
    
    private fun saveVoiceNote() {
        val content = recognizedText.toString().trim()
        
        if (content.isEmpty()) {
            Toast.makeText(this, "Sesli not boş!", Toast.LENGTH_SHORT).show()
            return
        }
        
        val note = Note(
            title = "Sesli Not - ${System.currentTimeMillis()}",
            content = content,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        
        lifecycleScope.launch {
            noteViewModel.insertNote(note)
            Toast.makeText(this@VoiceNoteActivity, "Sesli not kaydedildi!", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        speechRecognizer?.destroy()
    }
}
