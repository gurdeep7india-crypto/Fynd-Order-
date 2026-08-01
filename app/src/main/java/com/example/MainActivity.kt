package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppDatabase
import com.example.data.repository.FyndRepository
import com.example.ui.screens.AdminContainer
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.StoreUserContainer
import com.example.ui.theme.StyleBaazarTheme
import com.example.ui.viewmodel.AdminViewModel
import com.example.ui.viewmodel.AuthViewModel
import com.example.ui.viewmodel.StoreUserViewModel
import com.example.ui.viewmodel.StoreUserViewModelFactory
import com.example.ui.viewmodel.ViewModelFactory

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = AppDatabase.getDatabase(applicationContext)
        val repository = FyndRepository(database)

        setContent {
            StyleBaazarTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    StyleBaazarFyndApp(repository = repository)
                }
            }
        }
    }
}

@Composable
fun StyleBaazarFyndApp(repository: FyndRepository) {
    val factory = remember { ViewModelFactory(repository) }
    val authViewModel: AuthViewModel = viewModel(factory = factory)
    val adminViewModel: AdminViewModel = viewModel(factory = factory)

    val authState by authViewModel.authState.collectAsState()
    val activeStores by repository.activeStores.collectAsState(initial = emptyList())

    if (!authState.isLoggedIn) {
        LoginScreen(
            authViewModel = authViewModel,
            activeStores = activeStores
        )
    } else {
        if (authState.role == "ADMIN") {
            AdminContainer(
                adminViewModel = adminViewModel,
                adminUserId = authState.userId,
                onLogout = { authViewModel.logout() }
            )
        } else {
            val storeUserFactory = remember(authState.storeId) {
                StoreUserViewModelFactory(repository, authState.storeId)
            }
            val storeUserViewModel: StoreUserViewModel = viewModel(factory = storeUserFactory)

            StoreUserContainer(
                storeUserViewModel = storeUserViewModel,
                storeId = authState.storeId,
                userId = authState.userId,
                onLogout = { authViewModel.logout() }
            )
        }
    }
}
