package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.local.AppDatabase
import com.example.data.repository.WalletRepository
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PayContactScreen
import com.example.ui.screens.PayUpiScreen
import com.example.ui.screens.QrCodeScreen
import com.example.ui.screens.RechargeScreen
import com.example.ui.screens.ScanPayScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.WalletViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // Setup direct constructor injection with manual Factory injection inside ViewModel lifecycle or lazy initialization
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = WalletRepository(database.userDao(), database.transactionDao())
        
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFF0F172A) // Set default matching deep color
                ) {
                    val navController = rememberNavController()
                    
                    // Direct ViewModel instance using manual construction (clean architecture)
                    val walletViewModel: WalletViewModel = viewModel {
                        WalletViewModel(repository)
                    }

                    NavHost(
                        navController = navController,
                        startDestination = "splash"
                    ) {
                        // 1. Splash Screen
                        composable("splash") {
                            SplashScreen(
                                viewModel = walletViewModel,
                                onNavigateToAuth = {
                                    navController.navigate("auth") {
                                        popUpTo("splash") { inclusive = true }
                                    }
                                },
                                onNavigateToHome = {
                                    navController.navigate("home") {
                                        popUpTo("splash") { inclusive = true }
                                    }
                                }
                            )
                        }

                        // 2. Auth Flow Screen
                        composable("auth") {
                            AuthScreen(
                                viewModel = walletViewModel,
                                onAuthSuccess = {
                                    navController.navigate("home") {
                                        popUpTo("auth") { inclusive = true }
                                    }
                                }
                            )
                        }

                        // 3. Main Dashboard Screen
                        composable("home") {
                            HomeScreen(
                                viewModel = walletViewModel,
                                onNavigateToScan = { navController.navigate("scan") },
                                onNavigateToQr = { navController.navigate("qr") },
                                onNavigateToPayContact = { navController.navigate("pay_contact") },
                                onNavigateToPayUpi = { navController.navigate("pay_upi") },
                                onNavigateToRecharge = { navController.navigate("recharge") }
                            )
                        }

                        // 4. QR Code Presenter & Deposit simulation Screen
                        composable("qr") {
                            QrCodeScreen(
                                viewModel = walletViewModel,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }

                        // 5. Scan & Pay Viewfinder / simulated pay Screen
                        composable("scan") {
                            ScanPayScreen(
                                viewModel = walletViewModel,
                                onNavigateBack = { navController.popBackStack() },
                                onNavigateToPayUpiWithPrefill = { upiId, amount, note ->
                                    navController.navigate("pay_upi?upiId=$upiId&amount=$amount&note=$note") {
                                        popUpTo("scan") { inclusive = true }
                                    }
                                }
                            )
                        }

                        // 6. Pay Contact Selector Screen
                        composable("pay_contact") {
                            PayContactScreen(
                                viewModel = walletViewModel,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }

                        // 7. Pay UPI Direct Form Screen (with prefilled values support)
                        composable(
                            route = "pay_upi?upiId={upiId}&amount={amount}&note={note}",
                            arguments = listOf(
                                navArgument("upiId") { type = NavType.StringType; defaultValue = "" },
                                navArgument("amount") { type = NavType.FloatType; defaultValue = 0f },
                                navArgument("note") { type = NavType.StringType; defaultValue = "" }
                            )
                        ) { backStackEntry ->
                            val upiIdParam = backStackEntry.arguments?.getString("upiId") ?: ""
                            val amountParam = backStackEntry.arguments?.getFloat("amount") ?: 0f
                            val noteParam = backStackEntry.arguments?.getString("note") ?: ""

                            PayUpiScreen(
                                viewModel = walletViewModel,
                                prefilledUpiId = upiIdParam,
                                prefilledAmount = amountParam.toDouble(),
                                prefilledNote = noteParam,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }

                        // Fallback route for Pay UPI without params
                        composable("pay_upi") {
                            PayUpiScreen(
                                viewModel = walletViewModel,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }

                        // 8. Mobile Recharge Screen with platform fee
                        composable("recharge") {
                            RechargeScreen(
                                viewModel = walletViewModel,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
