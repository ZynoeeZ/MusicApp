package com.example.music

import android.content.Context
import android.media.MediaPlayer
import android.net.Uri
import com.example.music.models.Song

object PlayerManager {
    var mediaPlayer: MediaPlayer? = null
    var currentSong: Song? = null
    var isPlaying: Boolean = false
    var isRepeat: Boolean = false

    fun playSong(context: Context, song: Song) {
        // Nếu cùng bài hát và đang pause thì chỉ cần resume
        if (currentSong?.id == song.id && mediaPlayer != null) {
            mediaPlayer?.start()
            isPlaying = true
            return
        }

        mediaPlayer?.stop()
        mediaPlayer?.release()

        currentSong = song
        
        // Logic load nhạc linh hoạt từ thư mục raw
        val resId = when {
            song.url.startsWith("tiktok_") -> {
                context.resources.getIdentifier(song.url, "raw", context.packageName)
            }
            song.url.startsWith("raw_") -> {
                // Hỗ trợ cả định dạng cũ raw_tên_file
                val rawName = song.url.substring(4)
                context.resources.getIdentifier(rawName, "raw", context.packageName)
            }
            else -> 0
        }

        try {
            mediaPlayer = if (resId != 0) {
                MediaPlayer.create(context, resId)
            } else {
                // Nếu không phải file trong raw thì coi như là đường dẫn Uri/Url
                MediaPlayer.create(context, Uri.parse(song.url))
            }

            if (mediaPlayer == null) {
                // Trường hợp đặc biệt nếu create trả về null (VD file không tồn tại)
                isPlaying = false
                return
            }

            mediaPlayer?.isLooping = isRepeat
            mediaPlayer?.setOnCompletionListener {
                isPlaying = false
                // Bạn có thể thêm logic tự động chuyển bài ở đây
            }
            
            mediaPlayer?.start()
            isPlaying = true
        } catch (e: Exception) {
            e.printStackTrace()
            isPlaying = false
        }
    }

    fun pause() {
        mediaPlayer?.pause()
        isPlaying = false
    }

    fun resume() {
        mediaPlayer?.start()
        isPlaying = true
    }

    fun stop() {
        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null
        currentSong = null
        isPlaying = false
    }

    fun toggleRepeat() {
        isRepeat = !isRepeat
        mediaPlayer?.isLooping = isRepeat
    }
}
