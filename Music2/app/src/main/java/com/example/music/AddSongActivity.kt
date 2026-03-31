package com.example.music

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.music.db.DBHelper
import com.example.music.models.Song

class AddSongActivity : AppCompatActivity() {

    private val genres = arrayOf("Tiktok", "EDM", "Bolero", "Remix")
    private var isEditMode = false
    private var songId = -1
    private var existingImage = "ic_ryher"
    private var existingUrl = "raw_chiu_cach_minh_noi_thua"
    private var existingLyrics = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_song)

        val db = DBHelper(this)

        val edtTitle = findViewById<EditText>(R.id.edtTitle)
        val edtArtist = findViewById<EditText>(R.id.edtArtist)
        val spinnerGenre = findViewById<Spinner>(R.id.spinnerGenre)
        val btnAdd = findViewById<Button>(R.id.btnAdd)
        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val tvHeaderTitle = findViewById<TextView>(R.id.tvHeaderTitle)

        // Thiết lập danh sách chọn thể loại (Spinner) trước
        val adapter = ArrayAdapter(this, R.layout.spinner_item, genres)
        adapter.setDropDownViewResource(R.layout.spinner_item)
        spinnerGenre.adapter = adapter

        // Kiểm tra xem là chế độ Sửa hay Thêm bài hát
        if (intent.hasExtra("SONG_ID")) {
            isEditMode = true
            songId = intent.getIntExtra("SONG_ID", -1)
            edtTitle.setText(intent.getStringExtra("SONG_TITLE"))
            edtArtist.setText(intent.getStringExtra("SONG_ARTIST"))
            existingImage = intent.getStringExtra("SONG_IMAGE") ?: "ic_ryher"
            existingUrl = intent.getStringExtra("SONG_URL") ?: "raw_chiu_cach_minh_noi_thua"
            existingLyrics = intent.getStringExtra("SONG_LYRICS") ?: ""
            
            // Chọn thể loại cũ trong Spinner
            val genre = intent.getStringExtra("SONG_GENRE")
            val position = genres.indexOf(genre)
            if (position >= 0) spinnerGenre.setSelection(position)

            // Cập nhật UI cho chế độ sửa
            btnAdd.text = "CẬP NHẬT BÀI HÁT"
            tvHeaderTitle.text = "Sửa bài hát"
        }

        // Sự kiện nút quay lại
        btnBack.setOnClickListener {
            finish()
        }

        btnAdd.setOnClickListener {
            val title = edtTitle.text.toString().trim()
            val artist = edtArtist.text.toString().trim()
            val genre = spinnerGenre.selectedItem.toString()

            if (title.isEmpty() || artist.isEmpty()) {
                Toast.makeText(this, "Nhập đủ thông tin!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val song = Song(
                id = if (isEditMode) songId else 0,
                title = title,
                artist = artist,
                url = existingUrl,
                image = existingImage,
                isFavorite = 0, // Mặc định 0, có thể nâng cấp để truyền trạng thái cũ qua intent
                genre = genre,
                lyrics = existingLyrics
            )

            if (isEditMode) {
                db.updateSong(song)
                Toast.makeText(this, "Đã cập nhật bài hát! 🔄", Toast.LENGTH_SHORT).show()
            } else {
                db.insertSong(song)
                Toast.makeText(this, "Đã thêm vào kho $genre! 🎧", Toast.LENGTH_SHORT).show()
            }
            
            finish()
        }
    }
}
