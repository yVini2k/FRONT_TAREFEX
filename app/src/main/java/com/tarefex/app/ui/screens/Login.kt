package com.tarefex.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tarefex.app.ui.theme.*
import com.tarefex.app.viewmodel.LoginViewModel

@Composable
fun LoginScreen(vm: LoginViewModel, aoLogar: (Boolean) -> Unit, aoEsquecerSenha: () -> Unit = {}) {
    Box(Modifier.fillMaxSize().background(Lavanda)) {
        Column(
            Modifier.fillMaxWidth().background(Navy).statusBarsPadding().padding(top = 24.dp, bottom = 90.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("TAREFEX", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Spacer(Modifier.height(24.dp))
            Text("Bem-vindo", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Text("Entre para continuar sua evolução.", color = Color.White.copy(alpha = .7f), fontSize = 12.sp)
        }
        Card(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(top = 170.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Entrar na sua conta", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Navy)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    vm.email, { vm.email = it }, Modifier.fillMaxWidth(),
                    label = { Text("E-mail corporativo") }, placeholder = { Text("seuemail@empresa.com") },
                    singleLine = true, shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                )
                OutlinedTextField(
                    vm.senha, { vm.senha = it }, Modifier.fillMaxWidth(),
                    label = { Text("Senha") }, placeholder = { Text("Digite sua senha") },
                    singleLine = true, shape = RoundedCornerShape(12.dp),
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                )
                Box(Modifier.fillMaxWidth(), Alignment.CenterEnd) {
                    TextButton(onClick = aoEsquecerSenha) { Text("Esqueceu sua senha?", color = Roxo, fontSize = 12.sp) }
                }
                vm.erro?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
                Button(
                    onClick = { vm.entrar(aoLogar) }, enabled = !vm.carregando,
                    modifier = Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Navy)
                ) {
                    if (vm.carregando) CircularProgressIndicator(Modifier.size(20.dp), Color.White, strokeWidth = 2.dp)
                    else Text("ENTRAR", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
