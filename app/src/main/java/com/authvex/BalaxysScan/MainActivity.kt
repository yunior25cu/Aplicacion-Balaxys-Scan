package com.authvex.BalaxysScan

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.authvex.BalaxysScan.data.api.ApiService
import com.authvex.BalaxysScan.data.local.AuthPreferences
import com.authvex.BalaxysScan.data.repository.InvoiceRepository
import com.authvex.BalaxysScan.ui.login.LoginScreen
import com.authvex.BalaxysScan.ui.login.LoginViewModel
import com.authvex.BalaxysScan.ui.scan.ScanScreen
import com.authvex.BalaxysScan.ui.scan.ScanViewModel
import com.authvex.BalaxysScan.ui.status.StatusScreen
import com.authvex.BalaxysScan.ui.status.StatusViewModel
import com.authvex.BalaxysScan.ui.theme.BalaxysScanTheme
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val authPreferences = AuthPreferences(applicationContext)
        
        // Configuración de logging dinámica según el build type
        val logging = HttpLoggingInterceptor().apply { 
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY else HttpLoggingInterceptor.Level.NONE
        }

        val client = OkHttpClient.Builder()
            .addInterceptor(logging)
            .build()
        
        val json = Json { 
            ignoreUnknownKeys = true 
            coerceInputValues = true
        }
        val retrofit = Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
        
        val apiService = retrofit.create(ApiService::class.java)
        val repository = InvoiceRepository(apiService)

        enableEdgeToEdge()
        setContent {
            BalaxysScanTheme {
                AppNavigation(repository, authPreferences)
            }
        }
    }
}

@Composable
fun AppNavigation(repository: InvoiceRepository, authPreferences: AuthPreferences) {
    val navController = rememberNavController()
    
    NavHost(navController = navController, startDestination = "login") {
        composable("login") {
            val viewModel: LoginViewModel = viewModel(factory = ViewModelFactory(repository, authPreferences))
            LoginScreen(
                viewModel = viewModel,
                onLoginSuccess = {
                    navController.navigate("scan") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }
        composable("scan") {
            val viewModel: ScanViewModel = viewModel(factory = ViewModelFactory(repository, authPreferences))
            ScanScreen(
                viewModel = viewModel,
                onUploadSuccess = { uploadId ->
                    navController.navigate("status/$uploadId")
                }
            )
        }
        composable(
            route = "status/{uploadId}",
            arguments = listOf(navArgument("uploadId") { type = NavType.IntType })
        ) { backStackEntry ->
            val uploadId = backStackEntry.arguments?.getInt("uploadId") ?: 0
            val viewModel: StatusViewModel = viewModel(factory = ViewModelFactory(repository, authPreferences))
            StatusScreen(
                documentId = uploadId,
                viewModel = viewModel,
                onBackToHome = {
                    navController.navigate("scan") {
                        popUpTo("scan") { inclusive = true }
                    }
                }
            )
        }
    }
}

class ViewModelFactory(
    private val repository: InvoiceRepository,
    private val authPreferences: AuthPreferences
) : androidx.lifecycle.ViewModelProvider.Factory {
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(LoginViewModel::class.java) -> LoginViewModel(repository, authPreferences) as T
            modelClass.isAssignableFrom(ScanViewModel::class.java) -> ScanViewModel(repository, authPreferences) as T
            modelClass.isAssignableFrom(StatusViewModel::class.java) -> StatusViewModel(repository, authPreferences) as T
            else -> throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
