package com.example.music.activities

import android.content.res.ColorStateList
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.music.*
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

    // Offset về 0 để khớp chính xác với file .lrc đã căn chỉnh chuẩn
    private var lyricOffset = 0L 

    private val handler = Handler(Looper.getMainLooper())
    private val updateProgressAction = object : Runnable {
        override fun run() {
            PlayerManager.mediaPlayer?.let {
                if (it.isPlaying) {
                    val currentPos = it.currentPosition.toLong()
                    seekBar.progress = currentPos.toInt()
                    txtCurrentTime.text = formatTime(currentPos)
                    
                    val index = lyricsAdapter.updateHighlight(currentPos + lyricOffset)
                    if (index != -1) {
                        (recyclerLyrics.layoutManager as LinearLayoutManager).scrollToPositionWithOffset(index, 350)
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

        btnFavorite.setOnClickListener {
            btnFavorite.animate().scaleX(1.4f).scaleY(1.4f).setDuration(150).withEndAction {
                btnFavorite.animate().scaleX(1.0f).scaleY(1.0f).setDuration(150).start()
            }.start()

            val song = PlayerManager.currentSong ?: return@setOnClickListener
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
    }

    private fun updateFavoriteUI(isFav: Boolean) {
        if (isFav) {
            btnFavorite.setImageResource(R.drawable.ic_favorite)
            btnFavorite.imageTintList = ColorStateList.valueOf(ContextCompat.getColor(this, R.color.favorite_pink))
        } else {
            btnFavorite.setImageResource(R.drawable.ic_heart_outline)
            btnFavorite.imageTintList = ColorStateList.valueOf(ContextCompat.getColor(this, R.color.text_secondary))
        }
    }

    private fun setupPlayer() {
        val song = PlayerManager.currentSong ?: return
        txtTitle.text = song.title
        btnPlayPause.setImageResource(if (PlayerManager.isPlaying) R.drawable.ic_pause else R.drawable.ic_play)
        btnRepeat.alpha = if (PlayerManager.isRepeat) 1.0f else 0.5f
        
        // Load ảnh bìa bài hát vào đĩa xoay
        val resId = resources.getIdentifier(song.image, "drawable", packageName)
        if (resId != 0) {
            imgSongThumb.setImageResource(resId)
        } else {
            imgSongThumb.setImageResource(R.drawable.ic_chiu_cach_minh_noi_thua)
        }

        updateFavoriteUI(song.isFavorite == 1)

        PlayerManager.mediaPlayer?.let {
            seekBar.max = it.duration
            txtTotalTime.text = formatTime(it.duration.toLong())
        }
    }

    private fun loadLyrics() {
        val song = PlayerManager.currentSong ?: return
        val lyricsList = mutableListOf<LyricLine>()
        
        var lrcFileName = song.url.removePrefix("tiktok_").removePrefix("raw_")
        if (song.url.contains("chiu_cach_minh")) lrcFileName = "chiu_cach_minh_noi_thua"

        val resId = resources.getIdentifier(lrcFileName, "raw", packageName)

        if (resId != 0) {
            try {
                val inputStream = resources.openRawResource(resId)
                val reader = inputStream.bufferedReader()
                reader.forEachLine { line ->
                    if (line.startsWith("[") && line.contains("]")) {
                        try {
                            val timePart = line.substring(1, line.indexOf("]"))
                            val textPart = line.substring(line.indexOf("]") + 1).trim()
                            if (textPart.isNotEmpty() && (textPart[0].isLetter() || textPart[0].isDigit())) {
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