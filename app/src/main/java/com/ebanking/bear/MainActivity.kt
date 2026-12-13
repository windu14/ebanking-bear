// File: app/src/main/java/com/ebanking/bear/MainActivity.kt
package com.ebanking.bear

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ebanking.bear.di.AppContainer
import com.ebanking.bear.ui.navigation.BearNavGraph
import com.ebanking.bear.ui.state.BearBankViewModel
import com.ebanking.bear.ui.theme.EBankingBearTheme

class MainActivity : ComponentActivity() {

    private lateinit var appContainer: AppContainer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        appContainer = AppContainer(applicationContext)

        setContent {
            EBankingBearTheme {
                val bearBankViewModel: BearBankViewModel = viewModel(
                    factory = appContainer.viewModelFactory
                )
                BearNavGraph(viewModel = bearBankViewModel)
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::appContainer.isInitialized && isFinishing) {
            appContainer.close()
        }
    }
}
