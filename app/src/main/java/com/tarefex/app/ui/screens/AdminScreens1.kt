package com.tarefex.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tarefex.app.data.model.*
import com.tarefex.app.ui.components.*
import com.tarefex.app.ui.theme.*
import com.tarefex.app.viewmodel.LoadViewModel
import com.tarefex.app.viewmodel.UiState
import kotlinx.coroutines.launch

private val Vermelho = Color(0xFFD64545)

@Composable
fun AdminDashboardScreen(vm: LoadViewModel<AdminDashboard>) {
    val state by vm.state.collectAsState()
    val dados = (state as? UiState.Success)?.data
    TelaAdmin("Olá, Admin", "Gestão de aprendizes" + (dados?.let { " · ${it.organizacao}" } ?: "")) {
        AvisoDadosDemonstrativos("Os indicadores e atividades do painel de gestão ainda são demonstrativos.")
        EstadoTela(state, vm::carregar) { d ->
            SecaoTitulo("Indicadores")
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Kpi(d.aprendizesAtivos.toString(), "Aprendizes ativos", Azul, Modifier.weight(1f))
                Kpi(d.cadastrosPendentes.toString(), "Cadastros pendentes", Ambar, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Kpi(d.tarefasAtrasadas.toString(), "Tarefas atrasadas", Vermelho, Modifier.weight(1f))
                Kpi("${d.frequenciaMedia}%", "Frequência média", Verde, Modifier.weight(1f))
            }
            SecaoTitulo("Pendências")
            TarefexCard {
                d.pendencias.forEach { p ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(p.titulo, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                            Text(p.detalhe, fontSize = 11.sp, color = TextoSuave)
                        }
                        Etiqueta(p.tag)
                    }
                }
            }
            SecaoTitulo("Atividade recente")
            TarefexCard {
                d.atividades.forEachIndexed { i, a ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(8.dp).clip(CircleShape).background(if (i % 2 == 0) Verde else Azul))
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(a.titulo, fontSize = 13.sp)
                            Text(a.detalhe, fontSize = 11.sp, color = TextoSuave)
                        }
                        Text(a.hora, fontSize = 11.sp, color = TextoSuave)
                    }
                }
            }
            SecaoTitulo("Tendências")
            TarefexCard {
                Text("Frequência mensal", fontSize = 12.sp, color = TextoSuave)
                Spacer(Modifier.height(8.dp))
                GraficoLinha(d.frequenciaMensal)
            }
            SecaoTitulo("Aprendizes por status")
            TarefexCard {
                Text("${d.totalCadastrados} aprendizes cadastrados", fontSize = 13.sp)
                Spacer(Modifier.height(8.dp))
                val s = d.porStatus
                Row(Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp))) {
                    Box(Modifier.weight(s.ativos.coerceAtLeast(1).toFloat()).fillMaxHeight().background(Verde))
                    Box(Modifier.weight(s.inativos.coerceAtLeast(1).toFloat()).fillMaxHeight().background(Vermelho))
                    Box(Modifier.weight(s.pendentes.coerceAtLeast(1).toFloat()).fillMaxHeight().background(Ambar))
                }
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    Legenda("Ativos", s.ativos, Verde); Legenda("Inativos", s.inativos, Vermelho); Legenda("Pendentes", s.pendentes, Ambar)
                }
            }
        }
    }
}

@Composable
private fun Legenda(rotulo: String, valor: Int, cor: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(valor.toString(), fontWeight = FontWeight.Bold, color = cor)
        Text(rotulo, fontSize = 11.sp, color = TextoSuave)
    }
}

@Composable
fun UsuariosScreen(vm: LoadViewModel<List<UsuarioAdm>>, aoAbrir: (String) -> Unit, aoNovo: () -> Unit) {
    val state by vm.state.collectAsState()
    var busca by remember { mutableStateOf("") }
    var filtro by remember { mutableIntStateOf(0) }
    TelaAdmin("Usuários", "Consulte e gerencie os colaboradores") {
        Button(
            onClick = aoNovo, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Navy)
        ) { Text("+ Novo usuário") }
        OutlinedTextField(
            busca, { busca = it }, Modifier.fillMaxWidth(), singleLine = true,
            placeholder = { Text("Buscar por nome, e-mail ou cargo") }, shape = RoundedCornerShape(12.dp)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Todos", "Estagiários", "Aprendizes").forEachIndexed { i, t ->
                FilterChip(filtro == i, { filtro = i }, label = { Text(t) })
            }
        }
        EstadoTela(state, vm::carregar) { lista ->
            val filtrada = lista.filter {
                (filtro == 0 || (filtro == 1 && it.tipo == "Estagiário") || (filtro == 2 && it.tipo == "Aprendiz")) &&
                    (busca.isBlank() || it.nome.contains(busca, true) || it.email.contains(busca, true) || it.area.contains(busca, true))
            }
            TarefexCard {
                filtrada.forEach { u ->
                    Row(
                        Modifier.fillMaxWidth().clickable { aoAbrir(u.id) }.padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Avatar(iniciais(u.nome))
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(u.nome, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            Text("${u.tipo} · ${u.area}", fontSize = 11.sp, color = TextoSuave)
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = TextoSuave)
                    }
                }
                if (filtrada.isEmpty()) Text("Nenhum usuário encontrado.", color = TextoSuave, fontSize = 13.sp)
            }
        }
    }
}

@Composable
fun UsuarioPerfilScreen(
    vm: LoadViewModel<UsuarioAdm>,
    aoVoltar: () -> Unit,
    aoEditar: (String) -> Unit
) {
    val state by vm.state.collectAsState()
    TelaAdmin("Perfil do usuário", "Visão geral do desenvolvimento", aoVoltar) {
        EstadoTela(state, vm::carregar) { u ->
            TarefexCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Avatar(iniciais(u.nome), 56.dp)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(u.nome, fontWeight = FontWeight.Bold)
                        Text(u.email, fontSize = 12.sp, color = TextoSuave)
                        Spacer(Modifier.height(4.dp))
                        Etiqueta("${u.tipo} · ${u.status}", Verde)
                    }
                }
            }
            AvisoDadosDemonstrativos("A API fornece nome, e-mail, XP e pontos. Os demais indicadores deste perfil são demonstrativos.")
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Kpi(u.nivel.toString(), "Nível", Roxo, Modifier.weight(1f))
                Kpi(u.xp.fmt(), "XP total", Azul, Modifier.weight(1f))
                Kpi(u.pontos.fmt(), "Pontos", Ambar, Modifier.weight(1f))
            }
            TarefexCard {
                Row { Text("Progresso geral", Modifier.weight(1f), fontSize = 13.sp); Text("${u.progressoGeral}%", color = Roxo, fontWeight = FontWeight.Bold) }
                Spacer(Modifier.height(8.dp))
                BarraProgresso(u.progressoGeral, Verde)
            }
            TarefexCard {
                LinhaInfo("Cursos concluídos", u.cursosConcluidos)
                LinhaInfo("Tarefas concluídas", u.tarefasConcluidas)
                LinhaInfo("Pontualidade", "${u.pontualidade}%")
                LinhaInfo("Sequência ativa", "${u.sequenciaDias} dias")
            }
            SecaoTitulo("Últimas atividades")
            TarefexCard {
                u.ultimasAtividades.forEach { Text("• $it", fontSize = 13.sp, modifier = Modifier.padding(vertical = 4.dp)) }
            }
            Button(
                onClick = { aoEditar(u.id) },
                modifier = Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Navy)
            ) { Text("Editar usuário") }
        }
    }
}

@Composable
fun EditarUsuarioScreen(
    vm: LoadViewModel<UsuarioAdm>,
    aoVoltar: () -> Unit,
    aoSalvar: suspend (String, String, String) -> Result<Unit>,
    aoConcluir: () -> Unit
) {
    val state by vm.state.collectAsState()
    var erro by remember { mutableStateOf<String?>(null) }
    var salvando by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    TelaAdmin("Editar usuário", "Atualize os dados da conta", aoVoltar) {
        EstadoTela(state, vm::carregar) { usuario ->
            var nome by remember(usuario.id) { mutableStateOf(usuario.nome) }
            var email by remember(usuario.id) { mutableStateOf(usuario.email) }
            TarefexCard {
                Text("Dados da conta", fontWeight = FontWeight.Bold, color = Navy)
                OutlinedTextField(nome, { nome = it; erro = null }, Modifier.fillMaxWidth(), label = { Text("Nome") }, singleLine = true)
                OutlinedTextField(email, { email = it; erro = null }, Modifier.fillMaxWidth(), label = { Text("E-mail") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email))
                erro?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
                Button(
                    enabled = !salvando,
                    onClick = {
                        val nomeValidado = nome.trim()
                        val emailValidado = email.trim()
                        when {
                            nomeValidado.isBlank() -> erro = "Informe o nome."
                            !android.util.Patterns.EMAIL_ADDRESS.matcher(emailValidado).matches() -> erro = "Informe um e-mail válido."
                            else -> scope.launch {
                                salvando = true
                                aoSalvar(usuario.id, nomeValidado, emailValidado).fold(
                                    { vm.carregar(); aoConcluir() },
                                    { erro = it.message ?: "Não foi possível atualizar o usuário." }
                                )
                                salvando = false
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Navy)
                ) {
                    if (salvando) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                    else Text("Salvar alterações")
                }
            }
        }
    }
}

@Composable
private fun LinhaInfo(rotulo: String, valor: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Text(rotulo, Modifier.weight(1f), fontSize = 13.sp, color = TextoSuave)
        Text(valor, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}
