package com.tarefex.app.data.repository

import com.tarefex.app.data.model.NovaOS

interface OSRepository {
    suspend fun criar(os: NovaOS): Result<Unit>
}
