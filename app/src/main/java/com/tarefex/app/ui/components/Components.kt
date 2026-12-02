package com.tarefex.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tarefex.app.ui.theme.*
import com.tarefex.app.viewmodel.UiState
import java.util.Locale

fun Int.fmt(): String = String.format(Locale("pt", "BR"), "%,d", this)

@Composable
fun TarefexHeader(titulo: String, subtitulo: String? = null) {
    Row(
        Modifier.fillMaxWidth().background(Navy).statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(titulo, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            if (subtitulo != null) Text(subtitulo, color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
        }
        Icon(Icons.Filled.Notifications, "Notificações", tint = Color.White)
        Spacer(Modifier.width(14.dp))
        Icon(Icons.Filled.Settings, "Configurações", tint = Color.White)
    }
}

/** Estrutura padrão: header navy + conteúdo rolável em fundo lavanda. */
@Composable
fun TelaPadrao(titulo: String, subtitulo: String? = null, conteudo: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize().background(Lavanda)) {
        TarefexHeader(titulo, subtitulo)
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            content = conteudo
        )
    }
}

@Composable
fun TarefexCard(modifier: Modifier = Modifier, conteudo: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Borda)
    ) { Column(Modifier.padding(16.dp), content = conteudo) }
}

@Composable
fun AvisoDadosDemonstrativos(texto: String = "Esta área usa dados demonstrativos e ainda não está sincronizada com a API.") {
    Surface(
        color = Color(0xFFFFF4D6),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, Color(0xFFE7D49B))
    ) {
        Text(texto, Modifier.fillMaxWidth().padding(12.dp), color = Navy, fontSize = 12.sp)
    }
}

@Composable
fun SecaoTitulo(texto: String, acao: String? = null, aoClicar: () -> Unit = {}) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(texto, Modifier.weight(1f), fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Navy)
        if (acao != null) TextButton(onClick = aoClicar) { Text(acao, color = Roxo, fontSize = 12.sp) }
    }
}

@Composable
fun BarraProgresso(percentual: Int, cor: Color = Azul, modifier: Modifier = Modifier) {
    LinearProgressIndicator(
        progress = { percentual.coerceIn(0, 100) / 100f },
        modifier = modifier.fillMaxWidth().height(8.dp),
        color = cor, trackColor = Borda, strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
    )
}

@Composable
fun <T> EstadoTela(state: UiState<T>, aoTentarNovamente: () -> Unit, conteudo: @Composable (T) -> Unit) {
    when (state) {
        is UiState.Loading -> Box(Modifier.fillMaxWidth().padding(48.dp), Alignment.Center) {
            CircularProgressIndicator(color = Azul)
        }
        is UiState.Error -> Column(
            Modifier.fillMaxWidth().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(state.mensagem, color = TextoSuave)
            Spacer(Modifier.height(12.dp))
            Button(onClick = aoTentarNovamente, colors = ButtonDefaults.buttonColors(containerColor = Navy)) {
                Text("Tentar novamente")
            }
        }
        is UiState.Success -> conteudo(state.data)
    }
}
