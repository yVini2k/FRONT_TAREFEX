package com.tarefex.app.data.fake

import com.tarefex.app.data.model.*
import com.tarefex.app.data.repository.*
import kotlinx.coroutines.delay

private var pontosFalsos = 1250
private val usuarioFalso: Usuario
    get() = Usuario("1", "Aprendiz", "Estágio em Desenvolvimento de sistemas", 12, "Intermediário", 1250, pontosFalsos)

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
    override suspend fun listar(): Result<List<Curso>> {
        delay(300)
        return Result.success(listOf(
            Curso("1", "Excel de Básico ao Avançado", "Ferramentas", 40, true),
            Curso("2", "Comunicação e Oratória", "Soft skills", 10, true),
            Curso("3", "Gestão de Tempo", "Produtividade", 0, true),
            Curso("4", "Power BI para Iniciantes", "Dados", 0, false),
            Curso("5", "Liderança para Iniciantes", "Soft skills", 0, false)
        ))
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
        delay(300)
        val r = lista.firstOrNull { it.id == id } ?: return Result.failure(Exception("Recompensa não encontrada"))
        if (r.resgatada) return Result.failure(Exception("Recompensa já resgatada"))
        if (pontosFalsos < r.custo) return Result.failure(Exception("Pontos insuficientes"))
        pontosFalsos -= r.custo
        lista = lista.map { if (it.id == id) it.copy(resgatada = true) else it }
        return Result.success(Unit)
    }
}
