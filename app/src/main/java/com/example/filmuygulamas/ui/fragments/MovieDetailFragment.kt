package com.example.filmuygulamas.ui.fragments

import com.example.filmuygulamas.R

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import coil.load
import com.example.filmuygulamas.adapter.CastAdapter
import com.example.filmuygulamas.adapter.MovieAdapter
import com.example.filmuygulamas.databinding.FragmentMovieDetailBinding
import com.example.filmuygulamas.model.CastMember
import com.example.filmuygulamas.model.CastResponse
import com.example.filmuygulamas.model.Movie
import com.example.filmuygulamas.model.MovieDetailResponse
import com.example.filmuygulamas.model.MovieResponse
import com.example.filmuygulamas.model.VideoResponse
import com.example.filmuygulamas.repository.MovieRepository
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import com.example.filmuygulamas.database.AppDatabase
import com.example.filmuygulamas.viewmodel.WatchlistViewModel
import com.example.filmuygulamas.repository.WatchlistRepository


class MovieDetailFragment : Fragment() {

    private var _binding: FragmentMovieDetailBinding? = null
    private val binding get() = _binding!!

    private val args: MovieDetailFragmentArgs by navArgs()

    private lateinit var watchlistViewModel: WatchlistViewModel
    private val movieRepository = MovieRepository()
    private var currentMovieDetail: MovieDetailResponse? = null
    private var trailerKey: String? = null

    private lateinit var similarMoviesAdapter: MovieAdapter
    private val similarMoviesList = mutableListOf<Movie>()

    private lateinit var castAdapter: CastAdapter
    private val castList = mutableListOf<CastMember>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMovieDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val movieId = args.movieId

        // Watchlist ViewModel
        val application = requireActivity().application
        val database = AppDatabase.getDatabase(application)
        val watchlistDao = database.watchlistDao()
        val watchlistRepository = WatchlistRepository(watchlistDao)
        watchlistViewModel = ViewModelProvider(this, WatchlistViewModel.Factory(watchlistRepository))
            .get(WatchlistViewModel::class.java)

        // Setup
        setupClickListeners(movieId)
        setupCastRecyclerView()
        setupSimilarMoviesRecyclerView()

        // Fetch data
        fetchMovieDetail(movieId)
        fetchMovieCast(movieId)
        fetchSimilarMovies(movieId)
        fetchMovieTrailer(movieId)

        // Observe watchlist
        observeWatchlistStatus(movieId)
    }

    private fun setupClickListeners(movieId: Int) {
        // Back button
        binding.buttonBack.setOnClickListener {
            findNavController().popBackStack()
        }

        // Share button
        binding.buttonShare.setOnClickListener {
            currentMovieDetail?.let { detail ->
                val shareText = "${detail.title}\n★ ${String.format("%.1f", detail.voteAverage)}/10\nhttps://www.themoviedb.org/movie/${detail.id}"
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, shareText)
                }
                startActivity(Intent.createChooser(shareIntent, "Filmi Paylaş"))
            }
        }

        // Play trailer
        binding.buttonPlayTrailer.setOnClickListener {
            trailerKey?.let { key ->
                playYouTubeTrailer(key)
            }
        }

        // Watchlist button
        binding.addToWatchlistButton.setOnClickListener {
            toggleWatchlistStatus(movieId)
        }

        // Mark watched button
        binding.markWatchedButton.setOnClickListener {
            toggleWatchedStatus(movieId)
        }
    }

    private fun setupCastRecyclerView() {
        castAdapter = CastAdapter(castList) { castMember ->
            Log.d("MovieDetailFragment", "Oyuncuya tıklandı: ${castMember.name}")
        }
        binding.recyclerViewCast.apply {
            layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
            adapter = castAdapter
            setHasFixedSize(true)
            setItemViewCacheSize(10)
        }
    }

    private fun setupSimilarMoviesRecyclerView() {
        similarMoviesAdapter = MovieAdapter(similarMoviesList) { movie ->
            val action = MovieDetailFragmentDirections.actionMovieDetailFragmentSelf(movie.id)
            findNavController().navigate(action)
        }
        binding.recyclerViewSimilarMovies.apply {
            layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
            adapter = similarMoviesAdapter
            setHasFixedSize(true)
            setItemViewCacheSize(10)
        }
    }

    private fun fetchMovieDetail(movieId: Int) {
        movieRepository.getMovieDetail(movieId)
            .enqueue(object : Callback<MovieDetailResponse> {
                override fun onResponse(
                    call: Call<MovieDetailResponse>,
                    response: Response<MovieDetailResponse>
                ) {
                    if (_binding == null || !isAdded) return
                    if (response.isSuccessful) {
                        response.body()?.let {
                            currentMovieDetail = it
                            updateUI(it)
                        }
                    } else {
                        Log.e("MovieDetailFragment", "API Hatası: ${response.code()}")
                    }
                }

                override fun onFailure(call: Call<MovieDetailResponse>, t: Throwable) {
                    Log.e("MovieDetailFragment", "Ağ Hatası: ${t.message}", t)
                }
            })
    }

    private fun updateUI(movieDetail: MovieDetailResponse) {
        // Title
        binding.textViewTitle.text = movieDetail.title

        // Rating
        binding.textViewVoteAverage.text = String.format("%.1f/10", movieDetail.voteAverage)

        // Year
        binding.textViewReleaseDate.text = movieDetail.releaseDate.take(4)

        // Runtime (convert to h m format)
        val runtime = movieDetail.runtime ?: 0
        val hours = runtime / 60
        val minutes = runtime % 60
        binding.textViewRuntime.text = if (hours > 0) "${hours}h ${minutes}m" else "${minutes}m"

        // Synopsis
        binding.textViewOverview.text = movieDetail.overview ?: ""

        // Backdrop (w780 - daha hızlı yüklenir)
        movieDetail.backdropPath?.let { path ->
            binding.imageViewBackdrop.load("https://image.tmdb.org/t/p/w780$path") {
                crossfade(true)
                placeholder(R.drawable.ic_launcher_background)
                error(R.drawable.ic_launcher_background)
            }
        }

        // Genre Chips
        setupGenreChips(movieDetail.genres.map { it.name })
    }

    private fun setupGenreChips(genres: List<String>) {
        binding.layoutGenreChips.removeAllViews()
        for (genre in genres.take(3)) {
            val chip = TextView(requireContext()).apply {
                text = genre
                setTextColor(resources.getColor(android.R.color.white, null))
                textSize = 12f
                setBackgroundResource(R.drawable.genre_chip_bg)
                setPadding(
                    dpToPx(14), dpToPx(6),
                    dpToPx(14), dpToPx(6)
                )
            }
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            params.marginEnd = dpToPx(8)
            chip.layoutParams = params
            binding.layoutGenreChips.addView(chip)
        }
    }

    private fun dpToPx(dp: Int): Int {
        return (dp * resources.displayMetrics.density).toInt()
    }

    private fun observeWatchlistStatus(movieId: Int) {
        watchlistViewModel.allWatchlistItems.observe(viewLifecycleOwner) { items ->
            if (_binding == null) return@observe
            val existingItem = items.find { it.id == movieId }
            if (existingItem != null) {
                binding.addToWatchlistButton.text = "Remove from List"
                binding.addToWatchlistButton.setIconResource(R.drawable.ic_playlist_remove)
                binding.markWatchedButton.visibility = View.VISIBLE
                if (existingItem.isWatched) {
                    binding.markWatchedButton.text = "Watched ✓"
                    binding.markWatchedButton.setIconResource(R.drawable.ic_check_circle_filled)
                } else {
                    binding.markWatchedButton.text = "Mark as Watched"
                    binding.markWatchedButton.setIconResource(R.drawable.ic_check_circle_outline)
                }
            } else {
                binding.addToWatchlistButton.text = "Add to List"
                binding.addToWatchlistButton.setIconResource(R.drawable.ic_list)
                binding.markWatchedButton.visibility = View.GONE
            }
        }
    }

    private fun toggleWatchlistStatus(movieId: Int) {
        currentMovieDetail?.let { detail ->
            val genresText = detail.genres.joinToString(" / ") { it.name }
            watchlistViewModel.toggleWatchlist(
                movieId = movieId,
                title = detail.title,
                posterPath = detail.posterPath,
                releaseDate = detail.releaseDate,
                voteAverage = detail.voteAverage,
                genres = genresText
            )
        } ?: run {
            watchlistViewModel.toggleWatchlist(movieId)
        }
    }

    private fun toggleWatchedStatus(movieId: Int) {
        watchlistViewModel.toggleWatched(movieId)
    }

    private fun fetchMovieCast(movieId: Int) {
        movieRepository.getMovieCredits(movieId)
            .enqueue(object : Callback<CastResponse> {
                override fun onResponse(call: Call<CastResponse>, response: Response<CastResponse>) {
                    if (_binding == null || !isAdded) return
                    if (response.isSuccessful) {
                        response.body()?.cast?.let { cast ->
                            castList.clear()
                            castList.addAll(cast.take(10))
                            castAdapter.notifyDataSetChanged()
                        }
                    }
                }

                override fun onFailure(call: Call<CastResponse>, t: Throwable) {
                    Log.e("MovieDetailFragment", "Oyuncular Ağ Hatası: ${t.message}", t)
                }
            })
    }

    private fun fetchSimilarMovies(movieId: Int) {
        movieRepository.getSimilarMovies(movieId)
            .enqueue(object : Callback<MovieResponse> {
                override fun onResponse(call: Call<MovieResponse>, response: Response<MovieResponse>) {
                    if (_binding == null || !isAdded) return
                    if (response.isSuccessful) {
                        response.body()?.results?.let {
                            similarMoviesList.clear()
                            similarMoviesList.addAll(it.take(8))
                            similarMoviesAdapter.notifyDataSetChanged()
                        }
                    }
                }

                override fun onFailure(call: Call<MovieResponse>, t: Throwable) {
                    Log.e("MovieDetailFragment", "Benzer Filmler Ağ Hatası: ${t.message}", t)
                }
            })
    }

    private fun fetchMovieTrailer(movieId: Int) {
        Log.d("MovieDetailFragment", "fetchMovieTrailer çağrıldı, movieId: $movieId")
        movieRepository.getMovieVideos(movieId)
            .enqueue(object : Callback<VideoResponse> {
                override fun onResponse(call: Call<VideoResponse>, response: Response<VideoResponse>) {
                    if (_binding == null || !isAdded) return
                    Log.d("MovieDetailFragment", "Videos API yanıt: ${response.code()}, body: ${response.body()}")
                    if (response.isSuccessful) {
                        response.body()?.results?.let { videos ->
                            Log.d("MovieDetailFragment", "Toplam video sayısı: ${videos.size}")
                            videos.forEach { v ->
                                Log.d("MovieDetailFragment", "Video: ${v.name}, site=${v.site}, type=${v.type}, key=${v.key}")
                            }
                            // Önce Trailer'ı dene, bulamazsa Teaser, bulamazsa herhangi bir YouTube video
                            val trailer = videos.firstOrNull { video ->
                                video.site.equals("YouTube", ignoreCase = true) &&
                                video.type.equals("Trailer", ignoreCase = true)
                            } ?: videos.firstOrNull { video ->
                                video.site.equals("YouTube", ignoreCase = true) &&
                                video.type.equals("Teaser", ignoreCase = true)
                            } ?: videos.firstOrNull { video ->
                                video.site.equals("YouTube", ignoreCase = true)
                            }
                            
                            trailer?.let {
                                trailerKey = it.key
                                binding.buttonPlayTrailer.visibility = View.VISIBLE
                                Log.d("MovieDetailFragment", "Fragman bulundu: ${it.name}, key=${it.key}")
                            } ?: run {
                                binding.buttonPlayTrailer.visibility = View.GONE
                                Log.d("MovieDetailFragment", "Hiç YouTube video bulunamadı")
                            }
                        } ?: run {
                            binding.buttonPlayTrailer.visibility = View.GONE
                            Log.d("MovieDetailFragment", "results null geldi")
                        }
                    } else {
                        binding.buttonPlayTrailer.visibility = View.GONE
                        Log.e("MovieDetailFragment", "Videos API hatası: ${response.code()} - ${response.errorBody()?.string()}")
                    }
                }

                override fun onFailure(call: Call<VideoResponse>, t: Throwable) {
                    if (_binding == null) return
                    binding.buttonPlayTrailer.visibility = View.GONE
                    Log.e("MovieDetailFragment", "Videos API ağ hatası: ${t.message}", t)
                }
            })
    }

    private fun playYouTubeTrailer(videoKey: String) {
        Log.d("MovieDetailFragment", "playYouTubeTrailer çağrıldı, key: $videoKey")
        val dialog = VideoPlayerDialog.newInstance(videoKey)
        dialog.show(parentFragmentManager, "VideoPlayerDialog")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
