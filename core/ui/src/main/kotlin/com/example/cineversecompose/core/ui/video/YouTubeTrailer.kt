package com.example.cineversecompose.core.ui.video

import android.view.Gravity
import android.view.View
import android.widget.TextView
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.cineversecompose.core.ui.R
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView

/**
 * Tráiler con android-youtube-player (IFrame oficial dentro de un WebView).
 * Si el WebView del sistema no está disponible (se está actualizando, deshabilitado…),
 * la creación del View falla: en ese caso se muestra un texto en vez de crashear.
 */
@Composable
fun YouTubeTrailer(
    videoKey: String,
    modifier: Modifier = Modifier,
) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val unavailableText = stringResource(R.string.trailer_unavailable)

    AndroidView<View>(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .clip(MaterialTheme.shapes.large),
        factory = { context ->
            runCatching {
                YouTubePlayerView(context).apply {
                    lifecycle.addObserver(this)
                    addYouTubePlayerListener(
                        object : AbstractYouTubePlayerListener() {
                            override fun onReady(youTubePlayer: YouTubePlayer) {
                                // cueVideo: carga sin reproducir automáticamente.
                                youTubePlayer.cueVideo(videoKey, 0f)
                            }
                        },
                    )
                }
            }.getOrElse {
                TextView(context).apply {
                    text = unavailableText
                    gravity = Gravity.CENTER
                }
            }
        },
        onRelease = { view ->
            if (view is YouTubePlayerView) {
                lifecycle.removeObserver(view)
                view.release()
            }
        },
    )
}
