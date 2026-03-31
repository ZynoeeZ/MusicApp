package com.example.music

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.music.activities.PlayerActivity
import com.example.music.db.DBHelper
import com.example.music.models.Song
import kotlin.math.abs
import java.util.Random

class PlaylistActivity : AppCompatActivity() {

    private lateinit var rvPlaylistSongs: RecyclerView
    private lateinit var db: DBHelper
    private lateinit var btnBack: ImageView
    private lateinit var tvPlaylistTitle: TextView
    
    private lateinit var cardMiniPlayer: View
    private lateinit var txtMiniTitle: TextView
    private lateinit var txtMiniArtist: TextView
    private lateinit var btnMiniPlayPause: ImageView
    private lateinit var btnMiniFavorite: ImageView

    private lateinit var ivPlaylistArt: ImageView
    private lateinit var tvPlaylistArtText: TextView

    private var initialX = 0f
    private val swipeThreshold = 150

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_playlist)

        db = DBHelper(this)
        rvPlaylistSongs = findViewById(R.id.rvPlaylistSongs)
        btnBack = findViewById(R.id.btnBack)
        tvPlaylistTitle = findViewById(R.id.tvPlaylistArtText) // Dùng làm tiêu đề hiển thị

        cardMiniPlayer = findViewById(R.id.cardMiniPlayer)
        txtMiniTitle = findViewById(R.id.txtMiniTitle)
        txtMiniArtist = findViewById(R.id.txtMiniArtist)
        btnMiniPlayPause = findViewById(R.id.btnMiniPlayPause)
        btnMiniFavorite = findViewById(R.id.btnMiniFavorite)

        ivPlaylistArt = findViewById(R.id.ivPlaylistArt)
        tvPlaylistArtText = findViewById(R.id.tvPlaylistArtText)

        btnBack.setOnClickListener { finish() }

        // Nhận thể loại nhạc từ ExploreFragment
        val genre = intent.getStringExtra("GENRE_NAME") ?: "Tiktok"
        
        // Lấy nhạc theo đúng thể loại
        val songs = db.getSongsByGenre(genre)
        
        // Cập nhật giao diện theo thể loại
        tvPlaylistArtText.text = "Nhạc $genre cực hot"
        tvPlaylistArtText.visibility = View.VISIBLE

        if (songs.isNotEmpty()) {
            val firstSong = songs[0]
            val resId = resources.getIdentifier(firstSong.image, "drawable", packageName)
            if (resId != 0) {
                ivPlaylistArt.setImageResource(resId)
                ivPlaylistArt.visibility = View.VISIBLE
                tvPlaylistArtText.visibility = View.GONE
            }
        }

        val adapter = PlaylistAdapter(songs) { song ->
            PlayerManager.playSong(this, song)
            updateMiniPlayer()
        }

        rvPlaylistSongs.layoutManager = LinearLayoutManager(this)
        rvPlaylistSongs.adapter = adapter

        findViewById<View>(R.id.btnShuffle)?.setOnClickListener {
            if (songs.isNotEmpty()) {
                val randomSong = songs[Random().nextInt(songs.size)]
                PlayerManager.playSong(this, randomSong)
                updateMiniPlayer()
            }
        }

        setupMiniPlayerFunctions()
        updateMiniPlayer()
    }

    private fun setupMiniPlayerFunctions() {
        cardMiniPlayer.setOnClickListener {
            startActivity(Intent(this, PlayerActivity::class.java))
        }

        btnMiniPlayPause.setOnClickListener {
            if (PlayerManager.isPlaying) {
                PlayerManager.pause()
            } else {
                PlayerManager.resume()
            }
            updateMiniPlayer()
        }

        btnMiniFavorite.setOnClickListener {
            val currentSong = PlayerManager.currentSong ?: return@setOnClickListener
            if (currentSong.isFavorite == 1) {
                db.removeFavorite(currentSong.id)
                currentSong.isFavorite = 0
            } else {
                db.addFavorite(currentSong.id)
                currentSong.isFavorite = 1
            }
            updateFavoriteUI(currentSong)
        }

        cardMiniPlayer.setOnTouchListener { v, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = event.x
                    true
                }
                MotionEvent.ACTION_UP -> {
                    val finalX = event.x
                    val deltaX = finalX - initialX
                    if (abs(deltaX) > swipeThreshold) {
                        v.animate()
                            .translationX(if (deltaX > 0) v.width.toFloat() else -v.width.toFloat())
                            .alpha(0f)
                            .setDuration(300)
                            .withEndAction {
                                PlayerManager.mediaPlayer?.stop()
                                PlayerManager.isPlaying = false
                                PlayerManager.currentSong = null
                                v.visibility = View.GONE
                                v.translationX = 0f
                                v.alpha = 1f
                            }
                    } else {
                        v.performClick()
                    }
                    true
                }
                else -> false
            }
        }
    }

    private fun updateMiniPlayer() {
        val current = PlayerManager.currentSong
        if (current != null) {
            cardMiniPlayer.visibility = View.VISIBLE
            txtMiniTitle.text = current.title
            txtMiniArtist.text = current.artist
            btnMiniPlayPause.setImageResource(
                if (PlayerManager.isPlaying) R.drawable.ic_pause else R.drawable.ic_play
            )
            updateFavoriteUI(current)
        } else {
            cardMiniPlayer.visibility = View.GONE
        }
    }

    private fun updateFavoriteUI(song: Song) {
        if (song.isFavorite == 1) {
            btnMiniFavorite.setImageResource(R.drawable.ic_favorite)
            btnMiniFavorite.imageTintList = ColorStateList.valueOf(ContextCompat.getColor(this, R.color.favorite_pink))
            btnMiniFavorite.animate().scaleX(1.2f).scaleY(1.2f).setDuration(100).withEndAction {
                btnMiniFavorite.animate().scaleX(1f).scaleY(1f).duration = 100
            }
        } else {
            btnMiniFavorite.setImageResource(R.drawable.ic_heart_outline)
            btnMiniFavorite.imageTintList = ColorStateList.valueOf(ContextCompat.getColor(this, R.color.white))
        }
    }

    override fun onResume() {
        super.onResume()
        updateMiniPlayer()
    }
}