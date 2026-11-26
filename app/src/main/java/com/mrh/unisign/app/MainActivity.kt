package com.mrh.unisign.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import com.mrh.unisign.app.ui.theme.UniSignTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel by viewModels<ProfileViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val loggedIn by viewModel.loggedIn.collectAsState()

            if (loggedIn != null) {
                val isExpandSearchBar = rememberSaveable { mutableStateOf(false) }

                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    UniSignTheme(darkTheme = false) {
                        SetStatusBarColor(isExpandSearchBar.value)
                        AppNavHost(
                            startDestination = if (loggedIn == true) HOME_ROUTE else LOGIN_ROUTE,
                            isExpandSearchBar = isExpandSearchBar.value,
                            onExpandedChange = { isExpandSearchBar.value = it }
                        )
                    }
                }
            }
        }
    }
}


@Suppress("DEPRECATION")
@Composable
fun SetStatusBarColor(isExpandSearchBar: Boolean) {
    val systemUiController = rememberSystemUiController()
    val color = MaterialTheme.colorScheme.background
    val primaryColor = MaterialTheme.colorScheme.primary
    DisposableEffect(systemUiController, isExpandSearchBar) {
        systemUiController.setNavigationBarColor(
            color = color,
            darkIcons = true,
        )
        systemUiController.setStatusBarColor(
            color = if (isExpandSearchBar) Color.Transparent else primaryColor,
            darkIcons = isExpandSearchBar
        )
        onDispose {}

    }
}