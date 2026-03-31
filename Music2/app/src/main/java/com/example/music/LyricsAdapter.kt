package com.example.music

import android.graphics.Color
import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class LyricsAdapter(private val onLineClick: (Long) -> Unit) : RecyclerView.Adapter<LyricsAdapter.LyricsViewHolder>() {

    private var lyrics = listOf<LyricLine>()
    private var currentLineIndex = -1

    data class LyricLine(val time: Long, val text: String)

    class LyricsViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val textView: TextView = itemView.findViewById(android.R.id.text1)
    }

    fun setLyrics(list: List<LyricLine>) {
        lyrics = list
        notifyDataSetChanged()
    }

    fun updateHighlight(time: Long): Int {
        val index = lyrics.indexOfLast { it.time <= time }
        if (index != currentLineIndex) {
            val oldIndex = currentLineIndex
            currentLineIndex = index
            if (oldIndex != -1) notifyItemChanged(oldIndex)
            if (currentLineIndex != -1) notifyItemChanged(currentLineIndex)
            return currentLineIndex
        }
        return -1
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LyricsViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(android.R.layout.simple_list_item_1, parent, false)
        return LyricsViewHolder(view)
    }

    override fun onBindViewHolder(holder: LyricsViewHolder, position: Int) {
        val line = lyrics[position]
        holder.textView.text = line.text
        holder.textView.textAlignment = View.TEXT_ALIGNMENT_CENTER
        
        if (position == currentLineIndex) {
            // Hiệu ứng chữ đen đậm, có phát sáng nhẹ (Luminous effect for dark text)
            holder.textView.setTextColor(Color.BLACK)
            holder.textView.textSize = 22f
            holder.textView.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            // Đổ bóng màu xanh nhạt để tạo hiệu ứng "sáng" trên nền sáng
            holder.textView.setShadowLayer(12f, 0f, 0f, Color.parseColor("#804E73DF"))
            holder.textView.alpha = 1.0f
            
            // Hiệu ứng zoom nhẹ
            holder.textView.animate().scaleX(1.1f).scaleY(1.1f).setDuration(300).start()
        } else {
            holder.textView.setTextColor(Color.parseColor("#636E72")) // Màu xám đậm
            holder.textView.textSize = 17f
            holder.textView.typeface = Typeface.DEFAULT
            holder.textView.setShadowLayer(0f, 0f, 0f, Color.TRANSPARENT)
            holder.textView.alpha = 0.4f
            
            holder.textView.animate().scaleX(1.0f).scaleY(1.0f).setDuration(300).start()
        }

        holder.itemView.setOnClickListener {
            onLineClick(line.time)
        }
    }

    override fun getItemCount() = lyrics.size
}