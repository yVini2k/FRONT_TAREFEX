package com.tarefex.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tarefex.app.data.model.DashboardData
import com.tarefex.app.ui.components.*
import com.tarefex.app.ui.theme.*
import com.tarefex.app.viewmodel.LoadViewModel
import com.tarefex.app.viewmodel.UiState

@Composable
fun DashboardScreen(vm: LoadViewModel<DashboardData>, aoVerProgresso: () -> Unit, aoVerRecompensas: () -> Unit) {
    val state by vm.state.collectAsState()
    val dados = (state as? UiState.Success)?.data
    TelaPadrao("Olá, ${dados?.usuario?.nome ?: "Aprendiz"}!", dados?.usuario?.cargo) {
        AvisoDadosDemonstrativos("Resumo de tarefas, atividades e progresso desta página ainda contém dados demonstrativos.")
        EstadoTela(state, vm::carregar) { d ->
            TarefexCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Seu saldo", fontSize = 12.sp, color = TextoSuave)
                        Text("${d.usuario.pontos.fmt()} pts", fontSize = 26.sp, fontWeight = FontWeight.Bold)
                        Text("Resgatar recompensas", fontSize = 12.sp, color = Roxo,
                            modifier = Modifier.clickable(onClick = aoVerRecompensas))
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Nível ${d.usuario.nivel}", fontWeight = FontWeight.Bold)
                        Text(d.usuario.nivelNome, color = Roxo, fontSize = 12.sp)
                    }
                }
            }
            SecaoTitulo("Resumo do dia", "Ver relatório", aoVerProgresso)
            TarefexCard {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    Indicador(d.resumo.tarefas.toString(), "Tarefas")
                    Indicador(d.resumo.cursos.toString(), "Curso")
                    Indicador(d.resumo.xp.toString(), "XP ganho")
                }
            }
            SecaoTitulo("Atividades recentes")
            TarefexCard {
                d.atividades.forEach { a ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.CheckCircle, null, tint = Verde, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(a.titulo, Modifier.weight(1f), fontSize = 13.sp)
                        Text("+${a.xp} XP", color = Ambar, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Row(
                Modifier.fillMaxWidth().background(Navy, RoundedCornerShape(16.dp)).padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Continue assim!", color = Color.White, fontWeight = FontWeight.Bold)
                    Text("Faltam 200 pontos para o próximo nível.", color = Color.White.copy(alpha = .7f), fontSize = 12.sp)
                }
                Icon(Icons.Filled.EmojiEvents, null, tint = Ambar)
            }
        }
    }
}

@Composable
private fun Indicador(valor: String, rotulo: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(valor, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Roxo)
        Text(rotulo, fontSize = 11.sp, color = TextoSuave)
    }
}
