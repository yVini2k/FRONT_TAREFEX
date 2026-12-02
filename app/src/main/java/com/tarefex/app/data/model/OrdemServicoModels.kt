package com.tarefex.app.data.model

data class DepartamentoOpcao(
    val id: Int,
    val nome: String,
    val descricao: String? = null,
    val ativo: Boolean? = null
)

data class SkillOpcao(
    val id: Int,
    val nome: String,
    val descricao: String? = null
)

data class EvidenciaOS(
    val id: Int,
    val arquivoUrl: String?,
    val dataEnvio: String? = null
)

data class OrdemServico(
    val id: Int,
    val aprendizId: Int,
    val gestorId: Int? = null,
    val departamentoId: Int,
    val skillId: Int,
    val titulo: String,
    val dataAtividade: String,
    val horaInicio: String,
    val horaFim: String,
    val descricao: String,
    val status: String,
    val pontosRecompensa: Int? = null,
    val xpRecompensa: Int? = null,
    val comentarioGestor: String? = null,
    val aprendizNome: String? = null,
    val gestorNome: String? = null,
    val departamentoNome: String? = null,
    val skillNome: String? = null,
    val evidencias: List<EvidenciaOS> = emptyList(),
    val avisoNomes: String? = null
)

data class NovaOrdemServico(
    val departamentoId: Int,
    val skillId: Int,
    val titulo: String,
    val dataAtividade: String,
    val horaInicio: String,
    val horaFim: String,
    val descricao: String
)

data class DecisaoOrdemServicoRequest(
    val decisao: String,
    val pontosRecompensa: Int? = null,
    val xpRecompensa: Int? = null,
    val comentarioGestor: String? = null
)

data class MovimentacaoPontos(
    val id: Int,
    val aprendizId: Int,
    val ordemServicoId: Int? = null,
    val tipo: String,
    val quantidade: Int,
    val descricao: String,
    val dataMovimentacao: String
)

data class MeuPerfilApi(
    val id: Int,
    val nome: String,
    val email: String,
    val tipo: String,
    val cargo: String? = null,
    val xp: Int = 0,
    val pontos: Int = 0
)
