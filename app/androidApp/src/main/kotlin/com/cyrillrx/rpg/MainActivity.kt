package com.cyrillrx.rpg

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.cyrillrx.rpg.app.App
import com.cyrillrx.rpg.core.presentation.component.exposeTestTags

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val databaseDriverFactory = (application as TtrpgApp).databaseDriverFactory
        setContent {
            Box(Modifier.fillMaxSize().exposeTestTags()) {
                App(databaseDriverFactory)
            }
        }
    }
}
