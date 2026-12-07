package com.example.gymfit

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.gymfit.R
import kotlin.concurrent.thread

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

        // 3. CACHE STEP 1: Load the saved offline copy instantly and show it
        val cachedNews = repository.loadCached()
        updateList(cachedNews)

        // 4. CACHE STEP 2: Try to download fresh news in the background
        thread {
            val freshNews = repository.refresh()

            // If we are online and got new data, update the UI
            if (freshNews != null) {
                requireActivity().runOnUiThread {
                    updateList(freshNews)
                }
            }
        }
    }

    // Helper function to attach the adapter to the list
    private fun updateList(newsList: List<News>) {
        rvNews.adapter = NewsAdapter(newsList)
    }
}