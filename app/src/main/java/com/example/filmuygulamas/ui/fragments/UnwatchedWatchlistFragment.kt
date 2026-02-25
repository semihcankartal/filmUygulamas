package com.example.filmuygulamas.ui.fragments

import com.example.filmuygulamas.R

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.filmuygulamas.adapter.WatchlistItemAdapter
import com.example.filmuygulamas.databinding.FragmentUnwatchedWatchlistBinding
import com.example.filmuygulamas.repository.WatchlistRepository
import com.example.filmuygulamas.database.AppDatabase
import com.example.filmuygulamas.viewmodel.WatchlistViewModel

class UnwatchedWatchlistFragment : Fragment() {

    private var _binding: FragmentUnwatchedWatchlistBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: WatchlistViewModel
    private lateinit var watchlistAdapter: WatchlistItemAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentUnwatchedWatchlistBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val application = requireActivity().application
        val database = AppDatabase.getDatabase(application)
        val watchlistDao = database.watchlistDao()
        val watchlistRepository = WatchlistRepository(watchlistDao)

        viewModel = ViewModelProvider(this, WatchlistViewModel.Factory(watchlistRepository))
            .get(WatchlistViewModel::class.java)

        setupRecyclerView()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        watchlistAdapter = WatchlistItemAdapter(
            items = emptyList(),
            onItemClick = { item ->
                val action = WatchlistFragmentDirections.actionWatchlistFragmentToMovieDetailFragment(item.id)
                findNavController().navigate(action)
            },
            onWatchedToggle = { item ->
                viewModel.toggleWatched(item.id)
            }
        )
        binding.recyclerViewUnwatchedWatchlist.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = watchlistAdapter
        }
    }

    private fun observeViewModel() {
        viewModel.allWatchlistItems.observe(viewLifecycleOwner) { watchlistItems ->
            watchlistItems?.let { items ->
                val unwatchedItems = items.filter { !it.isWatched }
                watchlistAdapter.updateItems(unwatchedItems)
                binding.textViewEmptyState.visibility = if (unwatchedItems.isEmpty()) View.VISIBLE else View.GONE
                binding.recyclerViewUnwatchedWatchlist.visibility = if (unwatchedItems.isEmpty()) View.GONE else View.VISIBLE
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
