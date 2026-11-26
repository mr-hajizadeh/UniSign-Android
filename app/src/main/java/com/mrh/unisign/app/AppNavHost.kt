package com.mrh.unisign.app

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.mrh.unisign.app.courseDetail.CourseDetailScreen
import com.mrh.unisign.app.home.HomeScreen
import com.mrh.unisign.app.login.LoginScreen
import com.mrh.unisign.app.ui.component.Header
import com.mrh.unisign.app.ui.component.LogoutBottomSheet
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavHost(
    navController: NavHostController = rememberNavController(),
    startDestination: String,
    isExpandSearchBar: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    viewModel: ProfileViewModel = hiltViewModel(),
) {
    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestinations = currentBackStackEntry?.destination?.route

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()

    val sheetState = rememberModalBottomSheetState()

    val uiState by viewModel.uiState.collectAsState()
    var refreshCourse by remember { mutableStateOf(false) }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(modifier = Modifier.fillMaxWidth(.75f)) {

                Header(uiState.fullName, uiState.email)

                destinationList.forEachIndexed { index, destination ->
                    NavigationDrawerItem(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        label = { Text(text = stringResource(destination.label)) },
                        onClick = {
                            if (destination.route == LOG_OUT_ROUTE) {
                                coroutineScope.launch {
                                    sheetState.show()
                                    drawerState.close()
                                }
                            } else {
                                navController.navigate(destination.route)
                                coroutineScope.launch { drawerState.close() }
                            }
                        },
                        selected = currentDestinations == destination.route,
                        icon = {
                            Icon(
                                painter = painterResource(destination.icon),
                                contentDescription = stringResource(destination.label)
                            )
                        },
                        colors = NavigationDrawerItemDefaults.colors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = .1f)
                        )
                    )
                    if (index == destinationList.lastIndex - 1)
                        HorizontalDivider(
                            modifier = Modifier.padding(
                                horizontal = 16.dp,
                                vertical = 8.dp
                            )
                        )

                }
            }
        }
    ) {
        NavHost(
            modifier = Modifier.fillMaxSize(),
            navController = navController,
            startDestination = startDestination
        ) {
            composable(route = LOGIN_ROUTE) {
                LoginScreen(loggedIn = {
                    navController.navigate(HOME_ROUTE) {
                        popUpTo(LOGIN_ROUTE) {
                            inclusive = true
                        }
                    }
                })
            }
            composable(route = HOME_ROUTE) {
                HomeScreen(
                    isExpandSearchBar = isExpandSearchBar,
                    onExpandedChange = onExpandedChange,
                    onClickCourse = { courseId, courseName ->
                        navController.navigate("$COURSE_DETAIL_ROUTE/$courseId/$courseName")
                    }, onOpenDrawer = {
                        coroutineScope.launch {
                            if (drawerState.isClosed)
                                drawerState.open()
                        }
                    },
                    refresh = refreshCourse
                )
            }
            composable(
                route = COURSE_DETAIL_ROUTE_WITH_ARG,
                arguments = listOf(
                    navArgument(COURSE_ID_ARG) { type = NavType.IntType },
                    navArgument(COURSE_NAME_ARG) { type = NavType.StringType }
                )
            ) {
                CourseDetailScreen(
                    onBackClick = { navController.popBackStack() },
                    refreshCourse = { refreshCourse = it },
                )
            }
        }

        if (sheetState.isVisible)
            LogoutBottomSheet(
                sheetState = sheetState,
                onDismissRequest = {
                    coroutineScope.launch {
                        sheetState.hide()
                    }
                },
                onExit = {
                    navController.navigate(LOGIN_ROUTE) {
                        popUpTo(0)
                        coroutineScope.launch { viewModel.logout() }
                    }
                    coroutineScope.launch {
                        sheetState.hide()
                    }
                }
            )
    }
}

