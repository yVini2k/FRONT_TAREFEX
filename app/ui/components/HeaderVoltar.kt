package com.tarefex.app.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tarefex.app.ui.theme.Navy

/** Cabeçalho claro: botão voltar + título centralizado (mesmo visual da tela Criar OS). */
@Composable
fun HeaderVoltar(titulo: String, aoVoltar: () -> Unit) {
    Box(Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 8.dp, vertical = 12.dp)) {
        IconButton(onClick = aoVoltar, Modifier.align(Alignment.CenterStart)) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Voltar", tint = Navy)
        }
        Text(titulo, Modifier.align(Alignment.Center), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Navy)
    }
}
