package com.example.music

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.music.models.Song

class SearchAdapter(
    private var songs: List<Song>,
    private val onItemClick: (Song) -> Unit
) : RecyclerView.Adapter<SearchAdapter.SearchViewHolder>() {

    class SearchViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvRank: TextView = view.findViewById(R.id.tvRank)
        val tvSongTitle: TextView = view.findViewById(R.id.tvSongTitle)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SearchViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_song_rank, parent, false)
        return SearchViewHolder(view)
    }

    override fun onBindViewHolder(holder: SearchViewHolder, position: Int) {
        val song = songs[position]
        val rank = position + 1
        
        holder.tvRank.text = rank.toString()
        holder.tvSongTitle.text = song.title

        // Đổi màu số hạng 1, 2, 3 thành màu vàng (Gold) như bản Compose
        if (rank <= 3) {
            holder.tvRank.setTextColor(Color.parseColor("#FFD700"))
        } else {
            holder.tvRank.setTextColor(Color.parseColor("#B3B3B3"))
        }

        holder.itemView.setOnClickListener { onItemClick(song) }
    }

    override fun getItemCount() = songs.size

    fun updateList(newList: List<Song>) {
        songs = newList
        notifyDataSetChanged()
    }
}