package com.tarefex.app.data.remote

import com.tarefex.app.data.model.*
import retrofit2.http.*

/** Endpoints PROVISÓRIOS: ajustar quando a API estiver definida. */
interface TarefexApi {
    @POST("auth/login") suspend fun login(@Body body: LoginRequest): AuthResponse
    @POST("auth/register") suspend fun register(@Body body: RegisterRequest): AuthResponse
    @GET("dashboard") suspend fun dashboard(): DashboardData
    @GET("me") suspend fun perfil(): Usuario
    @GET("tarefas") suspend fun tarefas(): List<Tarefa>
    @POST("tarefas/{id}/concluir") suspend fun concluirTarefa(@Path("id") id: String)
    @GET("cursos") suspend fun cursos(): List<Curso>
    @GET("progresso") suspend fun progresso(): Progresso
    @GET("recompensas") suspend fun recompensas(): List<Recompensa>
    @POST("recompensas/{id}/resgatar") suspend fun resgatar(@Path("id") id: String)

    @POST("os") suspend fun criarOS(@Body body: NovaOS)

    // ---- Administrador (provisório) ----
    @GET("admin/dashboard") suspend fun admDashboard(): AdminDashboard
    @GET("admin/usuarios") suspend fun admUsuarios(): List<UsuarioAdm>
    @GET("admin/usuarios/{id}") suspend fun admUsuario(@Path("id") id: String): UsuarioAdm
    @POST("admin/usuarios") suspend fun admCriarUsuario(@Body body: NovoUsuario)
    @GET("admin/cursos") suspend fun admCursos(): List<CursoAdm>
    @POST("admin/cursos") suspend fun admCriarCurso(@Body body: NovoCurso)
    @GET("admin/tarefas") suspend fun admTarefas(): List<TarefaAdm>
    @GET("admin/notificacoes") suspend fun admNotificacoes(): List<NotificacaoAdm>
    @GET("admin/relatorios") suspend fun admRelatorio(@Query("dias") dias: Int): Relatorio
}
