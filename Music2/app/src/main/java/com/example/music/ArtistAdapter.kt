package com.example.music

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.music.models.Artist
import java.util.Locale

class ArtistAdapter(
    private val artists: List<Artist>,
    private val onArtistClick: (Artist) -> Unit
) : RecyclerView.Adapter<ArtistAdapter.ArtistViewHolder>() {

    class ArtistViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imgArtist: ImageView = itemView.findViewById(R.id.imgArtist)
        val txtName: TextView = itemView.findViewById(R.id.txtArtistName)
        val cardArtist: View = itemView.findViewById(R.id.cardArtist)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ArtistViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_artist, parent, false)
        return ArtistViewHolder(view)
    }

    override fun onBindViewHolder(holder: ArtistViewHolder, position: Int) {
        val artist = artists[position]
        holder.txtName.text = artist.name
        
        // --- TỰ ĐỘNG PHÂN TÍCH TÊN ẢNH ARTIST ---
        val context = holder.itemView.context
        val cleanName = artist.name.lowercase(Locale.ROOT)
            .replace(" ", "_")
            .replace("á|à|ả|ã|ạ|ă|ắ|ằ|ẳ|ẵ|ặ|â|ấ|ầ|ẩ|ẫ|ậ".toRegex(), "a")
            .replace("é|è|ẻ|ẽ|ẹ|ê|ế|ề|ể|ễ|ệ".toRegex(), "e")
            .replace("í|ì|ỉ|ĩ|ị".toRegex(), "i")
            .replace("ó|ò|ỏ|õ|ọ|ô|ố|ồ|ổ|ỗ|ộ|ơ|ớ|ờ|ở|ỡ|ợ".toRegex(), "o")
            .replace("ú|ù|ủ|ũ|ụ|ư|ứ|ừ|ử|ữ|ự".toRegex(), "u")
            .replace("ý|ỳ|ỷ|ỹ|ỵ".toRegex(), "y")
            .replace("đ".toRegex(), "d")
            .replace("[^a-z0-9_]".toRegex(), "")

        val resId = context.resources.getIdentifier("artist_$cleanName", "drawable", context.packageName)
        if (resId != 0) {
            holder.imgArtist.setImageResource(resId)
        } else {
            // Nếu không tìm thấy ảnh artist_xxx, dùng ảnh mặc định ic_profile
            holder.imgArtist.setImageResource(R.drawable.ic_profile)
        }

        // Hiệu ứng tương tác
        holder.itemView.setOnClickListener {
            holder.cardArtist.animate()
                .scaleX(0.9f)
                .scaleY(0.9f)
                .setDuration(100)
                .withEndAction {
                    holder.cardArtist.animate().scaleX(1.0f).scaleY(1.0f).setDuration(100).start()
                    onArtistClick(artist)
                }.start()
        }
    }

    override fun getItemCount() = artists.size
}