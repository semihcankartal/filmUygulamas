package com.example.filmuygulamas.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.filmuygulamas.databinding.ItemRecentSearchBinding

class RecentSearchAdapter(
    private var searches: List<String>,
    private val onItemClick: (String) -> Unit,
    private val onDeleteClick: (String) -> Unit
) : RecyclerView.Adapter<RecentSearchAdapter.RecentSearchViewHolder>() {

    inner class RecentSearchViewHolder(private val binding: ItemRecentSearchBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(query: String) {
            binding.textViewSearchQuery.text = query
            
            binding.root.setOnClickListener {
                onItemClick(query)
            }
            
            binding.imageViewDelete.setOnClickListener {
                onDeleteClick(query)
            }
        }
    }

    fun updateSearches(newSearches: List<String>) {
        searches = newSearches
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecentSearchViewHolder {
        val binding = ItemRecentSearchBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return RecentSearchViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RecentSearchViewHolder, position: Int) {
        holder.bind(searches[position])
    }

    override fun getItemCount(): Int = searches.size
}

