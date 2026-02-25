package com.example.filmuygulamas

import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.navigateUp
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import com.example.filmuygulamas.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {


    companion object {
        const val MOVIE_ID_EXTRA = "movie_id_extra"
    }

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        WindowCompat.setDecorFitsSystemWindows(window, false)




        // Status bar'ı siyah yap ve ikonları beyaz yap
        window.statusBarColor = Color.BLACK
        WindowCompat.setDecorFitsSystemWindows(window, true)
        
        val windowInsetsController = WindowCompat.getInsetsController(window, window.decorView)
        windowInsetsController.isAppearanceLightStatusBars = false // İkonlar beyaz olsun

        setSupportActionBar(binding.mainToolbar)

        val navHostFragment = supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHostFragment.navController

        val appBarConfiguration = AppBarConfiguration(setOf(R.id.homeFragment, R.id.searchFragment, R.id.watchlistFragment))
        setupActionBarWithNavController(navController, appBarConfiguration)

        // binding.bottomNavView.setupWithNavController(navController) // <-- BU SATIRI YORUM SATIRI YAP

        // YENİ: BottomNavigationView için manuel tıklama dinleyicisi

        binding.bottomNavView.setOnItemSelectedListener { item ->
            Log.d("MainActivity", "Bottom Nav Item Selected: ${item.title} (ID: ${item.itemId})")
            when (item.itemId) {
                R.id.homeFragment -> {
                    // HomeFragment'a git
                    navController.navigate(R.id.homeFragment, null,
                        androidx.navigation.navOptions {
                            popUpTo(navController.graph.startDestinationId) {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    )
                    Log.d("MainActivity", "Navigating to HomeFragment.")
                    true
                }
                R.id.searchFragment -> {
                    // SearchFragment'a git
                    navController.navigate(R.id.searchFragment, null,
                        androidx.navigation.navOptions {
                            popUpTo(navController.graph.startDestinationId) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    )
                    Log.d("MainActivity", "Navigating to SearchFragment.")
                    true
                }
                R.id.watchlistFragment -> {
                    // WatchlistFragment'a git
                    navController.navigate(R.id.watchlistFragment, null,
                        androidx.navigation.navOptions {
                            popUpTo(navController.graph.startDestinationId) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    )
                    Log.d("MainActivity", "Navigating to WatchlistFragment.")
                    true
                }
                else -> false
            }

        }


        // YENİ: BottomNavigationView'un görünürlük mantığını değiştiriyoruz
        navController.addOnDestinationChangedListener { _, destination, _ ->
            Log.d("MainActivity", "Destination changed to: ${destination.label} (${destination.id})")
            if (binding.bottomNavView.visibility != View.VISIBLE) {
                binding.bottomNavView.visibility = View.VISIBLE // Her zaman görünür
                Log.d("MainActivity", "BottomNavigationView visibility set to VISIBLE.")
            } else {
                Log.d("MainActivity", "BottomNavigationView is already VISIBLE.")
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        Log.d("MainActivity", "onSupportNavigateUp() çağrıldı.")
        return navController.navigateUp() || super.onSupportNavigateUp()
    }
}