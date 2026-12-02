package com.tarefex.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tarefex.app.ui.components.*
import com.tarefex.app.ui.theme.*
import com.tarefex.app.viewmodel.TarefasViewModel

@Composable
fun TarefasScreen(vm: TarefasViewModel) {
    val state by vm.state.collectAsState()
    var aba by remember { mutableIntStateOf(0) }
    TelaPadrao("Tarefas") {
        AvisoDadosDemonstrativos("As tarefas ainda usam dados demonstrativos. A API não oferece estas rotas neste momento.")
        vm.erroAcao?.let { erro ->
            Text(erro, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
            TextButton(onClick = { vm.limparErroAcao() }) { Text("Fechar") }
        }
        EstadoTela(state, vm::carregar) { todas ->
            val pendentes = todas.filter { !it.concluida }
            val concluidas = todas.filter { it.concluida }
            TabRow(selectedTabIndex = aba, containerColor = androidx.compose.ui.graphics.Color.Transparent) {
                Tab(aba == 0, { aba = 0 }, text = { Text("Pendentes (${pendentes.size})") })
                Tab(aba == 1, { aba = 1 }, text = { Text("Concluídas (${concluidas.size})") })
            }
            TarefexCard {
                (if (aba == 0) pendentes else concluidas).forEach { t ->
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(t.concluida, { if (!t.concluida) vm.concluir(t.id) }, enabled = vm.processandoId != t.id,
                            colors = CheckboxDefaults.colors(checkedColor = Verde))
                        Column(Modifier.weight(1f)) {
                            Text(t.titulo, fontSize = 14.sp,
                                textDecoration = if (t.concluida) TextDecoration.LineThrough else null)
                            Text("+${t.pontos} PTS · +${t.xp} XP", fontSize = 11.sp, color = Ambar)
                        }
                    }
                }
                if ((if (aba == 0) pendentes else concluidas).isEmpty())
                    Text("Nada por aqui.", color = TextoSuave, fontSize = 13.sp)
            }
            SecaoTitulo("Progresso diário")
            TarefexCard {
                val pct = if (todas.isEmpty()) 0 else concluidas.size * 100 / todas.size
                Row {
                    Text("${concluidas.size} de ${todas.size} tarefas concluídas", Modifier.weight(1f), fontSize = 13.sp)
                    Text("$pct%", fontWeight = FontWeight.Bold, color = Roxo)
                }
                Spacer(Modifier.height(8.dp))
                BarraProgresso(pct, Roxo)
            }
        }
    }
}
