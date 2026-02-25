package com.example.filmuygulamas.adapter

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.filmuygulamas.ui.fragments.AllWatchlistFragment
import com.example.filmuygulamas.ui.fragments.WatchedWatchlistFragment
import com.example.filmuygulamas.ui.fragments.UnwatchedWatchlistFragment

class WatchlistPagerAdapter(fragment: Fragment) : FragmentStateAdapter(fragment) {

    override fun getItemCount(): Int = 3

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> AllWatchlistFragment() // Tüm Listem
            1 -> UnwatchedWatchlistFragment() // İzlenmeyen Filmler
            2 -> WatchedWatchlistFragment() // İzlenen Filmler
            else -> AllWatchlistFragment()
        }
    }
}
