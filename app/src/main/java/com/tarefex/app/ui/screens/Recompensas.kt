package com.tarefex.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tarefex.app.data.model.Recompensa
import com.tarefex.app.ui.components.*
import com.tarefex.app.ui.theme.*
import com.tarefex.app.viewmodel.LoadViewModel

@Composable
fun RecompensasScreen(
    vm: LoadViewModel<List<Recompensa>>,
    saldo: Int,
    aoResgatar: (String) -> Unit,
    erroAcao: String? = null
) {
    val state by vm.state.collectAsState()
    TelaPadrao("Recompensas") {
        TarefexCard {
            Text("Você tem", fontSize = 12.sp, color = TextoSuave)
            Text("${saldo.fmt()} pts", fontSize = 26.sp, fontWeight = FontWeight.Bold)
        }
        erroAcao?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
        EstadoTela(state, vm::carregar) { lista ->
            TarefexCard {
                lista.filter { !it.resgatada }.forEach { r ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(r.titulo, fontSize = 14.sp)
                            Text("${r.custo.fmt()} pts", fontSize = 11.sp, color = TextoSuave)
                        }
                        OutlinedButton(
                            onClick = { aoResgatar(r.id) }, enabled = r.disponivel && saldo >= r.custo,
                            contentPadding = PaddingValues(horizontal = 12.dp)
                        ) { Text(if (r.disponivel) "Resgatar" else "Indisponível", fontSize = 12.sp) }
                    }
                }
            }
        }
    }
}
