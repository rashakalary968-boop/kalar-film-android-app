package com.deadcoder.kalarfilm.ui

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.deadcoder.kalarfilm.R
import com.deadcoder.kalarfilm.data.MovieRepository
import com.deadcoder.kalarfilm.model.Movie

class OwnerPanelActivity : AppCompatActivity() {

    private lateinit var title: EditText
    private lateinit var stream: EditText
    private lateinit var poster: EditText
    private lateinit var year: EditText
    private lateinit var rating: EditText
    private lateinit var genre: EditText
    private lateinit var description: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_owner_panel)

        title = findViewById(R.id.etMovieTitle)
        stream = findViewById(R.id.etMovieStream)
        poster = findViewById(R.id.etMoviePoster)
        year = findViewById(R.id.etMovieYear)
        rating = findViewById(R.id.etMovieRating)
        genre = findViewById(R.id.etMovieGenre)
        description = findViewById(R.id.etMovieDescription)

        findViewById<Button>(R.id.btnSaveMovie).setOnClickListener { saveMovie() }
        findViewById<Button>(R.id.btnOwnerLogout).setOnClickListener { finish() }
    }

    private fun saveMovie() {
        val movieTitle = title.text?.toString()?.trim().orEmpty()
        val video = stream.text?.toString()?.trim().orEmpty()

        if (movieTitle.isBlank() || video.isBlank()) {
            title.error = if (movieTitle.isBlank()) "Required" else null
            stream.error = if (video.isBlank()) "Required" else null
            Toast.makeText(
                this,
                "ناوی فیلم و لینکی پەخشکردن پێویستن",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val validStream = video.startsWith("http://", true) ||
            video.startsWith("https://", true) ||
            video.startsWith("content://", true) ||
            video.startsWith("file://", true)

        if (!validStream) {
            stream.error = "Invalid URL"
            Toast.makeText(
                this,
                "لینکی ڤیدیۆ دەبێت بە http:// یان https:// دەست پێ بکات",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val yr = year.text?.toString()?.toIntOrNull()?.coerceIn(1888, 2100) ?: 2026
        val rt = rating.text?.toString()?.toDoubleOrNull()?.coerceIn(0.0, 10.0) ?: 0.0
        val resolvedPoster = MovieRepository.resolvePosterUrl(poster.text?.toString().orEmpty())
        val resolvedBackdrop = MovieRepository.resolveBackdropUrl(poster.text?.toString().orEmpty())
        val genreText = genre.text?.toString()?.trim().orEmpty().ifBlank { "فیلم" }

        MovieRepository.addMovie(
            this,
            Movie(
                id = "owner-${System.currentTimeMillis()}",
                title = movieTitle,
                originalTitle = movieTitle,
                year = yr,
                rating = rt,
                duration = "",
                category = "فیلمەکان",
                genre = genreText,
                quality = "Owner Upload",
                subtitleLang = "ژێرنووسی کوردی",
                posterUrl = resolvedPoster,
                backdropUrl = resolvedBackdrop,
                streamUrl = video,
                description = description.text?.toString()?.trim().orEmpty()
            )
        )

        Toast.makeText(
            this,
            "فیلم زیادکرا. لە پەڕەی سەرەکی دەردەکەوێت",
            Toast.LENGTH_LONG
        ).show()

        listOf(title, stream, poster, year, rating, genre, description).forEach { it.text.clear() }
    }
}
