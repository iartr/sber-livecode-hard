package com.sber.systemdesigninterview

import android.content.pm.ApplicationInfo
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.CompositionLocalProvider
import com.sber.systemdesigninterview.di.AppComponent
import com.sber.systemdesigninterview.di.LocalAppComponent
import com.sber.systemdesigninterview.navigation.BankNavHost
import com.sber.systemdesigninterview.ui.theme.BankTheme

class MainActivity : AppCompatActivity() {

    private val appComponent: AppComponent by lazy {
        (application as BankApp).appComponent
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val isDebuggable = applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0
        if (!isDebuggable) {
            window.setFlags(
                WindowManager.LayoutParams.FLAG_SECURE,
                WindowManager.LayoutParams.FLAG_SECURE,
            )
        }
        enableEdgeToEdge()
        setContent {
            CompositionLocalProvider(LocalAppComponent provides appComponent) {
                BankTheme {
                    BankNavHost()
                }
            }
        }
    }

    // TODO: [Interview — Android SDK] 1. checkSessionTimeout() вызывается в onResume(). Почему именно onResume(), а не onStart()?

    override fun onResume() {
        super.onResume()
        appComponent.sessionManager().checkSessionTimeout()
    }

    override fun onUserInteraction() {
        super.onUserInteraction()
        appComponent.sessionManager().onUserActivity()
    }
}
