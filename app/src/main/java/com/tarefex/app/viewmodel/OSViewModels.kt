package com.tarefex.app.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tarefex.app.data.model.NovaOS
import com.tarefex.app.data.model.OpcoesOS
import com.tarefex.app.data.repository.OSRepository
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CriarOSViewModel(private val repo: OSRepository) : ViewModel() {
    var titulo by mutableStateOf("")
    var area by mutableStateOf(OpcoesOS.areas.first())
    var skill by mutableStateOf(OpcoesOS.skills.first())
    var data by mutableStateOf(SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR")).format(Date()))
    var descricao by mutableStateOf("")
    var arquivoUri by mutableStateOf<String?>(null)
    var arquivoNome by mutableStateOf<String?>(null)
    var carregando by mutableStateOf(false)
    var erro by mutableStateOf<String?>(null)
    var enviada by mutableStateOf(false)

    fun anexar(uri: String, nome: String) { arquivoUri = uri; arquivoNome = nome }
    fun removerAnexo() { arquivoUri = null; arquivoNome = null }

    fun enviar() {
        when {
            titulo.isBlank() -> erro = "Informe o título da OS"
            descricao.isBlank() -> erro = "Descreva a atividade"
            else -> viewModelScope.launch {
                carregando = true; erro = null
                repo.criar(NovaOS(titulo.trim(), area, skill, data, descricao.trim(), arquivoUri, arquivoNome))
                    .onSuccess { enviada = true }
                    .onFailure { erro = it.message ?: "Não foi possível enviar a OS" }
                carregando = false
            }
        }
    }
}
