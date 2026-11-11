package com.tarefex.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tarefex.app.data.model.PerfilData
import com.tarefex.app.ui.components.*
import com.tarefex.app.ui.theme.*
import com.tarefex.app.viewmodel.LoadViewModel

@Composable
fun PerfilScreen(vm: LoadViewModel<PerfilData>, aoSair: () -> Unit) {
    val state by vm.state.collectAsState()
    TelaPadrao("Meu perfil") {
        EstadoTela(state, vm::carregar) { d ->
            TarefexCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(56.dp).clip(CircleShape).background(Borda), Alignment.Center) {
                        Icon(Icons.Filled.Person, null, tint = Roxo, modifier = Modifier.size(32.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(d.usuario.nome, fontWeight = FontWeight.Bold)
                        Text(d.usuario.cargo, fontSize = 12.sp, color = TextoSuave)
                        Text("Nível ${d.usuario.nivel} · ${d.usuario.nivelNome}", fontSize = 12.sp, color = Roxo)
                    }
                }
            }
            TarefexCard {
                Text("Saldo disponível", fontSize = 12.sp, color = TextoSuave)
                Text("${d.usuario.pontos.fmt()} pontos", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
            SecaoTitulo("Recompensas resgatadas")
            TarefexCard {
                d.resgatadas.forEach { r ->
                    Column(Modifier.padding(vertical = 6.dp)) {
                        Text(r.titulo, fontSize = 14.sp)
                        Text("Concluído em ${r.dataResgate ?: "-"}", fontSize = 11.sp, color = TextoSuave)
                    }
                }
            }
            OutlinedButton(onClick = aoSair, Modifier.fillMaxWidth()) { Text("Sair") }
        }
    }
}
