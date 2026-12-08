package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.MindcraftRepository
import com.example.data.SettingsDataStore
import com.example.ui.navigation.MindcraftNavGraph
import com.example.ui.theme.Mindcraft3DTheme
import com.example.ui.viewmodel.MindcraftViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val repository = remember { MindcraftRepository() }
            val settingsStore = remember { SettingsDataStore(applicationContext) }
            val viewModel: MindcraftViewModel = viewModel(
                factory = MindcraftViewModel.Factory(repository, settingsStore)
            )
            Mindcraft3DTheme {
                MindcraftNavGraph(
                    viewModel = viewModel,
                    onQuitApplication = { finish() }
                )
            }
        }
    }
}
