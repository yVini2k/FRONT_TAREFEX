package com.tarefex.app

import android.app.Application
import android.content.Context
import com.tarefex.app.data.CarrinhoStore
import com.tarefex.app.data.fake.*
import com.tarefex.app.data.remote.*
import com.tarefex.app.data.repository.*

/** Único lugar que decide entre dados falsos e API real. */
class AppContainer(context: Context) {
    private val tokens = TokenStore(context)
    private val api by lazy { Network.criarApi(tokens) }
    private val fake = AppConfig.USAR_DADOS_FALSOS

    val auth: AuthRepository = if (fake) FakeAuthRepository() else RemoteAuthRepository(api, tokens)
    val usuario: UsuarioRepository = if (fake) FakeUsuarioRepository() else RemoteUsuarioRepository(api)
    val tarefas: TarefasRepository = if (fake) FakeTarefasRepository() else RemoteTarefasRepository(api)
    val cursos: CursosRepository = if (fake) FakeCursosRepository() else RemoteCursosRepository(api)
    val recompensas: RecompensasRepository = if (fake) FakeRecompensasRepository() else RemoteRecompensasRepository(api)
    val carrinho = CarrinhoStore()
    val os: OSRepository = if (fake) FakeOSRepository() else RemoteOSRepository(api)
    val admin: AdminRepository = if (fake) FakeAdminRepository() else RemoteAdminRepository(api)
}

class TarefexApp : Application() {
    lateinit var container: AppContainer
    override fun onCreate() { super.onCreate(); container = AppContainer(this) }
}
