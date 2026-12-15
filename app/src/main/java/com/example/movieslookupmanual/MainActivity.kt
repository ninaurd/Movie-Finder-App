package com.example.movieslookupmanual

import android.os.Bundle
import android.view.ContextThemeWrapper
import android.widget.Toast
import androidx.activity.addCallback
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.navOptions
import com.example.movieslookupmanual.databinding.ActivityMainBinding
import com.example.movieslookupmanual.utils.AnimationHelper

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
//        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // preparing the navigation controller for toolbars
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController


        // toolbar toast - navigation
        binding.topToolbar.setNavigationOnClickListener {
            Toast.makeText(this, R.string.navigation_toast, Toast.LENGTH_SHORT).show()
        }

        // toolbar items toasts
        binding.topToolbar.setOnMenuItemClickListener {
            when (it.itemId) {
                R.id.menu_menu -> {
                    Toast.makeText(this, R.string.menu_toast, Toast.LENGTH_SHORT).show()
                    true
                }

                R.id.menu_settings -> {
                    Toast.makeText(this, R.string.settings_toast, Toast.LENGTH_SHORT).show()
                    true
                }

                else -> false
            }
        }

        // bottom bar navigation
        binding.bottomToolbar.setOnItemSelectedListener {
            val destinationId = when (it.itemId) {
                R.id.menu_home -> R.id.mainFragment
                R.id.menu_selections -> R.id.selectionsFragment
                R.id.menu_favourites -> R.id.favFragment
                R.id.menu_for_later -> R.id.watchLaterFragment
                else -> return@setOnItemSelectedListener false
            }

            if (navController.currentDestination?.id == destinationId) {
                return@setOnItemSelectedListener true
            }

            AnimationHelper.shouldAnimate = true

            if (destinationId == R.id.mainFragment) {
                navController.popBackStack(destinationId, false)
            } else {
                navController.navigate(destinationId, null, navOptions {
                    popUpTo(R.id.mainFragment) {
                        inclusive = false
                    }
                    launchSingleTop = true
                })
            }
            true
        }

        // exit alert dialog
        onBackPressedDispatcher.addCallback(this) {
            if (navController.previousBackStackEntry != null) {
                navController.popBackStack()
            } else {
                AlertDialog.Builder(
                    ContextThemeWrapper(
                        this@MainActivity,
                        R.style.ExitAlertDialogStyle
                    )
                )
                    .setTitle(R.string.really_exit)
                    .setMessage(R.string.please_dont_exit)
                    .setIcon(R.drawable.ic_exit)
                    .setPositiveButton(R.string.yes) { _, _ -> finish() }
                    .setNegativeButton(R.string.no) { _, _ ->
                        Toast.makeText(this@MainActivity, R.string.good, Toast.LENGTH_SHORT)
                            .show()
                    }
                    .setNeutralButton(R.string.dunno) { _, _ ->
                        Toast.makeText(this@MainActivity, R.string.think_well, Toast.LENGTH_SHORT)
                            .show()
                    }
                    .show()
            }
        }
    }
}