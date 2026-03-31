package com.example.music

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.app.AlertDialog
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Handler
import android.os.Looper
import android.view.GestureDetector
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateInterpolator
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.PopupMenu
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.music.db.DBHelper
import com.example.music.models.Song
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.util.Random

class SongAdapter(private var fullList: List<Song>) : RecyclerView.Adapter<SongAdapter.SongViewHolder>() {

    private var displayList: MutableList<Song> = fullList.toMutableList()
    private val handler = Handler(Looper.getMainLooper())
    private val random = Random()

    class SongViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val txtTitle: TextView = itemView.findViewById(R.id.txtTitle)
        val txtArtist: TextView = itemView.findViewById(R.id.txtArtist)
        val tvTopBarTitle: TextView = itemView.findViewById(R.id.tvTopBarTitle)

        val ivHeartScroll: ImageView = itemView.findViewById(R.id.iv_heart_scroll)
        val containerHeart: FrameLayout = itemView.findViewById(R.id.container_heart)
        val ivPlayPause: FloatingActionButton = itemView.findViewById(R.id.iv_play_pause_scroll)

        val ivComment: ImageView = itemView.findViewById(R.id.iv_comment_scroll)
        val ivShare: ImageView = itemView.findViewById(R.id.iv_share_scroll)
        val ivDownload: ImageView = itemView.findViewById(R.id.iv_download_scroll)
        val ivPlaylist: ImageView = itemView.findViewById(R.id.iv_playlist_scroll)
        val ivSearchScroll: ImageView = itemView.findViewById(R.id.iv_search_scroll)
        val ivMoreOptions: ImageView = itemView.findViewById(R.id.iv_more_options)

        val seekBar: SeekBar = itemView.findViewById(R.id.seekBar)
        val tvCurrentTime: TextView = itemView.findViewById(R.id.tv_current_time)
        val tvTotalTime: TextView = itemView.findViewById(R.id.tv_total_time)

        val ivLikeAnimation: ImageView = itemView.findViewById(R.id.iv_like_animation)
        val ivLikeAnimationBorder: ImageView = itemView.findViewById(R.id.iv_like_animation_border)
        val backgroundImage: ImageView = itemView.findViewById(R.id.background_image)
        val backgroundImageBlur: ImageView = itemView.findViewById(R.id.background_image_blur)

        var updateRunnable: Runnable? = null
    }

    fun updateData(newList: List<Song>) {
        fullList = newList
        displayList = newList.toMutableList()
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SongViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_song_scroll, parent, false)
        return SongViewHolder(view)
    }

    override fun onBindViewHolder(holder: SongViewHolder, position: Int) {
        val song = displayList[position]
        val context = holder.itemView.context
        val db = DBHelper(context)

        holder.txtTitle.text = song.title
        holder.txtArtist.text = song.artist

        // Cập nhật Top Bar linh hoạt theo từng bài hát
        holder.tvTopBarTitle.text = "Gợi ý cho bạn: ${song.title}"

        // Load ảnh bìa riêng biệt cho từng bài hát
        val resId = context.resources.getIdentifier(song.image, "drawable", context.packageName)
        if (resId != 0) {
            holder.backgroundImage.setImageResource(resId)
            holder.backgroundImageBlur.setImageResource(resId)
        } else {
            holder.backgroundImage.setImageResource(R.drawable.ic_chiu_cach_minh_noi_thua)
            holder.backgroundImageBlur.setImageResource(R.drawable.ic_chiu_cach_minh_noi_thua)
        }

        holder.ivSearchScroll.setOnClickListener {
            val intent = Intent(context, SearchActivity::class.java)
            context.startActivity(intent)
        }

        holder.ivMoreOptions.setOnClickListener {
            showPopupMenu(it, song, db, position)
        }

        updateHeartUI(holder.ivHeartScroll, song.isFavorite == 1)
        holder.ivHeartScroll.setOnClickListener {
            val wasFavorite = song.isFavorite == 1
            toggleFavorite(db, song, holder.ivHeartScroll)
            if (!wasFavorite && song.isFavorite == 1) {
                createConfettiEffect(holder.containerHeart)
            }
        }

        val gestureDetector = GestureDetector(context, object : GestureDetector.SimpleOnGestureListener() {
            override fun onDoubleTap(e: MotionEvent): Boolean {
                if (song.isFavorite == 0) {
                    toggleFavorite(db, song, holder.ivHeartScroll)
                    createConfettiEffect(holder.containerHeart)
                }
                showLikeAnimation(holder.ivLikeAnimation, holder.ivLikeAnimationBorder)
                return true
            }
        })

        holder.backgroundImage.setOnTouchListener { v, event ->
            gestureDetector.onTouchEvent(event)
            if (event.action == MotionEvent.ACTION_UP) {
                v.performClick()
            }
            true
        }

        updatePlayPauseUI(holder, song)
        holder.ivPlayPause.setOnClickListener {
            if (PlayerManager.currentSong?.id == song.id && PlayerManager.isPlaying) {
                PlayerManager.pause()
            } else {
                PlayerManager.playSong(context, song)
            }
            updatePlayPauseUI(holder, song)
        }

        startUpdatingSeekBar(holder, song)
        holder.seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser && PlayerManager.currentSong?.id == song.id) {
                    PlayerManager.mediaPlayer?.seekTo(progress)
                    holder.tvCurrentTime.text = formatTime(progress)
                }
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
    }

    private fun showPopupMenu(view: View, song: Song, db: DBHelper, position: Int) {
        val popup = PopupMenu(view.context, view)
        popup.menu.add("Sửa bài hát")
        popup.menu.add("Xóa bài hát")
        
        popup.setOnMenuItemClickListener { item ->
            when (item.title) {
                "Sửa bài hát" -> {
                    val intent = Intent(view.context, AddSongActivity::class.java)
                    intent.putExtra("SONG_ID", song.id)
                    intent.putExtra("SONG_TITLE", song.title)
                    intent.putExtra("SONG_ARTIST", song.artist)
                    intent.putExtra("SONG_GENRE", song.genre)
                    intent.putExtra("SONG_IMAGE", song.image)
                    intent.putExtra("SONG_URL", song.url)
                    intent.putExtra("SONG_LYRICS", song.lyrics)
                    view.context.startActivity(intent)
                }
                "Xóa bài hát" -> {
                    AlertDialog.Builder(view.context)
                        .setTitle("Xóa bài hát")
                        .setMessage("Bạn có chắc chắn muốn xóa bài hát này khỏi hệ thống không?")
                        .setPositiveButton("Xóa") { _, _ ->
                            db.deleteSong(song.id)
                            displayList.removeAt(position)
                            notifyItemRemoved(position)
                            notifyItemRangeChanged(position, displayList.size)
                            Toast.makeText(view.context, "Đã xóa bài hát!", Toast.LENGTH_SHORT).show()
                            
                            // Nếu đang phát bài này thì dừng lại
                            if (PlayerManager.currentSong?.id == song.id) {
                                PlayerManager.stop()
                            }
                        }
                        .setNegativeButton("Hủy", null)
                        .show()
                }
            }
            true
        }
        popup.show()
    }

    private fun toggleFavorite(db: DBHelper, song: Song, icon: ImageView) {
        if (song.isFavorite == 1) {
            db.removeFavorite(song.id)
            song.isFavorite = 0
            updateHeartUI(icon, false)
        } else {
            db.addFavorite(song.id)
            song.isFavorite = 1
            updateHeartUI(icon, true)
        }
    }

    private fun createConfettiEffect(container: FrameLayout) {
        val colors = intArrayOf(
            Color.parseColor("#FF69B4"),
            Color.parseColor("#FF1493"),
            Color.parseColor("#FFFFFF"),
            Color.parseColor("#FFB6C1"),
            Color.parseColor("#FFC0CB")
        )
        val particleCount = 15

        for (i in 0 until particleCount) {
            val particle = ImageView(container.context)
            particle.setImageResource(R.drawable.ic_favorite)

            val size = random.nextInt(15) + 20
            val params = FrameLayout.LayoutParams(size, size)
            particle.layoutParams = params

            particle.scaleType = ImageView.ScaleType.CENTER_INSIDE
            particle.imageTintList = ColorStateList.valueOf(colors[random.nextInt(colors.size)])

            particle.x = (container.width / 2 - size / 2).toFloat()
            particle.y = (container.height / 2 - size / 2).toFloat()

            container.addView(particle)

            val angle = Math.toRadians(random.nextInt(360).toDouble())
            val distance = random.nextInt(150) + 100
            val destX = particle.x + (Math.cos(angle) * distance).toFloat()
            val destY = particle.y + (Math.sin(angle) * distance).toFloat()

            particle.animate()
                .translationX(destX)
                .translationY(destY)
                .rotation(random.nextInt(360).toFloat())
                .alpha(0f)
                .scaleX(0.3f)
                .scaleY(0.3f)
                .setDuration(800 + random.nextInt(400).toLong())
                .setInterpolator(DecelerateInterpolator())
                .setListener(object : AnimatorListenerAdapter() {
                    override fun onAnimationEnd(animation: Animator) {
                        container.removeView(particle)
                    }
                })
                .start()
        }
    }

    private fun showLikeAnimation(iv: ImageView, ivBorder: ImageView) {
        val rotation = (random.nextInt(40) - 20).toFloat()

        fun startAnim(v: View, isBorder: Boolean) {
            v.visibility = View.VISIBLE
            v.scaleX = 0f
            v.scaleY = 0f
            v.rotation = rotation
            v.alpha = 1f
            v.translationY = 0f

            v.animate()
                .scaleX(if (isBorder) 1.3f else 1.2f)
                .scaleY(if (isBorder) 1.3f else 1.2f)
                .setDuration(300)
                .setInterpolator(OvershootInterpolator())
                .withEndAction {
                    v.animate()
                        .scaleX(if (isBorder) 1.6f else 1.5f)
                        .scaleY(if (isBorder) 1.6f else 1.5f)
                        .alpha(0f)
                        .translationY(-250f)
                        .setDuration(600)
                        .setInterpolator(AccelerateInterpolator())
                        .withEndAction { v.visibility = View.GONE }
                        .start()
                }
                .start()
        }

        startAnim(ivBorder, true)
        startAnim(iv, false)
    }

    private fun updatePlayPauseUI(holder: SongViewHolder, song: Song) {
        if (PlayerManager.currentSong?.id == song.id && PlayerManager.isPlaying) {
            holder.ivPlayPause.setImageResource(R.drawable.ic_pause)
        } else {
            holder.ivPlayPause.setImageResource(R.drawable.ic_play)
        }
    }

    private fun startUpdatingSeekBar(holder: SongViewHolder, song: Song) {
        holder.updateRunnable?.let { handler.removeCallbacks(it) }
        val runnable = object : Runnable {
            override fun run() {
                if (PlayerManager.currentSong?.id == song.id && PlayerManager.mediaPlayer != null) {
                    val current = PlayerManager.mediaPlayer!!.currentPosition
                    val total = PlayerManager.mediaPlayer!!.duration
                    holder.seekBar.max = total
                    holder.seekBar.progress = current
                    holder.tvCurrentTime.text = formatTime(current)
                    holder.tvTotalTime.text = formatTime(total)
                }
                handler.postDelayed(this, 1000)
            }
        }
        holder.updateRunnable = runnable
        handler.post(runnable)
    }

    private fun formatTime(ms: Int): String {
        val totalSeconds = ms / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return String.format("%02d:%02d", minutes, seconds)
    }

    private fun updateHeartUI(btn: ImageView, isFav: Boolean) {
        val context = btn.context
        if (isFav) {
            btn.setImageResource(R.drawable.ic_favorite)
            btn.imageTintList = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.favorite_pink))
        } else {
            btn.setImageResource(R.drawable.ic_heart_outline)
            btn.imageTintList = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.white))
        }
    }

    override fun getItemCount() = displayList.size
}
