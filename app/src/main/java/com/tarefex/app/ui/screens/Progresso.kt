package com.tarefex.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tarefex.app.data.model.Progresso
import com.tarefex.app.ui.components.*
import com.tarefex.app.ui.theme.*
import com.tarefex.app.viewmodel.LoadViewModel

@Composable
fun ProgressoScreen(vm: LoadViewModel<Progresso>) {
    val state by vm.state.collectAsState()
    TelaPadrao("Progresso") {
        AvisoDadosDemonstrativos("O histórico, a sequência e o percentual de progresso ainda usam dados demonstrativos.")
        EstadoTela(state, vm::carregar) { p ->
            TarefexCard {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Progresso geral", fontSize = 12.sp, color = TextoSuave)
                    Spacer(Modifier.height(12.dp))
                    Box(contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(
                            progress = { p.percentual / 100f }, modifier = Modifier.size(110.dp),
                            color = Roxo, trackColor = Borda, strokeWidth = 10.dp
                        )
                        Text("${p.percentual}%", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("Nível ${p.nivel}", fontWeight = FontWeight.Bold)
                }
            }
            SecaoTitulo("Histórico de pontos")
            TarefexCard {
                p.historico.forEach { h ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(h.titulo, fontSize = 13.sp)
                            Text(h.data, fontSize = 11.sp, color = TextoSuave)
                        }
                        Text("+${h.pontos.fmt()}", color = Ambar, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
            Column(Modifier.fillMaxWidth().background(Navy, RoundedCornerShape(16.dp)).padding(16.dp)) {
                Text("Sequência atual: ${p.sequenciaDias} dias", color = Color.White, fontWeight = FontWeight.Bold)
                Text("Continue concluindo tarefas para manter o ritmo.", color = Color.White.copy(alpha = .7f), fontSize = 12.sp)
            }
        }
    }
}
