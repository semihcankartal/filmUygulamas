package com.example.filmuygulamas.ui.fragments

import com.example.filmuygulamas.R

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.filmuygulamas.adapter.WatchlistPagerAdapter
import com.example.filmuygulamas.databinding.FragmentWatchlistBinding
import com.google.android.material.tabs.TabLayoutMediator

class WatchlistFragment : Fragment() {

    private var _binding: FragmentWatchlistBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentWatchlistBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // ViewPager2 adapter'ını ayarla
        val adapter = WatchlistPagerAdapter(this)
        binding.viewPager.adapter = adapter

        // TabLayout ile ViewPager2'yi bağla
        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            tab.text = when (position) {
                0 -> "All"
                1 -> "Unwatched"
                2 -> "Watched"
                else -> null
            }
        }.attach()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

