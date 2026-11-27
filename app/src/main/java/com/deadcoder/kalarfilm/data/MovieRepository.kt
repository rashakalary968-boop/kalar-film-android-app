package com.deadcoder.kalarfilm.data

import android.content.Context
import com.deadcoder.kalarfilm.model.Movie
import org.json.JSONArray
import org.json.JSONObject

object MovieRepository {

    private const val DEFAULT_POSTER_URL =
        "https://images.unsplash.com/photo-1536440136628-849c177e76a1?w=600&q=80"

    private const val DEFAULT_BACKDROP_URL =
        "https://images.unsplash.com/photo-1489599849927-2ee91cede3ba?w=1200&q=80"

    private fun sampleMovies(): List<Movie> = listOf(
        Movie(
            id = "1",
            title = "تێرسە پۆڵاینەکان",
            originalTitle = "Tears of Steel",
            year = 2024,
            rating = 8.4,
            duration = "١ کاتژمێر و ٤٥ خولەک",
            category = "فیلمەکان",
            genre = "ئاکشن • خەیاڵی زانستی",
            quality = "1080p WEB-DL",
            subtitleLang = "ژێرنووسی کوردی",
            posterUrl = DEFAULT_POSTER_URL,
            backdropUrl = DEFAULT_BACKDROP_URL,
            streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4",
            description = "لە داهاتوویەکی نزیکدا لە شاری ئەمستردام، کۆمەڵێک جەنگاوەر و زانا هەوڵ دەدەن ڕێگری لە داگیرکاریی ڕۆبۆتە زیرەکەکان بکەن و ڕابردوو چاک بکەنەوە."
        ),
        Movie(
            id = "2",
            title = "خەونی بیابان",
            originalTitle = "Sintel",
            year = 2025,
            rating = 8.8,
            duration = "٢ کاتژمێر و ١٠ خولەک",
            category = "فیلمەکان",
            genre = "دراما • سەرکێشی",
            quality = "4K HDR",
            subtitleLang = "ژێرنووسی کوردی",
            posterUrl = "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?w=600&q=80",
            backdropUrl = "https://images.unsplash.com/photo-1509198397868-475647b2a1e5?w=1200&q=80",
            streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4",
            description = "کچێکی گەنج بە ناوی سینتێل گەشتێکی سەخت و مەترسیدار دەست پێدەکات بە ناو چیا و بیابانەکاندا بۆ دۆزینەوەی هاوڕێ بچووکەکەی."
        ),
        Movie(
            id = "3",
            title = "شەوانی تەمومژ",
            originalTitle = "Big Buck Bunny",
            year = 2024,
            rating = 7.9,
            duration = "١ کاتژمێر و ٥٥ خولەک",
            category = "زنجیرەکان",
            genre = "دراما • نهێنی",
            quality = "1080p",
            subtitleLang = "ژێرنووسی کوردی",
            posterUrl = "https://images.unsplash.com/photo-1440404653325-ab127d49abc1?w=600&q=80",
            backdropUrl = "https://images.unsplash.com/photo-1478720568477-152d9b164e26?w=1200&q=80",
            streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
            description = "چیرۆکی گوندێکی ئارام کە نهێنییەکی کۆن ژیانی دانیشتووانەکەی دەگۆڕێت و هەمووان ناچار دەکات ڕووبەڕووی ڕاستییەکان ببنەوە."
        ),
        Movie(
            id = "4",
            title = "هێڵی سوور",
            originalTitle = "Elephants Dream",
            year = 2023,
            rating = 8.1,
            duration = "٢ کاتژمێر و ٠٥ خولەک",
            category = "ئاکشن",
            genre = "ئاکشن • هەستبزوێن",
            quality = "1080p BluRay",
            subtitleLang = "ژێرنووسی کوردی",
            posterUrl = "https://images.unsplash.com/photo-1509347528160-9a9e33742cdb?w=600&q=80",
            backdropUrl = "https://images.unsplash.com/photo-1517604931442-7e0c8ed2963c?w=1200&q=80",
            streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
            description = "دوو هاوڕێ لە ناو جیهانێکی ئاڵۆز و پڕ لە مەترسیدا دەبێت بڕیارێکی چارەنووسساز بدەن پێش ئەوەی کات بەسەر بچێت."
        )
    )

    private const val PREFS = "kalar_film_owner_movies"
    private const val KEY_MOVIES = "added_movies_json"

    fun resolvePosterUrl(rawUrl: String): String {
        val trimmed = rawUrl.trim()
        return if (trimmed.startsWith("http://", true) || trimmed.startsWith("https://", true)) {
            trimmed
        } else {
            DEFAULT_POSTER_URL
        }
    }

    fun resolveBackdropUrl(rawUrl: String): String {
        val trimmed = rawUrl.trim()
        return if (trimmed.startsWith("http://", true) || trimmed.startsWith("https://", true)) {
            trimmed
        } else {
            DEFAULT_BACKDROP_URL
        }
    }

    fun getMovies(context: Context? = null): List<Movie> {
        val base = sampleMovies()
        if (context == null) return base
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_MOVIES, "[]") ?: "[]"
        val added = runCatching {
            val array = JSONArray(raw)
            (0 until array.length()).mapNotNull { i ->
                val o = array.optJSONObject(i) ?: return@mapNotNull null
                val titleVal = o.optString("title").trim()
                val streamVal = o.optString("streamUrl").trim()
                if (titleVal.isEmpty() || streamVal.isEmpty()) return@mapNotNull null
                val rawPoster = o.optString("posterUrl", "")
                val rawBackdrop = o.optString("backdropUrl", rawPoster)
                Movie(
                    id = o.optString("id", "owner-$i"),
                    title = titleVal,
                    originalTitle = o.optString("originalTitle", titleVal).ifBlank { titleVal },
                    year = o.optInt("year", 2026).coerceIn(1888, 2100),
                    rating = o.optDouble("rating", 0.0).coerceIn(0.0, 10.0),
                    duration = o.optString("duration", ""),
                    category = o.optString("category", "فیلمەکان").ifBlank { "فیلمەکان" },
                    genre = o.optString("genre", "فیلم").ifBlank { "فیلم" },
                    quality = o.optString("quality", "HD").ifBlank { "HD" },
                    subtitleLang = o.optString("subtitleLang", "ژێرنووسی کوردی"),
                    posterUrl = resolvePosterUrl(rawPoster),
                    backdropUrl = resolveBackdropUrl(rawBackdrop),
                    streamUrl = streamVal,
                    description = o.optString("description", "")
                )
            }
        }.getOrDefault(emptyList())
        return base + added
    }

    fun addMovie(context: Context, movie: Movie) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val array = runCatching {
            JSONArray(prefs.getString(KEY_MOVIES, "[]") ?: "[]")
        }.getOrElse { JSONArray() }
        val o = JSONObject().apply {
            put("id", movie.id)
            put("title", movie.title)
            put("originalTitle", movie.originalTitle)
            put("year", movie.year)
            put("rating", movie.rating)
            put("duration", movie.duration)
            put("category", movie.category)
            put("genre", movie.genre)
            put("quality", movie.quality)
            put("subtitleLang", movie.subtitleLang)
            put("posterUrl", resolvePosterUrl(movie.posterUrl))
            put("backdropUrl", resolveBackdropUrl(movie.backdropUrl))
            put("streamUrl", movie.streamUrl)
            put("description", movie.description)
        }
        array.put(o)
        prefs.edit().putString(KEY_MOVIES, array.toString()).apply()
    }
}
