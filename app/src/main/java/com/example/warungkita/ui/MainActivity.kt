package com.example.warungkita.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupActionBarWithNavController
import com.example.warungkita.R
import com.example.warungkita.databinding.ActivityMainBinding
import com.example.warungkita.utils.NotificationHelper

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Initialize Notification Channel
        NotificationHelper.createNotificationChannel(this)

        // Set Toolbar sebagai ActionBar
        setSupportActionBar(binding.toolbar)

        // Setup ActionBar dengan NavController
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController

        // Menentukan fragment mana saja yang dianggap sebagai Top Level (tidak ada tombol back)
        val appBarConfiguration = AppBarConfiguration(
            setOf(R.id.loginFragment, R.id.catalogFragment)
        )
        
        setupActionBarWithNavController(navController, appBarConfiguration)
    }

    override fun onSupportNavigateUp(): Boolean {
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController
        return navController.navigateUp() || super.onSupportNavigateUp()
    }
}
