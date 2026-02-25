package com.example.filmuygulamas.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.filmuygulamas.Constants
import com.example.filmuygulamas.R
import com.example.filmuygulamas.databinding.ItemMovieBinding
import com.example.filmuygulamas.model.Movie

class MovieAdapter(
    private var movies: List<Movie>, // Başlangıçta boş bir liste alır
    private val onItemClick: (Movie) -> Unit // Film tıklandığında çalışacak lambda fonksiyonu
) : RecyclerView.Adapter<MovieAdapter.MovieViewHolder>() {

    // Her film öğesi için View Holder
    inner class MovieViewHolder(private val binding: ItemMovieBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(movie: Movie) {
            binding.apply {
                textViewMovieTitle.text = movie.title

                // Rating badge
                textViewMovieRating.text = String.format("%.1f", movie.voteAverage ?: 0.0)

                movie.posterPath?.let { path ->
                    imageViewMoviePoster.load("${Constants.IMAGE_BASE_URL_W342}$path") {
                        crossfade(true)
                        placeholder(R.drawable.ic_launcher_background)
                        error(R.drawable.ic_launcher_background)
                    }
                } ?: run {
                    imageViewMoviePoster.setImageResource(R.drawable.ic_launcher_background)
                }

                root.setOnClickListener {
                    onItemClick(movie)
                }
            }
        }
    }

    // Yeni film listesi geldiğinde adaptörü güncellemek için
    fun updateMovies(newMovies: List<Movie>) {
        movies = newMovies
        notifyDataSetChanged() // Tüm liste değiştiği için adaptörü yeniden çiz
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MovieViewHolder {
        val binding = ItemMovieBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MovieViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MovieViewHolder, position: Int) {
        holder.bind(movies[position])
    }

    override fun getItemCount(): Int = movies.size
}