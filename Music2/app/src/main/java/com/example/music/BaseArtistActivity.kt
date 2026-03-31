package com.example.music

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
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

abstract class BaseArtistActivity : AppCompatActivity() {

    protected lateinit var rvPlaylistSongs: RecyclerView
    protected lateinit var db: DBHelper
    protected lateinit var btnBack: ImageView
    protected lateinit var tvPlaylistArtText: TextView
    protected lateinit var ivPlaylistArt: ImageView
    protected lateinit var tvMainTitle: TextView
    
    protected lateinit var cardMiniPlayer: View
    protected lateinit var txtMiniTitle: TextView
    protected lateinit var txtMiniArtist: TextView
    protected lateinit var btnMiniPlayPause: ImageView
    protected lateinit var btnMiniFavorite: ImageView
    protected lateinit var imgMiniThumb: ImageView

    private var initialX = 0f
    private val swipeThreshold = 150

    abstract fun getArtistName(): String
    abstract fun getArtistImage(): String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_playlist)

        db = DBHelper(this)
        rvPlaylistSongs = findViewById(R.id.rvPlaylistSongs)
        btnBack = findViewById(R.id.btnBack)
        tvPlaylistArtText = findViewById(R.id.tvPlaylistArtText)
        ivPlaylistArt = findViewById(R.id.ivPlaylistArt)
        tvMainTitle = findViewById(R.id.tvMainTitle)

        cardMiniPlayer = findViewById(R.id.cardMiniPlayer)
        txtMiniTitle = findViewById(R.id.txtMiniTitle)
        txtMiniArtist = findViewById(R.id.txtMiniArtist)
        btnMiniPlayPause = findViewById(R.id.btnMiniPlayPause)
        btnMiniFavorite = findViewById(R.id.btnMiniFavorite)
        imgMiniThumb = findViewById(R.id.imgMiniThumb)

        btnBack.setOnClickListener { finish() }

        val artistName = getArtistName()
        val songs = db.getSongs().filter { it.artist.contains(artistName, ignoreCase = true) }
        
        tvMainTitle.text = artistName
        findViewById<TextView>(R.id.tvSongCount)?.text = "${songs.size} bài hát"

        val imgRes = resources.getIdentifier(getArtistImage(), "drawable", packageName)
        if (imgRes != 0) {
            ivPlaylistArt.setImageResource(imgRes)
            ivPlaylistArt.visibility = View.VISIBLE
            tvPlaylistArtText.visibility = View.GONE
        }

        rvPlaylistSongs.layoutManager = LinearLayoutManager(this)
        rvPlaylistSongs.adapter = PlaylistAdapter(songs) { song ->
            PlayerManager.playSong(this, song)
            updateMiniPlayer()
        }

        setupMiniPlayerFunctions()
        updateMiniPlayer()
    }

    private fun setupMiniPlayerFunctions() {
        cardMiniPlayer.setOnClickListener {
            startActivity(Intent(this, PlayerActivity::class.java))
        }
        btnMiniPlayPause.setOnClickListener {
            if (PlayerManager.isPlaying) PlayerManager.pause() else PlayerManager.resume()
            updateMiniPlayer()
        }
    }

    protected fun updateMiniPlayer() {
        val current = PlayerManager.currentSong
        if (current != null) {
            cardMiniPlayer.visibility = View.VISIBLE
            txtMiniTitle.text = current.title
            txtMiniArtist.text = current.artist
            btnMiniPlayPause.setImageResource(if (PlayerManager.isPlaying) R.drawable.ic_pause else R.drawable.ic_play)
            
            // Hiển thị ảnh bìa bài hát trong khung vuông mini player
            val resId = resources.getIdentifier(current.image, "drawable", packageName)
            imgMiniThumb.setImageResource(if (resId != 0) resId else R.drawable.ic_chiu_cach_minh_noi_thua)
            
            updateFavoriteUI(current)
        } else cardMiniPlayer.visibility = View.GONE
    }

    private fun updateFavoriteUI(song: Song) {
        if (song.isFavorite == 1) {
            btnMiniFavorite?.setImageResource(R.drawable.ic_favorite)
            btnMiniFavorite?.imageTintList = ColorStateList.valueOf(ContextCompat.getColor(this, R.color.favorite_pink))
        } else {
            btnMiniFavorite?.setImageResource(R.drawable.ic_heart_outline)
            btnMiniFavorite?.imageTintList = ColorStateList.valueOf(ContextCompat.getColor(this, R.color.white))
        }
    }

    override fun onResume() {
        super.onResume()
        updateMiniPlayer()
    }
}