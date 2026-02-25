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
import com.example.filmuygulamas.databinding.FragmentAllWatchlistBinding
import com.example.filmuygulamas.repository.WatchlistRepository
import com.example.filmuygulamas.database.AppDatabase
import com.example.filmuygulamas.viewmodel.WatchlistViewModel


class AllWatchlistFragment : Fragment() {

    private var _binding: FragmentAllWatchlistBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: WatchlistViewModel
    private lateinit var watchlistAdapter: WatchlistItemAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAllWatchlistBinding.inflate(inflater, container, false)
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
        binding.recyclerViewAllWatchlist.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = watchlistAdapter
        }
    }

    private fun observeViewModel() {
        viewModel.allWatchlistItems.observe(viewLifecycleOwner) { watchlistItems ->
            watchlistItems?.let { items ->
                watchlistAdapter.updateItems(items)
                binding.textViewEmptyState.visibility = if (items.isEmpty()) View.VISIBLE else View.GONE
                binding.recyclerViewAllWatchlist.visibility = if (items.isEmpty()) View.GONE else View.VISIBLE
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
