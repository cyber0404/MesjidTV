package com.cyber004.masjidkutv.ui.components

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.SurfaceTexture
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.view.Surface
import android.view.TextureView
import android.view.ViewGroup
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import java.io.File

@Composable
fun LocalVideoPlayerView(
    videoPath: String,
    modifier: Modifier = Modifier,
    isMuted: Boolean = true,
    isLooping: Boolean = true,
    volume: Float = 1.0f,
    onCompletion: () -> Unit = {},
    onError: () -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val videoFile = remember(videoPath) {
        if (videoPath.isNotBlank()) File(videoPath) else null
    }

    if (videoFile == null || !videoFile.exists() || !videoFile.isFile) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(Color.Black)
        )
        return
    }

    var mediaPlayerRef by remember { mutableStateOf<MediaPlayer?>(null) }
    var surfaceRef by remember { mutableStateOf<Surface?>(null) }
    var textureViewRef by remember { mutableStateOf<TextureView?>(null) }

    val shouldLoop by rememberUpdatedState(isLooping)
    val muteSetting by rememberUpdatedState(isMuted)
    val targetVolume by rememberUpdatedState(volume)
    val currentOnCompletion by rememberUpdatedState(onCompletion)
    val currentOnError by rememberUpdatedState(onError)

    fun releasePlayer() {
        try {
            mediaPlayerRef?.let { mp ->
                if (mp.isPlaying) mp.stop()
                mp.reset()
                mp.release()
            }
        } catch (_: Exception) {}
        mediaPlayerRef = null
        try {
            surfaceRef?.release()
        } catch (_: Exception) {}
        surfaceRef = null
    }

    fun applyCenterCropTransform(tv: TextureView, videoWidth: Float, videoHeight: Float) {
        val width = tv.width.toFloat()
        val height = tv.height.toFloat()
        if (videoWidth > 0f && videoHeight > 0f && width > 0f && height > 0f) {
            val scaleX = width / videoWidth
            val scaleY = height / videoHeight
            val maxScale = Math.max(scaleX, scaleY)
            val scaledWidth = videoWidth * maxScale
            val scaledHeight = videoHeight * maxScale

            val matrix = android.graphics.Matrix()
            matrix.setScale(scaledWidth / width, scaledHeight / height, width / 2f, height / 2f)
            tv.setTransform(matrix)
        }
    }

    fun startOrRestartPlayer(tv: TextureView, st: SurfaceTexture) {
        releasePlayer()
        val surface = Surface(st)
        surfaceRef = surface
        try {
            val mp = MediaPlayer().apply {
                setDataSource(tv.context, Uri.fromFile(videoFile))
                setSurface(surface)
                this.isLooping = shouldLoop
                val actualVol = if (muteSetting) 0f else targetVolume.coerceIn(0f, 1f)
                setVolume(actualVol, actualVol)
                setOnPreparedListener { player ->
                    applyCenterCropTransform(tv, player.videoWidth.toFloat(), player.videoHeight.toFloat())
                    try {
                        player.start()
                    } catch (_: Exception) {}
                }
                setOnCompletionListener {
                    if (!shouldLoop) {
                        currentOnCompletion()
                    }
                }
                setOnErrorListener { _, _, _ ->
                    // Auto-recover from standby/codec errors if TextureView is still available
                    tv.postDelayed({
                        val availableSt = tv.surfaceTexture
                        if (tv.isAvailable && availableSt != null) {
                            startOrRestartPlayer(tv, availableSt)
                        } else {
                            currentOnError()
                        }
                    }, 1200)
                    true
                }
                prepareAsync()
            }
            mediaPlayerRef = mp
        } catch (_: Exception) {
            currentOnError()
        }
    }

    fun ensurePlayingOnWake() {
        val tv = textureViewRef ?: return
        val mp = mediaPlayerRef
        if (mp != null) {
            try {
                if (!mp.isPlaying) {
                    val actualVol = if (muteSetting) 0f else targetVolume.coerceIn(0f, 1f)
                    mp.setVolume(actualVol, actualVol)
                    mp.start()
                    return
                }
                return
            } catch (_: Exception) {
                // MediaPlayer in invalid/stalled state after standby -> recreate
            }
        }
        val st = tv.surfaceTexture
        if (tv.isAvailable && st != null) {
            startOrRestartPlayer(tv, st)
        }
    }

    // Resume / recreate MediaPlayer when Activity resumes or TV screen turns back ON from standby
    DisposableEffect(lifecycleOwner, context, videoPath) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> {
                    try {
                        mediaPlayerRef?.let { mp ->
                            if (mp.isPlaying) mp.pause()
                        }
                    } catch (_: Exception) {}
                }
                Lifecycle.Event.ON_RESUME -> {
                    textureViewRef?.postDelayed({ ensurePlayingOnWake() }, 300)
                }
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)

        val screenReceiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                if (intent?.action == Intent.ACTION_SCREEN_ON || intent?.action == Intent.ACTION_USER_PRESENT) {
                    textureViewRef?.postDelayed({ ensurePlayingOnWake() }, 400)
                }
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_USER_PRESENT)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(screenReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("DEPRECATION")
            context.registerReceiver(screenReceiver, filter)
        }

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            try {
                context.unregisterReceiver(screenReceiver)
            } catch (_: Exception) {}
            releasePlayer()
            textureViewRef = null
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                TextureView(ctx).apply {
                    textureViewRef = this
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                        override fun onSurfaceTextureAvailable(st: SurfaceTexture, width: Int, height: Int) {
                            startOrRestartPlayer(this@apply, st)
                        }

                        override fun onSurfaceTextureSizeChanged(st: SurfaceTexture, width: Int, height: Int) {
                            mediaPlayerRef?.let { mp ->
                                try {
                                    applyCenterCropTransform(this@apply, mp.videoWidth.toFloat(), mp.videoHeight.toFloat())
                                } catch (_: Exception) {}
                            }
                        }

                        override fun onSurfaceTextureDestroyed(st: SurfaceTexture): Boolean {
                            releasePlayer()
                            return true
                        }

                        override fun onSurfaceTextureUpdated(st: SurfaceTexture) {}
                    }
                }
            },
            update = { tv ->
                textureViewRef = tv
                mediaPlayerRef?.let { mp ->
                    try {
                        val actualVol = if (muteSetting) 0f else targetVolume.coerceIn(0f, 1f)
                        mp.setVolume(actualVol, actualVol)
                    } catch (_: Exception) {}
                }
            }
        )
    }
}
