package com.tarefex.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import com.tarefex.app.data.model.*
import com.tarefex.app.ui.components.*
import com.tarefex.app.ui.theme.*
import com.tarefex.app.viewmodel.CursosViewModel
import com.tarefex.app.viewmodel.UiState
import java.text.NumberFormat
import java.util.Locale

@Composable
fun CursosScreen(vm: CursosViewModel, abrirCheckout: (String) -> Unit) {
    val state by vm.state.collectAsState()
    val uriHandler = LocalUriHandler.current
    val context = LocalContext.current
    var cursoSelecionado by remember { mutableStateOf<Curso?>(null) }
    var compraAtual by remember { mutableStateOf<CompraCurso?>(null) }
    var checkoutUrl by remember { mutableStateOf<String?>(null) }
    var aviso by remember { mutableStateOf<String?>(null) }
    var filtroCategoria by remember { mutableStateOf("Todas") }
    var filtroAcesso by remember { mutableStateOf("Todos") }
    LaunchedEffect(Unit) { vm.carregar() }

    if (compraAtual != null) {
        TelaPadrao("Pagamento do curso", "Checkout seguro") {
            TarefexCard {
                Text("Compra do curso", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Navy)
                Spacer(Modifier.height(8.dp))
                Text("Conclua o pagamento na página segura. Depois, volte para cá e confira a confirmação.", color = TextoSuave)
                Spacer(Modifier.height(8.dp))
                TextoStatusCompra(compraAtual!!.status)
                if (compraAtual!!.status == StatusCompraCurso.AGUARDANDO_PAGAMENTO) {
                    checkoutUrl?.let { link ->
                        Button(onClick = { runCatching { abrirCheckout(link) }.onFailure { aviso = "Não foi possível abrir o checkout no navegador. Tente novamente." } }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Navy)) {
                            Text("Abrir checkout seguro")
                        }
                    }
                    OutlinedButton(
                        onClick = { vm.verificarCompra(compraAtual!!.id) { compraAtual = it; aviso = if (it.status == StatusCompraCurso.PAGO) "Pagamento confirmado. Seu curso está liberado. Obrigado por investir no seu aprendizado!" else null } },
                        enabled = !vm.verificandoCompra,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (vm.verificandoCompra) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                        else Text("Verificar pagamento")
                    }
                } else if (compraAtual!!.status == StatusCompraCurso.PAGO) {
                    Button(onClick = { compraAtual = null; cursoSelecionado = null; vm.carregar() }, modifier = Modifier.fillMaxWidth()) { Text("Acessar meus cursos") }
                } else {
                    Button(onClick = {
                        checkoutUrl = null
                        vm.comprar(compraAtual!!.cursoId, compraAtual!!.precoCentavos, compraAtual!!.moeda) { checkout ->
                            compraAtual = checkout.compra
                            context.getSharedPreferences("tarefex_pagamento", android.content.Context.MODE_PRIVATE)
                                .edit().putString("ultima_compra_id", checkout.compra.id).apply()
                            checkoutUrl = checkout.checkoutUrl
                            aviso = null
                            checkout.checkoutUrl?.let { link -> runCatching { abrirCheckout(link) }.onFailure { aviso = "Checkout criado, mas não foi possível abrir o navegador. Use o botão para tentar novamente." } }
                        }
                    }, enabled = !vm.iniciandoCheckout, modifier = Modifier.fillMaxWidth()) {
                        Text(if (vm.iniciandoCheckout) "Iniciando checkout..." else "Tentar novamente")
                    }
                }
                vm.erro?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
                aviso?.let { Text(it, color = Verde, fontWeight = FontWeight.Medium) }
                TextButton(onClick = { compraAtual = null; checkoutUrl = null; aviso = null }, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text("Voltar aos cursos") }
            }
        }
        return
    }

    cursoSelecionado?.let { curso ->
        TelaPadrao("Detalhes do curso") {
            TarefexCard {
                Text(curso.titulo, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Navy)
                Text(curso.categoria, color = TextoSuave, fontSize = 12.sp)
                Spacer(Modifier.height(12.dp))
                Text(curso.descricao.ifBlank { "Conteúdo de aprendizagem para desenvolver suas habilidades." })
                Spacer(Modifier.height(12.dp))
                if (curso.gratuito) Text("Gratuito", color = Verde, fontWeight = FontWeight.Bold)
                else Text(precoCurso(curso), color = Roxo, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(14.dp))
                when {
                    curso.possuiAcesso -> {
                        Button(onClick = {
                            val link = curso.url
                            if (link.isNullOrBlank()) aviso = "O gestor ainda não cadastrou o link do conteúdo."
                            else runCatching { uriHandler.openUri(link) }.onFailure { aviso = "Não foi possível abrir o conteúdo deste curso." }
                        }, modifier = Modifier.fillMaxWidth()) { Text("Abrir curso") }
                        aviso?.let { Text(it, color = TextoSuave, fontSize = 12.sp) }
                    }
                    curso.gratuito -> Button(onClick = { cursoSelecionado = null }, modifier = Modifier.fillMaxWidth()) { Text("Acessar curso gratuito") }
                    else -> Button(onClick = {
                        checkoutUrl = null
                        vm.comprar(curso.id, curso.precoCentavos, curso.moeda) { checkout ->
                            compraAtual = checkout.compra
                            context.getSharedPreferences("tarefex_pagamento", android.content.Context.MODE_PRIVATE)
                                .edit().putString("ultima_compra_id", checkout.compra.id).apply()
                            checkoutUrl = checkout.checkoutUrl
                            checkout.checkoutUrl?.let { link -> runCatching { abrirCheckout(link) }.onFailure { aviso = "Checkout criado, mas não foi possível abrir o navegador. Use o botão para tentar novamente." } }
                        }
                    }, enabled = !vm.iniciandoCheckout, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Navy)) {
                        Text(if (vm.iniciandoCheckout) "Iniciando checkout..." else "Comprar")
                    }
                }
                vm.erro?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
                TextButton(onClick = { cursoSelecionado = null }, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text("Voltar") }
            }
        }
        return
    }

    TelaPadrao("Cursos", "Aprenda no seu ritmo") {
        EstadoTela(state, vm::carregar) { cursos ->
            val categorias = listOf("Todas") + cursos.map { it.categoria }.filter { it.isNotBlank() }.distinct().sorted()
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                categorias.forEach { categoria -> FilterChip(filtroCategoria == categoria, { filtroCategoria = categoria }, label = { Text(categoria) }) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Todos", "Gratuitos", "Pagos", "Com acesso").forEach { filtro ->
                    FilterChip(filtroAcesso == filtro, { filtroAcesso = filtro }, label = { Text(filtro) })
                }
            }
            val filtrados = cursos.filter { curso ->
                curso.ativo && curso.status == "PUBLICADO" &&
                    (filtroCategoria == "Todas" || curso.categoria == filtroCategoria) &&
                    (filtroAcesso == "Todos" || (filtroAcesso == "Gratuitos" && curso.gratuito) ||
                        (filtroAcesso == "Pagos" && !curso.gratuito) || (filtroAcesso == "Com acesso" && curso.possuiAcesso))
            }
            val recomendados = filtrados.filter { it.recomendado }
            val demais = filtrados.filterNot { it.recomendado }
            if (filtrados.isEmpty()) TarefexCard { Text("Não encontramos cursos com esses filtros.", color = TextoSuave) }
            if (recomendados.isNotEmpty()) {
                SecaoTitulo("Recomendados")
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    recomendados.forEach { ItemCurso(it) { cursoSelecionado = it } }
                }
            }
            if (demais.isNotEmpty()) {
                SecaoTitulo("Explore outros cursos")
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    demais.forEach { ItemCurso(it) { cursoSelecionado = it } }
                }
            }
        }
    }
}

@Composable
private fun ItemCurso(curso: Curso, aoAbrir: () -> Unit) {
    TarefexCard(Modifier.width(280.dp).clickable(onClick = aoAbrir)) {
        ImagemCapaCurso(curso.thumbnail, Modifier.fillMaxWidth().height(120.dp))
        Spacer(Modifier.height(10.dp))
        Text(if (curso.gratuito) "GRATUITO" else "CURSO PREMIUM", color = if (curso.gratuito) Verde else Roxo, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))
        Text(curso.titulo, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Navy, minLines = 2)
        Spacer(Modifier.height(4.dp))
        Text(curso.categoria, fontSize = 12.sp, color = TextoSuave)
        Spacer(Modifier.height(8.dp))
        Text(curso.descricao.ifBlank { "Conteúdo selecionado para apoiar seu desenvolvimento." }, fontSize = 12.sp, color = TextoSuave, maxLines = 3, minLines = 3)
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(if (curso.possuiAcesso) "Acesso liberado" else if (curso.gratuito) "Comece agora" else "${precoCurso(curso)} · pagamento único", color = if (curso.possuiAcesso) Verde else Navy, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            Text("Ver curso  ›", color = Roxo, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        if (curso.progresso > 0) { Spacer(Modifier.height(10.dp)); BarraProgresso(curso.progresso, Azul); Text("${curso.progresso}% concluído", fontSize = 10.sp, color = TextoSuave) }
    }
}

@Composable
private fun TextoStatusCompra(status: StatusCompraCurso) {
    val texto = when (status) {
        StatusCompraCurso.AGUARDANDO_PAGAMENTO -> "Pagamento aguardando confirmação"
        StatusCompraCurso.PAGO -> "Pagamento concluído"
        StatusCompraCurso.FALHOU -> "Pagamento não concluído"
        StatusCompraCurso.EXPIRADO -> "Checkout expirado"
        StatusCompraCurso.REEMBOLSADO -> "Compra reembolsada; acesso removido"
    }
    Text(texto, color = if (status == StatusCompraCurso.PAGO) Verde else Roxo, fontWeight = FontWeight.Bold)
}

private fun precoCurso(curso: Curso): String {
    val centavos = curso.precoCentavos ?: return "Preço indisponível"
    if (curso.moeda != "BRL") return "Preço em ${curso.moeda}"
    return NumberFormat.getCurrencyInstance(Locale("pt", "BR")).format(centavos / 100.0)
}

@Composable
fun RetornoPagamentoScreen(
    resultado: String,
    autenticado: Boolean,
    buscarCompra: suspend (String) -> Result<CompraCurso>,
    aoLogin: () -> Unit,
    aoCursos: () -> Unit
) {
    val context = LocalContext.current
    val compraId = remember {
        context.getSharedPreferences("tarefex_pagamento", android.content.Context.MODE_PRIVATE)
            .getString("ultima_compra_id", null)
    }
    var compra by remember { mutableStateOf<CompraCurso?>(null) }
    var carregando by remember { mutableStateOf(false) }
    var erro by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    suspend fun consultar() {
        if (!autenticado) return
        if (compraId.isNullOrBlank()) {
            erro = "Não encontrei uma compra recente para confirmar. Abra Cursos no app e confira suas compras."
            return
        }
        carregando = true
        erro = null
        buscarCompra(compraId).fold({ compra = it }, { erro = it.message ?: "Não foi possível consultar o pagamento." })
        carregando = false
    }

    LaunchedEffect(compraId, autenticado) { consultar() }

    val mensagem = when (compra?.status) {
        StatusCompraCurso.PAGO -> "Pagamento confirmado pela API. Seu curso já está liberado. Obrigado por investir no seu aprendizado!"
        StatusCompraCurso.AGUARDANDO_PAGAMENTO -> if (resultado == "sucesso")
            "O retorno do Stripe chegou, mas a API ainda não confirmou o pagamento. Tente consultar novamente em instantes."
        else "O checkout foi encerrado. A compra ainda aparece aguardando confirmação na API."
        StatusCompraCurso.FALHOU -> "O pagamento não foi concluído. Você pode tentar novamente na página do curso."
        StatusCompraCurso.EXPIRADO -> "O checkout expirou. Você pode iniciar uma nova compra pelo curso."
        StatusCompraCurso.REEMBOLSADO -> "A API informa que esta compra foi reembolsada."
        null -> null
    }

    TelaPadrao("Retorno do pagamento", "Conferência segura da compra") {
        TarefexCard {
            Text(if (resultado == "sucesso") "Obrigado pela sua compra" else "Checkout finalizado", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Navy)
            Spacer(Modifier.height(8.dp))
            Text("A confirmação é consultada diretamente na sua conta. O redirecionamento do checkout, sozinho, não confirma o pagamento.", color = TextoSuave, fontSize = 13.sp)
            Spacer(Modifier.height(12.dp))
            if (!autenticado) {
                Text("Entre novamente para consultar o status da compra.", color = TextoSuave)
                Spacer(Modifier.height(8.dp))
                Button(onClick = aoLogin, modifier = Modifier.fillMaxWidth()) { Text("Entrar para conferir") }
            } else if (carregando) {
                CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally), color = Azul)
            } else {
                mensagem?.let { Text(it, color = if (compra?.status == StatusCompraCurso.PAGO) Verde else TextoSuave, fontWeight = FontWeight.Medium) }
                erro?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
                compra?.let { TextoStatusCompra(it.status) }
                if (erro != null || compra?.status == StatusCompraCurso.AGUARDANDO_PAGAMENTO) {
                    OutlinedButton(onClick = { scope.launch { consultar() } }, modifier = Modifier.fillMaxWidth()) { Text("Consultar novamente") }
                }
            }
        }
        Button(onClick = aoCursos, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Navy)) {
            Text("Voltar aos cursos")
        }
    }
}
