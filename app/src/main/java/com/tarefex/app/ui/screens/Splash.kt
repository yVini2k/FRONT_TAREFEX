package com.tarefex.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tarefex.app.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(aoTerminar: () -> Unit) {
    LaunchedEffect(Unit) { delay(1800); aoTerminar() }
    Column(
        Modifier.fillMaxSize().background(Navy).padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center
    ) {
        // TODO: trocar por o logo exportado do Figma (res/drawable/logo_tarefex.svg)
        Row {
            Text("TAREFE", color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Bold)
            Text("X", color = Verde, fontSize = 34.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(12.dp))
        Text("Tarefas de hoje,\nconquistas de amanhã.", color = Color.White.copy(alpha = .7f),
            textAlign = TextAlign.Center, fontSize = 14.sp)
        Spacer(Modifier.height(48.dp))
        CircularProgressIndicator(color = Azul, modifier = Modifier.size(28.dp), strokeWidth = 3.dp)
        Spacer(Modifier.height(8.dp))
        Text("Carregando...", color = Color.White.copy(alpha = .5f), fontSize = 11.sp)
    }
}
