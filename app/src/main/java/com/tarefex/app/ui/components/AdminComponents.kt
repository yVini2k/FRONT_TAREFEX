package com.tarefex.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tarefex.app.ui.navigation.Rotas
import com.tarefex.app.ui.theme.*

fun iniciais(nome: String) =
    nome.trim().split(" ").filter { it.isNotBlank() }.take(2).joinToString("") { it.first().uppercase() }

@Composable
fun Avatar(texto: String, tamanho: Dp = 36.dp) {
    Box(Modifier.size(tamanho).clip(CircleShape).background(Color(0xFFE4D7FB)), Alignment.Center) {
        Text(texto, color = Roxo, fontWeight = FontWeight.Bold, fontSize = 12.sp)
    }
}

@Composable
fun HeaderAdmin(titulo: String, subtitulo: String? = null, aoVoltar: (() -> Unit)? = null) {
    Row(
        Modifier.fillMaxWidth().background(Navy).statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (aoVoltar != null) {
            IconButton(onClick = aoVoltar) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Voltar", tint = Color.White) }
        }
        Column(Modifier.weight(1f).padding(start = if (aoVoltar == null) 4.dp else 0.dp)) {
            Text(titulo, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            if (subtitulo != null) Text(subtitulo, color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
        }
        Avatar("A")
    }
}

@Composable
fun TelaAdmin(
    titulo: String, subtitulo: String? = null, aoVoltar: (() -> Unit)? = null,
    conteudo: @Composable ColumnScope.() -> Unit
) {
    Column(Modifier.fillMaxSize().background(Lavanda)) {
        HeaderAdmin(titulo, subtitulo, aoVoltar)
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            content = conteudo
        )
    }
}

@Composable
fun Etiqueta(texto: String, cor: Color = Roxo) {
    Text(
        texto, color = cor, fontSize = 10.sp, fontWeight = FontWeight.Bold,
        modifier = Modifier.background(cor.copy(alpha = 0.12f), RoundedCornerShape(8.dp)).padding(horizontal = 8.dp, vertical = 3.dp)
    )
}

@Composable
fun Kpi(valor: String, rotulo: String, cor: Color, modifier: Modifier = Modifier) {
    TarefexCard(modifier) {
        Text(rotulo, fontSize = 11.sp, color = TextoSuave)
        Text(valor, fontSize = 26.sp, fontWeight = FontWeight.Bold, color = cor)
    }
}

@Composable
fun GraficoLinha(valores: List<Int>, modifier: Modifier = Modifier, cor: Color = Azul) {
    Canvas(modifier.fillMaxWidth().height(110.dp)) {
        if (valores.size < 2) return@Canvas
        val max = (valores.maxOrNull() ?: 1).toFloat()
        val min = (valores.minOrNull() ?: 0).toFloat()
        val faixa = (max - min).coerceAtLeast(1f)
        val dx = size.width / (valores.size - 1)
        val caminho = Path()
        valores.forEachIndexed { i, v ->
            val x = i * dx
            val y = size.height * 0.95f - ((v - min) / faixa) * size.height * 0.85f
            if (i == 0) caminho.moveTo(x, y) else caminho.lineTo(x, y)
        }
        drawLine(Borda, Offset(0f, size.height), Offset(size.width, size.height), 2f)
        drawPath(caminho, cor, style = Stroke(width = 5f, cap = StrokeCap.Round))
    }
}

private data class ItemAdm(val rota: String, val rotulo: String, val icone: ImageVector)

private val itensAdm = listOf(
    ItemAdm(Rotas.ADM_DASH, "Dashboard", Icons.Filled.Dashboard),
    ItemAdm(Rotas.ADM_USUARIOS, "Usuários", Icons.Filled.People),
    ItemAdm(Rotas.ADM_CURSOS, "Cursos", Icons.Filled.MenuBook),
    ItemAdm(Rotas.ADM_OS, "OS", Icons.Filled.Assignment),
    ItemAdm(Rotas.ADM_TAREFAS, "Tarefas", Icons.Filled.Checklist),
    ItemAdm(Rotas.ADM_MAIS, "Mais", Icons.Filled.MoreHoriz)
)

@Composable
fun BarraAdmin(rotaAtiva: String?, aoIr: (String) -> Unit) {
    Surface(shadowElevation = 8.dp, color = Color.White) {
        Row(
            Modifier.fillMaxWidth().navigationBarsPadding().padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically
        ) {
            itensAdm.forEach { item ->
                val cor = if (rotaAtiva == item.rota) Roxo else TextoSuave
                Column(
                    Modifier.clickable { aoIr(item.rota) }.padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(item.icone, item.rotulo, tint = cor)
                    Text(item.rotulo, color = cor, fontSize = 10.sp)
                }
            }
        }
    }
}
