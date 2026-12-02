package com.tarefex.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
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
import android.graphics.BitmapFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.URL

@Composable
fun CursosAdminScreen(vm: CursosAdminViewModel, aoNovo: () -> Unit, aoEditar: (CursoAdm) -> Unit) {
    val state by vm.state.collectAsState()
    var busca by remember { mutableStateOf("") }
    var excluir by remember { mutableStateOf<CursoAdm?>(null) }
    var categoriaFiltro by remember { mutableStateOf("Todas") }
    var acessoFiltro by remember { mutableStateOf("Todos") }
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
            val categorias = listOf("Todas") + lista.map { it.categoria }.filter { it.isNotBlank() }.distinct().sorted()
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                categorias.forEach { categoria -> FilterChip(categoriaFiltro == categoria, { categoriaFiltro = categoria }, label = { Text(categoria) }) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Todos", "Gratuitos", "Pagos").forEach { tipo -> FilterChip(acessoFiltro == tipo, { acessoFiltro = tipo }, label = { Text(tipo) }) }
            }
            TarefexCard {
                val filtrados = lista.filter { curso ->
                    (busca.isBlank() || curso.titulo.contains(busca, true) || curso.categoria.contains(busca, true)) &&
                        (categoriaFiltro == "Todas" || curso.categoria == categoriaFiltro) &&
                        (acessoFiltro == "Todos" || (acessoFiltro == "Gratuitos" && curso.gratuito) || (acessoFiltro == "Pagos" && !curso.gratuito))
                }
                filtrados.forEach { c ->
                    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                        ImagemCapaCurso(c.thumbnail, Modifier.fillMaxWidth().height(132.dp))
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(c.titulo, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                Text("${c.detalhe} · ${if (c.ativo) "Publicado" else "Inativo"}", fontSize = 11.sp, color = TextoSuave)
                            }
                            Text(if (c.gratuito) "Gratuito" else precoCursoAdm(c.precoCentavos), fontSize = 12.sp, color = Roxo, fontWeight = FontWeight.Bold)
                        }
                        if (c.descricao.isNotBlank()) Text(c.descricao, fontSize = 12.sp, color = TextoSuave)
                        Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                            TextButton(onClick = { aoEditar(c) }) { Text("Editar") }
                            TextButton(onClick = { excluir = c }) { Text("Excluir", color = MaterialTheme.colorScheme.error) }
                        }
                    }
                    HorizontalDivider(color = Borda)
                }
                if (filtrados.isEmpty()) Text("Nenhum curso corresponde aos filtros.", color = TextoSuave)
            }
        }
    }

    excluir?.let { curso ->
        AlertDialog(
            onDismissRequest = { excluir = null },
            title = { Text("Excluir curso") },
            text = { Text("Deseja desativar \"${curso.titulo}\" no catálogo?") },
            confirmButton = { TextButton(onClick = { vm.excluir(curso.id) { excluir = null } }) { Text("Excluir", color = MaterialTheme.colorScheme.error) } },
            dismissButton = { TextButton(onClick = { excluir = null }) { Text("Cancelar") } }
        )
    }
}

@Composable
fun FormularioCursoAdminScreen(vm: CursosAdminViewModel, curso: CursoAdm?, aoVoltar: () -> Unit, aoConcluir: () -> Unit) {
    var titulo by remember(curso?.id) { mutableStateOf(curso?.titulo.orEmpty()) }
    var descricao by remember(curso?.id) { mutableStateOf(curso?.descricao.orEmpty()) }
    var categoria by remember(curso?.id) { mutableStateOf(curso?.detalhe?.substringBefore(" · ").orEmpty()) }
    var gratuito by remember(curso?.id) { mutableStateOf(curso?.gratuito ?: true) }
    var preco by remember(curso?.id) { mutableStateOf(curso?.precoCentavos?.let { "%.2f".format(java.util.Locale.US, it / 100.0) }.orEmpty()) }
    var tipo by remember(curso?.id) { mutableStateOf(curso?.tipo ?: "VIDEO") }
    var url by remember(curso?.id) { mutableStateOf(curso?.url.orEmpty()) }
    var thumbnail by remember(curso?.id) { mutableStateOf(curso?.thumbnail.orEmpty()) }
    var xp by remember(curso?.id) { mutableStateOf(curso?.xpRecompensa?.toString() ?: "0") }
    var ativo by remember(curso?.id) { mutableStateOf(curso?.ativo ?: true) }
    var status by remember(curso?.id) { mutableStateOf(curso?.status ?: "PUBLICADO") }

    TelaAdmin(if (curso == null) "Novo curso" else "Editar curso", "Informações e acesso ao conteúdo", aoVoltar) {
            TarefexCard {
                Text("Informações do curso", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Navy)
                OutlinedTextField(titulo, { titulo = it }, label = { Text("Título") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(descricao, { descricao = it }, label = { Text("Descrição") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                OutlinedTextField(categoria, { categoria = it }, label = { Text("Categoria") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Text("Formato do conteúdo", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Navy)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("VIDEO", "TEXTO", "DOCUMENTO").forEach { formato ->
                        FilterChip(tipo == formato, { tipo = formato }, label = { Text(formato) })
                    }
                }
                OutlinedTextField(xp, { xp = it.filter(Char::isDigit) }, label = { Text("XP de conclusão") }, modifier = Modifier.fillMaxWidth(), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                Spacer(Modifier.height(6.dp))
                Text("Modelo de acesso", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Navy)
                Text("Escolha se o aprendiz acessa sem custo ou compra o curso.", fontSize = 11.sp, color = TextoSuave)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = gratuito, onClick = { gratuito = true; preco = "" }, label = { Text("Gratuito") })
                    FilterChip(selected = !gratuito, onClick = { gratuito = false }, label = { Text("Pago") })
                }
                if (!gratuito) OutlinedTextField(
                    preco, { preco = it }, label = { Text("Valor do curso") }, prefix = { Text("R$ ") },
                    supportingText = { Text("Pagamento único. O parcelamento será definido pela integração do Stripe.") },
                    modifier = Modifier.fillMaxWidth(), singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
                Spacer(Modifier.height(8.dp))
                Text("Conteúdo e publicação", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Navy)
                OutlinedTextField(thumbnail, { thumbnail = it }, label = { Text("URL da imagem de capa") }, supportingText = { Text("Use um endereço público de imagem, como HTTPS.") }, modifier = Modifier.fillMaxWidth(), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri))
                ImagemCapaCurso(thumbnail, Modifier.fillMaxWidth().height(150.dp))
                OutlinedTextField(url, { url = it }, label = { Text("Link do conteúdo") }, supportingText = { Text("Esse endereço só deve ser liberado ao aprendiz com acesso.") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("PUBLICADO", "RASCUNHO").forEach { opcao -> FilterChip(status == opcao, { status = opcao }, label = { Text(opcao) }) }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = ativo, onCheckedChange = { ativo = it })
                    Column {
                        Text("Curso publicado")
                        Text("Cursos inativos não aparecem no catálogo do aprendiz.", color = TextoSuave, fontSize = 10.sp)
                    }
                }
                vm.erro?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
                Button(
                    onClick = {
                        val centavos = if (gratuito) null else preco.replace(',', '.').toBigDecimalOrNull()?.movePointRight(2)?.toInt()
                        vm.salvar(curso?.id, CursoAdmForm(
                            titulo = titulo.trim(), descricao = descricao.trim(), url = url.trim().ifBlank { null },
                            thumbnail = thumbnail.trim().ifBlank { null }, tipo = tipo, xpRecompensa = xp.toIntOrNull() ?: 0,
                            ativo = ativo, categoria = categoria.trim(), gratuito = gratuito, precoCentavos = centavos,
                            moeda = "BRL", status = status
                        ), aoConcluir)
                    }, enabled = !vm.carregando, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Navy)
                ) { Text(if (vm.carregando) "Salvando..." else "Salvar curso") }
            }
    }
}

private fun precoCursoAdm(centavos: Int?): String = centavos?.let {
    java.text.NumberFormat.getCurrencyInstance(java.util.Locale("pt", "BR")).format(it / 100.0)
} ?: "Preço inválido"

@Composable
fun ImagemCapaCurso(url: String?, modifier: Modifier = Modifier) {
    var imagem by remember(url) { mutableStateOf<android.graphics.Bitmap?>(null) }
    LaunchedEffect(url) {
        imagem = if (url.isNullOrBlank() || !url.startsWith("https://")) null else withContext(Dispatchers.IO) {
            runCatching {
                (URL(url).openConnection() as java.net.HttpURLConnection).run {
                    connectTimeout = 5000
                    readTimeout = 5000
                    inputStream.use(BitmapFactory::decodeStream)
                }
            }.getOrNull()
        }
    }
    if (imagem != null) {
        Image(imagem!!.asImageBitmap(), contentDescription = "Imagem de capa do curso", modifier = modifier, contentScale = ContentScale.Crop)
    } else {
        Box(modifier.background(Color(0xFFECE8F5)), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Filled.Image, contentDescription = null, tint = TextoSuave, modifier = Modifier.size(30.dp))
                Text(if (url.isNullOrBlank()) "Prévia da capa" else "Não foi possível carregar a imagem", color = TextoSuave, fontSize = 11.sp)
            }
        }
    }
}

@Composable
fun TarefasAdminScreen(vm: LoadViewModel<List<TarefaAdm>>) {
    val state by vm.state.collectAsState()
    var aba by remember { mutableIntStateOf(0) }
    TelaAdmin("Tarefas", "Acompanhe as tarefas da equipe") {
        AvisoDadosDemonstrativos("Esta lista é demonstrativa. A API ainda não disponibiliza rotas para listar ou cadastrar tarefas.")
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
fun MaisAdminScreen(aoRelatorios: () -> Unit, aoNotificacoes: () -> Unit, aoConfig: () -> Unit, aoCursos: () -> Unit, aoTarefas: () -> Unit, aoSair: () -> Unit) {
    TelaAdmin("Mais", "Outras áreas do sistema") {
        TarefexCard {
            ItemMenu("Relatórios", "Participação e evolução", aoRelatorios)
            ItemMenu("Notificações", "Avisos e atualizações", aoNotificacoes)
            ItemMenu("Configurações", "Preferências e segurança do sistema", aoConfig)
            ItemMenu("Gerenciar cursos", "Adicione, edite ou remova cursos", aoCursos)
            ItemMenu("Gerenciar tarefas", "Lista demonstrativa; cadastro depende da API", aoTarefas)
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
            Text("Algumas opções administrativas ainda aguardam rotas próprias na API.", color = TextoSuave, fontSize = 12.sp)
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
fun NotificacoesScreen(
    vm: LoadViewModel<List<NotificacaoAdm>>,
    aoVoltar: () -> Unit,
    recuperacaoVm: SolicitacoesRecuperacaoViewModel? = null,
    aoRedefinirSenha: (Long) -> Unit = {}
) {
    val state by vm.state.collectAsState()
    val pedidosState = recuperacaoVm?.state?.collectAsState()?.value
    var aba by remember { mutableIntStateOf(0) }
    LaunchedEffect(recuperacaoVm) {
        if (recuperacaoVm != null) while (true) {
            kotlinx.coroutines.delay(15_000)
            recuperacaoVm.carregar()
        }
    }
    TelaAdmin("Notificações", "Acompanhe eventos importantes", aoVoltar) {
        if (recuperacaoVm != null) {
            SecaoTitulo("Pedidos de recuperação de acesso")
            Text("Pedidos de recuperação enviados por aprendizes e estagiários. Abra um pedido para definir uma senha temporária e concluir o atendimento.", color = TextoSuave, fontSize = 12.sp)
            when (val pedidos = pedidosState) {
                is UiState.Loading -> CircularProgressIndicator()
                is UiState.Error -> TarefexCard {
                    Text(pedidos.mensagem, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                    TextButton(onClick = recuperacaoVm::carregar) { Text("Tentar novamente") }
                }
                is UiState.Success -> if (pedidos.data.isEmpty()) {
                    TarefexCard { Text("Não há pedidos pendentes.", color = TextoSuave) }
                } else pedidos.data.forEach { pedido ->
                    TarefexCard {
                        Text(pedido.nome, fontWeight = FontWeight.Bold, color = Navy)
                        Text(pedido.email, color = TextoSuave, fontSize = 12.sp)
                        Text("Perfil: ${if (pedido.perfil == "ESTAGIARIO") "Estagiário" else "Aprendiz"} · ${pedido.dataSolicitacao.substringBefore('T')}", fontSize = 11.sp, color = TextoSuave)
                        Button(
                            onClick = { aoRedefinirSenha(pedido.id) },
                            enabled = recuperacaoVm.processandoId == null,
                            colors = ButtonDefaults.buttonColors(containerColor = Navy)
                        ) { Text("Redefinir senha") }
                    }
                }
                null -> Unit
            }
            recuperacaoVm.erroAcao?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
        }
        AvisoDadosDemonstrativos("Os pedidos de recuperação acima vêm da API. As notificações gerais abaixo são exemplos locais.")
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
        AvisoDadosDemonstrativos("Este relatório é demonstrativo e ainda não consulta os dados reais da API.")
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
                listOf("Estagiário", "Aprendiz", "Gestor").forEach { t ->
                    FilterChip(vm.tipo == t, { vm.tipo = t }, label = { Text(t, fontSize = 12.sp) })
                }
            }
            if (vm.tipo == "Gestor") {
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(vm.cargo, { vm.cargo = it }, Modifier.fillMaxWidth(), singleLine = true,
                    label = { Text("Cargo do gestor") })
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(vm.departamento, { vm.departamento = it }, Modifier.fillMaxWidth(), singleLine = true,
                    label = { Text("Departamento") })
                Spacer(Modifier.height(8.dp))
                Text("Nível de acesso: ${vm.nivelAcesso}", color = TextoSuave, fontSize = 12.sp)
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
