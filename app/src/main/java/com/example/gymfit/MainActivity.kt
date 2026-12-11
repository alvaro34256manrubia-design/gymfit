package com.example.gymfit

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.example.gymfit.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navHost = supportFragmentManager.findFragmentById(R.id.nav_host) as? NavHostFragment
            ?: supportFragmentManager.fragments.firstOrNull { it is NavHostFragment } as? NavHostFragment
        val navController = navHost?.navController

        if (navController != null) {
            binding.bottomNav.setupWithNavController(navController)

            val tabs = setOf(
                R.id.homeFragment,
                R.id.workoutsFragment,
                R.id.classesFragment,
                R.id.progressFragment,
                R.id.gymFragment
            )
            navController.addOnDestinationChangedListener { _, destination, _ ->
                binding.bottomNav.isVisible = destination.id in tabs
            }
        }
    }
}
