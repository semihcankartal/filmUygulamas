package com.example.filmuygulamas.ui.fragments

import com.example.filmuygulamas.R

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import coil.load
import com.example.filmuygulamas.adapter.MovieAdapter
import com.example.filmuygulamas.databinding.FragmentHomeBinding
import com.example.filmuygulamas.model.Movie
import com.example.filmuygulamas.viewmodel.HomeViewModel

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: HomeViewModel

    private lateinit var popularMoviesAdapter: MovieAdapter
    private lateinit var topRatedMoviesAdapter: MovieAdapter
    private lateinit var upcomingMoviesAdapter: MovieAdapter
    
    private var featuredMovie: Movie? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(this).get(HomeViewModel::class.java)

        setupRecyclerViews()
        setupFeaturedSection()
        observeViewModel()
    }

    private fun setupRecyclerViews() {
        // Film tıklama işlemi için ortak lambda
        val onItemClickListener: (Movie) -> Unit = { movie ->
            val action = HomeFragmentDirections.actionHomeFragmentToMovieDetailFragment(movie.id)
            findNavController().navigate(action)
        }

        // Popüler Filmler
        popularMoviesAdapter = MovieAdapter(emptyList(), onItemClickListener)
        binding.recyclerViewPopular.apply {
            layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
            adapter = popularMoviesAdapter
            setHasFixedSize(true)
            setItemViewCacheSize(10)
        }

        // En Yüksek Puanlılar
        topRatedMoviesAdapter = MovieAdapter(emptyList(), onItemClickListener)
        binding.recyclerViewTopRated.apply {
            layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
            adapter = topRatedMoviesAdapter
            setHasFixedSize(true)
            setItemViewCacheSize(10)
        }

        // Yakında Gelenler
        upcomingMoviesAdapter = MovieAdapter(emptyList(), onItemClickListener)
        binding.recyclerViewUpcoming.apply {
            layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
            adapter = upcomingMoviesAdapter
            setHasFixedSize(true)
            setItemViewCacheSize(10)
        }
    }

    private fun setupFeaturedSection() {
        binding.buttonPlayFeatured.setOnClickListener {
            featuredMovie?.let { movie ->
                val action = HomeFragmentDirections.actionHomeFragmentToMovieDetailFragment(movie.id)
                findNavController().navigate(action)
            }
        }
    }

    private fun observeViewModel() {
        // Popüler Filmleri Gözlemle
        viewModel.popularMovies.observe(viewLifecycleOwner) { movies ->
            movies?.let {
                if (it.isNotEmpty()) {
                    updateFeaturedSection(it[0])
                }
                // İlk 10 film yeterli - daha hızlı render
                popularMoviesAdapter.updateMovies(it.take(10))
            }
        }

        // En Yüksek Puanlıları Gözlemle
        viewModel.topRatedMovies.observe(viewLifecycleOwner) { movies ->
            movies?.let {
                topRatedMoviesAdapter.updateMovies(it.take(10))
            }
        }

        // Yakında Gelenleri Gözlemle
        viewModel.upcomingMovies.observe(viewLifecycleOwner) { movies ->
            movies?.let {
                upcomingMoviesAdapter.updateMovies(it.take(10))
            }
        }
    }

    private fun updateFeaturedSection(movie: Movie) {
        featuredMovie = movie
        
        // Backdrop image (w780 - emülatörde w1280 çok ağır)
        movie.backdropPath?.let { path ->
            binding.imageViewFeatured.load("https://image.tmdb.org/t/p/w780$path") {
                crossfade(true)
            }
        }
        
        // Movie info
        binding.textViewFeaturedTitle.text = movie.title
        binding.textViewFeaturedRating.text = String.format("%.1f", movie.voteAverage ?: 0.0)
        binding.textViewFeaturedYear.text = movie.releaseDate?.take(4) ?: ""
        binding.textViewFeaturedOverview.text = movie.overview
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
