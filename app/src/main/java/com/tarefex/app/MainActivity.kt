package com.tarefex.app

import android.os.Bundle
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.tarefex.app.ui.navigation.AppNav
import com.tarefex.app.ui.theme.TarefexTheme

class MainActivity : ComponentActivity() {
    private var retornoPagamento by mutableStateOf<Uri?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        retornoPagamento = intent?.data
        enableEdgeToEdge()
        setContent {
            TarefexTheme {
                AppNav(retornoPagamento) { retornoPagamento = null }
            }
        }
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        retornoPagamento = intent.data
    }
}
