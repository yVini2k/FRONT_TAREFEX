package com.tarefex.app.data.remote

import com.google.gson.JsonParser
import com.tarefex.app.data.model.*
import com.tarefex.app.data.repository.*
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException

class RemoteAuthRepository(private val api: TarefexApi, private val credentials: BasicAuthStore) : AuthRepository {
    override suspend fun login(email: String, senha: String): Result<Usuario> = request {
        credentials.salvarCredenciais(email.trim(), senha, "", "")
        try {
            val conta = api.meuUsuario()
            val papelGestor = conta.tipo.equals("GESTOR", true) || conta.tipo.equals("ADMIN", true)
            val usuario = if (papelGestor) {
                api.meuPerfilGestor()
                conta.paraUsuario().copy(papel = "admin")
            } else {
                val perfil = api.meuPerfilAprendiz()
                conta.paraUsuario(perfil).copy(papel = "aprendiz")
            }
            credentials.salvarCredenciais(email.trim(), senha, usuario.papel.orEmpty(), usuario.id)
            usuario
        } catch (erro: Throwable) {
            credentials.limpar()
            throw erro
        }
    }

    override suspend fun cadastrar(nome: String, email: String, senha: String): Result<Usuario> =
        Result.failure(UnsupportedOperationException("O cadastro é feito pela tela de gestão."))

    override fun logout() = credentials.limpar()
    override fun estaLogado() = credentials.credenciais() != null && credentials.usuarioId?.isNotBlank() == true
    override fun ehAdmin() = credentials.papel == "admin"
    override fun usuarioId() = credentials.usuarioId
}

/** Mantém no modo local as telas cujo contrato ainda não existe na API. */
class RemoteUsuarioRepository(
    private val api: TarefexApi,
    private val fallback: UsuarioRepository
) : UsuarioRepository {
    override suspend fun dashboard() = request {
        val localResumo = fallback.dashboard().getOrThrow()
        val conta = api.meuUsuario()
        val aprendiz = api.meuPerfilAprendiz()
        val cursosPublicados = api.cursos(ativo = true).count { it.status == null || it.status.equals("PUBLICADO", true) }
        val usuario = conta.paraUsuario(aprendiz)
        DashboardData(usuario, ResumoDia(localResumo.resumo.tarefas, cursosPublicados, usuario.xp), localResumo.atividades)
    }
    override suspend fun progresso() = fallback.progresso()
    override suspend fun perfil() = request {
        val conta = api.meuUsuario()
        if (conta.tipo.equals("GESTOR", true) || conta.tipo.equals("ADMIN", true)) {
            conta.paraUsuario()
        } else {
            conta.paraUsuario(api.meuPerfilAprendiz())
        }
    }
}

class RemoteCursosRepository(private val api: TarefexApi) : CursosRepository {
    override suspend fun listar() = request {
        val catalogo = api.cursos()
        val idsAcessiveis = api.cursosAcessiveis().mapTo(mutableSetOf()) { it.id }
        catalogo.map { it.paraCurso(possuiAcesso = it.gratuito || it.id in idsAcessiveis) }
    }

    override suspend fun buscar(id: String) = request {
        val curso = api.curso(id.toLong())
        val acesso = api.acessoCurso(id.toLong()).possuiAcesso
        curso.paraCurso(possuiAcesso = curso.gratuito || acesso)
    }

    override suspend fun iniciarCheckout(id: String, precoCentavos: Int?, moeda: String): Result<CheckoutCursoLocal> = request {
        val resposta = api.iniciarCheckout(id.toLong())
        CheckoutCursoLocal(CompraCurso(
            id = resposta.compraId.toString(),
            cursoId = id,
            precoCentavos = precoCentavos ?: 0,
            moeda = moeda,
            status = statusCompra(resposta.status)
        ), "Checkout iniciado. Conclua o pagamento na página segura.", resposta.checkoutUrl)
    }

    override suspend fun consultarCompra(id: String) = request { api.compra(id.toLong()).paraCompra() }

    private fun statusCompra(status: String) = when (status.uppercase()) {
        "PAGO", "APROVADO", "CONFIRMADO", "SUCESSO" -> StatusCompraCurso.PAGO
        "FALHOU", "CANCELADO", "CANCELADA" -> StatusCompraCurso.FALHOU
        "EXPIRADO", "EXPIRADA" -> StatusCompraCurso.EXPIRADO
        "REEMBOLSADO", "ESTORNADO" -> StatusCompraCurso.REEMBOLSADO
        else -> StatusCompraCurso.AGUARDANDO_PAGAMENTO
    }
}

class RemoteRecompensasRepository(private val api: TarefexApi) : RecompensasRepository {
    override suspend fun listar() = request {
        val recompensas = api.recompensas(ativo = true)
        val idsResgatados = api.meusResgates()
            .filterNot { it.status.equals("CANCELADO", true) || it.status.equals("REJEITADO", true) }
            .mapTo(mutableSetOf()) { it.recompensaId }
        recompensas.map { it.paraRecompensa(it.id in idsResgatados) }
    }

    override suspend fun resgatar(id: String) = request {
        api.criarResgate(CriarResgateApiRequest(recompensaId = id.toLong(), quantidade = 1))
        Unit
    }
}

class RemoteRecuperacaoSenhaRepository(private val api: TarefexApi) : RecuperacaoSenhaRepository {
    override suspend fun solicitar(nome: String, email: String, perfil: String) = request {
        val resposta = api.criarSolicitacaoRecuperacaoSenha(
            CriarSolicitacaoRecuperacaoSenhaRequest(nome.trim(), email.trim(), perfil)
        )
        if (!resposta.isSuccessful) throw HttpException(resposta)
        Unit
    }

    override suspend fun listarPendentes() = request { api.solicitacoesRecuperacaoSenha() }
    override suspend fun marcarAtendida(id: Long, novaSenha: String) = request {
        api.marcarSolicitacaoRecuperacaoAtendida(id, RedefinirSenhaSolicitacaoRequest(novaSenha))
        Unit
    }
}

internal suspend fun <T> request(chamada: suspend () -> T): Result<T> = try {
    Result.success(chamada())
} catch (cancelamento: CancellationException) {
    throw cancelamento
} catch (erro: Throwable) {
    Result.failure(IllegalStateException(mensagemApi(erro), erro))
}

internal fun mensagemApi(erro: Throwable): String {
    if (erro !is HttpException) return erro.message ?: "Não foi possível comunicar com o servidor."
    val detalhe = erro.response()?.errorBody()?.string()?.let { corpo ->
        runCatching {
            val objeto = JsonParser.parseString(corpo).asJsonObject
            listOf("detail", "message", "error").firstNotNullOfOrNull { chave ->
                objeto.get(chave)?.takeIf { it.isJsonPrimitive }?.asString?.takeIf { mensagem -> mensagem.isNotBlank() }
            }
        }.getOrNull()
    }
    return when (erro.code()) {
        400, 422 -> detalhe ?: "A API recusou os dados enviados. Revise os campos."
        401 -> detalhe ?: "E-mail ou senha incorretos. Entre novamente."
        403 -> detalhe ?: "Sua conta não tem permissão para essa ação."
        404 -> detalhe ?: "O registro solicitado não foi encontrado."
        409 -> detalhe ?: "Esse registro já foi alterado. Atualize a tela e tente de novo."
        else -> detalhe ?: "A API não conseguiu concluir a solicitação (${erro.code()})."
    }
}
