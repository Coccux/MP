package com.example.jopapisun.data

import com.example.jopapisun.data.network.ApiClient
import com.example.jopapisun.data.network.TrackDto
import com.example.jopapisun.model.Album
import com.example.jopapisun.model.Playlist
import com.example.jopapisun.model.Track
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*
import androidx.compose.ui.graphics.Color
import kotlin.random.Random

object MusicRepository {
    private val client = ApiClient.client

    // Цвета для обложек, если с бэка не пришла картинка
    private val coverColors = listOf(
        Color(0xFFE57373), Color(0xFFBA68C8), Color(0xFF4FC3F7),
        Color(0xFF81C784), Color(0xFFFFB74D)
    )

    // РЕАЛЬНЫЙ ЗАПРОС К БЭКЕНДУ ЧЕРЕЗ KTOR
    suspend fun loadTracksFromServer(): List<Track> {
        return try {
            // Идем на бэкенд по пути /tracks (как у тебя в доках)
            val response = client.get("/tracks")

            if (response.status == HttpStatusCode.OK) {
                val dtoList: List<TrackDto> = response.body()

                // Превращаем данные сервера в наши UI-модели
                dtoList.mapIndexed { index, dto ->
                    Track(
                        id = dto.id,
                        title = dto.title,
                        artist = dto.artist,
                        durationSeconds = dto.duration,
                        audioUrl = "${ApiClient.BASE_URL}${dto.fileUrl}", // Полная ссылка на mp3
                        coverUrl = dto.coverUrl,
                        coverColor = coverColors[index % coverColors.size],
                        isFavorite = false
                    )
                }
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    // Пока оставляем локальные методы для плейлистов, чтобы не сломать UI сразу.
    // Потом их тоже переведешь на suspend методы Ktor.
    private val _playlists = mutableListOf<Playlist>()
    private val _albums = mutableListOf<Album>()

    fun getPlaylists(): List<Playlist> = _playlists
    fun getAlbums(): List<Album> = _albums

    fun createPlaylist(name: String, author: String): Playlist {
        val newId = (_playlists.maxOfOrNull { it.id } ?: 200) + 1
        val newPlaylist = Playlist(newId, name, author, false, mutableListOf())
        _playlists.add(newPlaylist)
        return newPlaylist
    }

    fun addTrackToPlaylist(playlistId: Long, track: Track) {
        val playlist = _playlists.find { it.id == playlistId }
        if (playlist != null && playlist.tracks.none { it.id == track.id }) {
            playlist.tracks.add(track)
        }
    }
}