package com.mynote.mynote.utils

import android.content.Context
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ClickableSpan
import android.text.style.ForegroundColorSpan
import android.view.View
import androidx.core.content.ContextCompat
import com.mynote.mynote.R

object WikiLinkHelper {
    
    fun createClickableWikiLinks(
        context: Context,
        content: String,
        onLinkClick: (String) -> Unit
    ): SpannableString {
        val spannable = SpannableString(content)
        val wikiLinkPattern = """\[\[([^\]]+)\]\]""".toRegex()
        
        wikiLinkPattern.findAll(content).forEach { matchResult ->
            val linkText = matchResult.groupValues[1]
            val start = matchResult.range.first
            val end = matchResult.range.last + 1
            
            val clickableSpan = object : ClickableSpan() {
                override fun onClick(widget: View) {
                    onLinkClick(linkText)
                }
            }
            
            spannable.setSpan(
                clickableSpan,
                start,
                end,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
            
            spannable.setSpan(
                ForegroundColorSpan(
                    ContextCompat.getColor(context, R.color.primary_blue)
                ),
                start,
                end,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        }
        
        return spannable
    }
    
    fun searchNoteByTitle(title: String, allNotes: List<com.mynote.mynote.data.Note>): com.mynote.mynote.data.Note? {
        return allNotes.find { 
            it.title.equals(title, ignoreCase = true) ||
            it.title.contains(title, ignoreCase = true)
        }
    }
}
