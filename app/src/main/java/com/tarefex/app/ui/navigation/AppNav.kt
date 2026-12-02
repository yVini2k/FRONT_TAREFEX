package com.tarefex.app.ui.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import android.net.Uri
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.tarefex.app.TarefexApp
import com.tarefex.app.data.model.*
import com.tarefex.app.ui.components.BarraAdmin
import com.tarefex.app.ui.components.BarraInferior
import com.tarefex.app.ui.screens.*
import com.tarefex.app.ui.theme.Lavanda
import com.tarefex.app.viewmodel.*
import kotlinx.coroutines.launch

object Rotas {
    // Aprendiz
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val RECUPERAR_SENHA = "recuperar_senha"
    const val DASHBOARD = "dashboard"
    const val TAREFAS = "tarefas"
    const val CURSOS = "cursos"
    const val RETORNO_PAGAMENTO = "retorno_pagamento/{resultado}"
    const val PERFIL = "perfil"
    const val PROGRESSO = "progresso"
    const val RECOMPENSAS = "recompensas"
    const val CRIAR_OS = "criar_os"
    const val ORDENS_SERVICO = "ordens_servico"
    const val ORDEM_SERVICO_DETALHE = "ordem_servico/{id}"

    // Administrador (todas começam com "adm_")
    const val ADM_DASH = "adm_dashboard"
    const val ADM_USUARIOS = "adm_usuarios"
    const val ADM_USUARIO = "adm_usuario/{id}"
    const val ADM_USUARIO_EDICAO = "adm_usuario_editar/{id}"
    const val ADM_CURSOS = "adm_cursos"
    const val ADM_OS = "adm_ordens_servico"
    const val ADM_OS_DECISAO = "adm_os_decisao/{id}/{tipo}"
    const val ADM_CURSO_FORM = "adm_curso_form"
    const val ADM_TAREFAS = "adm_tarefas"
    const val ADM_MAIS = "adm_mais"
    const val ADM_CONFIG = "adm_config"
    const val ADM_NOTIF = "adm_notificacoes"
    const val ADM_REDEFINIR_SENHA = "adm_redefinir_senha/{id}"
    const val ADM_RELATORIOS = "adm_relatorios"
    const val ADM_CADASTRO = "adm_cadastro"
    const val ADM_CADASTRO_OK = "adm_cadastro_ok"
    val comBarra = setOf(DASHBOARD, TAREFAS, CURSOS, PERFIL, PROGRESSO, RECOMPENSAS, ORDENS_SERVICO)
    val semBarraAdmin = setOf(ADM_CADASTRO, ADM_CADASTRO_OK)
}

private fun NavHostController.irPara(rota: String, raiz: String) = navigate(rota) {
    popUpTo(raiz) { saveState = true }
    launchSingleTop = true
    restoreState = true
}

/** Qual aba da barra do admin fica destacada em cada tela. */
private fun abaAdmin(rota: String?) = when (rota) {
    Rotas.ADM_USUARIO, Rotas.ADM_USUARIO_EDICAO, Rotas.ADM_USUARIOS -> Rotas.ADM_USUARIOS
    Rotas.ADM_CONFIG, Rotas.ADM_NOTIF, Rotas.ADM_RELATORIOS, Rotas.ADM_MAIS -> Rotas.ADM_MAIS
    else -> rota
}

@Composable
fun AppNav(retornoUri: Uri?, aoConsumirRetorno: () -> Unit) {
    val c = (LocalContext.current.applicationContext as TarefexApp).container
    val nav = rememberNavController()
    val rota = nav.currentBackStackEntryAsState().value?.destination?.route
    val scope = rememberCoroutineScope()
    val uriHandler = LocalUriHandler.current
    var retornoPendente by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(retornoUri) {
        val resultado = retornoUri?.lastPathSegment?.lowercase()
        if (resultado == "sucesso" || resultado == "cancelado") {
            retornoPendente = resultado
            nav.navigate("retorno_pagamento/$resultado") { launchSingleTop = true }
        }
        if (retornoUri != null) aoConsumirRetorno()
    }

    val barraAluno = rota in Rotas.comBarra
    val barraAdmin = rota != null && rota.startsWith("adm_") && rota !in Rotas.semBarraAdmin

    fun sair() { c.auth.logout(); nav.navigate(Rotas.LOGIN) { popUpTo(0) } }

    Scaffold(
        containerColor = Lavanda,
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            if (barraAluno) BarraInferior(rota, aoIr = { nav.irPara(it, Rotas.DASHBOARD) }, aoClicarMais = { nav.navigate(Rotas.ORDENS_SERVICO) { launchSingleTop = true } })
            else if (barraAdmin) BarraAdmin(abaAdmin(rota), aoIr = { nav.irPara(it, Rotas.ADM_DASH) })
        }
    ) { padding ->
        NavHost(nav, Rotas.SPLASH, Modifier.padding(padding)) {
            composable(Rotas.SPLASH) {
                SplashScreen {
                    val destino = when {
                        !c.auth.estaLogado() -> Rotas.LOGIN
                        c.auth.ehAdmin() -> Rotas.ADM_DASH
                        else -> Rotas.DASHBOARD
                    }
                    nav.navigate(destino) { popUpTo(Rotas.SPLASH) { inclusive = true } }
                }
            }
            composable(Rotas.LOGIN) {
                val vm = viewModel<LoginViewModel>(factory = vmFactory { LoginViewModel(c.auth) })
                LoginScreen(vm, aoLogar = { admin ->
                    val destino = retornoPendente?.let { "retorno_pagamento/$it" }
                        ?: if (admin) Rotas.ADM_DASH else Rotas.DASHBOARD
                    nav.navigate(destino) { popUpTo(Rotas.LOGIN) { inclusive = true } }
                }, aoEsquecerSenha = { nav.navigate(Rotas.RECUPERAR_SENHA) })
            }
            composable(Rotas.RECUPERAR_SENHA) {
                val vm = viewModel<RecuperacaoSenhaViewModel>(factory = vmFactory { RecuperacaoSenhaViewModel(c.recuperacaoSenha) })
                RecuperacaoSenhaScreen(vm, aoVoltar = { nav.popBackStack() }, abrirEmail = { uri ->
                    runCatching { uriHandler.openUri(uri) }.isSuccess
                })
            }

            composable(Rotas.RETORNO_PAGAMENTO, arguments = listOf(navArgument("resultado") { type = NavType.StringType })) { entry ->
                val resultado = entry.arguments?.getString("resultado") ?: "cancelado"
                RetornoPagamentoScreen(
                    resultado = resultado,
                    autenticado = c.auth.estaLogado(),
                    buscarCompra = { id -> c.cursos.consultarCompra(id) },
                    aoLogin = { nav.navigate(Rotas.LOGIN) },
                    aoCursos = {
                        retornoPendente = null
                        nav.navigate(Rotas.CURSOS) {
                            popUpTo(Rotas.RETORNO_PAGAMENTO) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }

            // ---------- Aprendiz ----------
            composable(Rotas.DASHBOARD) {
                val vm = viewModel<LoadViewModel<DashboardData>>(factory = vmFactory { LoadViewModel { c.usuario.dashboard() } })
                DashboardScreen(vm, { nav.irPara(Rotas.PROGRESSO, Rotas.DASHBOARD) }, { nav.irPara(Rotas.RECOMPENSAS, Rotas.DASHBOARD) })
            }
            composable(Rotas.TAREFAS) {
                val vm = viewModel<TarefasViewModel>(factory = vmFactory { TarefasViewModel(c.tarefas) })
                TarefasScreen(vm)
            }
            composable(Rotas.CURSOS) {
                val vm = viewModel<CursosViewModel>(factory = vmFactory { CursosViewModel(c.cursos) })
                CursosScreen(vm, abrirCheckout = { link -> uriHandler.openUri(link) })
            }
            composable(Rotas.PROGRESSO) {
                val vm = viewModel<LoadViewModel<Progresso>>(factory = vmFactory { LoadViewModel { c.usuario.progresso() } })
                ProgressoScreen(vm)
            }
            composable(Rotas.RECOMPENSAS) {
                val vm = viewModel<LoadViewModel<List<Recompensa>>>(factory = vmFactory { LoadViewModel { c.recompensas.listar() } })
                var saldo by remember { mutableIntStateOf(0) }
                var erroResgate by remember { mutableStateOf<String?>(null) }
                LaunchedEffect(Unit) { saldo = c.usuario.perfil().getOrNull()?.pontos ?: 0 }
                RecompensasScreen(vm, saldo = saldo, aoResgatar = { id ->
                    scope.launch {
                        erroResgate = null
                        c.recompensas.resgatar(id).onSuccess {
                            vm.carregar()
                            saldo = c.usuario.perfil().getOrNull()?.pontos ?: saldo
                        }.onFailure { erroResgate = it.message ?: "Não foi possível solicitar o resgate." }
                    }
                }, erroAcao = erroResgate)
            }
            composable(Rotas.PERFIL) {
                val vm = viewModel<LoadViewModel<PerfilData>>(factory = vmFactory {
                    LoadViewModel {
                        runCatching {
                            PerfilData(c.usuario.perfil().getOrThrow(), c.recompensas.listar().getOrThrow().filter { it.resgatada })
                        }
                    }
                })
                PerfilScreen(vm, aoSair = { sair() })
            }

            composable(Rotas.CRIAR_OS) {
                val listaEntry = remember(nav) { nav.getBackStackEntry(Rotas.ORDENS_SERVICO) }
                val listaVm = viewModel<ListaOrdensServicoViewModel>(viewModelStoreOwner = listaEntry, factory = vmFactory { ListaOrdensServicoViewModel(c.ordensServico, gestor = false) })
                val vm = viewModel<NovaOrdemServicoViewModel>(factory = vmFactory { NovaOrdemServicoViewModel(c.ordensServico) })
                NovaOrdemServicoScreen(vm, aoVoltar = { nav.popBackStack() }, aoConcluir = { listaVm.carregar(); nav.popBackStack() })
            }
            composable(Rotas.ORDENS_SERVICO) {
                val vm = viewModel<ListaOrdensServicoViewModel>(factory = vmFactory { ListaOrdensServicoViewModel(c.ordensServico, gestor = false) })
                OrdensServicoScreen(vm, gestor = false, aoAbrir = { nav.navigate("ordem_servico/$it") }, aoNova = { nav.navigate(Rotas.CRIAR_OS) })
            }
            composable(Rotas.ADM_OS) {
                val vm = viewModel<ListaOrdensServicoViewModel>(factory = vmFactory { ListaOrdensServicoViewModel(c.ordensServico, gestor = true) })
                OrdensServicoScreen(vm, gestor = true, aoAbrir = { nav.navigate("ordem_servico/$it") })
            }
            composable(Rotas.ORDEM_SERVICO_DETALHE, arguments = listOf(navArgument("id") { type = NavType.IntType })) { entry ->
                val id = entry.arguments?.getInt("id") ?: return@composable
                val gestor = c.auth.ehAdmin()
                val listaVm = if (gestor) {
                    val listaEntry = remember(nav) { nav.getBackStackEntry(Rotas.ADM_OS) }
                    viewModel<ListaOrdensServicoViewModel>(viewModelStoreOwner = listaEntry, factory = vmFactory { ListaOrdensServicoViewModel(c.ordensServico, gestor = true) })
                } else null
                val vm = viewModel<OrdemServicoDetalheViewModel>(factory = vmFactory {
                    OrdemServicoDetalheViewModel(c.ordensServico, id, gestor, c.auth.usuarioId())
                })
                OrdemServicoDetalheScreen(
                    vm,
                    gestor = gestor,
                    aoVoltar = { nav.popBackStack() },
                    aoAtualizarLista = { listaVm?.carregar() },
                    aoDecidir = { ordemId, tipo -> nav.navigate("adm_os_decisao/$ordemId/$tipo") }
                )
            }
            composable(Rotas.ADM_OS_DECISAO, arguments = listOf(
                navArgument("id") { type = NavType.IntType },
                navArgument("tipo") { type = NavType.StringType }
            )) { entry ->
                val id = entry.arguments?.getInt("id") ?: return@composable
                val tipo = entry.arguments?.getString("tipo") ?: "APROVADA"
                val detailEntry = nav.previousBackStackEntry ?: return@composable
                val vm = viewModel<OrdemServicoDetalheViewModel>(viewModelStoreOwner = detailEntry, factory = vmFactory {
                    OrdemServicoDetalheViewModel(c.ordensServico, id, gestor = true, c.auth.usuarioId())
                })
                val listaEntry = remember(nav) { nav.getBackStackEntry(Rotas.ADM_OS) }
                val listaVm = viewModel<ListaOrdensServicoViewModel>(viewModelStoreOwner = listaEntry, factory = vmFactory { ListaOrdensServicoViewModel(c.ordensServico, gestor = true) })
                DecisaoOrdemServicoScreen(vm, tipo, aoVoltar = { nav.popBackStack() }, aoConcluir = {
                    listaVm.carregar()
                    nav.popBackStack()
                })
            }

            // ---------- Administrador ----------
            composable(Rotas.ADM_DASH) {
                val vm = viewModel<LoadViewModel<AdminDashboard>>(factory = vmFactory { LoadViewModel { c.admin.dashboard() } })
                AdminDashboardScreen(vm)
            }
            composable(Rotas.ADM_USUARIOS) {
                val vm = viewModel<LoadViewModel<List<UsuarioAdm>>>(factory = vmFactory { LoadViewModel { c.admin.usuarios() } })
                UsuariosScreen(vm, aoAbrir = { id -> nav.navigate("adm_usuario/$id") }, aoNovo = { nav.navigate(Rotas.ADM_CADASTRO) })
            }
            composable(Rotas.ADM_USUARIO, arguments = listOf(navArgument("id") { type = NavType.StringType })) { entry ->
                val id = entry.arguments?.getString("id") ?: ""
                val vm = viewModel<LoadViewModel<UsuarioAdm>>(factory = vmFactory { LoadViewModel { c.admin.usuario(id) } })
                UsuarioPerfilScreen(vm, aoVoltar = { nav.popBackStack() }, aoEditar = { usuarioId -> nav.navigate("adm_usuario_editar/$usuarioId") })
            }
            composable(Rotas.ADM_USUARIO_EDICAO, arguments = listOf(navArgument("id") { type = NavType.StringType })) { entry ->
                val id = entry.arguments?.getString("id") ?: ""
                val detailEntry = nav.previousBackStackEntry ?: return@composable
                val vm = viewModel<LoadViewModel<UsuarioAdm>>(viewModelStoreOwner = detailEntry, factory = vmFactory { LoadViewModel { c.admin.usuario(id) } })
                EditarUsuarioScreen(vm, aoVoltar = { nav.popBackStack() }, aoSalvar = { usuarioId, nome, email ->
                    c.admin.atualizarUsuario(usuarioId, nome, email)
                }, aoConcluir = { nav.popBackStack() })
            }
            composable(Rotas.ADM_CURSOS) {
                val vm = viewModel<CursosAdminViewModel>(factory = vmFactory { CursosAdminViewModel(c.admin) })
                CursosAdminScreen(vm,
                    aoNovo = { nav.currentBackStackEntry?.savedStateHandle?.set("cursoEdicao", null); nav.navigate(Rotas.ADM_CURSO_FORM) },
                    aoEditar = { curso -> nav.currentBackStackEntry?.savedStateHandle?.set("cursoEdicao", curso); nav.navigate(Rotas.ADM_CURSO_FORM) }
                )
            }
            composable(Rotas.ADM_CURSO_FORM) {
                val curso = nav.previousBackStackEntry?.savedStateHandle?.get<CursoAdm>("cursoEdicao")
                val telaLista = remember(nav) { nav.getBackStackEntry(Rotas.ADM_CURSOS) }
                val vm = viewModel<CursosAdminViewModel>(viewModelStoreOwner = telaLista, factory = vmFactory { CursosAdminViewModel(c.admin) })
                FormularioCursoAdminScreen(vm, curso, aoVoltar = { nav.popBackStack() }, aoConcluir = { nav.popBackStack() })
            }
            composable(Rotas.ADM_TAREFAS) {
                val vm = viewModel<LoadViewModel<List<TarefaAdm>>>(factory = vmFactory { LoadViewModel { c.admin.tarefas() } })
                TarefasAdminScreen(vm)
            }
            composable(Rotas.ADM_MAIS) {
                MaisAdminScreen(
                    aoRelatorios = { nav.navigate(Rotas.ADM_RELATORIOS) },
                    aoNotificacoes = { nav.navigate(Rotas.ADM_NOTIF) },
                    aoConfig = { nav.navigate(Rotas.ADM_CONFIG) },
                    aoCursos = { nav.navigate(Rotas.ADM_CURSOS) },
                    aoTarefas = { nav.navigate(Rotas.ADM_TAREFAS) },
                    aoSair = { sair() }
                )
            }
            composable(Rotas.ADM_CONFIG) { ConfiguracoesScreen(aoVoltar = { nav.popBackStack() }) }
            composable(Rotas.ADM_NOTIF) {
                val vm = viewModel<LoadViewModel<List<NotificacaoAdm>>>(factory = vmFactory { LoadViewModel { c.admin.notificacoes() } })
                val recuperacaoVm = viewModel<SolicitacoesRecuperacaoViewModel>(factory = vmFactory { SolicitacoesRecuperacaoViewModel(c.recuperacaoSenha) })
                NotificacoesScreen(vm, aoVoltar = { nav.popBackStack() }, recuperacaoVm = recuperacaoVm,
                    aoRedefinirSenha = { pedidoId -> nav.navigate("adm_redefinir_senha/$pedidoId") })
            }
            composable(Rotas.ADM_REDEFINIR_SENHA, arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
                val pedidoId = entry.arguments?.getLong("id") ?: return@composable
                val notifEntry = remember(nav) { nav.getBackStackEntry(Rotas.ADM_NOTIF) }
                val vm = viewModel<SolicitacoesRecuperacaoViewModel>(viewModelStoreOwner = notifEntry, factory = vmFactory { SolicitacoesRecuperacaoViewModel(c.recuperacaoSenha) })
                RedefinirSenhaSolicitacaoScreen(vm, pedidoId, aoVoltar = { nav.popBackStack() }, aoConcluir = { nav.popBackStack() })
            }
            composable(Rotas.ADM_RELATORIOS) {
                val vm = viewModel<RelatorioViewModel>(factory = vmFactory { RelatorioViewModel(c.admin) })
                RelatoriosScreen(vm, aoVoltar = { nav.popBackStack() })
            }
            composable(Rotas.ADM_CADASTRO) {
                val vm = viewModel<CadastroViewModel>(factory = vmFactory { CadastroViewModel(c.admin) })
                CadastroScreen(vm, aoConcluir = { nav.navigate(Rotas.ADM_CADASTRO_OK) }, aoVoltar = { nav.popBackStack() })
            }
            composable(Rotas.ADM_CADASTRO_OK) {
                CadastroConcluidoScreen(aoContinuar = {
                    nav.navigate(Rotas.ADM_USUARIOS) { popUpTo(Rotas.ADM_USUARIOS) { inclusive = true } }
                })
            }
        }
    }
}
