package com.skybet.crash.ui.main_activity

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.navigation.NavController
import androidx.navigation.Navigation
import androidx.navigation.findNavController
import com.skybet.crash.R
import com.skybet.crash.databinding.ActivityMainBinding
import org.koin.androidx.viewmodel.ext.android.viewModel

class MainActivity : AppCompatActivity(), MainView {

    private val binding by lazy { ActivityMainBinding.inflate(layoutInflater) }
    private val mainActivityViewModel by viewModel<MainActivityViewModel>()
    private var doubleClick = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContentView(binding.root)
        mainActivityViewModel.attack(this)
        onBackPressedDispatcher.addCallback(this, onBackPressedCallback)
    }

    override fun onDestroy() {
        super.onDestroy()
        mainActivityViewModel.detach()
    }

    private val onBackPressedCallback: OnBackPressedCallback =
        object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                var childNavController: NavController? = null
                var currentDestinationId: Int? = null
                val fragmentContainer =
                    binding.root.findViewById<View>(R.id.fragment_container_view_small)
                if (fragmentContainer != null) {
                    childNavController = Navigation.findNavController(fragmentContainer)
                    currentDestinationId = childNavController.currentDestination?.id
                    if (currentDestinationId == R.id.settingsFragment) {
                        childNavController.popBackStack()
                        return
                    }
                }
                when (findNavController(R.id.fragment_container_view).currentDestination?.id) {
                    R.id.gameFragment -> {
                        if (mainActivityViewModel.getIsPlaying()) {
                            childNavController?.navigate(R.id.pauseFragment)
                        } else {
                            when (currentDestinationId) {
                                R.id.gameOverFragment -> {
                                    mainActivityViewModel.emitInitGame()
                                    childNavController?.navigate(R.id.action_gameOverFragment_to_mainFragment)
                                }

                                R.id.nextLevelOrTryAgainFragment -> {
                                    mainActivityViewModel.emitInitGame()
                                    childNavController?.navigate(R.id.action_nextLevelOrTryAgainFragment_to_mainFragment)
                                }

                                R.id.mainFragment, R.id.pauseFragment -> {
                                    if (doubleClick) {
                                        finish()
                                        return
                                    }
                                    doubleClick = true
                                    Toast.makeText(
                                        this@MainActivity,
                                        "Please click BACK again to exit",
                                        Toast.LENGTH_SHORT
                                    )
                                        .show()

                                    Handler(Looper.getMainLooper()).postDelayed({
                                        doubleClick = false
                                    }, 2000)
                                }
                            }
                        }
                    }

                    R.id.splashFragment, R.id.loadingFragment -> {
                        finish()
                    }

                    else -> {
                        findNavController(R.id.fragment_container_view).navigateUp()
                    }
                }
            }
        }
}