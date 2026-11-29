package com.tarefex.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tarefex.app.data.model.*
import com.tarefex.app.ui.components.*
import com.tarefex.app.ui.theme.*
import com.tarefex.app.viewmodel.*

@Composable
fun CursosAdminScreen(vm: LoadViewModel<List<CursoAdm>>, aoNovo: () -> Unit) {
    val state by vm.state.collectAsState()
    var busca by remember { mutableStateOf("") }
    TelaAdmin("Cursos", "Gerencie conteúdos e certificados") {
        OutlinedTextField(
            busca, { busca = it }, Modifier.fillMaxWidth(), singleLine = true,
            placeholder = { Text("Buscar curso...") }, shape = RoundedCornerShape(12.dp)
        )
        Button(
            onClick = aoNovo,
            modifier = Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Navy)
        ) { Text("+ Criar novo curso") }
        EstadoTela(state, vm::carregar) { lista ->
            TarefexCard {
                lista.filter { busca.isBlank() || it.titulo.contains(busca, true) }.forEach { c ->
                    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(c.titulo, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                Text(c.detalhe, fontSize = 11.sp, color = TextoSuave)
                            }
                            val preco = c.preco
                            if (c.pago && preco != null) Etiqueta(preco.fmtReais(), Ambar)
                            else if (c.pago) Etiqueta("PAGO", Ambar)
                            else Etiqueta("GRATUITO", Verde)
                            Spacer(Modifier.width(8.dp))
                            Text("${c.progresso}%", fontSize = 12.sp, color = Roxo)
                        }
                        Spacer(Modifier.height(6.dp))
                        BarraProgresso(c.progresso, Roxo)
                    }
                }
            }
        }
    }
}

@Composable
fun TarefasAdminScreen(vm: LoadViewModel<List<TarefaAdm>>) {
    val state by vm.state.collectAsState()
    var aba by remember { mutableIntStateOf(0) }
    TelaAdmin("Tarefas", "Crie e acompanhe as tarefas da equipe") {
        Button(
            onClick = { /* TODO: tela de criar tarefa (não veio no Figma) */ },
            modifier = Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Navy)
        ) { Text("+ Criar tarefa") }
        EstadoTela(state, vm::carregar) { todas ->
            val pend = todas.filter { !it.concluida }; val conc = todas.filter { it.concluida }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(aba == 0, { aba = 0 }, label = { Text("Pendentes (${pend.size})") })
                FilterChip(aba == 1, { aba = 1 }, label = { Text("Concluídas (${conc.size})") })
            }
            TarefexCard {
                (if (aba == 0) pend else conc).forEach { t ->
                    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                        Text(t.titulo, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        Text("${t.categoria} · +${t.pontos} XP", fontSize = 11.sp, color = Roxo)
                        Text(t.prazo, fontSize = 11.sp, color = TextoSuave)
                    }
                }
            }
        }
    }
}

@Composable
fun MaisAdminScreen(aoRelatorios: () -> Unit, aoNotificacoes: () -> Unit, aoConfig: () -> Unit, aoSair: () -> Unit) {
    TelaAdmin("Mais", "Outras áreas do sistema") {
        TarefexCard {
            ItemMenu("Relatórios", "Participação e evolução", aoRelatorios)
            ItemMenu("Notificações", "Avisos e atualizações", aoNotificacoes)
            ItemMenu("Configurações", "Preferências e segurança do sistema", aoConfig)
        }
        OutlinedButton(onClick = aoSair, Modifier.fillMaxWidth()) { Text("Sair") }
    }
}

@Composable
private fun ItemMenu(titulo: String, detalhe: String, aoClicar: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(onClick = aoClicar).padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(titulo, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text(detalhe, fontSize = 11.sp, color = TextoSuave)
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = TextoSuave)
    }
}

@Composable
fun ConfiguracoesScreen(aoVoltar: () -> Unit) {
    TelaAdmin("Configurações", "Preferências e segurança do sistema", aoVoltar) {
        TarefexCard {
            // TODO: ligar cada item a sua tela quando existirem
            ItemMenu("Gerenciar cursos", "Adicione, edite ou remova cursos", {})
            ItemMenu("Gerenciar tarefas", "Crie e organize tarefas", {})
            ItemMenu("Benefícios e recompensas", "Configure regras de pontos", {})
            ItemMenu("Notificações", "Controle os avisos enviados", {})
            ItemMenu("Integrações", "Conecte outros sistemas", {})
            ItemMenu("Backup e segurança", "Rotinas e acessos", {})
        }
        SecaoTitulo("Informações do sistema")
        TarefexCard {
            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Text("Versão do aplicativo", Modifier.weight(1f), fontSize = 13.sp, color = TextoSuave)
                Text("v1.0.0", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Text("Status do sistema", Modifier.weight(1f), fontSize = 13.sp, color = TextoSuave)
                Etiqueta("Online", Verde)
            }
        }
    }
}

@Composable
fun NotificacoesScreen(vm: LoadViewModel<List<NotificacaoAdm>>, aoVoltar: () -> Unit) {
    val state by vm.state.collectAsState()
    var aba by remember { mutableIntStateOf(0) }
    TelaAdmin("Notificações", "Acompanhe eventos importantes", aoVoltar) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Todas", "Sistema", "Usuários").forEachIndexed { i, t -> FilterChip(aba == i, { aba = i }, label = { Text(t) }) }
        }
        EstadoTela(state, vm::carregar) { lista ->
            val filtrada = lista.filter { aba == 0 || (aba == 1 && it.tipo == "sistema") || (aba == 2 && it.tipo == "usuario") }
            TarefexCard {
                filtrada.forEach { n ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.Top) {
                        Column(Modifier.weight(1f)) {
                            Text(n.titulo, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                            Text(n.detalhe, fontSize = 11.sp, color = TextoSuave)
                        }
                        Text(n.tempo, fontSize = 10.sp, color = TextoSuave)
                    }
                }
            }
        }
    }
}

@Composable
fun RelatoriosScreen(vm: RelatorioViewModel, aoVoltar: () -> Unit) {
    val state by vm.state.collectAsState()
    TelaAdmin("Relatórios", "Indicadores de participação e evolução", aoVoltar) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(7, 30, 90).forEach { d -> FilterChip(vm.dias == d, { vm.trocarPeriodo(d) }, label = { Text("$d dias") }) }
        }
        EstadoTela(state, vm::carregar) { r ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Kpi(r.usuariosAtivos.fmt(), "Usuários ativos", Navy, Modifier.weight(1f))
                Kpi(r.tarefasConcluidas.fmt(), "Tarefas concluídas", Navy, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Kpi(r.cursosConcluidos.fmt(), "Cursos concluídos", Navy, Modifier.weight(1f))
                Kpi(r.pontos.fmt(), "Pontos distribuídos", Navy, Modifier.weight(1f))
            }
            SecaoTitulo("Evolução da participação")
            TarefexCard { GraficoLinha(r.evolucao, cor = Roxo) }
            SecaoTitulo("Ranking de usuários")
            TarefexCard {
                r.ranking.forEachIndexed { i, rk ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("${i + 1}", Modifier.width(24.dp), color = Roxo, fontWeight = FontWeight.Bold)
                        Text(rk.nome, Modifier.weight(1f), fontSize = 13.sp)
                        Text("${rk.xp.fmt()} XP", color = Roxo, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun CadastroScreen(vm: CadastroViewModel, aoConcluir: () -> Unit, aoVoltar: () -> Unit) {
    TelaAdmin("Criar usuário", null, aoVoltar) {
        TarefexCard {
            Text("Dados do usuário", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(Modifier.height(8.dp))
            val forma = RoundedCornerShape(12.dp)
            OutlinedTextField(vm.nome, { vm.nome = it }, Modifier.fillMaxWidth(), singleLine = true, shape = forma,
                label = { Text("Nome completo") }, placeholder = { Text("Digite seu nome") })
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(vm.email, { vm.email = it }, Modifier.fillMaxWidth(), singleLine = true, shape = forma,
                label = { Text("E-mail corporativo") }, placeholder = { Text("seuemail@empresa.com") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email))
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(vm.senha, { vm.senha = it }, Modifier.fillMaxWidth(), singleLine = true, shape = forma,
                label = { Text("Senha") }, placeholder = { Text("Crie uma senha") },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password))
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(vm.confirmar, { vm.confirmar = it }, Modifier.fillMaxWidth(), singleLine = true, shape = forma,
                label = { Text("Confirmar senha") }, placeholder = { Text("Repita a senha") },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password))
            Spacer(Modifier.height(12.dp))
            Text("Tipo de usuário", fontSize = 12.sp, color = TextoSuave)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Estagiário", "Aprendiz", "Administrador").forEach { t ->
                    FilterChip(vm.tipo == t, { vm.tipo = t }, label = { Text(t, fontSize = 12.sp) })
                }
            }
            vm.erro?.let { Spacer(Modifier.height(8.dp)); Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = { vm.enviar(aoConcluir) }, enabled = !vm.carregando,
                modifier = Modifier.fillMaxWidth().height(48.dp), shape = forma,
                colors = ButtonDefaults.buttonColors(containerColor = Navy)
            ) {
                if (vm.carregando) CircularProgressIndicator(Modifier.size(20.dp), Color.White, strokeWidth = 2.dp)
                else Text("CRIAR CONTA", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun CadastroConcluidoScreen(aoContinuar: () -> Unit) {
    Column(
        Modifier.fillMaxSize().background(Lavanda).padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center
    ) {
        Box(Modifier.size(80.dp).background(Verde, CircleShape), Alignment.Center) {
            Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(44.dp))
        }
        Spacer(Modifier.height(20.dp))
        Text("Cadastro realizado!", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Navy)
        Text("Tudo certo! O cadastro foi criado.", color = TextoSuave, textAlign = TextAlign.Center, fontSize = 13.sp)
        Spacer(Modifier.height(32.dp))
        Button(
            onClick = aoContinuar, modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = Navy)
        ) { Text("CONTINUAR", fontWeight = FontWeight.Bold) }
    }
}
