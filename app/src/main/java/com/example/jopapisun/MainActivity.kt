package com.example.jopapisun

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.jopapisun.data.MusicRepository
import com.example.jopapisun.model.Playlist
import com.example.jopapisun.presentation.components.AddToPlaylistDialog
import com.example.jopapisun.presentation.components.CreatePlaylistDialog
import com.example.jopapisun.presentation.screens.*
import com.example.jopapisun.presentation.state.MusicPlayerState

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                val context = LocalContext.current
                val playerState = remember { MusicPlayerState(context) }

                var currentScreen by remember { mutableIntStateOf(0) }
                var isAuthenticated by remember { mutableStateOf(false) }

                // ЗАПРОС К KTOR БЭКЕНДУ РАБОТАЕТ ТУТ:
                LaunchedEffect(Unit) {
                    playerState.allTracks = MusicRepository.loadTracksFromServer() // ИСПРАВЛЕНО
                    playerState.playlists = MusicRepository.getPlaylists()
                    playerState.albums = MusicRepository.getAlbums()
                }

                if (!isAuthenticated) {
                    AuthScreen(
                        onAuthSuccess = { isAuthenticated = true },
                        playerState = playerState
                    )
                    return@MaterialTheme
                }

                Scaffold(
                    bottomBar = {
                        NavigationBar {
                            NavigationBarItem(
                                icon = { Icon(Icons.Default.Home, contentDescription = null) },
                                label = { Text("Главная") },
                                selected = currentScreen == 0,
                                onClick = { currentScreen = 0 }
                            )
                            NavigationBarItem(
                                icon = { Icon(Icons.Default.Favorite, contentDescription = null) },
                                label = { Text("Избранное") },
                                selected = currentScreen == 1,
                                onClick = { currentScreen = 1 }
                            )
                            NavigationBarItem(
                                icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                                label = { Text("Настройки") },
                                selected = currentScreen == 2,
                                onClick = { currentScreen = 2 }
                            )
                            NavigationBarItem(
                                icon = { Icon(Icons.Default.Person, contentDescription = null) },
                                label = { Text("Профиль") },
                                selected = currentScreen == 3,
                                onClick = { currentScreen = 3 }
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
                        when (currentScreen) {
                            0 -> HomeScreen(playerState = playerState, context = context)
                            1 -> FavoritesScreen(playerState = playerState, context = context)
                            2 -> SettingsScreen(
                                playerState = playerState,
                                onLogout = { isAuthenticated = false },
                                onChangeAccount = { isAuthenticated = false }
                            )
                            3 -> ProfileScreen(
                                onLogout = { isAuthenticated = false },
                                playerState = playerState
                            )
                        }

                        Column(modifier = Modifier.align(Alignment.BottomCenter)) {
                            if (playerState.currentTrack != null && !playerState.isPlayerExpanded) {
                                MiniPlayer(playerState = playerState)
                            }
                        }
                    }
                }

                if (playerState.isPlayerExpanded) {
                    FullPlayerScreen(playerState = playerState)
                }

                if (playerState.showCreatePlaylistDialog) {
                    CreatePlaylistDialog(
                        onDismiss = { playerState.showCreatePlaylistDialog = false },
                        onCreate = { name -> playerState.createNewPlaylist(name) },
                        language = playerState.currentLanguage
                    )
                }

                if (playerState.showAddToPlaylistDialog) {
                    AddToPlaylistDialog(
                        playlists = playerState.playlists,
                        onDismiss = { playerState.showAddToPlaylistDialog = false },
                        onSelect = { playlist: Playlist -> playerState.addTrackToPlaylist(playlist) },
                        language = playerState.currentLanguage
                    )
                }
            }
        }
    }


    override fun onDestroy() {
        super.onDestroy()

    }
}