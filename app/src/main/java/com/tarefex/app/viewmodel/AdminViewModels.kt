package com.tarefex.app.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tarefex.app.data.model.NovoUsuario
import com.tarefex.app.data.model.CursoAdm
import com.tarefex.app.data.model.CursoAdmForm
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
    var cargo by mutableStateOf("")
    var departamento by mutableStateOf("")
    var nivelAcesso by mutableStateOf("GESTOR")
    var carregando by mutableStateOf(false)
    var erro by mutableStateOf<String?>(null)

    fun enviar(aoConcluir: () -> Unit) {
        when {
            nome.isBlank() || email.isBlank() || senha.isBlank() -> erro = "Preencha todos os campos"
            !email.contains("@") -> erro = "E-mail inválido"
            senha.length < 8 -> erro = "A senha precisa ter ao menos 8 caracteres"
            senha != confirmar -> erro = "As senhas não coincidem"
            tipo == "Gestor" && cargo.isBlank() -> erro = "Informe o cargo do gestor."
            tipo == "Gestor" && departamento.isBlank() -> erro = "Informe o departamento do gestor."
            else -> viewModelScope.launch {
                carregando = true; erro = null
                repo.criarUsuario(NovoUsuario(nome.trim(), email.trim(), senha, tipo, cargo.trim(), departamento.trim(), nivelAcesso))
                    .onSuccess { aoConcluir() }
                    .onFailure { erro = it.message ?: "Não foi possível cadastrar" }
                carregando = false
            }
        }
    }
}

class CursosAdminViewModel(private val repo: AdminRepository) : ViewModel() {
    private val _state = MutableStateFlow<UiState<List<CursoAdm>>>(UiState.Loading)
    val state: StateFlow<UiState<List<CursoAdm>>> = _state.asStateFlow()
    var erro by mutableStateOf<String?>(null)
        private set
    var carregando by mutableStateOf(false)
        private set

    init { carregar() }
    fun carregar() {
        viewModelScope.launch {
            _state.value = UiState.Loading
            _state.value = repo.cursos().fold({ UiState.Success(it) }, { UiState.Error(it.message ?: "Não foi possível carregar os cursos.") })
        }
    }
    fun salvar(id: String?, form: CursoAdmForm, aoConcluir: () -> Unit) {
        when {
            form.titulo.isBlank() -> erro = "Informe o título do curso."
            form.descricao.isBlank() -> erro = "Informe a descrição do curso."
            form.categoria.isBlank() -> erro = "Informe a categoria do curso."
            !form.gratuito && (form.precoCentavos == null || form.precoCentavos <= 0) -> erro = "Informe um preço maior que zero."
            else -> viewModelScope.launch {
                carregando = true; erro = null
                val resultado = if (id == null) repo.criarCurso(form) else repo.atualizarCurso(id, form)
                resultado.onSuccess { carregar(); aoConcluir() }.onFailure { erro = it.message ?: "Não foi possível salvar o curso." }
                carregando = false
            }
        }
    }
    fun excluir(id: String, aoConcluir: () -> Unit) {
        viewModelScope.launch {
            carregando = true; erro = null
            repo.excluirCurso(id).onSuccess { carregar(); aoConcluir() }.onFailure { erro = it.message ?: "Não foi possível excluir o curso." }
            carregando = false
        }
    }
}
