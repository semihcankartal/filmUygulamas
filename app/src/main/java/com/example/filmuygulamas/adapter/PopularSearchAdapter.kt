package com.example.filmuygulamas.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil.load
import coil.transform.CircleCropTransformation
import com.example.filmuygulamas.Constants
import com.example.filmuygulamas.R
import com.example.filmuygulamas.databinding.ItemPopularSearchBinding
import com.example.filmuygulamas.model.Movie

class PopularSearchAdapter(
    private var movies: List<Movie>,
    private val onItemClick: (Movie) -> Unit
) : RecyclerView.Adapter<PopularSearchAdapter.PopularSearchViewHolder>() {

    inner class PopularSearchViewHolder(private val binding: ItemPopularSearchBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(movie: Movie) {
            binding.apply {
                textViewTitle.text = movie.title
                
                // Subtitle: Release year or "N/A"
                val year = movie.releaseDate?.take(4) ?: "N/A"
                textViewSubtitle.text = "$year"

                movie.posterPath?.let { path ->
                    imageViewPoster.load("${Constants.IMAGE_BASE_URL_W185}$path") {
                        crossfade(true)
                        transformations(CircleCropTransformation())
                        placeholder(R.drawable.ic_launcher_background)
                        error(R.drawable.ic_launcher_background)
                    }
                } ?: run {
                    imageViewPoster.setImageResource(R.drawable.ic_launcher_background)
                }

                root.setOnClickListener {
                    onItemClick(movie)
                }
            }
        }
    }

    fun updateMovies(newMovies: List<Movie>) {
        movies = newMovies
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PopularSearchViewHolder {
        val binding = ItemPopularSearchBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return PopularSearchViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PopularSearchViewHolder, position: Int) {
        holder.bind(movies[position])
    }

    override fun getItemCount(): Int = movies.size
}

