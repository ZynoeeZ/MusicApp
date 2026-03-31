package com.example.music

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.music.db.DBHelper
import com.example.music.models.Song

class FavoriteFragment : Fragment() {

    private lateinit var db: DBHelper
    private lateinit var adapter: PlaylistAdapter
    private lateinit var favoriteSongs: MutableList<Song>

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.activity_favorite, container, false)

        db = DBHelper(requireContext())

        val recycler = view.findViewById<RecyclerView>(R.id.recyclerFav)
        recycler.layoutManager = LinearLayoutManager(requireContext())

        favoriteSongs = db.getFavorites().toMutableList()
        
        // Sử dụng PlaylistAdapter để có giao diện danh sách ngang chuyên nghiệp hơn
        adapter = PlaylistAdapter(favoriteSongs) { song ->
            PlayerManager.playSong(requireContext(), song)
            (activity as? MainActivity)?.updateMiniPlayerVisibility()
            // Cập nhật lại UI để hiện icon đang phát
            adapter.notifyDataSetChanged()
        }
        recycler.adapter = adapter

        // Thêm tính năng vuốt để xóa bài hát khỏi danh sách yêu thích
        val swipe = ItemTouchHelper(object :
            ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {

            override fun onMove(
                r: RecyclerView,
                v: RecyclerView.ViewHolder,
                t: RecyclerView.ViewHolder
            ): Boolean = false

            override fun onSwiped(holder: RecyclerView.ViewHolder, dir: Int) {
                val position = holder.adapterPosition
                val song = favoriteSongs[position]

                db.removeFavorite(song.id)
                favoriteSongs.removeAt(position)
                adapter.notifyItemRemoved(position)
                
                // Cập nhật lại Mini Player nếu bài đang xóa là bài đang phát
                (activity as? MainActivity)?.updateMiniPlayerVisibility()
            }
        })

        swipe.attachToRecyclerView(recycler)

        return view
    }

    override fun onResume() {
        super.onResume()
        // Làm mới danh sách khi quay lại tab Yêu thích
        favoriteSongs.clear()
        favoriteSongs.addAll(db.getFavorites())
        adapter.notifyDataSetChanged()
    }
}