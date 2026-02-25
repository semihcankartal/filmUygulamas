package com.example.filmuygulamas.ui.fragments

import com.example.filmuygulamas.R

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.KeyEvent
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.content.Context
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.filmuygulamas.adapter.PopularSearchAdapter
import com.example.filmuygulamas.adapter.RecentSearchAdapter
import com.example.filmuygulamas.databinding.FragmentSearchBinding
import com.example.filmuygulamas.model.Movie
import com.example.filmuygulamas.model.MovieResponse
import com.example.filmuygulamas.repository.MovieRepository
import com.example.filmuygulamas.util.SearchHistoryManager
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class SearchFragment : Fragment() {

    private var _binding: FragmentSearchBinding? = null
    private val binding get() = _binding!!

    private val movieRepository = MovieRepository()
    private lateinit var searchHistoryManager: SearchHistoryManager

    private lateinit var popularSearchesAdapter: PopularSearchAdapter
    private lateinit var searchResultsAdapter: PopularSearchAdapter
    private lateinit var recentSearchAdapter: RecentSearchAdapter

    private val popularMovies = mutableListOf<Movie>()
    private val searchResults = mutableListOf<Movie>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSearchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        searchHistoryManager = SearchHistoryManager(requireContext())

        setupRecyclerViews()
        setupSearchInput()
        setupClickListeners()
        loadPopularSearches()
        loadRecentSearches()
    }

    private fun setupRecyclerViews() {
        // Popular searches adapter
        popularSearchesAdapter = PopularSearchAdapter(popularMovies) { movie ->
            navigateToMovieDetail(movie.id)
        }
        binding.recyclerViewPopularSearches.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = popularSearchesAdapter
        }

        // Search results adapter (aynı popüler tasarım ile)
        searchResultsAdapter = PopularSearchAdapter(searchResults) { movie ->
            navigateToMovieDetail(movie.id)
        }
        binding.recyclerViewSearchResults.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = searchResultsAdapter
        }

        // Recent searches adapter
        recentSearchAdapter = RecentSearchAdapter(
            searches = emptyList(),
            onItemClick = { query ->
                binding.editTextSearch.setText(query)
                binding.editTextSearch.setSelection(query.length)
                searchMovies(query)
            },
            onDeleteClick = { query ->
                searchHistoryManager.removeSearchQuery(query)
                loadRecentSearches()
            }
        )
        binding.recyclerViewRecentSearches.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = recentSearchAdapter
        }
    }

    private fun setupSearchInput() {
        binding.editTextSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val query = s?.toString() ?: ""
                if (query.isEmpty()) {
                    showPopularSearches()
                }
            }
        })

        binding.editTextSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH || actionId == EditorInfo.IME_ACTION_DONE) {
                performSearch()
                true
            } else {
                false
            }
        }

        // Enter tuşu için ek dinleyici
        binding.editTextSearch.setOnKeyListener { _, keyCode, event ->
            if (keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_DOWN) {
                performSearch()
                true
            } else {
                false
            }
        }
    }

    private fun performSearch() {
        val query = binding.editTextSearch.text.toString()
        if (query.isNotBlank()) {
            searchMovies(query)
            // Klavyeyi kapat
            val imm = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.hideSoftInputFromWindow(binding.editTextSearch.windowToken, 0)
        }
    }

    private fun setupClickListeners() {
        binding.buttonBack.setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }

        binding.buttonVoiceSearch.setOnClickListener {
            // Voice search functionality can be added here
            Log.d("SearchFragment", "Voice search clicked")
        }

        // Aramayı Temizle butonu - arama sayfasında kal
        binding.buttonClearSearch.setOnClickListener {
            clearSearch()
        }

        // Ana Sayfaya Dön butonu
        binding.buttonBackToHome.setOnClickListener {
            clearSearch()
        }

        // Clear All recent searches
        binding.textViewClearAll.setOnClickListener {
            searchHistoryManager.clearSearchHistory()
            loadRecentSearches()
        }
    }

    private fun loadPopularSearches() {
        movieRepository.getTopRatedMovies(page = 1)
            .enqueue(object : Callback<MovieResponse> {
                override fun onResponse(call: Call<MovieResponse>, response: Response<MovieResponse>) {
                    if (response.isSuccessful) {
                        response.body()?.results?.let { movies ->
                            popularMovies.clear()
                            popularMovies.addAll(movies.take(10))
                            popularSearchesAdapter.updateMovies(popularMovies)
                            Log.d("SearchFragment", "Popular searches loaded: ${movies.size}")
                        }
                    } else {
                        Log.e("SearchFragment", "Popular searches API error: ${response.code()}")
                    }
                }

                override fun onFailure(call: Call<MovieResponse>, t: Throwable) {
                    Log.e("SearchFragment", "Popular searches network error: ${t.message}", t)
                }
            })
    }

    private fun searchMovies(query: String) {
        if (query.isBlank()) {
            showPopularSearches()
            return
        }

        // Save to history
        try {
            searchHistoryManager.addSearchQuery(query)
            loadRecentSearches()
        } catch (e: Exception) {
            Log.e("SearchFragment", "Error saving search history: ${e.message}", e)
        }

        movieRepository.searchMovies(query, page = 1)
            .enqueue(object : Callback<MovieResponse> {
                override fun onResponse(call: Call<MovieResponse>, response: Response<MovieResponse>) {
                    if (_binding == null || !isAdded) return

                    if (response.isSuccessful) {
                        val movies = response.body()?.results ?: emptyList()
                        searchResults.clear()
                        searchResults.addAll(movies)
                        searchResultsAdapter.updateMovies(searchResults)

                        if (movies.isEmpty()) {
                            showNoResults(query)
                        } else {
                            showSearchResults()
                        }
                        Log.d("SearchFragment", "Search results: ${movies.size} movies found")
                    } else {
                        Log.e("SearchFragment", "Search API error: ${response.code()}")
                        showNoResults(query)
                    }
                }

                override fun onFailure(call: Call<MovieResponse>, t: Throwable) {
                    if (_binding == null || !isAdded) return
                    Log.e("SearchFragment", "Search network error: ${t.message}", t)
                    showNoResults(query)
                }
            })
    }

    private fun loadRecentSearches() {
        val history = searchHistoryManager.getSearchHistory()
        recentSearchAdapter.updateSearches(history)
        
        // Show/hide recent searches section
        if (binding.editTextSearch.text.isNullOrEmpty() && history.isNotEmpty()) {
            binding.layoutRecentSearches.visibility = View.VISIBLE
        } else {
            binding.layoutRecentSearches.visibility = View.GONE
        }
    }

    private fun showPopularSearches() {
        if (_binding == null || !isAdded) return

        val hasHistory = searchHistoryManager.getSearchHistory().isNotEmpty()
        val searchIsEmpty = binding.editTextSearch.text.isNullOrEmpty()
        
        binding.layoutTrendingCategories.visibility = View.VISIBLE
        binding.layoutRecentSearches.visibility = 
            if (hasHistory && searchIsEmpty) View.VISIBLE else View.GONE
        binding.layoutPopularSearchesHeader.visibility = View.VISIBLE
        binding.recyclerViewPopularSearches.visibility = View.VISIBLE
        binding.recyclerViewSearchResults.visibility = View.GONE
        binding.layoutNoResults.visibility = View.GONE
    }

    private fun showSearchResults() {
        if (_binding == null || !isAdded) return

        binding.layoutTrendingCategories.visibility = View.GONE
        binding.layoutRecentSearches.visibility = View.GONE
        binding.layoutPopularSearchesHeader.visibility = View.GONE
        binding.recyclerViewPopularSearches.visibility = View.GONE
        binding.recyclerViewSearchResults.visibility = View.VISIBLE
        binding.layoutNoResults.visibility = View.GONE
    }

    private fun showNoResults(query: String) {
        if (_binding == null || !isAdded) return

        binding.layoutTrendingCategories.visibility = View.GONE
        binding.layoutRecentSearches.visibility = View.GONE
        binding.layoutPopularSearchesHeader.visibility = View.GONE
        binding.recyclerViewPopularSearches.visibility = View.GONE
        binding.recyclerViewSearchResults.visibility = View.GONE
        binding.layoutNoResults.visibility = View.VISIBLE
        
        // Update message with search query
        binding.textViewNoResultsMessage.text = 
            "\"$query\" ile eşleşen film bulunamadı. Yazım denetimi yapın veya farklı anahtar kelimeler kullanın."
    }

    private fun clearSearch() {
        binding.editTextSearch.text?.clear()
        showPopularSearches()
    }

    private fun navigateToMovieDetail(movieId: Int) {
        val action = SearchFragmentDirections.actionSearchFragmentToMovieDetailFragment(movieId)
        findNavController().navigate(action)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
