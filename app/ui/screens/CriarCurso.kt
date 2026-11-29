package com.tarefex.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tarefex.app.data.model.OpcoesCurso
import com.tarefex.app.ui.components.*
import com.tarefex.app.ui.theme.*
import com.tarefex.app.viewmodel.CriarCursoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CriarCursoScreen(vm: CriarCursoViewModel, aoConcluir: () -> Unit, aoVoltar: () -> Unit) {
    val forma = RoundedCornerShape(12.dp)
    TelaAdmin("Criar curso", "Cadastre um novo conteúdo", aoVoltar) {
        TarefexCard {
            Text("Dados do curso", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(Modifier.height(12.dp))

            RotuloCampo("Título do curso")
            OutlinedTextField(
                vm.titulo, { vm.titulo = it }, Modifier.fillMaxWidth(), singleLine = true,
                shape = forma, colors = camposBrancos(), placeholder = { Text("Ex.: Excel do Básico ao Avançado") }
            )
            Spacer(Modifier.height(12.dp))

            RotuloCampo("Categoria")
            CampoSelecao(vm.categoria, OpcoesCurso.categorias, { vm.categoria = it })
            Spacer(Modifier.height(12.dp))

            RotuloCampo("Carga horária (horas)")
            OutlinedTextField(
                vm.cargaHoraria, { vm.cargaHoraria = it.filter { c -> c.isDigit() }.take(3) },
                Modifier.fillMaxWidth(), singleLine = true, shape = forma, colors = camposBrancos(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            Spacer(Modifier.height(12.dp))

            RotuloCampo("Descrição")
            OutlinedTextField(
                vm.descricao, { vm.descricao = it }, Modifier.fillMaxWidth(), minLines = 4,
                shape = forma, colors = camposBrancos()
            )
            Spacer(Modifier.height(16.dp))

            RotuloCampo("Tipo de curso")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(!vm.pago, { vm.pago = false }, label = { Text("Gratuito") })
                FilterChip(vm.pago, { vm.pago = true }, label = { Text("Pago") })
            }
            if (vm.pago) {
                Spacer(Modifier.height(12.dp))
                RotuloCampo("Preço")
                OutlinedTextField(
                    vm.preco, { vm.preco = it.filter { c -> c.isDigit() || c == ',' || c == '.' }.take(9) },
                    Modifier.fillMaxWidth(), singleLine = true, shape = forma, colors = camposBrancos(),
                    prefix = { Text("R$ ") }, placeholder = { Text("0,00") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
            }

            vm.erro?.let {
                Spacer(Modifier.height(12.dp))
                Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
            }
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = { vm.enviar() }, enabled = !vm.carregando,
                modifier = Modifier.fillMaxWidth().height(48.dp), shape = forma,
                colors = ButtonDefaults.buttonColors(containerColor = Navy)
            ) {
                if (vm.carregando) CircularProgressIndicator(Modifier.size(20.dp), Color.White, strokeWidth = 2.dp)
                else Text("CRIAR CURSO", fontWeight = FontWeight.Bold)
            }
        }
    }

    if (vm.criado) {
        AlertDialog(
            onDismissRequest = aoConcluir,
            title = { Text("Curso criado!", fontWeight = FontWeight.Bold, color = Navy) },
            text = { Text(if (vm.pago) "O curso pago foi cadastrado." else "O curso gratuito foi cadastrado.") },
            confirmButton = { TextButton(onClick = aoConcluir) { Text("OK", color = Roxo) } },
            containerColor = Color.White
        )
    }
}
