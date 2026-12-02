package com.tarefex.app.data.repository

import com.tarefex.app.data.model.DecisaoOrdemServicoRequest
import com.tarefex.app.data.model.DepartamentoOpcao
import com.tarefex.app.data.model.NovaOrdemServico
import com.tarefex.app.data.model.OrdemServico
import com.tarefex.app.data.model.SkillOpcao

interface OrdemServicoRepository {
    suspend fun listarMinhas(): Result<List<OrdemServico>>
    suspend fun listarFilaGestor(): Result<List<OrdemServico>>
    suspend fun buscar(id: Int): Result<OrdemServico>
    suspend fun departamentos(): Result<List<DepartamentoOpcao>>
    suspend fun skills(): Result<List<SkillOpcao>>
    suspend fun criar(nova: NovaOrdemServico): Result<OrdemServico>
    suspend fun assumir(id: Int): Result<OrdemServico>
    suspend fun decidir(id: Int, decisao: DecisaoOrdemServicoRequest): Result<OrdemServico>
}
