package com.deadcoder.kalarfilm.ui

import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.deadcoder.kalarfilm.R

class PlayerActivity : AppCompatActivity() {

    private var player: ExoPlayer? = null
    private lateinit var playerView: PlayerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_player)

        playerView = findViewById(R.id.playerView)
        hideSystemBars()

        findViewById<TextView>(R.id.tvPlayerTitle).text =
            intent.getStringExtra("MOVIE_TITLE").orEmpty()
        findViewById<View>(R.id.btnClosePlayer).setOnClickListener { finish() }

        val streamUrl = intent.getStringExtra("STREAM_URL")?.trim().orEmpty()
        if (streamUrl.isNotEmpty()) {
            initializePlayer(streamUrl)
        } else {
            Toast.makeText(this, "لینکی ڤیدیۆ بەردەست نییە", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun initializePlayer(url: String) {
        player = ExoPlayer.Builder(this).build().also { exo ->
            playerView.player = exo
            exo.addListener(object : Player.Listener {
                override fun onPlayerError(error: PlaybackException) {
                    Toast.makeText(
                        this@PlayerActivity,
                        "کێشەیەک لە پەخشکردنی ڤیدیۆکەدا هەیە",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
            exo.setMediaItem(MediaItem.fromUri(url))
            exo.prepare()
            exo.playWhenReady = true
        }
    }

    private fun hideSystemBars() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.systemBars())
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }

    override fun onStop() {
        super.onStop()
        player?.release()
        player = null
    }
}
