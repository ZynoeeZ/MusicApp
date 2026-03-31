package com.example.music

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.music.models.Song

class PlaylistAdapter(
    private val songs: List<Song>,
    private val onItemClick: (Song) -> Unit
) : RecyclerView.Adapter<PlaylistAdapter.PlaylistViewHolder>() {

    class PlaylistViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivSongThumb: ImageView = view.findViewById(R.id.ivSongThumb)
        val tvSongTitle: TextView = view.findViewById(R.id.tvSongTitle)
        val tvSongArtist: TextView = view.findViewById(R.id.tvSongArtist)
        val tvSongLabel: TextView = view.findViewById(R.id.tvSongLabel)
        val ivPlayingIcon: ImageView = view.findViewById(R.id.ivPlayingIcon)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PlaylistViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_song_playlist, parent, false)
        return PlaylistViewHolder(view)
    }

    override fun onBindViewHolder(holder: PlaylistViewHolder, position: Int) {
        val song = songs[position]
        holder.tvSongTitle.text = song.title
        holder.tvSongArtist.text = song.artist
        holder.tvSongLabel.text = "WARNER RECORDED MUSIC" // Placeholder label

        val isPlaying = PlayerManager.currentSong?.id == song.id
        holder.ivPlayingIcon.visibility = if (isPlaying) View.VISIBLE else View.GONE
        holder.tvSongTitle.setTextColor(if (isPlaying) 0xFF00E5FF.toInt() else 0xFFFFFFFF.toInt())

        // Load image (placeholder)
        val resId = holder.itemView.context.resources.getIdentifier(song.image, "drawable", holder.itemView.context.packageName)
        if (resId != 0) {
            holder.ivSongThumb.setImageResource(resId)
        } else {
            holder.ivSongThumb.setImageResource(R.drawable.ic_chiu_cach_minh_noi_thua)
        }

        holder.itemView.setOnClickListener { onItemClick(song) }
    }

    override fun getItemCount() = songs.size
}