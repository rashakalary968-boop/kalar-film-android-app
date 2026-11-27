package com.deadcoder.kalarfilm.ui

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import coil.load
import com.deadcoder.kalarfilm.R
import com.deadcoder.kalarfilm.model.Movie

class MovieDetailActivity : AppCompatActivity() {

    @Suppress("DEPRECATION")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_movie_detail)

        val movie: Movie? = if (Build.VERSION.SDK_INT >= 33) {
            intent.getSerializableExtra("MOVIE_DATA", Movie::class.java)
        } else {
            intent.getSerializableExtra("MOVIE_DATA") as? Movie
        }

        movie?.let { item ->
            findViewById<TextView>(R.id.tvDetailTitle).text = item.title
            findViewById<TextView>(R.id.tvOriginalTitle).text = "${item.originalTitle} (${item.year})"
            findViewById<TextView>(R.id.tvDetailBadges).text =
                "★ ${item.rating} • ${item.quality} • ${item.subtitleLang}"
            findViewById<TextView>(R.id.tvDetailGenre).text = "${item.genre} | ${item.duration}"
            findViewById<TextView>(R.id.tvDescription).text = item.description
            findViewById<ImageView>(R.id.ivBackdrop).load(item.backdropUrl) { crossfade(true) }
            findViewById<ImageView>(R.id.ivDetailPoster).load(item.posterUrl) { crossfade(true) }
            findViewById<Button>(R.id.btnWatchNow).setOnClickListener {
                startActivity(
                    Intent(this, PlayerActivity::class.java)
                        .putExtra("STREAM_URL", item.streamUrl)
                        .putExtra("MOVIE_TITLE", item.title)
                )
            }
        }

        findViewById<View>(R.id.btnBack).setOnClickListener { finish() }
    }
}
