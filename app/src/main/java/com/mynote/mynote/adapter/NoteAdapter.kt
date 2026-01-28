package com.mynote.mynote.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.mynote.mynote.R
import com.mynote.mynote.data.Note
import com.mynote.mynote.utils.ColorHelper
import java.text.SimpleDateFormat
import java.util.*

class NoteAdapter(
    private val onItemClick: (Note) -> Unit,
    private val onItemLongClick: (Note) -> Boolean,
    private val onFavoriteClick: ((Note) -> Unit)? = null,
    private val onTagClick: ((String) -> Unit)? = null
) : ListAdapter<Note, NoteAdapter.NoteViewHolder>(NoteDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_note, parent, false)
        return NoteViewHolder(view)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        val note = getItem(position)
        holder.bind(note)
    }

    inner class NoteViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val cardView: MaterialCardView = itemView.findViewById(R.id.cardView)
        private val tvTitle: TextView = itemView.findViewById(R.id.tvTitle)
        private val tvContent: TextView = itemView.findViewById(R.id.tvContent)
        private val tvDate: TextView = itemView.findViewById(R.id.tvDate)
        private val ivFavorite: ImageView = itemView.findViewById(R.id.ivFavorite)
        private val ivHasImage: ImageView = itemView.findViewById(R.id.ivHasImage)
        private val chipGroupTags: ChipGroup = itemView.findViewById(R.id.chipGroupTags)

        fun bind(note: Note) {
            tvTitle.text = note.title.ifEmpty { "Başlıksız Not" }
            tvContent.text = note.content
            tvDate.text = formatDate(note.updatedAt)

            // Renk ayarla
            cardView.setCardBackgroundColor(ColorHelper.getColorInt(note.color))

            // Favori ikonu
            if (note.isFavorite) {
                ivFavorite.visibility = View.VISIBLE
                ivFavorite.setImageResource(android.R.drawable.star_big_on)
            } else {
                ivFavorite.visibility = View.GONE
            }

            // Resim ikonu
            ivHasImage.visibility = if (note.hasImage) View.VISIBLE else View.GONE

            // Etiketler
            chipGroupTags.removeAllViews()
            if (note.tags.isNotEmpty()) {
                val tags = note.tags.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                tags.forEach { tag ->
                    val chip = Chip(itemView.context).apply {
                        text = "#$tag"
                        isClickable = true
                        isCheckable = false
                        setOnClickListener {
                            onTagClick?.invoke(tag)
                        }
                    }
                    chipGroupTags.addView(chip)
                }
            }

            itemView.setOnClickListener { onItemClick(note) }
            itemView.setOnLongClickListener { onItemLongClick(note) }
            
            ivFavorite.setOnClickListener {
                onFavoriteClick?.invoke(note)
            }
        }

        private fun formatDate(timestamp: Long): String {
            val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("tr"))
            return sdf.format(Date(timestamp))
        }
    }

    class NoteDiffCallback : DiffUtil.ItemCallback<Note>() {
        override fun areItemsTheSame(oldItem: Note, newItem: Note): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Note, newItem: Note): Boolean {
            return oldItem == newItem
        }
    }
}
