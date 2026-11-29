package com.tarefex.app.ui.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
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

object Rotas {
    // Aprendiz
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val DASHBOARD = "dashboard"
    const val TAREFAS = "tarefas"
    const val CURSOS = "cursos"
    const val PERFIL = "perfil"
    const val PROGRESSO = "progresso"
    const val RECOMPENSAS = "recompensas"
    const val CRIAR_OS = "criar_os"
    const val CARRINHO = "carrinho"
    val comBarra = setOf(DASHBOARD, TAREFAS, CURSOS, PERFIL, PROGRESSO, RECOMPENSAS)

    // Administrador (todas começam com "adm_")
    const val ADM_DASH = "adm_dashboard"
    const val ADM_USUARIOS = "adm_usuarios"
    const val ADM_USUARIO = "adm_usuario/{id}"
    const val ADM_CURSOS = "adm_cursos"
    const val ADM_TAREFAS = "adm_tarefas"
    const val ADM_MAIS = "adm_mais"
    const val ADM_CONFIG = "adm_config"
    const val ADM_NOTIF = "adm_notificacoes"
    const val ADM_RELATORIOS = "adm_relatorios"
    const val ADM_CADASTRO = "adm_cadastro"
    const val ADM_CADASTRO_OK = "adm_cadastro_ok"
    const val ADM_CURSO_NOVO = "adm_curso_novo"
    val semBarraAdmin = setOf(ADM_CADASTRO, ADM_CADASTRO_OK, ADM_CURSO_NOVO)
}

private fun NavHostController.irPara(rota: String, raiz: String) = navigate(rota) {
    popUpTo(raiz) { saveState = true }
    launchSingleTop = true
    restoreState = true
}

/** Qual aba da barra do admin fica destacada em cada tela. */
private fun abaAdmin(rota: String?) = when (rota) {
    Rotas.ADM_USUARIO, Rotas.ADM_USUARIOS -> Rotas.ADM_USUARIOS
    Rotas.ADM_CONFIG, Rotas.ADM_NOTIF, Rotas.ADM_RELATORIOS, Rotas.ADM_MAIS -> Rotas.ADM_MAIS
    else -> rota
}

@Composable
fun AppNav() {
    val c = (LocalContext.current.applicationContext as TarefexApp).container
    val nav = rememberNavController()
    val rota = nav.currentBackStackEntryAsState().value?.destination?.route

    val barraAluno = rota in Rotas.comBarra
    val barraAdmin = rota != null && rota.startsWith("adm_") && rota !in Rotas.semBarraAdmin

    fun sair() { c.auth.logout(); c.carrinho.limpar(); nav.navigate(Rotas.LOGIN) { popUpTo(0) } }

    Scaffold(
        containerColor = Lavanda,
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            if (barraAluno) BarraInferior(rota, aoIr = { nav.irPara(it, Rotas.DASHBOARD) }, aoClicarMais = { nav.navigate(Rotas.CRIAR_OS) { launchSingleTop = true } })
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
                    nav.navigate(if (admin) Rotas.ADM_DASH else Rotas.DASHBOARD) { popUpTo(Rotas.LOGIN) { inclusive = true } }
                })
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
                val vm = viewModel<LoadViewModel<List<Curso>>>(factory = vmFactory { LoadViewModel { c.cursos.listar() } })
                CursosScreen(vm)
            }
            composable(Rotas.PROGRESSO) {
                val vm = viewModel<LoadViewModel<Progresso>>(factory = vmFactory { LoadViewModel { c.usuario.progresso() } })
                ProgressoScreen(vm)
            }
            composable(Rotas.RECOMPENSAS) {
                val vm = viewModel<RecompensasViewModel>(factory = vmFactory { RecompensasViewModel(c.recompensas, c.usuario, c.carrinho) })
                RecompensasScreen(vm, aoAbrirCarrinho = { nav.navigate(Rotas.CARRINHO) { launchSingleTop = true } })
            }
            composable(Rotas.CARRINHO) {
                val vm = viewModel<CarrinhoViewModel>(factory = vmFactory { CarrinhoViewModel(c.recompensas, c.usuario, c.carrinho) })
                CarrinhoScreen(vm, aoVoltar = { nav.popBackStack() }, aoConcluir = { nav.popBackStack() })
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
                val vm = viewModel<CriarOSViewModel>(factory = vmFactory { CriarOSViewModel(c.os) })
                CriarOSScreen(vm, aoConcluir = { nav.popBackStack() }, aoVoltar = { nav.popBackStack() })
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
                UsuarioPerfilScreen(vm, aoVoltar = { nav.popBackStack() })
            }
            composable(Rotas.ADM_CURSOS) { entry ->
                val vm = viewModel<LoadViewModel<List<CursoAdm>>>(factory = vmFactory { LoadViewModel { c.admin.cursos() } })
                // Quando a tela "Criar curso" conclui, ela sinaliza aqui e a lista é recarregada.
                val criado by entry.savedStateHandle.getStateFlow("curso_criado", false).collectAsState()
                LaunchedEffect(criado) {
                    if (criado) { vm.carregar(); entry.savedStateHandle["curso_criado"] = false }
                }
                CursosAdminScreen(vm, aoNovo = { nav.navigate(Rotas.ADM_CURSO_NOVO) })
            }
            composable(Rotas.ADM_CURSO_NOVO) {
                val vm = viewModel<CriarCursoViewModel>(factory = vmFactory { CriarCursoViewModel(c.admin) })
                CriarCursoScreen(vm,
                    aoConcluir = { nav.previousBackStackEntry?.savedStateHandle?.set("curso_criado", true); nav.popBackStack() },
                    aoVoltar = { nav.popBackStack() })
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
                    aoSair = { sair() }
                )
            }
            composable(Rotas.ADM_CONFIG) { ConfiguracoesScreen(aoVoltar = { nav.popBackStack() }) }
            composable(Rotas.ADM_NOTIF) {
                val vm = viewModel<LoadViewModel<List<NotificacaoAdm>>>(factory = vmFactory { LoadViewModel { c.admin.notificacoes() } })
                NotificacoesScreen(vm, aoVoltar = { nav.popBackStack() })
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
