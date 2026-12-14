package com.easystudy.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import com.easystudy.app.ui.EasyStudyNav
import com.easystudy.app.ui.LocalAppContainer
import com.easystudy.app.ui.theme.EasyStudyTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as EasyStudyApp).container
        setContent {
            EasyStudyTheme {
                CompositionLocalProvider(LocalAppContainer provides container) {
                    Surface(modifier = Modifier.fillMaxSize()) {
                        EasyStudyNav()
                    }
                }
            }
        }
    }
}
