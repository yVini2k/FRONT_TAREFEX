package com.tarefex.app

import android.app.Application
import android.content.Context
import com.tarefex.app.data.fake.*
import com.tarefex.app.data.remote.*
import com.tarefex.app.data.repository.*

/** Centraliza a escolha da API e os repositórios locais que ainda não têm rota. */
class AppContainer(context: Context) {
    private val tokens = BasicAuthStore()
    private val api by lazy { Network.criarApi(tokens) }
    private val fake = AppConfig.USAR_DADOS_FALSOS
    private val fakeUsuario = FakeUsuarioRepository()
    private val fakeAdmin = FakeAdminRepository()

    private val fakeAuth = FakeAuthRepository()
    val auth: AuthRepository = if (fake) fakeAuth else RemoteAuthRepository(api, tokens)
    val usuario: UsuarioRepository = if (fake) fakeUsuario else RemoteUsuarioRepository(api, fakeUsuario)
    // A API ainda não publica rotas de tarefas; esse módulo permanece local por enquanto.
    val tarefas: TarefasRepository = FakeTarefasRepository()
    val cursos: CursosRepository = if (fake) FakeCursosRepository() else RemoteCursosRepository(api)
    val recompensas: RecompensasRepository = if (fake) FakeRecompensasRepository() else RemoteRecompensasRepository(api)
    val recuperacaoSenha: RecuperacaoSenhaRepository = RemoteRecuperacaoSenhaRepository(api)
    val os: OSRepository = FakeOSRepository()
    val ordensServico: OrdemServicoRepository = if (fake) {
        FakeOrdemServicoRepository(context, { auth.usuarioId() }, { auth.ehAdmin() }, fakeAdmin)
    } else RemoteOrdemServicoRepository(api)
    // Cursos e usuários usam a API; áreas da gestão sem rota ficam no repositório local.
    val admin: AdminRepository = if (fake) fakeAdmin else RemoteAdminRepository(api, fakeAdmin)
}

class TarefexApp : Application() {
    lateinit var container: AppContainer
    override fun onCreate() { super.onCreate(); container = AppContainer(this) }
}
