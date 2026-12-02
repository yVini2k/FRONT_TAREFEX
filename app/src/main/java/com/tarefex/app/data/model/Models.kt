package com.tarefex.app.data.model

// ATENÇÃO: nomes dos campos devem bater com o JSON da API (ou use @SerializedName).
data class Usuario(
    val id: String, val nome: String, val cargo: String,
    val nivel: Int, val nivelNome: String, val xp: Int, val pontos: Int,
    val papel: String? = null // "admin" ou "aprendiz" (vem da API no login)
)

data class Tarefa(
    val id: String, val titulo: String, val pontos: Int, val xp: Int, val concluida: Boolean
)

data class Curso(
    val id: String, val titulo: String, val categoria: String,
    val progresso: Int, val recomendado: Boolean,
    val descricao: String = "",
    val url: String? = null,
    val thumbnail: String? = null,
    val tipo: String = "VIDEO",
    val xpRecompensa: Int = 0,
    val ativo: Boolean = true,
    val dataCriacao: String? = null,
    val gratuito: Boolean = true,
    val precoCentavos: Int? = null,
    val moeda: String = "BRL",
    val status: String = "PUBLICADO",
    val dataAtualizacao: String? = null,
    val possuiAcesso: Boolean = gratuito
)

enum class StatusCompraCurso { AGUARDANDO_PAGAMENTO, PAGO, FALHOU, EXPIRADO, REEMBOLSADO }

data class CompraCurso(
    val id: String,
    val cursoId: String,
    val precoCentavos: Int,
    val moeda: String = "BRL",
    val status: StatusCompraCurso
)

data class CheckoutCursoLocal(
    val compra: CompraCurso,
    val mensagem: String,
    val checkoutUrl: String? = null
)

data class Recompensa(
    val id: String, val titulo: String, val custo: Int,
    val disponivel: Boolean, val resgatada: Boolean, val dataResgate: String? = null
)

data class Atividade(val titulo: String, val xp: Int)
data class ResumoDia(val tarefas: Int, val cursos: Int, val xp: Int)
data class DashboardData(val usuario: Usuario, val resumo: ResumoDia, val atividades: List<Atividade>)

data class PontoHistorico(val titulo: String, val data: String, val pontos: Int)
data class Progresso(
    val nivel: Int, val percentual: Int,
    val historico: List<PontoHistorico>, val sequenciaDias: Int
)

data class PerfilData(val usuario: Usuario, val resgatadas: List<Recompensa>)

data class LoginRequest(val email: String, val senha: String)
data class RegisterRequest(val nome: String, val email: String, val senha: String)
data class AuthResponse(val token: String, val usuario: Usuario)

// ---------- Ordem de Serviço (OS) ----------
data class NovaOS(
    val titulo: String, val area: String, val skill: String,
    val data: String,            // dd/MM/yyyy
    val descricao: String,
    val arquivoUri: String? = null, val arquivoNome: String? = null
)

/** Opções dos dropdowns (Frame 10 = áreas, Frame 11 = skills no Figma). */
object OpcoesOS {
    val areas = listOf("Administração", "Desenvolvimento", "Recursos Humanos", "Marketing", "Financeiro")
    val skills = listOf("Organização", "Comunicação", "Tecnologia", "Liderança", "Trabalho em Equipe")
}
