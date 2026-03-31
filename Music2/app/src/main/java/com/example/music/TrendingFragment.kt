package com.example.music

import android.os.Bundle
import android.view.*
import androidx.fragment.app.Fragment
import androidx.viewpager2.widget.ViewPager2
import com.example.music.db.DBHelper
import com.example.music.models.Song

class TrendingFragment : Fragment() {

    private lateinit var db: DBHelper
    private lateinit var adapter: SongAdapter
    private lateinit var originalList: MutableList<Song>
    private lateinit var viewPager: ViewPager2

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_trending, container, false)

        db = DBHelper(requireContext())
        viewPager = view.findViewById(R.id.viewPagerSongs)

        originalList = db.getSongs().toMutableList()
        adapter = SongAdapter(originalList)
        
        viewPager.adapter = adapter
        viewPager.orientation = ViewPager2.ORIENTATION_VERTICAL

        // Logic tự động phát nhạc khi lướt (TikTok Style)
        viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                if (position >= 0 && position < originalList.size) {
                    val songToPlay = originalList[position]
                    PlayerManager.playSong(requireContext(), songToPlay)
                    // Cập nhật trạng thái nút Play/Pause trên toàn bộ danh sách
                    adapter.notifyDataSetChanged()
                }
            }
        })

        return view
    }

    override fun onResume() {
        super.onResume()
        originalList = db.getSongs().toMutableList()
        adapter.updateData(originalList)
        
        // Tự động phát bài đầu tiên ngay khi vào màn hình
        if (originalList.isNotEmpty() && PlayerManager.currentSong == null) {
            val firstSong = originalList[0]
            PlayerManager.playSong(requireContext(), firstSong)
            adapter.notifyDataSetChanged()
        }
    }
}