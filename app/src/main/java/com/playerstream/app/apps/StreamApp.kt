package com.playerstream.app.apps

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import com.playerstream.app.R
import com.playerstream.app.ui.theme.PsColors

enum class StreamApp(
    val id: String,
    @StringRes val label: Int,
    @StringRes val subtitle: Int,
    val packages: List<String>,
    val isVideo: Boolean,
    val accent: Color,
) {
    GOOGLE("google", R.string.app_google, R.string.app_google_sub, emptyList(), false, PsColors.Google),
    MAPS("maps", R.string.app_maps, R.string.app_maps_sub, listOf("com.google.android.apps.maps"), false, PsColors.Maps),
    YOUTUBE("youtube", R.string.app_youtube, R.string.app_youtube_sub, listOf("com.google.android.youtube"), true, PsColors.YouTube),
    YOUTUBE_MUSIC(
        "ytmusic", R.string.app_ytmusic, R.string.app_ytmusic_sub,
        listOf("com.google.android.apps.youtube.music"), false, PsColors.YouTubeMusic,
    ),
    NETFLIX("netflix", R.string.app_netflix, R.string.app_netflix_sub, listOf("com.netflix.mediaclient"), true, PsColors.Netflix),
    TIKTOK(
        "tiktok", R.string.app_tiktok, R.string.app_tiktok_sub,
        listOf("com.ss.android.ugc.trill", "com.zhiliaoapp.musically"), true, PsColors.TikTok,
    );

    companion object {
        fun fromId(id: String): StreamApp? = entries.firstOrNull { it.id == id }
    }
}
