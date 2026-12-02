package com.tarefex.app.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tarefex.app.data.model.DecisaoOrdemServicoRequest
import com.tarefex.app.data.model.DepartamentoOpcao
import com.tarefex.app.data.model.OrdemServico
import com.tarefex.app.data.model.SkillOpcao
import com.tarefex.app.ui.components.*
import com.tarefex.app.ui.theme.*
import com.tarefex.app.viewmodel.ListaOrdensServicoViewModel
import com.tarefex.app.viewmodel.NovaOrdemServicoViewModel
import com.tarefex.app.viewmodel.OrdemServicoDetalheViewModel
import com.tarefex.app.viewmodel.UiState
import java.util.Calendar
import java.util.Locale
import kotlinx.coroutines.delay

private val statusOS = listOf("TODAS", "PENDENTE", "EM_ANALISE", "APROVADA", "REJEITADA")

@Composable
fun OrdensServicoScreen(
    vm: ListaOrdensServicoViewModel,
    gestor: Boolean,
    aoAbrir: (Int) -> Unit,
    aoNova: (() -> Unit)? = null
) {
    val state by vm.state.collectAsState()
    var filtro by remember(gestor) { mutableStateOf(if (gestor) "PENDENTE" else "TODAS") }
    LaunchedEffect(vm, gestor) {
        if (gestor) {
            while (true) {
                delay(15_000)
                vm.carregar()
            }
        }
    }

    val conteudo: @Composable ColumnScope.() -> Unit = {
        if (gestor && vm.atualizando) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp, color = Azul)
                Spacer(Modifier.width(8.dp))
                Text("Atualizando fila...", color = TextoSuave, fontSize = 12.sp)
            }
        }
        if (gestor) vm.erroAtualizacao?.let { mensagem ->
            TarefexCard { Text("Não foi possível atualizar a fila: $mensagem", color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
        }
        if (!gestor && aoNova != null) {
            Button(
                onClick = aoNova,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Navy)
            ) { Text("+ Cadastrar nova OS", fontWeight = FontWeight.Bold) }
        }
        if (gestor) Text("Fila de análise", color = TextoSuave, fontSize = 12.sp)
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            statusOS.forEach { status ->
                FilterChip(
                    selected = filtro == status,
                    onClick = { filtro = status },
                    label = { Text(rotuloStatus(status), fontSize = 11.sp) }
                )
            }
        }
        EstadoTela(state, vm::carregar) { ordens ->
            ordens.firstNotNullOfOrNull { it.avisoNomes }?.let { aviso ->
                TarefexCard { Text(aviso, color = TextoSuave, fontSize = 12.sp) }
            }
            val filtradas = ordens.filter { filtro == "TODAS" || it.status.equals(filtro, true) }
            if (filtradas.isEmpty()) {
                TarefexCard { Text(if (gestor) "Não há OS neste filtro." else "Você ainda não cadastrou uma OS.", color = TextoSuave, fontSize = 13.sp) }
            } else {
                filtradas.forEach { ordem -> ItemOrdemServico(ordem, aoAbrir) }
            }
        }
    }

    if (gestor) TelaAdmin("Ordens de Serviço", "Acompanhe e analise as entregas", conteudo = conteudo)
    else TelaPadrao("Ordens de Serviço", "Suas atividades e solicitações", conteudo = conteudo)
}

@Composable
private fun ItemOrdemServico(ordem: OrdemServico, aoAbrir: (Int) -> Unit) {
    TarefexCard(Modifier.clickable { aoAbrir(ordem.id) }) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(ordem.titulo, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Navy)
                Text("${ordem.dataAtividade} · ${ordem.horaInicio.take(5)}–${ordem.horaFim.take(5)}", fontSize = 11.sp, color = TextoSuave)
            }
            Etiqueta(rotuloStatus(ordem.status), corStatus(ordem.status))
        }
        Spacer(Modifier.height(8.dp))
        Text("${ordem.departamentoNome ?: "Departamento ${ordem.departamentoId}"} · ${ordem.skillNome ?: "Skill ${ordem.skillId}"}", fontSize = 12.sp, color = TextoSuave)
        if (ordem.aprendizNome != null) Text("Aprendiz: ${ordem.aprendizNome}", fontSize = 11.sp, color = TextoSuave)
    }
}

@Composable
fun NovaOrdemServicoScreen(
    vm: NovaOrdemServicoViewModel,
    aoVoltar: () -> Unit,
    aoConcluir: () -> Unit
) {
    val context = LocalContext.current
    TelaPadrao("Cadastrar OS", "Registre uma atividade realizada") {
        TarefexCard {
            Text("Dados da atividade", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Navy)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = vm.titulo,
                onValueChange = { vm.titulo = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                label = { Text("Título") },
                placeholder = { Text("Ex.: Apoio na organização de arquivos") }
            )
            Spacer(Modifier.height(8.dp))
            if (vm.carregandoOpcoes) {
                Box(Modifier.fillMaxWidth().padding(12.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Azul)
                }
            } else {
                SeletorOS(
                    rotulo = "Departamento",
                    selecionado = vm.departamentos.firstOrNull { it.id == vm.departamentoId }?.nome,
                    opcoes = vm.departamentos,
                    nome = { it.nome },
                    selecionar = { vm.departamentoId = it.id }
                )
                Spacer(Modifier.height(8.dp))
                SeletorOS(
                    rotulo = "Skill",
                    selecionado = vm.skills.firstOrNull { it.id == vm.skillId }?.nome,
                    opcoes = vm.skills,
                    nome = { it.nome },
                    selecionar = { vm.skillId = it.id }
                )
            }
            vm.erroOpcoes?.let {
                Spacer(Modifier.height(6.dp))
                Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                TextButton(onClick = vm::carregarOpcoes) { Text("Carregar opções novamente") }
            }
            Spacer(Modifier.height(8.dp))
            val calendario = remember { Calendar.getInstance() }
            OutlinedTextField(
                value = vm.dataAtividade,
                onValueChange = {},
                modifier = Modifier.fillMaxWidth().clickable {
                    DatePickerDialog(
                        context,
                        { _, ano, mes, dia -> vm.dataAtividade = String.format(Locale.ROOT, "%04d-%02d-%02d", ano, mes + 1, dia) },
                        calendario.get(Calendar.YEAR), calendario.get(Calendar.MONTH), calendario.get(Calendar.DAY_OF_MONTH)
                    ).show()
                },
                readOnly = true,
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                label = { Text("Data da atividade") },
                placeholder = { Text("Selecione a data") },
                trailingIcon = {
                    TextButton(onClick = {
                        DatePickerDialog(
                            context,
                            { _, ano, mes, dia -> vm.dataAtividade = String.format(Locale.ROOT, "%04d-%02d-%02d", ano, mes + 1, dia) },
                            calendario.get(Calendar.YEAR), calendario.get(Calendar.MONTH), calendario.get(Calendar.DAY_OF_MONTH)
                        ).show()
                    }) { Text("Escolher") }
                }
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = vm.horaInicio,
                onValueChange = {},
                modifier = Modifier.fillMaxWidth(),
                readOnly = true,
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                label = { Text("Horário de início") },
                placeholder = { Text("Selecione o horário") },
                trailingIcon = {
                    TextButton(onClick = {
                        val agora = Calendar.getInstance()
                        TimePickerDialog(context, { _, hora, minuto -> vm.horaInicio = String.format(Locale.ROOT, "%02d:%02d", hora, minuto) }, agora.get(Calendar.HOUR_OF_DAY), agora.get(Calendar.MINUTE), true).show()
                    }) { Text("Escolher") }
                }
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = vm.horaFim,
                onValueChange = {},
                modifier = Modifier.fillMaxWidth(),
                readOnly = true,
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                label = { Text("Horário de fim") },
                placeholder = { Text("Selecione o horário") },
                trailingIcon = {
                    TextButton(onClick = {
                        val agora = Calendar.getInstance()
                        TimePickerDialog(context, { _, hora, minuto -> vm.horaFim = String.format(Locale.ROOT, "%02d:%02d", hora, minuto) }, agora.get(Calendar.HOUR_OF_DAY), agora.get(Calendar.MINUTE), true).show()
                    }) { Text("Escolher") }
                }
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = vm.descricao,
                onValueChange = { vm.descricao = it },
                modifier = Modifier.fillMaxWidth().heightIn(min = 120.dp),
                shape = RoundedCornerShape(12.dp),
                label = { Text("Descrição da atividade") },
                placeholder = { Text("Conte o que foi feito e qual foi o resultado") }
            )
            vm.erro?.let {
                Spacer(Modifier.height(8.dp))
                Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
            }
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = { vm.enviar { aoConcluir() } },
                enabled = !vm.carregando && !vm.carregandoOpcoes && vm.erroOpcoes == null,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Navy)
            ) {
                if (vm.carregando) CircularProgressIndicator(Modifier.size(20.dp), color = androidx.compose.ui.graphics.Color.White, strokeWidth = 2.dp)
                else Text("ENVIAR PARA ANÁLISE", fontWeight = FontWeight.Bold)
            }
            TextButton(onClick = aoVoltar, modifier = Modifier.fillMaxWidth()) { Text("Cancelar") }
        }
    }
}

@Composable
private fun <T> SeletorOS(
    rotulo: String,
    selecionado: String?,
    opcoes: List<T>,
    nome: (T) -> String,
    selecionar: (T) -> Unit
) {
    var expandido by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { expandido = true }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
            Text(selecionado ?: "Selecione $rotulo", Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.Start)
            Icon(Icons.Filled.ArrowDropDown, null)
        }
        DropdownMenu(expanded = expandido, onDismissRequest = { expandido = false }) {
            opcoes.forEach { opcao ->
                DropdownMenuItem(
                    text = { Text(nome(opcao)) },
                    onClick = { selecionar(opcao); expandido = false }
                )
            }
        }
    }
}

@Composable
fun OrdemServicoDetalheScreen(
    vm: OrdemServicoDetalheViewModel,
    gestor: Boolean,
    aoVoltar: () -> Unit,
    aoAtualizarLista: () -> Unit = {},
    aoDecidir: (Int, String) -> Unit = { _, _ -> }
) {
    val state by vm.state.collectAsState()
    val conteudo: @Composable ColumnScope.() -> Unit = {
        vm.erro?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
        EstadoTela(state, vm::carregar) { ordem ->
            TarefexCard {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("${ordem.titulo}", Modifier.weight(1f), fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Navy)
                    Etiqueta(rotuloStatus(ordem.status), corStatus(ordem.status))
                }
                Spacer(Modifier.height(12.dp))
                LinhaOS("Aprendiz", ordem.aprendizNome ?: "Aprendiz ${ordem.aprendizId}")
                LinhaOS("Departamento", ordem.departamentoNome ?: "Departamento ${ordem.departamentoId}")
                LinhaOS("Skill", ordem.skillNome ?: "Skill ${ordem.skillId}")
                LinhaOS("Data", ordem.dataAtividade)
                LinhaOS("Horário", "${ordem.horaInicio.take(5)}–${ordem.horaFim.take(5)}")
                Spacer(Modifier.height(8.dp))
                Text("Descrição", fontSize = 12.sp, color = TextoSuave)
                Text(ordem.descricao, fontSize = 14.sp)
                if (ordem.status == "APROVADA") {
                    Spacer(Modifier.height(10.dp))
                    SecaoTitulo("Resultado da análise")
                    LinhaOS("XP concedido", (ordem.xpRecompensa ?: 0).toString())
                    LinhaOS("Pontos concedidos", (ordem.pontosRecompensa ?: 0).toString())
                    ordem.comentarioGestor?.takeIf { it.isNotBlank() }?.let { LinhaOS("Comentário do gestor", it) }
                }
                if (ordem.status == "REJEITADA") {
                    Spacer(Modifier.height(10.dp))
                    Text("Motivo da rejeição", fontSize = 12.sp, color = TextoSuave)
                    Text(ordem.comentarioGestor.orEmpty(), fontSize = 14.sp)
                }
                if (gestor) {
                    Spacer(Modifier.height(12.dp))
                    SecaoTitulo("Evidências")
                    if (ordem.evidencias.isEmpty()) Text("Nenhuma evidência anexada.", color = TextoSuave, fontSize = 12.sp)
                    else ordem.evidencias.forEach { evidencia ->
                        val uriHandler = LocalUriHandler.current
                        evidencia.arquivoUrl?.takeIf { it.isNotBlank() }?.let { url ->
                            Text(
                                url,
                                color = Roxo,
                                fontSize = 13.sp,
                                modifier = Modifier.clickable { runCatching { uriHandler.openUri(url) } }
                            )
                        }
                    }
                }
                if (gestor && ordem.status == "PENDENTE") {
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = { vm.assumir(aoAtualizarLista) },
                        enabled = !vm.processando,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Navy)
                    ) {
                        if (vm.processando) CircularProgressIndicator(Modifier.size(18.dp), color = androidx.compose.ui.graphics.Color.White, strokeWidth = 2.dp)
                        else Text("ASSUMIR ANÁLISE", fontWeight = FontWeight.Bold)
                    }
                }
                if (gestor && ordem.status == "EM_ANALISE") {
                    if (vm.podeDecidir) {
                        Spacer(Modifier.height(12.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = { aoDecidir(ordem.id, "REJEITADA") },
                                enabled = !vm.processando,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) { Text("Rejeitar") }
                            Button(
                                onClick = { aoDecidir(ordem.id, "APROVADA") },
                                enabled = !vm.processando,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Navy)
                            ) { Text("Aprovar") }
                        }
                    } else {
                        Text("Em análise por ${ordem.gestorNome ?: "outro gestor"}.", color = TextoSuave, fontSize = 12.sp)
                    }
                }
            }
        }
        TextButton(onClick = aoVoltar, modifier = Modifier.fillMaxWidth()) { Text("Voltar") }
    }

    if (gestor) TelaAdmin("Detalhe da OS", "Análise da atividade", aoVoltar, conteudo)
    else TelaPadrao("Detalhe da OS", conteudo = conteudo)
}

@Composable
fun DecisaoOrdemServicoScreen(
    vm: OrdemServicoDetalheViewModel,
    tipo: String,
    aoVoltar: () -> Unit,
    aoConcluir: () -> Unit
) {
    val state by vm.state.collectAsState()
    val aprovacao = tipo == "APROVADA"
    var xpTexto by remember { mutableStateOf("") }
    var pontosTexto by remember { mutableStateOf("") }
    var comentario by remember { mutableStateOf("") }
    var erro by remember { mutableStateOf<String?>(null) }
    TelaAdmin(if (aprovacao) "Aprovar OS" else "Rejeitar OS", "Revise os dados antes de concluir", aoVoltar) {
        vm.erro?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
        EstadoTela(state, vm::carregar) { ordem ->
            TarefexCard {
                Text(ordem.titulo, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = Navy)
                LinhaOS("Aprendiz", ordem.aprendizNome ?: "Aprendiz ${ordem.aprendizId}")
                LinhaOS("Departamento", ordem.departamentoNome ?: "Departamento ${ordem.departamentoId}")
                LinhaOS("Skill", ordem.skillNome ?: "Skill ${ordem.skillId}")
                LinhaOS("Data", ordem.dataAtividade)
                Spacer(Modifier.height(8.dp))
                Text(ordem.descricao, fontSize = 14.sp)
            }
            TarefexCard {
                if (aprovacao) {
                    OutlinedTextField(xpTexto, { xpTexto = it.filter(Char::isDigit); erro = null }, Modifier.fillMaxWidth(), label = { Text("XP a conceder") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                    OutlinedTextField(pontosTexto, { pontosTexto = it.filter(Char::isDigit); erro = null }, Modifier.fillMaxWidth(), label = { Text("Pontos a conceder") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                    OutlinedTextField(comentario, { comentario = it }, Modifier.fillMaxWidth(), label = { Text("Comentário (opcional)") }, minLines = 2)
                } else {
                    OutlinedTextField(comentario, { comentario = it; erro = null }, Modifier.fillMaxWidth(), label = { Text("Motivo da rejeição") }, minLines = 3)
                }
                erro?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
                Button(
                    enabled = !vm.processando,
                    onClick = {
                        if (aprovacao) {
                            val xp = xpTexto.toIntOrNull()
                            val pontos = pontosTexto.toIntOrNull()
                            when {
                                xp == null || pontos == null -> erro = "Informe XP e pontos com valores iguais ou maiores que zero."
                                else -> vm.decidir(DecisaoOrdemServicoRequest("APROVADA", pontos, xp, comentario.trim().ifBlank { null }), aoConcluir)
                            }
                        } else if (comentario.isBlank()) erro = "Informe o motivo da rejeição."
                        else vm.decidir(DecisaoOrdemServicoRequest("REJEITADA", comentarioGestor = comentario.trim()), aoConcluir)
                    },
                    modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Navy)
                ) {
                    if (vm.processando) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                    else Text(if (aprovacao) "Confirmar aprovação" else "Confirmar rejeição")
                }
            }
        }
    }
}

@Composable
private fun LinhaOS(rotulo: String, valor: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(rotulo, Modifier.weight(0.9f), fontSize = 12.sp, color = TextoSuave)
        Text(valor, Modifier.weight(1.1f), fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}

private fun rotuloStatus(status: String): String = when (status.uppercase()) {
    "PENDENTE" -> "Pendente"
    "EM_ANALISE" -> "Em análise"
    "APROVADA" -> "Aprovada"
    "REJEITADA" -> "Rejeitada"
    "TODAS" -> "Todas"
    else -> status
}

private fun corStatus(status: String) = when (status.uppercase()) {
    "APROVADA" -> Verde
    "REJEITADA" -> Ambar
    "EM_ANALISE" -> Azul
    else -> Roxo
}
