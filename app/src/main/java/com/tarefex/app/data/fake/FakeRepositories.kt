package com.tarefex.app.data.fake

import com.tarefex.app.data.model.*
import com.tarefex.app.data.repository.*
import kotlinx.coroutines.delay

private val usuarioFalso = Usuario("1", "Aprendiz", "Estágio em Desenvolvimento de sistemas", 12, "Intermediário", 1250, 1250)

class FakeAuthRepository : AuthRepository {
    private var logado = false
    private var admin = false
    override suspend fun login(email: String, senha: String): Result<Usuario> {
        delay(600); logado = true
        // Para testar: qualquer e-mail com "admin" entra como administrador
        admin = email.contains("admin", ignoreCase = true)
        return Result.success(usuarioFalso.copy(papel = if (admin) "admin" else "aprendiz"))
    }
    override suspend fun cadastrar(nome: String, email: String, senha: String): Result<Usuario> {
        delay(600); logado = true; return Result.success(usuarioFalso.copy(nome = nome))
    }
    override fun logout() { logado = false; admin = false }
    override fun estaLogado() = logado
    override fun ehAdmin() = admin
    override fun usuarioId() = if (logado) usuarioFalso.id else null
}

class FakeUsuarioRepository : UsuarioRepository {
    override suspend fun dashboard(): Result<DashboardData> {
        delay(400)
        return Result.success(DashboardData(
            usuarioFalso, ResumoDia(3, 1, 125),
            listOf(Atividade("Enviar relatório diário", 50), Atividade("Excel de Básico ao Avançado", 30), Atividade("Curso concluído", 100))
        ))
    }
    override suspend fun perfil() = Result.success(usuarioFalso)
    override suspend fun progresso(): Result<Progresso> {
        delay(400)
        return Result.success(Progresso(12, 70,
            listOf(
                PontoHistorico("Comunicação", "12/10", 1250), PontoHistorico("Tarefa realizada", "11/10", 50),
                PontoHistorico("Curso concluído", "10/10", 100), PontoHistorico("Bônus de sequência", "09/10", 25)
            ), 7))
    }
}

class FakeTarefasRepository : TarefasRepository {
    private var lista = listOf(
        Tarefa("1", "Enviar relatório diário", 50, 20, true),
        Tarefa("2", "Reunião com a equipe", 30, 15, false),
        Tarefa("3", "Atualizar planilha de indicadores", 40, 20, false),
        Tarefa("4", "Responder e-mails", 20, 10, false),
        Tarefa("5", "Planejar campanha", 60, 30, false)
    )
    override suspend fun listar(): Result<List<Tarefa>> { delay(300); return Result.success(lista) }
    override suspend fun concluir(id: String): Result<Unit> {
        lista = lista.map { if (it.id == id) it.copy(concluida = true) else it }
        return Result.success(Unit)
    }
}

class FakeCursosRepository : CursosRepository {
    private val compras = mutableMapOf<String, CompraCurso>()
    private val catalogo = listOf(
        Curso("1", "Excel de Básico ao Avançado", "Ferramentas", 40, true, "Aprenda a trabalhar com planilhas e dados.", tipo = "VIDEO", xpRecompensa = 50, gratuito = true, possuiAcesso = true),
        Curso("2", "Comunicação e Oratória", "Soft skills", 10, true, "Desenvolva sua comunicação profissional.", tipo = "VIDEO", xpRecompensa = 30, gratuito = true, possuiAcesso = true),
        Curso("3", "Gestão de Tempo", "Produtividade", 0, true, "Organize sua rotina e prioridades.", tipo = "VIDEO", xpRecompensa = 40, gratuito = false, precoCentavos = 4990, possuiAcesso = false),
        Curso("4", "TESTE - Fundamentos de Banco de Dados", "Banco de Dados", 0, false, "Curso pago utilizado para validar o sistema de compras.", tipo = "VIDEO", gratuito = false, precoCentavos = 4990, possuiAcesso = false),
        Curso("5", "Liderança para Iniciantes", "Soft skills", 0, false, "Fundamentos de liderança para equipes.", tipo = "VIDEO", gratuito = true, possuiAcesso = true)
    )

    override suspend fun listar(): Result<List<Curso>> {
        delay(300)
        return Result.success(catalogo.map { curso ->
            curso.copy(possuiAcesso = curso.gratuito || compras[curso.id]?.status == StatusCompraCurso.PAGO)
        })
    }

    override suspend fun buscar(id: String): Result<Curso> = listar().fold(
        { cursos -> cursos.firstOrNull { it.id == id }?.let { Result.success(it) } ?: Result.failure(NoSuchElementException("Curso não encontrado.")) },
        { Result.failure(it) }
    )

    override suspend fun iniciarCheckout(id: String, precoCentavos: Int?, moeda: String): Result<CheckoutCursoLocal> {
        delay(250)
        val curso = catalogo.firstOrNull { it.id == id }
            ?: return Result.failure(NoSuchElementException("Curso não encontrado."))
        if (curso.gratuito) return Result.failure(IllegalArgumentException("Este curso é gratuito e não precisa de compra."))
        compras[id]?.takeIf { it.status == StatusCompraCurso.PAGO }?.let {
            return Result.failure(IllegalStateException("Você já tem acesso a este curso."))
        }
        val compra = CompraCurso(
            id = "demo-${id}-${System.currentTimeMillis()}",
            cursoId = id,
            precoCentavos = precoCentavos ?: curso.precoCentavos ?: 0,
            moeda = moeda,
            status = StatusCompraCurso.AGUARDANDO_PAGAMENTO
        )
        compras[id] = compra
        return Result.success(CheckoutCursoLocal(compra, "Esta é uma demonstração local. Nenhum pagamento real foi realizado."))
    }

    override suspend fun consultarCompra(id: String): Result<CompraCurso> {
        delay(100)
        return compras.values.firstOrNull { it.id == id }?.let { Result.success(it) }
            ?: Result.failure(NoSuchElementException("Compra não encontrada nesta sessão."))
    }

    suspend fun atualizarStatusDemo(compraId: String, status: StatusCompraCurso): Result<CompraCurso> {
        val cursoId = compras.entries.firstOrNull { it.value.id == compraId }?.key
            ?: return Result.failure(NoSuchElementException("Compra não encontrada."))
        if (status == StatusCompraCurso.AGUARDANDO_PAGAMENTO) {
            return Result.failure(IllegalArgumentException("Escolha um estado final para a demonstração."))
        }
        return compras[cursoId]!!.copy(status = status).let {
            compras[cursoId] = it
            Result.success(it)
        }
    }
}

class FakeRecompensasRepository : RecompensasRepository {
    private var lista = listOf(
        Recompensa("1", "Home Office", 500, true, false),
        Recompensa("2", "Dia de folga", 1000, true, false),
        Recompensa("3", "Banco de horas", 800, false, false),
        Recompensa("4", "Vale cultura", 600, true, true, "14/10/2025"),
        Recompensa("5", "Dia de folga", 1000, true, true, "02/09/2025"),
        Recompensa("6", "Surpresa especial", 1500, false, false)
    )
    override suspend fun listar(): Result<List<Recompensa>> { delay(300); return Result.success(lista) }
    override suspend fun resgatar(id: String): Result<Unit> {
        lista = lista.map { if (it.id == id) it.copy(resgatada = true) else it }
        return Result.success(Unit)
    }
}
