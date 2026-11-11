package com.tarefex.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tarefex.app.data.model.Curso
import com.tarefex.app.ui.components.*
import com.tarefex.app.ui.theme.*
import com.tarefex.app.viewmodel.LoadViewModel

@Composable
fun CursosScreen(vm: LoadViewModel<List<Curso>>) {
    val state by vm.state.collectAsState()
    TelaPadrao("Cursos") {
        EstadoTela(state, vm::carregar) { cursos ->
            SecaoTitulo("Cursos recomendados", "Ver todos")
            TarefexCard { cursos.filter { it.recomendado }.forEach { ItemCurso(it) } }
            SecaoTitulo("Mais cursos para você")
            TarefexCard { cursos.filter { !it.recomendado }.forEach { ItemCurso(it) } }
        }
    }
}

@Composable
private fun ItemCurso(c: Curso) {
    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(c.titulo, fontWeight = FontWeight.Medium, fontSize = 14.sp)
                Text(c.categoria, fontSize = 11.sp, color = TextoSuave)
            }
            Text("${c.progresso}%", fontSize = 12.sp, color = Roxo)
        }
        Spacer(Modifier.height(6.dp))
        BarraProgresso(c.progresso, Azul)
    }
}
