package com.tarefex.app.data.remote

import com.tarefex.app.data.model.*
import retrofit2.http.*

/** Endpoints publicados pela API do Tarefex. O caminho não usa /api nem versão. */
interface TarefexApi {
    @GET("usuarios/me") suspend fun meuUsuario(): ApiUsuarioResponse
    @GET("aprendizes/me") suspend fun meuPerfilAprendiz(): ApiAprendizResponse
    @GET("gestores/me") suspend fun meuPerfilGestor(): ApiGestorResponse

    @GET("usuarios") suspend fun usuarios(): List<ApiUsuarioResponse>
    @GET("usuarios/{id}") suspend fun usuario(@Path("id") id: Long): ApiUsuarioResponse
    @PUT("usuarios/{id}") suspend fun atualizarUsuario(@Path("id") id: Long, @Body body: AtualizarUsuarioApiRequest): ApiUsuarioResponse
    @GET("aprendizes") suspend fun aprendizes(): List<ApiAprendizResponse>
    @GET("gestores") suspend fun gestores(): List<ApiGestorResponse>
    @POST("usuarios/aprendizes") suspend fun criarAprendiz(@Body body: CriarAprendizApiRequest): ApiUsuarioResponse
    @POST("usuarios/gestores") suspend fun criarGestor(@Body body: CriarGestorApiRequest): ApiUsuarioResponse

    @GET("cursos") suspend fun cursos(@Query("ativo") ativo: Boolean? = null): List<ApiCursoResponse>
    @GET("cursos/{id}") suspend fun curso(@Path("id") id: Long): ApiCursoResponse
    @POST("cursos") suspend fun criarCurso(@Body body: CursoAdmForm): ApiCursoResponse
    @PUT("cursos/{id}") suspend fun atualizarCurso(@Path("id") id: Long, @Body body: CursoAdmForm): ApiCursoResponse
    @DELETE("cursos/{id}") suspend fun excluirCurso(@Path("id") id: Long)
    @GET("cursos/acessiveis") suspend fun cursosAcessiveis(): List<ApiCursoResponse>
    @GET("cursos/{id}/acesso") suspend fun acessoCurso(@Path("id") id: Long): ApiAcessoCursoResponse

    @POST("compras-cursos/cursos/{cursoId}/checkout")
    suspend fun iniciarCheckout(@Path("cursoId") cursoId: Long): ApiCheckoutResponse
    @GET("compras-cursos/meus/{compraId}")
    suspend fun compra(@Path("compraId") compraId: Long): ApiCompraCursoResponse
    @GET("compras-cursos/meus") suspend fun minhasCompras(): List<ApiCompraCursoResponse>

    @GET("recompensas") suspend fun recompensas(@Query("ativo") ativo: Boolean? = null): List<ApiRecompensaResponse>
    @GET("resgates/meus") suspend fun meusResgates(): List<ApiResgateResponse>
    @POST("resgates") suspend fun criarResgate(@Body body: CriarResgateApiRequest): ApiResgateResponse

    @GET("ordens-servico") suspend fun listarOrdensServico(): List<OrdemServico>
    @GET("ordens-servico/{id}") suspend fun ordemServico(@Path("id") id: Int): OrdemServico
    @POST("ordens-servico") suspend fun criarOrdemServico(@Body body: NovaOrdemServico): OrdemServico
    @PATCH("ordens-servico/{id}/assumir") suspend fun assumirOrdemServico(@Path("id") id: Int): OrdemServico
    @PATCH("ordens-servico/{id}/decisao") suspend fun decidirOrdemServico(
        @Path("id") id: Int,
        @Body body: DecisaoOrdemServicoRequest
    ): OrdemServico
    @GET("ordens-servico/{ordemServicoId}/evidencias")
    suspend fun evidencias(@Path("ordemServicoId") ordemServicoId: Int): List<EvidenciaOS>

    @GET("departamentos") suspend fun departamentos(@Query("ativo") ativo: Boolean? = null): List<DepartamentoOpcao>
    @GET("skills") suspend fun skills(): List<SkillOpcao>

    @POST("solicitacoes-recuperacao-senha")
    suspend fun criarSolicitacaoRecuperacaoSenha(@Body body: CriarSolicitacaoRecuperacaoSenhaRequest): retrofit2.Response<Unit>
    @GET("solicitacoes-recuperacao-senha")
    suspend fun solicitacoesRecuperacaoSenha(): List<ApiSolicitacaoRecuperacaoSenhaResponse>
    @PATCH("solicitacoes-recuperacao-senha/{id}/atendida")
    suspend fun marcarSolicitacaoRecuperacaoAtendida(
        @Path("id") id: Long,
        @Body body: RedefinirSenhaSolicitacaoRequest
    ): ApiSolicitacaoRecuperacaoSenhaResponse
}
