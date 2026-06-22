package com.sber.systemdesigninterview.di

import androidx.compose.runtime.staticCompositionLocalOf

val LocalAppComponent = staticCompositionLocalOf<AppComponent> {
    error("AppComponent not provided. Did you forget CompositionLocalProvider in setContent {}?")
}
