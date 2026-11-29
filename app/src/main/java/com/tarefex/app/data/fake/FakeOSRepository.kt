package com.tarefex.app.data.fake

import com.tarefex.app.data.model.NovaOS
import com.tarefex.app.data.repository.OSRepository
import kotlinx.coroutines.delay

class FakeOSRepository : OSRepository {
    override suspend fun criar(os: NovaOS): Result<Unit> { delay(600); return Result.success(Unit) }
}
