package com.tarefex.app.data.remote

import com.tarefex.app.data.model.DecisaoOrdemServicoRequest
import com.tarefex.app.data.model.DepartamentoOpcao
import com.tarefex.app.data.model.NovaOrdemServico
import com.tarefex.app.data.model.OrdemServico
import com.tarefex.app.data.model.SkillOpcao
import com.tarefex.app.data.repository.OrdemServicoRepository
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException

class RemoteOrdemServicoRepository(private val api: TarefexApi) : OrdemServicoRepository {
    override suspend fun listarMinhas() = request { enriquecer(api.listarOrdensServico(), incluirAprendiz = false) }
    override suspend fun listarFilaGestor() = request { enriquecer(api.listarOrdensServico(), incluirAprendiz = true) }
    override suspend fun buscar(id: Int) = request {
        val ordem = api.ordemServico(id)
        enriquecer(listOf(ordem), incluirAprendiz = true).single().copy(evidencias = api.evidencias(id))
    }
    override suspend fun departamentos() = request { api.departamentos(ativo = true).filter { it.ativo != false } }
    override suspend fun skills() = request { api.skills() }
    override suspend fun criar(nova: NovaOrdemServico) = request { api.criarOrdemServico(nova) }
    override suspend fun assumir(id: Int) = request { api.assumirOrdemServico(id) }
    override suspend fun decidir(id: Int, decisao: DecisaoOrdemServicoRequest) = request {
        api.decidirOrdemServico(id, decisao)
    }

    private suspend fun <T> request(chamada: suspend () -> T): Result<T> = try {
        Result.success(chamada())
    } catch (cancelamento: CancellationException) {
        throw cancelamento
    } catch (erro: Throwable) {
        Result.failure(IllegalStateException(mensagemErro(erro), erro))
    }

    private fun mensagemErro(erro: Throwable): String {
        if (erro !is HttpException) return erro.message ?: "Não foi possível comunicar com o servidor"
        if (erro.code() == 409) {
            return "Esta OS já foi assumida ou decidida por outro gestor. Atualize a lista."
        }
        return mensagemApi(erro)
    }

    private suspend fun enriquecer(ordens: List<OrdemServico>, incluirAprendiz: Boolean): List<OrdemServico> {
        if (ordens.isEmpty()) return ordens
        var falhouEnriquecimento = false
        val departamentos = try { api.departamentos().associate { it.id to it.nome } } catch (cancelamento: CancellationException) { throw cancelamento } catch (_: Throwable) { falhouEnriquecimento = true; emptyMap() }
        val skills = try { api.skills().associate { it.id to it.nome } } catch (cancelamento: CancellationException) { throw cancelamento } catch (_: Throwable) { falhouEnriquecimento = true; emptyMap() }
        val aprendizes = if (incluirAprendiz) {
            try { api.usuarios().associate { it.id to it.nome } } catch (cancelamento: CancellationException) { throw cancelamento } catch (_: Throwable) { falhouEnriquecimento = true; emptyMap() }
        } else emptyMap()
        return ordens.map { ordem -> ordem.copy(
            departamentoNome = ordem.departamentoNome ?: departamentos[ordem.departamentoId],
            skillNome = ordem.skillNome ?: skills[ordem.skillId],
            aprendizNome = ordem.aprendizNome ?: aprendizes[ordem.aprendizId],
            avisoNomes = if (falhouEnriquecimento) "Alguns nomes não foram carregados. Os IDs serão exibidos no lugar; atualize para tentar novamente." else null
        ) }
    }
}
