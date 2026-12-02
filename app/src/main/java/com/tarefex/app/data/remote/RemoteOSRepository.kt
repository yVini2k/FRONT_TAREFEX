package com.tarefex.app.data.remote

import com.tarefex.app.data.model.NovaOS
import com.tarefex.app.data.repository.OSRepository

class RemoteOSRepository(private val api: TarefexApi) : OSRepository {
    // A tela legada não coleta horários nem IDs de departamento/skill. O fluxo novo
    // usa OrdemServicoRepository, que envia o contrato completo sem IDs de usuário.
    override suspend fun criar(os: NovaOS): Result<Unit> = Result.failure(
        UnsupportedOperationException("Use o formulário atualizado de Ordem de Serviço.")
    )
}
