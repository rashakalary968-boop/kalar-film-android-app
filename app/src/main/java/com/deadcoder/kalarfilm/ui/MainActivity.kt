package com.deadcoder.kalarfilm.ui

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.deadcoder.kalarfilm.R
import com.deadcoder.kalarfilm.data.MovieRepository
import com.deadcoder.kalarfilm.model.Movie
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup

class MainActivity : AppCompatActivity() {

    private lateinit var adapter: MovieAdapter
    private lateinit var rvMovies: RecyclerView
    private lateinit var chipGroup: ChipGroup
    private lateinit var search: EditText
    private lateinit var appTitle: TextView
    private var allMovies: List<Movie> = emptyList()
    private var selectedCategory = "هەموو"
    private var searchQuery = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        rvMovies = findViewById(R.id.rvMovies)
        chipGroup = findViewById(R.id.chipGroupCategories)
        search = findViewById(R.id.etSearch)
        appTitle = findViewById(R.id.tvAppTitle)

        allMovies = MovieRepository.getMovies(this)
        setupRecyclerView()

        appTitle.setOnLongClickListener {
            startActivity(Intent(this, OwnerLoginActivity::class.java))
            true
        }

        setupCategories()
        setupSearch()
    }

    override fun onResume() {
        super.onResume()
        if (::adapter.isInitialized) {
            allMovies = MovieRepository.getMovies(this)
            filterMovies()
        }
    }

    private fun setupRecyclerView() {
        adapter = MovieAdapter(allMovies) { movie ->
            startActivity(
                Intent(this, MovieDetailActivity::class.java).putExtra("MOVIE_DATA", movie)
            )
        }
        rvMovies.layoutManager = GridLayoutManager(this, 2)
        rvMovies.adapter = adapter
    }

    private fun setupCategories() {
        val categories = listOf("هەموو", "فیلمەکان", "زنجیرەکان", "ئاکشن", "دراما")
        categories.forEachIndexed { index, category ->
            val chip = Chip(this).apply {
                text = category
                isCheckable = true
                isChecked = index == 0
                setOnClickListener {
                    selectedCategory = category
                    filterMovies()
                }
            }
            chipGroup.addView(chip)
        }
    }

    private fun setupSearch() {
        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                searchQuery = s?.toString()?.trim().orEmpty()
                filterMovies()
            }
            override fun afterTextChanged(s: Editable?) = Unit
        })
    }

    private fun filterMovies() {
        val filtered = allMovies.filter { movie ->
            val categoryMatch = selectedCategory == "هەموو" ||
                movie.category == selectedCategory ||
                movie.genre.contains(selectedCategory)
            val searchMatch = searchQuery.isEmpty() ||
                movie.title.contains(searchQuery, true) ||
                movie.originalTitle.contains(searchQuery, true)
            categoryMatch && searchMatch
        }
        adapter.updateList(filtered)
    }
}
