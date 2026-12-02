package com.tarefex.app.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tarefex.app.data.model.DecisaoOrdemServicoRequest
import com.tarefex.app.data.model.DepartamentoOpcao
import com.tarefex.app.data.model.NovaOrdemServico
import com.tarefex.app.data.model.OrdemServico
import com.tarefex.app.data.model.SkillOpcao
import com.tarefex.app.data.repository.OrdemServicoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job
import java.text.SimpleDateFormat
import java.util.Locale

class ListaOrdensServicoViewModel(
    private val repo: OrdemServicoRepository,
    private val gestor: Boolean
) : ViewModel() {
    private val _state = MutableStateFlow<UiState<List<OrdemServico>>>(UiState.Loading)
    val state: StateFlow<UiState<List<OrdemServico>>> = _state.asStateFlow()
    var atualizando by mutableStateOf(false)
        private set
    var erroAtualizacao by mutableStateOf<String?>(null)
        private set
    private var carregamento: Job? = null

    init { carregar() }

    fun carregar() {
        if (carregamento?.isActive == true) return
        carregamento = viewModelScope.launch {
            val estadoAnterior = _state.value
            val temDados = estadoAnterior is UiState.Success
            if (!temDados) _state.value = UiState.Loading
            atualizando = true
            val resultado = if (gestor) repo.listarFilaGestor() else repo.listarMinhas()
            resultado.onSuccess {
                erroAtualizacao = null
                _state.value = UiState.Success(it)
            }.onFailure {
                val mensagem = it.message ?: "Não foi possível atualizar as OS."
                if (temDados) erroAtualizacao = mensagem else _state.value = UiState.Error(mensagem)
            }
            atualizando = false
        }
    }

}

class NovaOrdemServicoViewModel(private val repo: OrdemServicoRepository) : ViewModel() {
    var titulo by mutableStateOf("")
    var departamentoId by mutableStateOf<Int?>(null)
    var skillId by mutableStateOf<Int?>(null)
    var dataAtividade by mutableStateOf("")
    var horaInicio by mutableStateOf("")
    var horaFim by mutableStateOf("")
    var descricao by mutableStateOf("")
    var carregando by mutableStateOf(false)
    var erro by mutableStateOf<String?>(null)
    var erroOpcoes by mutableStateOf<String?>(null)
        private set
    var carregandoOpcoes by mutableStateOf(true)
        private set
    var departamentos by mutableStateOf<List<DepartamentoOpcao>>(emptyList())
        private set
    var skills by mutableStateOf<List<SkillOpcao>>(emptyList())
        private set

    init { carregarOpcoes() }

    fun carregarOpcoes() {
        viewModelScope.launch {
            carregandoOpcoes = true
            val resultadoDepartamentos = repo.departamentos()
            val resultadoSkills = repo.skills()
            resultadoDepartamentos.onSuccess { departamentos = it }
            resultadoSkills.onSuccess { skills = it }
            erroOpcoes = resultadoDepartamentos.exceptionOrNull()?.message
                ?: resultadoSkills.exceptionOrNull()?.message
                ?: if (departamentos.isEmpty() || skills.isEmpty()) "Não há departamentos ou skills cadastrados." else null
            carregandoOpcoes = false
        }
    }

    fun enviar(aoConcluir: (OrdemServico) -> Unit) {
        val tituloLimpo = titulo.trim()
        val descricaoLimpa = descricao.trim()
        val inicio = minutos(horaInicio)
        val fim = minutos(horaFim)
        when {
            tituloLimpo.isBlank() -> erro = "Informe o título da atividade."
            departamentoId == null -> erro = "Selecione um departamento."
            skillId == null -> erro = "Selecione uma skill."
            !dataValida(dataAtividade) -> erro = "Informe uma data válida no formato AAAA-MM-DD."
            inicio == null -> erro = "Informe o horário inicial no formato HH:MM."
            fim == null -> erro = "Informe o horário final no formato HH:MM."
            fim <= inicio -> erro = "O horário final deve ser posterior ao inicial."
            descricaoLimpa.isBlank() -> erro = "Descreva a atividade realizada."
            else -> viewModelScope.launch {
                carregando = true
                erro = null
                val novo = NovaOrdemServico(
                    departamentoId = departamentoId!!,
                    skillId = skillId!!,
                    titulo = tituloLimpo,
                    dataAtividade = dataAtividade,
                    horaInicio = horaInicio,
                    horaFim = horaFim,
                    descricao = descricaoLimpa
                )
                repo.criar(novo)
                    .onSuccess(aoConcluir)
                    .onFailure { erro = it.message ?: "Não foi possível cadastrar a OS." }
                carregando = false
            }
        }
    }

    private fun minutos(valor: String): Int? {
        if (!HORARIO.matches(valor)) return null
        val partes = valor.split(":")
        val hora = partes[0].toIntOrNull() ?: return null
        val minuto = partes[1].toIntOrNull() ?: return null
        if (hora !in 0..23 || minuto !in 0..59) return null
        return hora * 60 + minuto
    }

    private fun dataValida(valor: String): Boolean {
        if (!DATA.matches(valor)) return false
        val formato = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).apply { isLenient = false }
        return runCatching { formato.parse(valor) != null }.getOrDefault(false)
    }

    private companion object {
        val HORARIO = Regex("^([01]\\d|2[0-3]):[0-5]\\d$")
        val DATA = Regex("^\\d{4}-\\d{2}-\\d{2}$")
    }
}

class OrdemServicoDetalheViewModel(
    private val repo: OrdemServicoRepository,
    private val ordemId: Int,
    private val gestor: Boolean,
    private val usuarioId: String?
) : ViewModel() {
    private val _state = MutableStateFlow<UiState<OrdemServico>>(UiState.Loading)
    val state: StateFlow<UiState<OrdemServico>> = _state.asStateFlow()
    var processando by mutableStateOf(false)
        private set
    var erro by mutableStateOf<String?>(null)
        private set

    init { carregar() }

    val podeDecidir: Boolean
        get() {
            val ordem = (_state.value as? UiState.Success)?.data ?: return false
            return gestor && ordem.status == "EM_ANALISE" && ordem.gestorId?.toString() == usuarioId
        }

    fun carregar() {
        viewModelScope.launch {
            _state.value = UiState.Loading
            _state.value = repo.buscar(ordemId).fold(
                { UiState.Success(it) },
                { UiState.Error(it.message ?: "Não foi possível carregar esta OS") }
            )
        }
    }

    fun assumir(aoConcluir: () -> Unit = {}) {
        executarAcao(acao = { repo.assumir(ordemId) }, aoConcluir = aoConcluir)
    }

    fun decidir(decisao: DecisaoOrdemServicoRequest, aoConcluir: () -> Unit) {
        executarAcao({ repo.decidir(ordemId, decisao) }, aoConcluir)
    }

    private fun executarAcao(
        acao: suspend () -> Result<OrdemServico>,
        aoConcluir: () -> Unit = {}
    ) {
        viewModelScope.launch {
            processando = true
            erro = null
            acao().onSuccess {
                _state.value = UiState.Success(it)
                aoConcluir()
            }.onFailure { erro = it.message ?: "A ação não pôde ser concluída." }
            processando = false
        }
    }
}
