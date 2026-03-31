package com.example.music.activities

import android.app.AlertDialog
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.music.R
import com.example.music.db.DBHelper
import com.example.music.models.Song
import com.example.music.PlayerManager
import com.example.music.ManagementAdapter
import java.util.Locale

class AddSongActivity : AppCompatActivity() {

    private val genres = arrayOf("Tiktok", "EDM", "Bolero", "Remix")
    private var isEditMode = false
    private var songId = -1
    private var existingUrl = "raw_chiu_cach_minh_noi_thua"
    private var existingLyrics = ""

    private lateinit var db: DBHelper
    private lateinit var adapter: ManagementAdapter
    private lateinit var edtTitle: EditText
    private lateinit var edtArtist: EditText
    private lateinit var edtImage: EditText
    private lateinit var spinnerGenre: Spinner
    private lateinit var btnAdd: Button
    private lateinit var tvFormLabel: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_song)

        db = DBHelper(this)

        edtTitle = findViewById(R.id.edtTitle)
        edtArtist = findViewById(R.id.edtArtist)
        edtImage = findViewById(R.id.edtImage)
        spinnerGenre = findViewById(R.id.spinnerGenre)
        btnAdd = findViewById(R.id.btnAdd)
        tvFormLabel = findViewById(R.id.tvFormLabel)
        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val btnResetAdd = findViewById<ImageView>(R.id.btnResetAdd)
        val rvManageSongs = findViewById<RecyclerView>(R.id.rvManageSongs)

        // 1. Thiết lập Spinner
        val spinnerAdapter = ArrayAdapter(this, R.layout.spinner_item, genres)
        spinnerAdapter.setDropDownViewResource(R.layout.spinner_item)
        spinnerGenre.adapter = spinnerAdapter

        // 2. Thiết lập RecyclerView hiển thị danh sách để quản lý
        adapter = ManagementAdapter(
            db.getSongs(),
            onEdit = { song -> fillDataForEdit(song) },
            onDelete = { song -> showDeleteConfirm(song) }
        )
        rvManageSongs.layoutManager = LinearLayoutManager(this)
        rvManageSongs.adapter = adapter

        btnBack.setOnClickListener { finish() }
        
        // Nút reset để quay về chế độ thêm mới
        btnResetAdd.setOnClickListener {
            resetForm()
            Toast.makeText(this, "Đã chuyển sang chế độ Thêm mới", Toast.LENGTH_SHORT).show()
        }

        btnAdd.setOnClickListener {
            handleSaveOrUpdate()
        }
    }

    private fun fillDataForEdit(song: Song) {
        isEditMode = true
        songId = song.id
        edtTitle.setText(song.title)
        edtArtist.setText(song.artist)
        edtImage.setText(song.image)
        existingUrl = song.url
        existingLyrics = song.lyrics
        
        val position = genres.indexOf(song.genre)
        if (position >= 0) spinnerGenre.setSelection(position)

        btnAdd.text = "XÁC NHẬN SỬA ĐỔI"
        tvFormLabel.text = "Đang chỉnh sửa bài hát"
        Toast.makeText(this, "Đã tải dữ liệu bài: ${song.title}", Toast.LENGTH_SHORT).show()
    }

    private fun showDeleteConfirm(song: Song) {
        AlertDialog.Builder(this)
            .setTitle("Xóa bài hát")
            .setMessage("Xóa vĩnh viễn '${song.title}' khỏi hệ thống?")
            .setPositiveButton("XÓA") { _, _ ->
                db.deleteSong(song.id)
                if (PlayerManager.currentSong?.id == song.id) {
                    PlayerManager.stop()
                }
                refreshList()
                Toast.makeText(this, "Đã xóa thành công!", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("HỦY", null)
            .show()
    }

    private fun handleSaveOrUpdate() {
        val title = edtTitle.text.toString().trim()
        val artistName = edtArtist.text.toString().trim()
        val imageName = edtImage.text.toString().trim()
        val genre = spinnerGenre.selectedItem.toString()

        if (title.isEmpty() || artistName.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đủ Tên bài và Ca sĩ!", Toast.LENGTH_SHORT).show()
            return
        }

        // Xử lý ảnh: Ưu tiên tên file người dùng nhập, nếu trống thì tự nhận diện
        val finalImage = if (imageName.isNotEmpty()) imageName else {
            val cleanArtist = cleanStringForFileName(artistName)
            if (resources.getIdentifier("artist_$cleanArtist", "drawable", packageName) != 0) "artist_$cleanArtist" else "ic_ryher"
        }

        if (!isEditMode) {
            // Tự động tìm file nhạc trong raw khi thêm mới
            val cleanTitle = cleanStringForFileName(title)
            val possibleNames = arrayOf("tiktok_$cleanTitle", cleanTitle)
            for (name in possibleNames) {
                if (resources.getIdentifier(name, "raw", packageName) != 0) {
                    existingUrl = name
                    break
                }
            }
            if (resources.getIdentifier(cleanTitle, "raw", packageName) != 0) {
                existingLyrics = cleanTitle
            }
        }

        val song = Song(
            id = if (isEditMode) songId else 0,
            title = title,
            artist = artistName,
            url = existingUrl,
            image = finalImage,
            isFavorite = 0,
            genre = genre,
            lyrics = existingLyrics
        )

        if (isEditMode) {
            db.updateSong(song)
            Toast.makeText(this, "Đã cập nhật dữ liệu! 🔄", Toast.LENGTH_SHORT).show()
            resetForm()
        } else {
            db.insertSong(song)
            Toast.makeText(this, "Đã thêm thành công! 🎧", Toast.LENGTH_SHORT).show()
            resetForm()
        }
        refreshList()
    }

    private fun resetForm() {
        isEditMode = false
        songId = -1
        edtTitle.text.clear()
        edtArtist.text.clear()
        edtImage.text.clear()
        btnAdd.text = "THÊM VÀO DATABASE"
        tvFormLabel.text = "Nhập thông tin bài hát mới"
        existingUrl = "raw_chiu_cach_minh_noi_thua"
        existingLyrics = ""
    }

    private fun refreshList() {
        adapter.updateList(db.getSongs())
    }

    private fun cleanStringForFileName(input: String): String {
        return input.lowercase(Locale.ROOT)
            .replace(" ", "_")
            .replace("á|à|ả|ã|ạ|ă|ắ|ằ|ẳ|ẵ|ặ|â|ấ|ầ|ẩ|ẫ|ậ".toRegex(), "a")
            .replace("é|è|ẻ|ẽ|ẹ|ê|ế|ề|ể|ễ|ệ".toRegex(), "e")
            .replace("í|ì|ỉ|ĩ|ị".toRegex(), "i")
            .replace("ó|ò|ỏ|õ|ọ|ô|ố|ồ|ổ|ỗ|ộ|ơ|ớ|ờ|ở|ỡ|ợ".toRegex(), "o")
            .replace("ú|ù|ủ|ũ|ụ|ư|ứ|ừ|ử|ữ|ự".toRegex(), "u")
            .replace("ý|ỳ|ỷ|ỹ|ỵ".toRegex(), "y")
            .replace("đ".toRegex(), "d")
            .replace("[^a-z0-9_]".toRegex(), "")
    }
}
