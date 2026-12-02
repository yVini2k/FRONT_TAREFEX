package com.tarefex.app.ui.screens

import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tarefex.app.ui.components.TarefexCard
import com.tarefex.app.ui.theme.Navy
import com.tarefex.app.ui.theme.Roxo
import com.tarefex.app.viewmodel.RecuperacaoSenhaViewModel
import com.tarefex.app.viewmodel.SolicitacoesRecuperacaoViewModel
import com.tarefex.app.viewmodel.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecuperacaoSenhaScreen(
    vm: RecuperacaoSenhaViewModel,
    aoVoltar: () -> Unit,
    abrirEmail: (String) -> Boolean
) {
    var menuAberto by remember { mutableStateOf(false) }
    var erroEmail by remember { mutableStateOf<String?>(null) }
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        TextButton(onClick = aoVoltar) { Text("Voltar ao login", color = Roxo) }
        Text("Recuperar acesso", fontSize = 25.sp, fontWeight = FontWeight.Bold, color = Navy)
        Text("Informe seus dados para que a equipe possa orientar a recuperação da conta.", fontSize = 14.sp)

        if (vm.sucesso) {
            TarefexCard {
                Text("Solicitação registrada", fontWeight = FontWeight.Bold, color = Navy)
                Spacer(Modifier.height(8.dp))
                Text("Seu pedido foi encaminhado à equipe gestora. Ela verificará seus dados e entrará em contato para ajudar a recuperar o acesso.")
            }
        } else {
            TarefexCard {
                OutlinedTextField(vm.nome, { vm.nome = it }, Modifier.fillMaxWidth(), label = { Text("Nome completo") }, singleLine = true)
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(vm.email, { vm.email = it }, Modifier.fillMaxWidth(), label = { Text("E-mail da conta") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email))
                Spacer(Modifier.height(10.dp))
                ExposedDropdownMenuBox(expanded = menuAberto, onExpandedChange = { menuAberto = it }) {
                    OutlinedTextField(
                        value = when (vm.perfil) {
                            "GESTOR" -> "Gestor"
                            "ESTAGIARIO" -> "Estagiário"
                            else -> "Aprendiz"
                        },
                        onValueChange = {}, readOnly = true, label = { Text("Perfil da conta") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuAberto) },
                        modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(expanded = menuAberto, onDismissRequest = { menuAberto = false }) {
                        DropdownMenuItem(text = { Text("Aprendiz") }, onClick = { vm.perfil = "APRENDIZ"; menuAberto = false })
                        DropdownMenuItem(text = { Text("Estagiário") }, onClick = { vm.perfil = "ESTAGIARIO"; menuAberto = false })
                        DropdownMenuItem(text = { Text("Gestor") }, onClick = { vm.perfil = "GESTOR"; menuAberto = false })
                    }
                }
            }
            Text("Não informe sua senha. A equipe nunca precisa dela para verificar o pedido.", fontSize = 12.sp)
            vm.erro?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
            erroEmail?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
            Button(
                onClick = {
                    if (vm.perfil != "GESTOR") vm.enviar()
                    else if (!vm.validarCampos()) Unit
                    else {
                        val assunto = "Solicitação de recuperação de acesso - Tarefex"
                        val corpo = "Olá, equipe Tarefex.\n\nSou ${vm.nome.trim()}, gestor(a), e minha conta está vinculada ao e-mail ${vm.email.trim()}. Perdi o acesso e gostaria de receber orientação para recuperar minha conta.\n\nNão estou enviando minha senha. Por favor, confirmem minha identidade e indiquem os próximos passos.\n\nObrigado(a)."
                        val uri = "mailto:equipe.tarefex@tarefex.com?subject=${Uri.encode(assunto)}&body=${Uri.encode(corpo)}"
                        if (abrirEmail(uri)) erroEmail = "O aplicativo de e-mail foi aberto com a mensagem pronta. Revise e toque em Enviar para concluir."
                        else erroEmail = "Não foi possível abrir um aplicativo de e-mail. Instale ou configure um para enviar o pedido ao suporte."
                    }
                }, enabled = !vm.enviando, modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = Navy)
            ) {
                if (vm.enviando) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                else Text(if (vm.perfil == "GESTOR") "Abrir e-mail para o suporte" else "Enviar solicitação")
            }
        }
    }
}

@Composable
fun RedefinirSenhaSolicitacaoScreen(
    vm: SolicitacoesRecuperacaoViewModel,
    solicitacaoId: Long,
    aoVoltar: () -> Unit,
    aoConcluir: () -> Unit
) {
    val state by vm.state.collectAsState()
    var novaSenha by remember { mutableStateOf("") }
    var confirmarSenha by remember { mutableStateOf("") }
    var erro by remember { mutableStateOf<String?>(null) }
    val solicitacao = (state as? UiState.Success)?.data?.firstOrNull { it.id == solicitacaoId }
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        TextButton(onClick = aoVoltar) { Text("Voltar aos pedidos", color = Roxo) }
        Text("Redefinir senha", fontSize = 25.sp, fontWeight = FontWeight.Bold, color = Navy)
        when {
            state is UiState.Loading -> CircularProgressIndicator()
            state is UiState.Error -> Text((state as UiState.Error).mensagem, color = MaterialTheme.colorScheme.error)
            solicitacao == null -> Text("Este pedido não está mais pendente. Atualize a lista de solicitações.")
            else -> {
                TarefexCard {
                    Text("Conta a ser atualizada", fontWeight = FontWeight.Bold, color = Navy)
                    Text(solicitacao.nome)
                    Text(solicitacao.email, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(8.dp))
                    Text("Defina uma senha temporária com pelo menos 8 caracteres e informe-a ao aprendiz por um canal seguro.", fontSize = 12.sp)
                }
                OutlinedTextField(
                    novaSenha, { novaSenha = it; erro = null }, Modifier.fillMaxWidth(),
                    label = { Text("Nova senha temporária") }, singleLine = true,
                    visualTransformation = PasswordVisualTransformation()
                )
                OutlinedTextField(
                    confirmarSenha, { confirmarSenha = it; erro = null }, Modifier.fillMaxWidth(),
                    label = { Text("Confirmar nova senha") }, singleLine = true,
                    visualTransformation = PasswordVisualTransformation()
                )
                Text("A API salva a senha com BCrypt e marca este pedido como atendido somente quando a alteração for concluída.", fontSize = 12.sp)
                erro?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
                vm.erroAcao?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
                Button(
                    enabled = vm.processandoId == null,
                    onClick = {
                        when {
                            novaSenha.length < 8 -> erro = "A senha precisa ter pelo menos 8 caracteres."
                            novaSenha != confirmarSenha -> erro = "As senhas não coincidem."
                            else -> vm.redefinirSenhaEAtender(solicitacaoId, novaSenha, aoConcluir)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Navy)
                ) {
                    if (vm.processandoId == solicitacaoId) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                    else Text("Redefinir senha e concluir pedido")
                }
            }
        }
    }
}
