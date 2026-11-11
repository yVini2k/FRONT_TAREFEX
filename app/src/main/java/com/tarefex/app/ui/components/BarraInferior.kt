package com.tarefex.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tarefex.app.ui.navigation.Rotas
import com.tarefex.app.ui.theme.*

private data class ItemBarra(val rota: String, val rotulo: String, val icone: ImageVector)

private val itens = listOf(
    ItemBarra(Rotas.DASHBOARD, "Dashboard", Icons.Filled.Home),
    ItemBarra(Rotas.TAREFAS, "Tarefas", Icons.Filled.CheckCircle),
    ItemBarra(Rotas.CURSOS, "Cursos", Icons.Filled.School),
    ItemBarra(Rotas.PERFIL, "Perfil", Icons.Filled.Person)
)

@Composable
fun BarraInferior(rotaAtual: String?, aoIr: (String) -> Unit, aoClicarMais: () -> Unit) {
    Surface(shadowElevation = 8.dp, color = Color.White) {
        Row(
            Modifier.fillMaxWidth().navigationBarsPadding().padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically
        ) {
            Item(itens[0], rotaAtual, aoIr); Item(itens[1], rotaAtual, aoIr)
            Box(
                Modifier.size(44.dp).clip(CircleShape).background(Azul).clickable(onClick = aoClicarMais),
                Alignment.Center
            ) { Icon(Icons.Filled.Add, "Adicionar", tint = Color.White) }
            Item(itens[2], rotaAtual, aoIr); Item(itens[3], rotaAtual, aoIr)
        }
    }
}

@Composable
private fun Item(item: ItemBarra, rotaAtual: String?, aoIr: (String) -> Unit) {
    val cor = if (rotaAtual == item.rota) Roxo else TextoSuave
    Column(Modifier.clickable { aoIr(item.rota) }.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(item.icone, item.rotulo, tint = cor)
        Text(item.rotulo, color = cor, fontSize = 10.sp)
    }
}
