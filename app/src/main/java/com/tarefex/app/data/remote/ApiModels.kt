package com.tarefex.app.data.remote

import com.tarefex.app.data.model.*

data class ApiUsuarioResponse(
    val id: Int,
    val nome: String,
    val email: String,
    val tipo: String,
    val ativo: Boolean = true
)

data class ApiAprendizResponse(
    val id: Int,
    val xpTotal: Int = 0,
    val saldoPontos: Int = 0,
    val dataIngresso: String? = null,
    val cargoAtual: String? = null,
    val status: String? = null
)

data class ApiGestorResponse(
    val id: Int,
    val cargo: String? = null,
    val departamento: String? = null,
    val dataIngresso: String? = null,
    val nivelAcesso: String? = null
)

data class CriarAprendizApiRequest(
    val nome: String,
    val email: String,
    val senha: String,
    val cargoAtual: String? = null
)

data class CriarGestorApiRequest(
    val nome: String,
    val email: String,
    val senha: String,
    val cargo: String,
    val departamento: String,
    val nivelAcesso: String
)

data class AtualizarUsuarioApiRequest(val nome: String, val email: String)

data class ApiCursoResponse(
    val id: Long,
    val titulo: String,
    val descricao: String? = null,
    val url: String? = null,
    val thumbnail: String? = null,
    val tipo: String = "VIDEO",
    val xpRecompensa: Int = 0,
    val ativo: Boolean = true,
    val dataCriacao: String? = null,
    val categoria: String? = null,
    val gratuito: Boolean = true,
    val precoCentavos: Long? = null,
    val moeda: String? = "BRL",
    val status: String? = "PUBLICADO",
    val dataAtualizacao: String? = null
)

data class ApiAcessoCursoResponse(val cursoId: Long, val possuiAcesso: Boolean, val motivo: String? = null)
data class ApiCheckoutResponse(val compraId: Long, val status: String, val checkoutUrl: String)
data class ApiCompraCursoResponse(
    val id: Long,
    val cursoId: Long,
    val precoCentavos: Long,
    val moeda: String = "BRL",
    val status: String,
    val dataCriacao: String? = null
)

data class ApiRecompensaResponse(
    val id: Long,
    val nome: String,
    val descricao: String? = null,
    val valorPontos: Long,
    val quantidadeEstoque: Int = 0,
    val ativo: Boolean = true
)

data class ApiResgateResponse(
    val id: Int,
    val recompensaId: Long,
    val status: String,
    val dataResgate: String? = null
)

data class CriarResgateApiRequest(val recompensaId: Long, val quantidade: Int = 1)

data class CriarSolicitacaoRecuperacaoSenhaRequest(
    val nome: String,
    val email: String,
    val perfil: String
)

data class ApiSolicitacaoRecuperacaoSenhaResponse(
    val id: Long,
    val nome: String,
    val email: String,
    val perfil: String,
    val status: String,
    val dataSolicitacao: String
)
data class RedefinirSenhaSolicitacaoRequest(val novaSenha: String)

fun ApiCursoResponse.paraCurso(possuiAcesso: Boolean = gratuito) = Curso(
    id = id.toString(),
    titulo = titulo,
    categoria = categoria.orEmpty(),
    progresso = 0,
    recomendado = false,
    descricao = descricao.orEmpty(),
    url = url,
    thumbnail = thumbnail,
    tipo = tipo,
    xpRecompensa = xpRecompensa,
    ativo = ativo,
    dataCriacao = dataCriacao,
    gratuito = gratuito,
    precoCentavos = precoCentavos?.toInt(),
    moeda = moeda ?: "BRL",
    status = status ?: "PUBLICADO",
    dataAtualizacao = dataAtualizacao,
    possuiAcesso = possuiAcesso
)

fun ApiCursoResponse.paraCursoAdm() = CursoAdm(
    id = id.toString(),
    titulo = titulo,
    detalhe = categoria.orEmpty(),
    progresso = 0,
    descricao = descricao.orEmpty(),
    gratuito = gratuito,
    precoCentavos = precoCentavos?.toInt(),
    moeda = moeda ?: "BRL",
    url = url,
    ativo = ativo,
    thumbnail = thumbnail,
    tipo = tipo,
    xpRecompensa = xpRecompensa,
    categoria = categoria.orEmpty(),
    status = status ?: "PUBLICADO"
)

fun ApiCompraCursoResponse.paraCompra() = CompraCurso(
    id = id.toString(),
    cursoId = cursoId.toString(),
    precoCentavos = precoCentavos.toInt(),
    moeda = moeda,
    status = when (status.uppercase()) {
        "PAGO", "APROVADO", "CONFIRMADO", "SUCESSO" -> StatusCompraCurso.PAGO
        "FALHOU", "CANCELADO", "CANCELADA" -> StatusCompraCurso.FALHOU
        "EXPIRADO", "EXPIRADA" -> StatusCompraCurso.EXPIRADO
        "REEMBOLSADO", "ESTORNADO" -> StatusCompraCurso.REEMBOLSADO
        else -> StatusCompraCurso.AGUARDANDO_PAGAMENTO
    }
)

fun ApiRecompensaResponse.paraRecompensa(resgatada: Boolean) = Recompensa(
    id = id.toString(),
    titulo = nome,
    custo = valorPontos.toInt(),
    disponivel = ativo && quantidadeEstoque > 0,
    resgatada = resgatada
)

fun ApiUsuarioResponse.paraUsuario(perfilAprendiz: ApiAprendizResponse? = null) = Usuario(
    id = id.toString(),
    nome = nome,
    cargo = perfilAprendiz?.cargoAtual ?: tipo,
    nivel = 1,
    nivelNome = "Iniciante",
    xp = perfilAprendiz?.xpTotal ?: 0,
    pontos = perfilAprendiz?.saldoPontos ?: 0,
    papel = if (tipo.equals("GESTOR", true) || tipo.equals("ADMIN", true)) "admin" else "aprendiz"
)

fun ApiUsuarioResponse.paraUsuarioAdm(
    aprendiz: ApiAprendizResponse? = null,
    gestor: ApiGestorResponse? = null
) = UsuarioAdm(
    id = id.toString(),
    nome = nome,
    email = email,
    tipo = if (gestor != null || tipo.equals("GESTOR", true)) "Gestor" else aprendiz?.cargoAtual ?: tipo,
    area = gestor?.departamento ?: "",
    status = if (ativo) "Ativo" else "Inativo",
    nivel = 1,
    xp = aprendiz?.xpTotal ?: 0,
    pontos = aprendiz?.saldoPontos ?: 0,
    progressoGeral = 0,
    cursosConcluidos = "0",
    tarefasConcluidas = "0",
    pontualidade = 0,
    sequenciaDias = 0,
    ultimasAtividades = emptyList()
)
