package com.deadcoder.kalarfilm.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.deadcoder.kalarfilm.R
import com.deadcoder.kalarfilm.model.Movie

class MovieAdapter(
    private var movies: List<Movie>,
    private val onMovieClick: (Movie) -> Unit
) : RecyclerView.Adapter<MovieAdapter.MovieViewHolder>() {

    class MovieViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val title: TextView = itemView.findViewById(R.id.tvTitle)
        val meta: TextView = itemView.findViewById(R.id.tvMeta)
        val rating: TextView = itemView.findViewById(R.id.tvRating)
        val quality: TextView = itemView.findViewById(R.id.tvQuality)
        val poster: ImageView = itemView.findViewById(R.id.ivPoster)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MovieViewHolder =
        MovieViewHolder(
            LayoutInflater.from(parent.context).inflate(R.layout.item_movie, parent, false)
        )

    override fun onBindViewHolder(holder: MovieViewHolder, position: Int) {
        val movie = movies[position]
        holder.title.text = movie.title
        holder.meta.text = "${movie.year} • ${movie.genre}"
        holder.rating.text = "★ ${movie.rating}"
        holder.quality.text = movie.quality
        holder.poster.load(movie.posterUrl) { crossfade(true) }
        holder.itemView.setOnClickListener { onMovieClick(movie) }
    }

    override fun getItemCount(): Int = movies.size

    fun updateList(newList: List<Movie>) {
        movies = newList
        notifyDataSetChanged()
    }
}
