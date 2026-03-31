package com.example.music

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.music.db.DBHelper
import com.example.music.models.Song

class ArtistPlaylistFragment : Fragment() {

    companion object {
        fun newInstance(artistName: String): ArtistPlaylistFragment {
            val args = Bundle()
            args.putString("ARTIST_NAME", artistName)
            val fragment = ArtistPlaylistFragment()
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Sử dụng layout activity_trending đã được cập nhật
        val view = inflater.inflate(R.layout.activity_trending, container, false)

        val artistName = arguments?.getString("ARTIST_NAME") ?: ""

        // Sửa lỗi ID không tồn tại
        val txtTitle = view.findViewById<TextView>(R.id.tv_trending_title)
        txtTitle.text = "Nhạc của $artistName"
        txtTitle.visibility = View.VISIBLE

        // Khởi tạo db
        val db = DBHelper(requireContext())

        val recycler = view.findViewById<RecyclerView>(R.id.recyclerTrending)
        recycler.layoutManager = LinearLayoutManager(requireContext())

        // Lấy danh sách nhạc và lọc theo tên ca sĩ
        val allSongs = db.getSongs()
        val artistSongs = allSongs.filter { it.artist.contains(artistName, ignoreCase = true) }

        // Hiển thị danh sách
        val adapter = SongAdapter(artistSongs)
        recycler.adapter = adapter

        return view
    }
}