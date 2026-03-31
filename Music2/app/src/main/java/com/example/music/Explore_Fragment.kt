package com.example.music

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.cardview.widget.CardView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.music.db.DBHelper

class ExploreFragment : Fragment() {

    private lateinit var db: DBHelper
    private lateinit var rvRankingSongs: RecyclerView
    private lateinit var rcvArtist: RecyclerView
    private lateinit var rcvForYou: RecyclerView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_explore, container, false)

        db = DBHelper(requireContext())
        rvRankingSongs = view.findViewById(R.id.rvRankingSongs)
        rcvArtist = view.findViewById(R.id.rcvArtist)
        rcvForYou = view.findViewById(R.id.rcvForYou)

        // Cài đặt click mở đúng Activity riêng cho từng mục
        view.findViewById<CardView>(R.id.cardTikTok)?.setOnClickListener { 
            startActivity(Intent(requireContext(), TiktokPlaylistActivity::class.java)) 
        }
        view.findViewById<CardView>(R.id.cardRemix)?.setOnClickListener { 
            startActivity(Intent(requireContext(), RemixPlaylistActivity::class.java)) 
        }
        view.findViewById<CardView>(R.id.cardBolero)?.setOnClickListener { 
            startActivity(Intent(requireContext(), BoleroPlaylistActivity::class.java)) 
        }
        view.findViewById<CardView>(R.id.cardEDM)?.setOnClickListener { 
            startActivity(Intent(requireContext(), EdmPlaylistActivity::class.java)) 
        }

        setupRankingList()
        setupArtistList()
        setupForYouList()

        return view
    }

    private fun setupRankingList() {
        val songs = db.getSongs()
            .distinctBy { it.title.lowercase().replace(" ", "") }
            .filter { it.title != "Chiucachminhnoithua" }

        val topSongs = songs.take(2)
        
        val adapter = SearchAdapter(topSongs) { song ->
            db.recordClick(song.genre)
            PlayerManager.playSong(requireContext(), song)
            (activity as? MainActivity)?.updateMiniPlayerVisibility()
            setupForYouList()
        }
        rvRankingSongs.layoutManager = LinearLayoutManager(requireContext())
        rvRankingSongs.adapter = adapter
    }

    private fun setupForYouList() {
        val recommendedSongs = db.getRecommendedSongs()
        val adapter = ForYouAdapter(recommendedSongs) { song ->
            db.recordClick(song.genre)
            PlayerManager.playSong(requireContext(), song)
            (activity as? MainActivity)?.updateMiniPlayerVisibility()
            setupForYouList()
        }
        rcvForYou.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        rcvForYou.adapter = adapter
    }

    private fun setupArtistList() {
        val artists = listOf(
            com.example.music.models.Artist(1, "Rhyder", "ic_ryher"),
            com.example.music.models.Artist(2, "HIEUTHUHAI", "ic_profile")
        )
        val adapter = ArtistAdapter(artists) { artist ->
             val intent = when(artist.name) {
                 "Rhyder" -> Intent(requireContext(), RhyderActivity::class.java)
                 "HIEUTHUHAI" -> Intent(requireContext(), HieuThuHaiActivity::class.java)
                 else -> Intent(requireContext(), TiktokPlaylistActivity::class.java)
             }
             startActivity(intent)
        }
        rcvArtist.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        rcvArtist.adapter = adapter
    }

    override fun onResume() {
        super.onResume()
        setupRankingList()
        setupForYouList()
    }
}