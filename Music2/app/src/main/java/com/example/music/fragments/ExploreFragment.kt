package com.example.music.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.cardview.widget.CardView
import androidx.fragment.app.Fragment
import com.example.music.PlaylistActivity
import com.example.music.R

class ExploreFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_explore, container, false)

        // Ánh xạ các khu nhạc
        val cardTikTok = view.findViewById<CardView>(R.id.cardTikTok)
        val cardRemix = view.findViewById<CardView>(R.id.cardRemix)
        val cardBolero = view.findViewById<CardView>(R.id.cardBolero)
        val cardEDM = view.findViewById<CardView>(R.id.cardEDM)

        // Thiết lập sự kiện click để lọc theo đúng thể loại (Genre)
        cardTikTok.setOnClickListener { openPlaylist("Tiktok") }
        cardRemix.setOnClickListener { openPlaylist("Remix") }
        cardBolero.setOnClickListener { openPlaylist("Bolero") }
        cardEDM.setOnClickListener { openPlaylist("EDM") }

        return view
    }

    private fun openPlaylist(genre: String) {
        val intent = Intent(requireContext(), PlaylistActivity::class.java)
        // Truyền tên khu nhạc sang Activity hiển thị danh sách
        intent.putExtra("GENRE_NAME", genre)
        startActivity(intent)
    }
}