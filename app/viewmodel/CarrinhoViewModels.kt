package com.tarefex.app.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tarefex.app.data.CarrinhoStore
import com.tarefex.app.data.model.Recompensa
import com.tarefex.app.data.model.RecompensasData
import com.tarefex.app.data.repository.RecompensasRepository
import com.tarefex.app.data.repository.UsuarioRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Lista de recompensas + saldo real de pontos do usuário. A tela chama carregar() ao abrir. */
class RecompensasViewModel(
    private val recompensas: RecompensasRepository,
    private val usuario: UsuarioRepository,
    val carrinho: CarrinhoStore
) : ViewModel() {
    private val _state = MutableStateFlow<UiState<RecompensasData>>(UiState.Loading)
    val state: StateFlow<UiState<RecompensasData>> = _state.asStateFlow()

    fun carregar() {
        viewModelScope.launch {
            _state.value = UiState.Loading
            _state.value = runCatching {
                RecompensasData(recompensas.listar().getOrThrow(), usuario.perfil().getOrThrow().pontos)
            }.fold(
                { UiState.Success(it) },
                { UiState.Error(it.message ?: "Erro ao carregar") }
            )
        }
    }
}

class CarrinhoViewModel(
    private val recompensas: RecompensasRepository,
    private val usuario: UsuarioRepository,
    private val carrinho: CarrinhoStore
) : ViewModel() {
    val itens: StateFlow<List<Recompensa>> = carrinho.itens
    var saldo by mutableStateOf<Int?>(null)
    var carregando by mutableStateOf(false)
    var erro by mutableStateOf<String?>(null)
    var concluido by mutableStateOf(false)

    init { carregarSaldo() }

    private fun carregarSaldo() {
        viewModelScope.launch {
            usuario.perfil()
                .onSuccess { saldo = it.pontos }
                .onFailure { erro = "Não foi possível carregar seu saldo" }
        }
    }

    fun remover(id: String) = carrinho.remover(id)

    fun finalizar() {
        val lista = carrinho.itens.value
        val disponivel = saldo
        when {
            lista.isEmpty() -> erro = "Seu carrinho está vazio"
            disponivel == null -> { erro = null; carregarSaldo() }
            lista.sumOf { it.custo } > disponivel -> erro = "Pontos insuficientes para este resgate"
            else -> viewModelScope.launch {
                carregando = true; erro = null
                // Resgata um a um; o que der certo sai do carrinho, o que falhar permanece.
                for (r in lista) {
                    val resultado = recompensas.resgatar(r.id)
                    if (resultado.isFailure) {
                        erro = "Não foi possível resgatar \"${r.titulo}\": " +
                            (resultado.exceptionOrNull()?.message ?: "erro desconhecido")
                        break
                    }
                    carrinho.remover(r.id)
                    saldo = (saldo ?: 0) - r.custo
                }
                if (erro == null) concluido = true
                carregando = false
            }
        }
    }
}
