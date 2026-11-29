package com.tarefex.app.data.remote

import com.tarefex.app.data.model.NovaOS
import com.tarefex.app.data.repository.OSRepository

class RemoteOSRepository(private val api: TarefexApi) : OSRepository {
    // TODO: se a API exigir upload do arquivo, trocar por multipart (ler o arquivoUri com ContentResolver).
    override suspend fun criar(os: NovaOS) = runCatching { api.criarOS(os) }
}
