package com.example.pc02_20100798

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.pc02_20100798.ui.theme.PC02_20100798Theme
import com.google.firebase.FirebaseApp

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        try {
            FirebaseApp.initializeApp(this)
            Log.d("FIREBASE_TEST", "Firebase inicializado correctamente")
        } catch (e: Exception) {
            Log.e("FIREBASE_TEST", "Error inicializando Firebase: ${e.message}")
        }

        setContent {
            PC02_20100798Theme {
                Liga1App()
            }
        }
    }

}

@Composable
fun Liga1App() {
    val navController = rememberNavController()
    Surface(color = MaterialTheme.colorScheme.background) {
        AppNavHost(navController)
    }
}

@Composable
fun AppNavHost(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = "registro"
    ) {
        composable("registro") {
            RegistroScreen(
                onGuardado = {
                    navController.navigate("listado")
                }
            )
        }
        composable("listado") {
            ListadoScreen()
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewLiga1() {
    PC02_20100798Theme {
        Liga1App()
    }
}


