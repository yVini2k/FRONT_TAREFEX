package com.tarefex.app.data

import com.tarefex.app.data.model.Recompensa
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Carrinho em memória, compartilhado entre as telas Recompensas e Carrinho (vive no AppContainer). */
class CarrinhoStore {
    private val _itens = MutableStateFlow<List<Recompensa>>(emptyList())
    val itens: StateFlow<List<Recompensa>> = _itens.asStateFlow()

    fun adicionar(r: Recompensa) = _itens.update { lista -> if (lista.any { it.id == r.id }) lista else lista + r }
    fun remover(id: String) = _itens.update { lista -> lista.filter { it.id != id } }
    fun limpar() { _itens.value = emptyList() }
}
