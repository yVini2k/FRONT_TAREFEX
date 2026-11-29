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

data class NovoUsuario(val nome: String, val email: String, val senha: String, val tipo: String)

data class CursoAdm(
    val id: String, val titulo: String, val detalhe: String, val progresso: Int,
    val pago: Boolean = false, val preco: Double? = null   // preco só vale quando pago = true
)

data class NovoCurso(
    val titulo: String, val categoria: String, val descricao: String,
    val cargaHoraria: Int,            // em horas
    val pago: Boolean, val preco: Double?  // preco = null quando o curso é gratuito
)

object OpcoesCurso {
    val categorias = listOf("Ferramentas", "Soft skills", "Produtividade", "Dados", "Tecnologia")
}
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
