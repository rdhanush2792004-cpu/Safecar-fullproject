package com.example.safecar

import com.example.safecar.R
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.ui.platform.LocalContext
import android.content.Context
import com.example.safecar.network.DamageResponse
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.compose.material3.Scaffold
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.padding

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object Signup : Screen("signup")
    object Home : Screen("home")
    object Upload : Screen("upload/{carName}") {
        fun createRoute(carName: String) = "upload/${Uri.encode(carName)}"
    }
    object Interior : Screen("interior/{carName}") {
        fun createRoute(carName: String) = "interior/${Uri.encode(carName)}"
    }
    object Exterior : Screen("exterior/{carName}") {
        fun createRoute(carName: String) = "exterior/${Uri.encode(carName)}"
    }
    object Paperwork : Screen("paperwork/{carName}") {
        fun createRoute(carName: String) = "paperwork/${Uri.encode(carName)}"
    }
    object History : Screen("history/{id}") {
        fun createRoute(id: String) = "history/$id"
    }
    object Reports : Screen("reports/{carName}/{intCount}/{extCount}/{papCount}") {
        fun createRoute(carName: String, int: Int, ext: Int, pap: Int) = 
            "reports/${Uri.encode(carName)}/$int/$ext/$pap"
    }
    object Profile : Screen("profile")
    object ForgotPassword : Screen("forgot_password")
}

@Composable
fun AppNavigation(navController: NavHostController = rememberNavController()) {
    // Helper to navigate between main tabs smoothly
    val navigateToTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            // Pop up to the start destination of the graph to
            // avoid building up a large stack of destinations
            // on the backstack as users select items
            popUpTo(Screen.Home.route) {
                saveState = true
            }
            // Avoid multiple copies of the same destination when
            // reselecting the same item
            launchSingleTop = true
            // Restore state when reselecting a previously selected item
            restoreState = true
        }
    }

    var selectedCarName by rememberSaveable { mutableStateOf("") }
    var userEmail by rememberSaveable { mutableStateOf("user@safecar.ai") }
    
    // States to persist inspection data
    var interiorCount by rememberSaveable { mutableIntStateOf(0) }
    var exteriorCount by rememberSaveable { mutableIntStateOf(0) }
    var paperworkCount by rememberSaveable { mutableIntStateOf(0) }

    // AI Scan Results
    var latestScanResults by remember { mutableStateOf<List<ImageScanResult>>(emptyList()) }
    var latestOverallDamage by remember { mutableStateOf<DamageResponse?>(null) }
    var latestCarNumber by rememberSaveable { mutableStateOf("") }

    // History List
    val context = LocalContext.current
    val sharedPreferences = remember { context.getSharedPreferences("safecar_prefs", Context.MODE_PRIVATE) }
    val gson = remember { Gson() }
    
    val historyList = remember { 
        val savedHistory = sharedPreferences.getString("history_list", null)
        val list = mutableStateListOf<InspectionHistory>()
        try {
            if (savedHistory != null) {
                val type = object : TypeToken<List<InspectionHistory>>() {}.type
                val storedList: List<InspectionHistory>? = gson.fromJson(savedHistory, type)
                storedList?.let { 
                    list.addAll(it)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        list
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Check if bottom bar should be visible
    val showBottomBar = currentRoute in listOf(
        Screen.Home.route,
        Screen.Reports.route,
        Screen.Profile.route
    )

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                val currentTab = when {
                    currentRoute == Screen.Home.route -> "HOME"
                    currentRoute == Screen.Reports.route -> "REPORTS"
                    currentRoute == Screen.Profile.route -> "PROFILE"
                    else -> "HOME"
                }

                AppBottomBar(
                    currentTab = currentTab,
                    onHomeClick = { navigateToTab(Screen.Home.route) },
                    onReportsClick = { navigateToTab(Screen.Reports.createRoute(selectedCarName, interiorCount, exteriorCount, paperworkCount)) },
                    onProfileClick = { navigateToTab(Screen.Profile.route) }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Splash.route,
            modifier = androidx.compose.ui.Modifier.padding(
                bottom = if (showBottomBar) 0.dp else 0.dp // Usually innerPadding applies here
            )
        ) {
        composable(Screen.Splash.route) {
            SplashScreen(onTimeout = {
                navController.navigate(Screen.Login.route) {
                    popUpTo(Screen.Splash.route) { inclusive = true }
                }
            })
        }

        composable(Screen.Login.route) {
            LoginScreen(
                onLoginClick = { email ->
                    userEmail = email
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onSignupClick = { navController.navigate(Screen.Signup.route) },
                onForgotPasswordClick = { navController.navigate(Screen.ForgotPassword.route) }
            )
        }

        composable(Screen.Signup.route) {
            SignupScreen(
                onSignupClick = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Signup.route) { inclusive = true }
                    }
                },
                onLoginClick = { navController.navigate(Screen.Login.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.ForgotPassword.route) {
            ForgotPasswordScreen(
                onBackClick = { navController.popBackStack() },
                onResetSuccess = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.ForgotPassword.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Home.route) {
            HomeScreen(
                currentCar = selectedCarName,
                userEmail = userEmail,
                historyList = historyList,
                onCarChanged = { selectedCarName = it },
                onFullScanClick = { carName -> 
                    navController.navigate(Screen.Upload.createRoute(carName)) 
                },
                onInteriorClick = { carName -> navController.navigate(Screen.Interior.createRoute(carName)) },
                onExteriorClick = { carName -> navController.navigate(Screen.Exterior.createRoute(carName)) },
                onPaperworkClick = { carName -> navController.navigate(Screen.Paperwork.createRoute(carName)) },
                onHomeClick = { /* Already on Home */ },
                onReportsClick = { carName -> 
                    navigateToTab(Screen.Reports.createRoute(carName, interiorCount, exteriorCount, paperworkCount)) 
                },
                onProfileClick = { navigateToTab(Screen.Profile.route) },
                onHistoryClick = { item: InspectionHistory ->
                    navController.navigate(Screen.History.createRoute(item.id))
                },
                paddingValues = innerPadding
            )
        }

        composable(
            route = Screen.Upload.route,
            arguments = listOf(navArgument("carName") { type = NavType.StringType })
        ) { backStackEntry ->
            val carName = backStackEntry.arguments?.getString("carName") ?: selectedCarName
            UploadScreen(
                carName = carName,
                onBackClick = { navController.popBackStack() },
                onScanClick = {
                    navController.navigate(Screen.Reports.createRoute(carName, interiorCount, exteriorCount, paperworkCount))
                },
                onScanComplete = { damageResponse, scanResults, carNum ->
                    // Map AI damage percentage to exterior score
                    val aiDamageCount = ((damageResponse.damagePercent / 100.0) * 25).toInt().coerceIn(0, 25)
                    exteriorCount = aiDamageCount
                    latestOverallDamage = damageResponse
                    latestScanResults = scanResults
                    latestCarNumber = carNum
                }
            )
        }

        composable(
            route = Screen.Interior.route,
            arguments = listOf(navArgument("carName") { type = NavType.StringType })
        ) { backStackEntry ->
            val carName = backStackEntry.arguments?.getString("carName") ?: selectedCarName
            BackHandler { navController.navigate(Screen.Home.route) }
            InteriorChecklistScreen(
                carName = carName,
                initialCheckedCount = interiorCount,
                onSaveProgress = { interiorCount = it },
                onBackClick = { navController.navigate(Screen.Home.route) }
            )
        }

        composable(
            route = Screen.Exterior.route,
            arguments = listOf(navArgument("carName") { type = NavType.StringType })
        ) { backStackEntry ->
            val carName = backStackEntry.arguments?.getString("carName") ?: selectedCarName
            BackHandler { navController.navigate(Screen.Home.route) }
            ExteriorChecklistScreen(
                carName = carName,
                initialCheckedCount = exteriorCount,
                onSaveProgress = { exteriorCount = it },
                onBackClick = { navController.navigate(Screen.Home.route) }
            )
        }

        composable(
            route = Screen.Paperwork.route,
            arguments = listOf(navArgument("carName") { type = NavType.StringType })
        ) { backStackEntry ->
            val carName = backStackEntry.arguments?.getString("carName") ?: selectedCarName
            BackHandler { navController.navigate(Screen.Home.route) }
            PaperworkChecklistScreen(
                carName = carName,
                initialCheckedCount = paperworkCount,
                onSaveProgress = { paperworkCount = it },
                onBackClick = { navController.navigate(Screen.Home.route) }
            )
        }

        composable(
            route = Screen.History.route,
            arguments = listOf(navArgument("id") { type = NavType.StringType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id")
            val historyItem = historyList.find { it.id == id }

            BackHandler { navController.navigate(Screen.Home.route) }
            HistoryScreen(
                carName = historyItem?.carName ?: "Unknown",
                intCount = historyItem?.interiorCount ?: 0,
                extCount = historyItem?.exteriorCount ?: 0,
                papCount = historyItem?.paperworkCount ?: 0,
                aiDamagePercent = historyItem?.aiDamagePercent ?: 0.0,
                aiDamages = historyItem?.aiDamages ?: emptyList(),
                resultImageUrls = historyItem?.resultImageUrls ?: emptyList(),
                inputImageUrls = historyItem?.inputImageUrls ?: emptyList(),
                carNumber = historyItem?.carNumber ?: "",
                onBackClick = { navController.navigate(Screen.Home.route) }
            )
        }

        composable(
            route = Screen.Reports.route,
            arguments = listOf(
                navArgument("carName") { type = NavType.StringType },
                navArgument("intCount") { type = NavType.IntType },
                navArgument("extCount") { type = NavType.IntType },
                navArgument("papCount") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val carName = Uri.decode(backStackEntry.arguments?.getString("carName") ?: selectedCarName)
            val intC = backStackEntry.arguments?.getInt("intCount") ?: 0
            val extC = backStackEntry.arguments?.getInt("extCount") ?: 0
            val papC = backStackEntry.arguments?.getInt("papCount") ?: 0

            BackHandler { navController.navigate(Screen.Home.route) }
            ReportScreen(
                carName = carName,
                userEmail = userEmail,
                intCount = intC,
                extCount = extC,
                papCount = papC,
                scanResults = latestScanResults,
                overallDamage = latestOverallDamage,
                carNumber = latestCarNumber,
                onBackClick = { navigateToTab(Screen.Home.route) },
                onHomeClick = { navigateToTab(Screen.Home.route) },
                onReportsClick = { /* Already on Reports */ },
                onProfileClick = { navigateToTab(Screen.Profile.route) },
                onSaveToHistory = {
                    try {
                        val date = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())
                        val score = ((intC + extC + papC) * 100) / 110
                        val newItem = InspectionHistory(
                            carName = carName,
                            date = date,
                            interiorCount = intC,
                            exteriorCount = extC,
                            paperworkCount = papC,
                            overallScore = score,
                            aiDamagePercent = latestOverallDamage?.damagePercent ?: 0.0,
                            aiDamages = latestOverallDamage?.damages ?: emptyList(),
                            resultImageUrls = latestScanResults.map { it.resultImageUrl },
                            inputImageUrls = latestScanResults.map { it.inputImageUrl },
                            carNumber = latestCarNumber
                        )
                        historyList.add(0, newItem)
                        
                        // Use .toList() to ensure Gson serializes a plain list, avoiding SnapshotStateList internal issues
                        val historyJson = gson.toJson(historyList.toList())
                        sharedPreferences.edit().putString("history_list", historyJson).apply()
                        
                        // Reset counts and data for next inspection session
                        interiorCount = 0
                        exteriorCount = 0
                        paperworkCount = 0
                        latestScanResults = emptyList()
                        latestOverallDamage = null
                        latestCarNumber = ""
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                },
                historyList = historyList,
                onHistoryItemClick = { item ->
                    if (item.id.isNotEmpty()) {
                        navController.navigate(Screen.History.createRoute(item.id))
                    }
                },
                showSaveButton = true,
                paddingValues = innerPadding
            )
        }

        composable(Screen.Profile.route) {
            BackHandler { navController.navigate(Screen.Home.route) }
            ProfileScreen(
                userEmail = userEmail,
                onBackClick = { navigateToTab(Screen.Home.route) },
                onHomeClick = { navigateToTab(Screen.Home.route) },
                onReportsClick = { 
                    navigateToTab(Screen.Reports.createRoute(selectedCarName, interiorCount, exteriorCount, paperworkCount))
                },
                onProfileClick = { /* Already on Profile */ },
                onLogoutClick = { 
                    // Handle Logout: reset state and navigate to Login
                    userEmail = "user@safecar.ai" 
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                },
                onDeleteAccountClick = {
                    // Navigate to Login Screen on Account Deletion
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                paddingValues = innerPadding
            )
        }
    }
    }
}
