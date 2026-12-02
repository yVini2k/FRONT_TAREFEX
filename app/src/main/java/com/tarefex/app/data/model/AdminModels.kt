package com.tarefex.app.data.model

// ATENÇÃO: nomes dos campos devem bater com o JSON da API (ou use @SerializedName).
data class Pendencia(val titulo: String, val detalhe: String, val tag: String)
data class AtividadeAdm(val titulo: String, val detalhe: String, val hora: String)
data class StatusContagem(val ativos: Int, val inativos: Int, val pendentes: Int)

data class AdminDashboard(
    val organizacao: String,
    val aprendizesAtivos: Int, val cadastrosPendentes: Int,
    val tarefasAtrasadas: Int, val frequenciaMedia: Int,
    val pendencias: List<Pendencia>, val atividades: List<AtividadeAdm>,
    val frequenciaMensal: List<Int>,
    val totalCadastrados: Int, val porStatus: StatusContagem
)

data class UsuarioAdm(
    val id: String, val nome: String, val email: String,
    val tipo: String,   // "Estagiário" | "Aprendiz"
    val area: String, val status: String,
    val nivel: Int, val xp: Int, val pontos: Int,
    val progressoGeral: Int, val cursosConcluidos: String, val tarefasConcluidas: String,
    val pontualidade: Int, val sequenciaDias: Int,
    val ultimasAtividades: List<String>
)

data class NovoUsuario(
    val nome: String,
    val email: String,
    val senha: String,
    val tipo: String,
    val cargo: String = "",
    val departamento: String = "",
    val nivelAcesso: String = "GESTOR"
)

data class CursoAdm(
    val id: String, val titulo: String, val detalhe: String, val progresso: Int,
    val descricao: String = "", val gratuito: Boolean = true, val precoCentavos: Int? = null,
    val moeda: String = "BRL", val url: String? = null, val ativo: Boolean = true,
    val thumbnail: String? = null, val tipo: String = "VIDEO", val xpRecompensa: Int = 0,
    val categoria: String = "", val status: String = "PUBLICADO"
) : java.io.Serializable
data class CursoAdmForm(
    val titulo: String,
    val descricao: String,
    val url: String?,
    val thumbnail: String?,
    val tipo: String,
    val xpRecompensa: Int,
    val ativo: Boolean,
    val categoria: String,
    val gratuito: Boolean,
    val precoCentavos: Int?,
    val moeda: String = "BRL",
    val status: String = "PUBLICADO"
)
data class TarefaAdm(
    val id: String, val titulo: String, val categoria: String,
    val pontos: Int, val prazo: String, val concluida: Boolean
)
data class NotificacaoAdm(
    val id: String, val titulo: String, val detalhe: String, val tempo: String,
    val tipo: String // "sistema" | "usuario"
)

data class RankItem(val nome: String, val xp: Int)
data class Relatorio(
    val usuariosAtivos: Int, val tarefasConcluidas: Int, val cursosConcluidos: Int, val pontos: Int,
    val evolucao: List<Int>, val ranking: List<RankItem>
)
