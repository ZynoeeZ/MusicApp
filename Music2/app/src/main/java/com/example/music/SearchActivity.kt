package com.example.music

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.MotionEvent
import android.view.View
import android.widget.EditText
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

class SearchActivity : AppCompatActivity() {

    private lateinit var etSearch: EditText
    private lateinit var btnClear: ImageView
    private lateinit var tvCancel: TextView
    private lateinit var tvHistoryHeader: TextView
    private lateinit var rvSearchSuggestions: RecyclerView
    private lateinit var searchAdapter: SearchAdapter
    private lateinit var db: DBHelper
    private var allSongs: List<Song> = listOf()

    // Mini Player views
    private lateinit var bottomMiniPlayer: View
    private lateinit var tvMiniTitle: TextView
    private lateinit var tvMiniArtist: TextView
    private lateinit var ivMiniPlay: ImageView
    private lateinit var ivMiniFav: ImageView
    private lateinit var imgMiniThumb: ImageView // 👈 THÊM

    private var initialX = 0f
    private val swipeThreshold = 150

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_search)

        db = DBHelper(this)
        allSongs = db.getSongs()

        // Initialize views
        etSearch = findViewById(R.id.etSearch)
        btnClear = findViewById(R.id.btnClear)
        tvCancel = findViewById(R.id.tvCancel)
        tvHistoryHeader = findViewById(R.id.tvHistoryHeader)
        rvSearchSuggestions = findViewById(R.id.rvSearchSuggestions)

        bottomMiniPlayer = findViewById(R.id.bottomMiniPlayer)
        tvMiniTitle = findViewById(R.id.tvMiniTitle)
        tvMiniArtist = findViewById(R.id.tvMiniArtist)
        ivMiniPlay = findViewById(R.id.ivMiniPlay)
        ivMiniFav = findViewById(R.id.ivMiniFav)
        imgMiniThumb = findViewById(R.id.imgMiniThumb) // 👈 THÊM

        // Setup Adapter
        searchAdapter = SearchAdapter(allSongs) { song ->
            PlayerManager.playSong(this, song)
            updateMiniPlayer()
        }

        rvSearchSuggestions.layoutManager = LinearLayoutManager(this)
        rvSearchSuggestions.adapter = searchAdapter

        setupListeners()
        setupMiniPlayerFunctions()
        updateMiniPlayer()
    }

    private fun setupListeners() {
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s.toString().trim()
                if (query.isNotEmpty()) {
                    btnClear.visibility = View.VISIBLE
                    tvHistoryHeader.text = "Kết quả tìm kiếm"
                    filterSongs(query)
                } else {
                    btnClear.visibility = View.GONE
                    tvHistoryHeader.text = "Gợi ý bài hát"
                    searchAdapter.updateList(allSongs)
                }
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        btnClear.setOnClickListener { etSearch.text.clear() }
        tvCancel.setOnClickListener { finish() }
    }

    private fun setupMiniPlayerFunctions() {

        bottomMiniPlayer.setOnClickListener {
            startActivity(Intent(this, PlayerActivity::class.java))
        }

        ivMiniPlay.setOnClickListener {
            if (PlayerManager.isPlaying) {
                PlayerManager.pause()
            } else {
                PlayerManager.resume()
            }
            updateMiniPlayer()
        }

        ivMiniFav.setOnClickListener {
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

        bottomMiniPlayer.setOnTouchListener { v, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = event.x
                    true
                }
                MotionEvent.ACTION_UP -> {
                    val deltaX = event.x - initialX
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
                    } else v.performClick()
                    true
                }
                else -> false
            }
        }
    }

    private fun filterSongs(query: String) {
        val filtered = allSongs.filter {
            it.title.contains(query, true) ||
                    it.artist.contains(query, true)
        }
        searchAdapter.updateList(filtered)
    }

    // 🔥 FIX ẢNH MINI PLAYER THEO TỪNG BÀI
    private fun updateMiniPlayerImage(song: Song) {
        when (song.title) {
            "Chịu Cách Mình Nói Thua" -> {
                imgMiniThumb.setImageResource(R.drawable.ic_chiu_cach_minh_noi_thua)
            }
            "Sau Cơn Suy" -> {
                imgMiniThumb.setImageResource(R.drawable.ic_rhyder2)
            }
            else -> {
                imgMiniThumb.setImageResource(R.drawable.ic_chiu_cach_minh_noi_thua)
            }
        }
    }

    private fun updateMiniPlayer() {
        val current = PlayerManager.currentSong
        if (current != null) {
            bottomMiniPlayer.visibility = View.VISIBLE
            tvMiniTitle.text = current.title
            tvMiniArtist.text = current.artist

            // 👇 GỌI Ở ĐÂY
            updateMiniPlayerImage(current)

            ivMiniPlay.setImageResource(
                if (PlayerManager.isPlaying) R.drawable.ic_pause
                else R.drawable.ic_play
            )
            updateFavoriteUI(current)
        } else {
            bottomMiniPlayer.visibility = View.GONE
        }
    }

    private fun updateFavoriteUI(song: Song) {
        if (song.isFavorite == 1) {
            ivMiniFav.setImageResource(R.drawable.ic_favorite)
            ivMiniFav.imageTintList = ColorStateList.valueOf(
                ContextCompat.getColor(this, R.color.favorite_pink)
            )
        } else {
            ivMiniFav.setImageResource(R.drawable.ic_heart_outline)
            ivMiniFav.imageTintList = ColorStateList.valueOf(
                ContextCompat.getColor(this, R.color.white)
            )
        }
    }

    override fun onResume() {
        super.onResume()
        updateMiniPlayer()
    }
}