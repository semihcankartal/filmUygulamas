package com.example.filmuygulamas.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.filmuygulamas.Constants
import com.example.filmuygulamas.R
import com.example.filmuygulamas.databinding.ItemWatchlistBinding
import com.example.filmuygulamas.model.WatchlistItem

class WatchlistItemAdapter(
    private var items: List<WatchlistItem>,
    private val onItemClick: (WatchlistItem) -> Unit,
    private val onWatchedToggle: (WatchlistItem) -> Unit
) : RecyclerView.Adapter<WatchlistItemAdapter.WatchlistViewHolder>() {

    inner class WatchlistViewHolder(private val binding: ItemWatchlistBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: WatchlistItem) {
            binding.apply {
                // Başlık
                textViewTitle.text = item.title

                // Yıl • Tür
                val year = item.releaseDate.take(4)
                val genre = item.genres ?: ""
                textViewYearGenre.text = if (genre.isNotEmpty()) {
                    "$year • $genre"
                } else {
                    year
                }

                // Puan
                textViewRating.text = String.format("%.1f", item.voteAverage)

                // Poster
                item.posterPath?.let { path ->
                    imageViewPoster.load("${Constants.IMAGE_BASE_URL_W500}$path") {
                        crossfade(true)
                        placeholder(R.drawable.ic_launcher_background)
                        error(R.drawable.ic_launcher_background)
                    }
                } ?: run {
                    imageViewPoster.setImageResource(R.drawable.ic_launcher_background)
                }

                // İzlendi durumu ikonu
                if (item.isWatched) {
                    imageViewWatchedCheck.setImageResource(R.drawable.ic_check_circle_filled)
                } else {
                    imageViewWatchedCheck.setImageResource(R.drawable.ic_check_circle_outline)
                }

                // İzlendi toggle tıklama
                imageViewWatchedCheck.setOnClickListener {
                    onWatchedToggle(item)
                }

                // Film detaya git
                root.setOnClickListener {
                    onItemClick(item)
                }
            }
        }
    }

    fun updateItems(newItems: List<WatchlistItem>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WatchlistViewHolder {
        val binding = ItemWatchlistBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return WatchlistViewHolder(binding)
    }

    override fun onBindViewHolder(holder: WatchlistViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size
}

