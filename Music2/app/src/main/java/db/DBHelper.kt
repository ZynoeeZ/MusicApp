package com.example.music.db

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.music.models.Song

class DBHelper(context: Context) :
    SQLiteOpenHelper(context, "MusicDB", null, 4) { // Version 4

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE songs(
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT,
                artist TEXT,
                url TEXT,
                image TEXT,
                genre TEXT,
                lyrics TEXT
            )
        """)

        db.execSQL("""
            CREATE TABLE favorites(
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                song_id INTEGER
            )
        """)
        
        db.execSQL("""
            CREATE TABLE song_clicks(
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                genre TEXT,
                timestamp DATETIME DEFAULT CURRENT_TIMESTAMP
            )
        """)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE songs ADD COLUMN genre TEXT DEFAULT ''")
        }
        if (oldVersion < 3) {
            db.execSQL("CREATE TABLE song_clicks(id INTEGER PRIMARY KEY AUTOINCREMENT, genre TEXT, timestamp DATETIME DEFAULT CURRENT_TIMESTAMP)")
        }
        if (oldVersion < 4) {
            db.execSQL("ALTER TABLE songs ADD COLUMN lyrics TEXT DEFAULT ''")
        }
    }

    fun insertSong(song: Song) {
        val db = writableDatabase
        val cv = ContentValues()
        cv.put("title", song.title)
        cv.put("artist", song.artist)
        cv.put("url", song.url)
        cv.put("image", song.image)
        cv.put("genre", song.genre)
        cv.put("lyrics", song.lyrics)
        db.insert("songs", null, cv)
    }

    fun updateSong(song: Song) {
        val db = writableDatabase
        val cv = ContentValues()
        cv.put("title", song.title)
        cv.put("artist", song.artist)
        cv.put("url", song.url)
        cv.put("image", song.image)
        cv.put("genre", song.genre)
        cv.put("lyrics", song.lyrics)
        db.update("songs", cv, "id=?", arrayOf(song.id.toString()))
    }

    fun deleteSong(songId: Int) {
        val db = writableDatabase
        // Xóa khỏi bảng favorites trước để tránh lỗi ràng buộc (nếu có)
        db.delete("favorites", "song_id=?", arrayOf(songId.toString()))
        // Xóa bài hát
        db.delete("songs", "id=?", arrayOf(songId.toString()))
    }

    fun getSongs(): MutableList<Song> {
        val list = mutableListOf<Song>()
        val db = readableDatabase
        val cursor = db.rawQuery("""
            SELECT songs.*, (SELECT COUNT(*) FROM favorites WHERE favorites.song_id = songs.id) as isFav 
            FROM songs ORDER BY id DESC
        """, null)
        while (cursor.moveToNext()) {
            list.add(Song(
                cursor.getInt(0), 
                cursor.getString(1), 
                cursor.getString(2), 
                cursor.getString(3), 
                cursor.getString(4), 
                if (cursor.getInt(7) > 0) 1 else 0,
                cursor.getString(5),
                cursor.getString(6)
            ))
        }
        cursor.close()
        return list
    }

    fun getFavorites(): MutableList<Song> {
        val list = mutableListOf<Song>()
        val db = readableDatabase
        val cursor = db.rawQuery("""
            SELECT songs.*, 1 as isFav
            FROM songs
            JOIN favorites ON songs.id = favorites.song_id
        """, null)
        while (cursor.moveToNext()) {
            list.add(Song(
                cursor.getInt(0), cursor.getString(1), cursor.getString(2), cursor.getString(3), cursor.getString(4),
                1, cursor.getString(5), cursor.getString(6)
            ))
        }
        cursor.close()
        return list
    }
    
    fun getSongsByGenre(genre: String): MutableList<Song> {
        val list = mutableListOf<Song>()
        val db = readableDatabase
        val cursor = db.rawQuery("""
            SELECT songs.*, (SELECT COUNT(*) FROM favorites WHERE favorites.song_id = songs.id) as isFav 
            FROM songs WHERE genre = ?
        """, arrayOf(genre))
        while (cursor.moveToNext()) {
            list.add(Song(
                cursor.getInt(0), cursor.getString(1), cursor.getString(2), cursor.getString(3), cursor.getString(4),
                if (cursor.getInt(7) > 0) 1 else 0, cursor.getString(5), cursor.getString(6)
            ))
        }
        cursor.close()
        return list
    }

    fun getRecommendedSongs(): List<Song> {
        val mostGenre = getMostListenedGenre()
        val db = readableDatabase
        val query = if (mostGenre != null) "SELECT songs.*, (SELECT COUNT(*) FROM favorites WHERE favorites.song_id = songs.id) as isFav FROM songs WHERE genre = ? ORDER BY RANDOM() LIMIT 10"
                    else "SELECT songs.*, (SELECT COUNT(*) FROM favorites WHERE favorites.song_id = songs.id) as isFav FROM songs ORDER BY RANDOM() LIMIT 10"
        val cursor = db.rawQuery(query, if (mostGenre != null) arrayOf(mostGenre) else null)
        val list = mutableListOf<Song>()
        while (cursor.moveToNext()) {
            list.add(Song(
                cursor.getInt(0), cursor.getString(1), cursor.getString(2), cursor.getString(3), cursor.getString(4),
                if (cursor.getInt(7) > 0) 1 else 0, cursor.getString(5), cursor.getString(6)
            ))
        }
        cursor.close()
        return list
    }

    fun recordClick(genre: String) {
        if (genre.isEmpty()) return
        val db = writableDatabase
        val cv = ContentValues()
        cv.put("genre", genre)
        db.insert("song_clicks", null, cv)
    }

    fun getMostListenedGenre(): String? {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT genre, COUNT(*) as count FROM song_clicks GROUP BY genre ORDER BY count DESC LIMIT 1", null)
        var genre: String? = null
        if (cursor.moveToFirst()) genre = cursor.getString(0)
        cursor.close()
        return genre
    }

    fun addFavorite(songId: Int) {
        val db = writableDatabase
        val cv = ContentValues()
        cv.put("song_id", songId)
        db.insert("favorites", null, cv)
    }

    fun removeFavorite(songId: Int) {
        val db = writableDatabase
        db.delete("favorites", "song_id=?", arrayOf(songId.toString()))
    }
}
