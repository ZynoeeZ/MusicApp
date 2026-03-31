package com.example.music

import android.content.res.ColorStateList
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.LinearSmoothScroller
import androidx.recyclerview.widget.RecyclerView
import com.example.music.db.DBHelper
import com.example.music.LyricsAdapter.LyricLine
import java.util.Locale

class PlayerActivity : AppCompatActivity() {

    private lateinit var recyclerLyrics: RecyclerView
    private lateinit var lyricsAdapter: LyricsAdapter
    private lateinit var btnPlayPause: com.google.android.material.floatingactionbutton.FloatingActionButton
    private lateinit var seekBar: SeekBar
    private lateinit var txtTitle: TextView
    private lateinit var txtCurrentTime: TextView
    private lateinit var txtTotalTime: TextView
    private lateinit var btnFavorite: ImageView
    private lateinit var btnRepeat: ImageView
    private lateinit var imgSongThumb: ImageView

    // Biến dùng để tinh chỉnh thời gian lời nhạc (ms)
    private var lyricOffset = 0L 

    private val handler = Handler(Looper.getMainLooper())
    private val updateProgressAction = object : Runnable {
        override fun run() {
            PlayerManager.mediaPlayer?.let {
                if (it.isPlaying) {
                    val currentPos = it.currentPosition.toLong()
                    seekBar.progress = currentPos.toInt()
                    txtCurrentTime.text = formatTime(currentPos)
                    
                    // Áp dụng offset để đồng bộ lời nhạc
                    val index = lyricsAdapter.updateHighlight(currentPos + lyricOffset)
                    if (index != -1) {
                        // TẠO SMOOTH SCROLLER ĐỂ CUỘN MƯỢT VÀ CHẬM
                        val smoothScroller = object : LinearSmoothScroller(this@PlayerActivity) {
                            override fun getVerticalSnapPreference(): Int = SNAP_TO_START
                            
                            // CHỈNH TỐC ĐỘ CUỘN: Số càng lớn cuộn càng chậm (mặc định là 25f)
                            override fun calculateSpeedPerPixel(displayMetrics: android.util.DisplayMetrics): Float {
                                return 450f / displayMetrics.densityDpi
                            }
                            
                            override fun calculateDtToFit(viewStart: Int, viewEnd: Int, boxStart: Int, boxEnd: Int, snapPreference: Int): Int {
                                // Căn chỉnh câu lyric hiện tại nằm cách đỉnh RecyclerView khoảng 350px
                                return (boxStart + 350) - viewStart
                            }
                        }
                        smoothScroller.targetPosition = index
                        recyclerLyrics.layoutManager?.startSmoothScroll(smoothScroller)
                    }
                }
            }
            handler.postDelayed(this, 100)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_player)

        initViews()
        setupPlayer()
        loadLyrics()
        handler.post(updateProgressAction)
    }

    private fun initViews() {
        recyclerLyrics = findViewById(R.id.recyclerLyrics)
        btnPlayPause = findViewById(R.id.btnPlayPause)
        seekBar = findViewById(R.id.seekBar)
        txtTitle = findViewById(R.id.txtSongTitle)
        txtCurrentTime = findViewById(R.id.txtCurrentTime)
        txtTotalTime = findViewById(R.id.txtTotalTime)
        btnFavorite = findViewById(R.id.btnFavorite)
        btnRepeat = findViewById(R.id.btnRepeat)
        imgSongThumb = findViewById(R.id.imgSongThumb)
        val btnBack = findViewById<ImageView>(R.id.btnBack)

        lyricsAdapter = LyricsAdapter { targetTime ->
            PlayerManager.mediaPlayer?.seekTo(targetTime.toInt())
            if (!PlayerManager.isPlaying) {
                PlayerManager.resume()
                btnPlayPause.setImageResource(R.drawable.ic_pause)
            }
        }
        
        recyclerLyrics.layoutManager = LinearLayoutManager(this)
        recyclerLyrics.adapter = lyricsAdapter

        btnBack.setOnClickListener { finish() }

        btnPlayPause.setOnClickListener {
            if (PlayerManager.isPlaying) {
                PlayerManager.pause()
                btnPlayPause.setImageResource(R.drawable.ic_play)
            } else {
                PlayerManager.resume()
                btnPlayPause.setImageResource(R.drawable.ic_pause)
            }
        }

        seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    txtCurrentTime.text = formatTime(progress.toLong())
                }
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {
                seekBar?.let { PlayerManager.mediaPlayer?.seekTo(it.progress) }
            }
        })

        btnRepeat.setOnClickListener {
            PlayerManager.toggleRepeat()
            btnRepeat.alpha = if (PlayerManager.isRepeat) 1.0f else 0.5f
        }

        btnFavorite.setOnClickListener { toggleFavorite() }
    }

    private fun toggleFavorite() {
        val song = PlayerManager.currentSong ?: return
        val db = DBHelper(this)
        if (song.isFavorite == 1) {
            db.removeFavorite(song.id)
            song.isFavorite = 0
            updateFavoriteUI(false)
        } else {
            db.addFavorite(song.id)
            song.isFavorite = 1
            updateFavoriteUI(true)
        }
    }

    private fun updateFavoriteUI(isFav: Boolean) {
        if (isFav) {
            btnFavorite.setImageResource(R.drawable.ic_favorite)
            btnFavorite.imageTintList = ColorStateList.valueOf(ContextCompat.getColor(this, R.color.favorite_pink))
        } else {
            btnFavorite.setImageResource(R.drawable.ic_heart_outline)
            btnFavorite.imageTintList = ColorStateList.valueOf(ContextCompat.getColor(this, R.color.white))
        }
    }

    private fun setupPlayer() {
        val song = PlayerManager.currentSong ?: return
        txtTitle.text = song.title
        btnPlayPause.setImageResource(if (PlayerManager.isPlaying) R.drawable.ic_pause else R.drawable.ic_play)
        btnRepeat.alpha = if (PlayerManager.isRepeat) 1.0f else 0.5f
        
        updateFavoriteUI(song.isFavorite == 1)

        // Tinh chỉnh lyric cho bài Sau Cơn Suy (làm nó chậm lại 6000ms theo yêu cầu của bạn)
        if (song.title.contains("Sau Cơn Suy", true)) {
            lyricOffset = -6000L
        } else {
            lyricOffset = 0L
        }

        val resId = resources.getIdentifier(song.image, "drawable", packageName)
        imgSongThumb.setImageResource(if (resId != 0) resId else R.drawable.ic_chiu_cach_minh_noi_thua)

        PlayerManager.mediaPlayer?.let {
            seekBar.max = it.duration
            txtTotalTime.text = formatTime(it.duration.toLong())
        }
    }

    private fun loadLyrics() {
        val song = PlayerManager.currentSong ?: return
        val lyricsList = mutableListOf<LyricLine>()
        
        val rawUrl = song.url
        val possibleLrcNames = mutableListOf<String>()
        possibleLrcNames.add(rawUrl.removePrefix("tiktok_")) 
        possibleLrcNames.add(rawUrl)
        possibleLrcNames.add(rawUrl.removePrefix("tiktok_").replace("_", ""))
        if (song.title.contains("Chịu Cách Mình Nói Thua", true)) possibleLrcNames.add("chiu_cach_minh_noi_thua")

        var resId = 0
        for (name in possibleLrcNames) {
            resId = resources.getIdentifier(name, "raw", packageName)
            if (resId != 0) break
        }

        if (resId != 0) {
            try {
                val inputStream = resources.openRawResource(resId)
                val reader = inputStream.bufferedReader()
                reader.forEachLine { line ->
                    if (line.startsWith("[") && line.contains("]")) {
                        try {
                            val timePart = line.substring(1, line.indexOf("]"))
                            val textPart = line.substring(line.indexOf("]") + 1).trim()
                            if (textPart.isNotEmpty()) {
                                val timeMillis = parseTimeToMillis(timePart)
                                lyricsList.add(LyricLine(timeMillis, textPart))
                            }
                        } catch (e: Exception) { }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        
        if (lyricsList.isEmpty()) {
            lyricsList.add(LyricLine(0, "Đang tải lời bài hát..."))
        }
        lyricsAdapter.setLyrics(lyricsList)
    }

    private fun formatTime(millis: Long): String {
        val minutes = (millis / 1000) / 60
        val seconds = (millis / 1000) % 60
        return String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)
    }

    private fun parseTimeToMillis(time: String): Long {
        return try {
            val parts = time.split(":")
            val minutes = parts[0].toLong()
            val secondParts = parts[1].split(".")
            val seconds = secondParts[0].toLong()
            
            var milliseconds = 0L
            if (secondParts.size > 1) {
                val msStr = secondParts[1]
                milliseconds = when (msStr.length) {
                    1 -> msStr.toLong() * 100
                    2 -> msStr.toLong() * 10
                    else -> msStr.substring(0, 3).toLong()
                }
            }
            (minutes * 60 + seconds) * 1000 + milliseconds
        } catch (e: Exception) {
            0L
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(updateProgressAction)
    }
}