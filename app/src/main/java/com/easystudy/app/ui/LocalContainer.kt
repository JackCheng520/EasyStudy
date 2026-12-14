package com.easystudy.app.ui

import androidx.compose.runtime.staticCompositionLocalOf
import com.easystudy.app.AppContainer

val LocalAppContainer = staticCompositionLocalOf<AppContainer> {
    error("AppContainer not provided")
}
