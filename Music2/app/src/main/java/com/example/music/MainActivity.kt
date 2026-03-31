package com.example.music

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.example.music.activities.PlayerActivity
import com.example.music.db.DBHelper
import com.example.music.models.Song
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    private var miniPlayer: View? = null
    private var txtMiniTitle: TextView? = null
    private var txtMiniArtist: TextView? = null
    private var btnMiniPlayPause: ImageView? = null
    private var btnMiniClose: ImageView? = null
    private var btnMiniFavorite: ImageView? = null
    private var imgMiniThumb: ImageView? = null

    private var initialX = 0f
    private val swipeThreshold = 150

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val sys = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(sys.left, sys.top, sys.right, 0)
            insets
        }

        initMiniPlayer()
        seedData()

        val bottomNav = findViewById<BottomNavigationView?>(R.id.bottomNav)
        replaceFragment(TrendingFragment())

        bottomNav?.setOnItemSelectedListener {
            when (it.itemId) {
                R.id.nav_trending -> replaceFragment(TrendingFragment())
                R.id.nav_favorite -> replaceFragment(ExploreFragment())
                R.id.nav_library -> replaceFragment(LibraryFragment())
                R.id.nav_add -> {
                    startActivity(Intent(this, com.example.music.activities.AddSongActivity::class.java))
                }
            }
            true
        }
    }

    private fun seedData() {
        val db = DBHelper(this)

        // 🔥 XÓA ĐÚNG 2 BÀI ĐỂ TRÁNH DỮ LIỆU CŨ
        db.writableDatabase.delete(
            "songs",
            "title = ? OR title = ?",
            arrayOf("Chịu Cách Mình Nói Thua", "Sau Cơn Suy")
        )

        // 🔥 THÊM LẠI ĐÚNG ẢNH
        db.insertSong(
            Song(
                0,
                "Chịu Cách Mình Nói Thua",
                "Rhyder",
                "tiktok_chiu_cach_minh_noi_thua",
                "ic_rhyher",   // 👈 ẢNH 1
                0,
                "Tiktok"
            )
        )

        db.insertSong(
            Song(
                0,
                "Sau Cơn Suy",
                "Rhyder",
                "tiktok_sau_con_suy",
                "ic_rhyder2",  // 👈 ẢNH 2
                0,
                "Tiktok"
            )
        )
    }

    private fun initMiniPlayer() {
        miniPlayer = findViewById(R.id.cardMiniPlayer)
        txtMiniTitle = findViewById(R.id.txtMiniTitle)
        txtMiniArtist = findViewById(R.id.txtMiniArtist)
        btnMiniPlayPause = findViewById(R.id.btnMiniPlayPause)
        btnMiniClose = findViewById(R.id.btnMiniClose)
        btnMiniFavorite = findViewById(R.id.btnMiniFavorite)
        imgMiniThumb = findViewById(R.id.imgMiniThumb)

        miniPlayer?.setOnClickListener { startActivity(Intent(this, PlayerActivity::class.java)) }
        btnMiniPlayPause?.setOnClickListener {
            if (PlayerManager.isPlaying) PlayerManager.pause() else PlayerManager.resume()
            updateMiniPlayerVisibility()
        }

        btnMiniFavorite?.setOnClickListener {
            val song = PlayerManager.currentSong ?: return@setOnClickListener
            btnMiniFavorite?.animate()?.scaleX(1.5f)?.scaleY(1.5f)?.setDuration(100)?.withEndAction {
                btnMiniFavorite?.animate()?.scaleX(1f)?.scaleY(1f)?.setDuration(100)?.start()
            }?.start()
            val db = DBHelper(this)
            if (song.isFavorite == 1) { db.removeFavorite(song.id); song.isFavorite = 0 }
            else { db.addFavorite(song.id); song.isFavorite = 1 }
            updateFavoriteUI(song)
        }
    }

    fun updateMiniPlayerVisibility() {
        val currentSong = PlayerManager.currentSong
        val currentFragment = supportFragmentManager.findFragmentById(R.id.frameLayout)
        if (currentSong != null && currentFragment !is TrendingFragment) {
            miniPlayer?.visibility = View.VISIBLE
            txtMiniTitle?.text = currentSong.title
            txtMiniArtist?.text = currentSong.artist
            val resId = resources.getIdentifier(currentSong.image, "drawable", packageName)
            imgMiniThumb?.setImageResource(if (resId != 0) resId else R.drawable.ic_chiu_cach_minh_noi_thua)
            btnMiniPlayPause?.setImageResource(if (PlayerManager.isPlaying) R.drawable.ic_pause else R.drawable.ic_play)
            updateFavoriteUI(currentSong)
        } else miniPlayer?.visibility = View.GONE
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

    override fun onResume() { super.onResume(); updateMiniPlayerVisibility() }
    private fun replaceFragment(f: Fragment) { supportFragmentManager.beginTransaction().replace(R.id.frameLayout, f).commitNow(); updateMiniPlayerVisibility() }
}