package com.libred

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.libred.ui.navigation.AppNavGraph
import com.libred.ui.theme.LibreDrzdTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LibreDrzdTheme {
                AppNavGraph()
            }
        }
    }
}
