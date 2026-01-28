package com.mynote.mynote.utils

import android.content.Context
import android.widget.TextView
import io.noties.markwon.Markwon
import io.noties.markwon.SoftBreakAddsNewLinePlugin

object MarkdownHelper {
    
    private var markwon: Markwon? = null
    
    fun getMarkwon(context: Context): Markwon {
        if (markwon == null) {
            markwon = Markwon.builder(context)
                .usePlugin(SoftBreakAddsNewLinePlugin.create())
                .build()
        }
        return markwon!!
    }
    
    fun renderMarkdown(context: Context, textView: TextView, markdown: String) {
        getMarkwon(context).setMarkdown(textView, markdown)
    }
    
    fun parseWikiLinks(content: String): List<String> {
        val wikiLinkPattern = """\[\[([^\]]+)\]\]""".toRegex()
        return wikiLinkPattern.findAll(content)
            .map { it.groupValues[1] }
            .toList()
    }
    
    fun extractTags(content: String): List<String> {
        val tagPattern = """#([a-zA-Z0-9_\u00C0-\u017F]+)""".toRegex()
        return tagPattern.findAll(content)
            .map { it.groupValues[1] }
            .distinct()
            .toList()
    }
}
