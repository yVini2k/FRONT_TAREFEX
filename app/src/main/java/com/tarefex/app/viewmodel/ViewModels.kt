package com.tarefex.app.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.tarefex.app.data.model.Tarefa
import com.tarefex.app.data.model.Curso
import com.tarefex.app.data.model.CompraCurso
import com.tarefex.app.data.model.StatusCompraCurso
import com.tarefex.app.data.model.CheckoutCursoLocal
import com.tarefex.app.data.repository.AuthRepository
import com.tarefex.app.data.repository.CursosRepository
import com.tarefex.app.data.repository.TarefasRepository
import com.tarefex.app.data.repository.RecuperacaoSenhaRepository
import com.tarefex.app.data.remote.ApiSolicitacaoRecuperacaoSenhaResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val mensagem: String) : UiState<Nothing>
}

inline fun <reified VM : ViewModel> vmFactory(crossinline criar: () -> VM) =
    object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = criar() as T
    }

/** ViewModel genérico para telas que só carregam dados (dashboard, cursos, progresso...). */
class LoadViewModel<T>(private val carregador: suspend () -> Result<T>) : ViewModel() {
    private val _state = MutableStateFlow<UiState<T>>(UiState.Loading)
    val state: StateFlow<UiState<T>> = _state.asStateFlow()
    init { carregar() }
    fun carregar() {
        viewModelScope.launch {
            _state.value = UiState.Loading
            _state.value = carregador().fold(
                { UiState.Success(it) },
                { UiState.Error(it.message ?: "Erro ao carregar") }
            )
        }
    }
}

class LoginViewModel(private val auth: AuthRepository) : ViewModel() {
    var email by mutableStateOf("")
    var senha by mutableStateOf("")
    var carregando by mutableStateOf(false)
    var erro by mutableStateOf<String?>(null)

    fun entrar(aoLogar: (Boolean) -> Unit) {
        if (email.isBlank() || senha.isBlank()) { erro = "Preencha e-mail e senha"; return }
        viewModelScope.launch {
            carregando = true; erro = null
            auth.login(email.trim(), senha)
                .onSuccess { aoLogar(it.papel == "admin") }
                .onFailure { erro = it.message ?: "Não foi possível entrar" }
            carregando = false
        }
    }
}

class RecuperacaoSenhaViewModel(private val repo: RecuperacaoSenhaRepository) : ViewModel() {
    var nome by mutableStateOf("")
    var email by mutableStateOf("")
    var perfil by mutableStateOf("APRENDIZ")
    var enviando by mutableStateOf(false)
    var erro by mutableStateOf<String?>(null)
        private set
    var sucesso by mutableStateOf(false)
        private set

    fun validarCampos(): Boolean {
        erro = null
        if (nome.isBlank() || email.isBlank()) {
            erro = "Preencha seu nome e e-mail."
            return false
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
            erro = "Digite um endereço de e-mail válido."
            return false
        }
        return true
    }

    fun enviar() {
        if (!validarCampos()) return
        viewModelScope.launch {
            enviando = true
            repo.solicitar(nome, email, perfil).onSuccess { sucesso = true }
                .onFailure { erro = it.message ?: "Não foi possível enviar a solicitação." }
            enviando = false
        }
    }
}

class SolicitacoesRecuperacaoViewModel(private val repo: RecuperacaoSenhaRepository) : ViewModel() {
    private val _state = MutableStateFlow<UiState<List<ApiSolicitacaoRecuperacaoSenhaResponse>>>(UiState.Loading)
    val state: StateFlow<UiState<List<ApiSolicitacaoRecuperacaoSenhaResponse>>> = _state.asStateFlow()
    var processandoId by mutableStateOf<Long?>(null)
        private set
    var erroAcao by mutableStateOf<String?>(null)
        private set
    init { carregar() }
    fun carregar() { viewModelScope.launch {
        repo.listarPendentes().fold({ _state.value = UiState.Success(it) }, {
            if (_state.value !is UiState.Success) _state.value = UiState.Error(it.message ?: "Não foi possível carregar os pedidos.")
        })
    } }
    fun redefinirSenhaEAtender(id: Long, novaSenha: String, aoConcluir: () -> Unit) { viewModelScope.launch {
        processandoId = id
        erroAcao = null
        repo.marcarAtendida(id, novaSenha).fold({
            carregar()
            aoConcluir()
        }, { erroAcao = it.message ?: "Não foi possível redefinir a senha." })
        processandoId = null
    } }
}

class TarefasViewModel(private val repo: TarefasRepository) : ViewModel() {
    private val _state = MutableStateFlow<UiState<List<Tarefa>>>(UiState.Loading)
    val state: StateFlow<UiState<List<Tarefa>>> = _state.asStateFlow()
    var erroAcao by mutableStateOf<String?>(null)
        private set
    var processandoId by mutableStateOf<String?>(null)
        private set
    fun limparErroAcao() { erroAcao = null }
    init { carregar() }
    fun carregar() {
        viewModelScope.launch {
            _state.value = repo.listar().fold(
                { UiState.Success(it) },
                { UiState.Error(it.message ?: "Erro ao carregar") }
            )
        }
    }
    fun concluir(id: String) {
        viewModelScope.launch {
            erroAcao = null
            processandoId = id
            repo.concluir(id).fold(
                { carregar() },
                { erroAcao = it.message ?: "Não foi possível concluir a tarefa. Tente novamente." }
            )
            processandoId = null
        }
    }
}

class CursosViewModel(private val repo: CursosRepository) : ViewModel() {
    private val _state = MutableStateFlow<UiState<List<Curso>>>(UiState.Loading)
    val state: StateFlow<UiState<List<Curso>>> = _state.asStateFlow()
    var erro by mutableStateOf<String?>(null)
        private set

    init { carregar() }

    fun carregar() {
        viewModelScope.launch {
            _state.value = UiState.Loading
            _state.value = repo.listar().fold({ UiState.Success(it) }, { UiState.Error(it.message ?: "Não foi possível carregar os cursos.") })
        }
    }

    var verificandoCompra by mutableStateOf(false)
        private set
    var iniciandoCheckout by mutableStateOf(false)
        private set

    fun comprar(cursoId: String, precoCentavos: Int?, moeda: String, aoIniciar: (CheckoutCursoLocal) -> Unit) {
        viewModelScope.launch {
            iniciandoCheckout = true
            erro = null
            repo.iniciarCheckout(cursoId, precoCentavos, moeda).onSuccess(aoIniciar).onFailure {
                erro = it.message ?: "Não foi possível iniciar a compra."
            }
            iniciandoCheckout = false
        }
    }

    fun verificarCompra(compraId: String, aoAtualizar: (CompraCurso) -> Unit) {
        viewModelScope.launch {
            verificandoCompra = true
            erro = null
            repo.consultarCompra(compraId).onSuccess {
                aoAtualizar(it)
                if (it.status == StatusCompraCurso.PAGO) carregar()
            }.onFailure { erro = it.message ?: "Não foi possível consultar o pagamento." }
            verificandoCompra = false
        }
    }

    fun simularResultado(compraId: String, status: StatusCompraCurso, aoAtualizar: (CompraCurso) -> Unit) {
        viewModelScope.launch {
            erro = null
            val local = repo as? com.tarefex.app.data.fake.FakeCursosRepository
            if (local == null) {
                erro = "A simulação de pagamento não está disponível nesta configuração."
                return@launch
            }
            local.atualizarStatusDemo(compraId, status).onSuccess {
                aoAtualizar(it)
                carregar()
            }.onFailure { erro = it.message ?: "Não foi possível atualizar a compra." }
        }
    }
}
