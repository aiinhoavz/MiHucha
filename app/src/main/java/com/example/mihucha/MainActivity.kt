package com.example.mihucha

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.NavOptions
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.example.mihucha.databinding.ActivityMainBinding
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {

        installSplashScreen()

        super.onCreate(savedInstanceState)

        binding =
            ActivityMainBinding.inflate(layoutInflater)

        setContentView(binding.root)

        // PERMISO NOTIFICACIONES

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {

            if (
                ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {

                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(
                        Manifest.permission.POST_NOTIFICATIONS
                    ),
                    100
                )
            }
        }

        // NAVIGATION

        val navHostFragment =
            supportFragmentManager
                .findFragmentById(R.id.navHostFragment)
                    as NavHostFragment

        val navController =
            navHostFragment.navController

        // AUTO LOGIN

        val user =
            FirebaseAuth
                .getInstance()
                .currentUser

        if (
            user != null &&
            navController.currentDestination?.id ==
            R.id.bienvenidoFragment
        ) {

            navController.navigate(
                R.id.homeFragment,
                null,
                NavOptions.Builder()
                    .setPopUpTo(
                        R.id.bienvenidoFragment,
                        true
                    )
                    .build()
            )
        }

        // BOTTOM NAVIGATION

        binding.bottomNavigation
            .setupWithNavController(navController)
    }
}