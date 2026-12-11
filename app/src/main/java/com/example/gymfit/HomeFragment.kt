package com.example.gymfit

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.launch

class HomeFragment : Fragment(R.layout.fragment_home) {

    private lateinit var repository: NewsRepository
    private lateinit var rvNews: RecyclerView

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1. Find the RecyclerView from fragment_home.xml
        rvNews = view.findViewById(R.id.rvNews)
        rvNews.layoutManager = LinearLayoutManager(requireContext())

        // 2. Initialize the repository
        repository = NewsRepository(requireContext())

        // 3. Load cache and fresh news asynchronously using Coroutines off the main thread
        viewLifecycleOwner.lifecycleScope.launch {
            // Step 1: Load offline cached news
            val cachedNews = repository.loadCached()
            updateList(cachedNews)

            // Step 2: Refresh news from network
            val freshNews = repository.refresh()
            if (freshNews != null) {
                updateList(freshNews)
            }
        }
    }

    // Helper function to attach the adapter to the list
    private fun updateList(newsList: List<News>) {
        if (isAdded) {
            rvNews.adapter = NewsAdapter(newsList)
        }
    }
}
