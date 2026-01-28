package com.mynote.mynote

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.appbar.MaterialToolbar
import com.mynote.mynote.data.Note
import com.mynote.mynote.utils.EncryptionHelper
import com.mynote.mynote.viewmodel.NoteViewModel

class EncryptedNoteActivity : AppCompatActivity() {
    
    private lateinit var noteViewModel: NoteViewModel
    private lateinit var toolbar: MaterialToolbar
    private lateinit var etTitle: EditText
    private lateinit var etContent: EditText
    private lateinit var btnSetPassword: Button
    private lateinit var btnSave: Button
    
    private var encryptionPassword: String? = null
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_encrypted_note)
        
        noteViewModel = ViewModelProvider(this)[NoteViewModel::class.java]
        
        toolbar = findViewById(R.id.toolbar)
        etTitle = findViewById(R.id.etEncryptedTitle)
        etContent = findViewById(R.id.etEncryptedContent)
        btnSetPassword = findViewById(R.id.btnSetPassword)
        btnSave = findViewById(R.id.btnSaveEncrypted)
        
        setSupportActionBar(toolbar)
        toolbar.setNavigationOnClickListener { finish() }
        
        btnSetPassword.setOnClickListener {
            showPasswordDialog()
        }
        
        btnSave.setOnClickListener {
            saveEncryptedNote()
        }
    }
    
    private fun showPasswordDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_password, null)
        val etPassword = dialogView.findViewById<EditText>(R.id.etPassword)
        val etConfirmPassword = dialogView.findViewById<EditText>(R.id.etConfirmPassword)
        
        AlertDialog.Builder(this)
            .setTitle("Şifre Belirle")
            .setView(dialogView)
            .setPositiveButton("Tamam") { _, _ ->
                val password = etPassword.text.toString()
                val confirm = etConfirmPassword.text.toString()
                
                if (password != confirm) {
                    Toast.makeText(this, "Şifreler eşleşmiyor!", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                
                if (!EncryptionHelper.isStrongPassword(password)) {
                    Toast.makeText(this, "Şifre en az 6 karakter olmalı!", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                
                encryptionPassword = password
                btnSetPassword.text = "✓ Şifre Ayarlandı"
                Toast.makeText(this, "Şifre belirlendi", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("İptal", null)
            .show()
    }
    
    private fun saveEncryptedNote() {
        val password = encryptionPassword
        if (password == null) {
            Toast.makeText(this, "Önce şifre belirleyin!", Toast.LENGTH_SHORT).show()
            return
        }
        
        val title = etTitle.text.toString().trim()
        val content = etContent.text.toString().trim()
        
        if (title.isEmpty() && content.isEmpty()) {
            Toast.makeText(this, "Not boş olamaz!", Toast.LENGTH_SHORT).show()
            return
        }
        
        // Encrypt content
        val encryptedTitle = if (title.isNotEmpty()) {
            EncryptionHelper.encrypt(title, password)
        } else {
            "🔒 Şifreli Not"
        }
        
        val encryptedContent = EncryptionHelper.encrypt(content, password)
        
        val note = Note(
            title = encryptedTitle,
            content = encryptedContent,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis(),
            isEncrypted = true
        )
        
        noteViewModel.insertNote(note)
        Toast.makeText(this, "Şifreli not kaydedildi!", Toast.LENGTH_SHORT).show()
        finish()
    }
}
