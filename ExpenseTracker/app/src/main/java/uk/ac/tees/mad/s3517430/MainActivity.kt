package uk.ac.tees.mad.s3517430

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.compose.rememberNavController
import dagger.hilt.android.AndroidEntryPoint
import uk.ac.tees.mad.s3517430.navigation.AppNavigation
import uk.ac.tees.mad.s3517430.ui.theme.ExpenseTrackerTheme
import kotlinx.coroutines.delay

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        // Install splash screen
        val splashScreen = installSplashScreen()

        super.onCreate(savedInstanceState)

        // Keep splash screen visible while loading
        var keepSplashScreenOn = true
        splashScreen.setKeepOnScreenCondition { keepSplashScreenOn }

        enableEdgeToEdge()

        setContent {
            ExpenseTrackerTheme {
                // Set splash screen timer
                LaunchedEffect(Unit) {
                    delay(2000) // 2 seconds splash screen
                    keepSplashScreenOn = false
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    ExpenseTrackerAppUI()
                }
            }
        }
    }
}

@Composable
fun ExpenseTrackerAppUI() {
    val navController = rememberNavController()
    AppNavigation(navController = navController)
}
