package com.tarefex.app.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tarefex.app.data.model.NovoCurso
import com.tarefex.app.data.model.NovoUsuario
import com.tarefex.app.data.model.OpcoesCurso
import com.tarefex.app.data.model.Relatorio
import com.tarefex.app.data.repository.AdminRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RelatorioViewModel(private val repo: AdminRepository) : ViewModel() {
    var dias by mutableIntStateOf(7)
        private set
    private val _state = MutableStateFlow<UiState<Relatorio>>(UiState.Loading)
    val state: StateFlow<UiState<Relatorio>> = _state.asStateFlow()
    init { carregar() }
    fun carregar() {
        viewModelScope.launch {
            _state.value = UiState.Loading
            _state.value = repo.relatorio(dias).fold(
                { UiState.Success(it) },
                { UiState.Error(it.message ?: "Erro ao carregar") }
            )
        }
    }
    fun trocarPeriodo(novo: Int) { dias = novo; carregar() }
}

class CadastroViewModel(private val repo: AdminRepository) : ViewModel() {
    var nome by mutableStateOf("")
    var email by mutableStateOf("")
    var senha by mutableStateOf("")
    var confirmar by mutableStateOf("")
    var tipo by mutableStateOf("Estagiário")
    var carregando by mutableStateOf(false)
    var erro by mutableStateOf<String?>(null)

    fun enviar(aoConcluir: () -> Unit) {
        when {
            nome.isBlank() || email.isBlank() || senha.isBlank() -> erro = "Preencha todos os campos"
            !email.contains("@") -> erro = "E-mail inválido"
            senha.length < 6 -> erro = "A senha precisa ter ao menos 6 caracteres"
            senha != confirmar -> erro = "As senhas não coincidem"
            else -> viewModelScope.launch {
                carregando = true; erro = null
                repo.criarUsuario(NovoUsuario(nome.trim(), email.trim(), senha, tipo))
                    .onSuccess { aoConcluir() }
                    .onFailure { erro = it.message ?: "Não foi possível cadastrar" }
                carregando = false
            }
        }
    }
}

class CriarCursoViewModel(private val repo: AdminRepository) : ViewModel() {
    var titulo by mutableStateOf("")
    var categoria by mutableStateOf(OpcoesCurso.categorias.first())
    var cargaHoraria by mutableStateOf("")
    var descricao by mutableStateOf("")
    var pago by mutableStateOf(false)
    var preco by mutableStateOf("")
    var carregando by mutableStateOf(false)
    var erro by mutableStateOf<String?>(null)
    var criado by mutableStateOf(false)

    fun enviar() {
        val horas = cargaHoraria.toIntOrNull()
        val valor = preco.replace(',', '.').toDoubleOrNull()
        when {
            titulo.isBlank() -> erro = "Informe o título do curso"
            horas == null || horas <= 0 -> erro = "Informe a carga horária (em horas)"
            descricao.isBlank() -> erro = "Descreva o curso"
            pago && (valor == null || valor <= 0.0) -> erro = "Informe um preço maior que zero"
            else -> viewModelScope.launch {
                carregando = true; erro = null
                repo.criarCurso(NovoCurso(titulo.trim(), categoria, descricao.trim(), horas ?: 0, pago, if (pago) valor else null))
                    .onSuccess { criado = true }
                    .onFailure { erro = it.message ?: "Não foi possível criar o curso" }
                carregando = false
            }
        }
    }
}
