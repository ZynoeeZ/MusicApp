package com.example.music

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.music.models.Song

class ManagementAdapter(
    private var songs: MutableList<Song>,
    private val onEdit: (Song) -> Unit,
    private val onDelete: (Song) -> Unit
) : RecyclerView.Adapter<ManagementAdapter.ManagementViewHolder>() {

    class ManagementViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivSongThumb: ImageView = view.findViewById(R.id.ivSongThumb)
        val tvSongTitle: TextView = view.findViewById(R.id.tvSongTitle)
        val tvSongArtist: TextView = view.findViewById(R.id.tvSongArtist)
        val btnEdit: ImageView = view.findViewById(R.id.btnEdit)
        val btnDelete: ImageView = view.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ManagementViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_song_management, parent, false)
        return ManagementViewHolder(view)
    }

    override fun onBindViewHolder(holder: ManagementViewHolder, position: Int) {
        val song = songs[position]
        holder.tvSongTitle.text = song.title
        holder.tvSongArtist.text = song.artist

        val context = holder.itemView.context
        val resId = context.resources.getIdentifier(song.image, "drawable", context.packageName)
        if (resId != 0) {
            holder.ivSongThumb.setImageResource(resId)
        } else {
            holder.ivSongThumb.setImageResource(R.drawable.ic_chiu_cach_minh_noi_thua)
        }

        holder.btnEdit.setOnClickListener { onEdit(song) }
        holder.btnDelete.setOnClickListener { onDelete(song) }
    }

    fun updateList(newList: List<Song>) {
        songs.clear()
        songs.addAll(newList)
        notifyDataSetChanged()
    }

    override fun getItemCount() = songs.size
}
