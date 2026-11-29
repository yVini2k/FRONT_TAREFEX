package com.tarefex.app.ui.screens

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tarefex.app.data.model.OpcoesOS
import com.tarefex.app.ui.components.*
import com.tarefex.app.ui.theme.*
import com.tarefex.app.viewmodel.CriarOSViewModel

private fun nomeDoArquivo(context: Context, uri: Uri): String =
    context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
        if (c.moveToFirst()) c.getString(0) else null
    } ?: (uri.lastPathSegment ?: "arquivo")

@Composable
fun CriarOSScreen(vm: CriarOSViewModel, aoConcluir: () -> Unit, aoVoltar: () -> Unit) {
    val context = LocalContext.current
    val forma = RoundedCornerShape(12.dp)
    val seletor = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) vm.anexar(uri.toString(), nomeDoArquivo(context, uri))
    }

    Column(Modifier.fillMaxSize().background(Lavanda)) {
        // Cabeçalho: voltar + título centralizado
        Box(Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 8.dp, vertical = 12.dp)) {
            IconButton(onClick = aoVoltar, Modifier.align(Alignment.CenterStart)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Voltar", tint = Navy)
            }
            Text(
                "Criar OS", Modifier.align(Alignment.Center),
                fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Navy
            )
        }

        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Text("Dados do usuário", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Navy)
            Spacer(Modifier.height(16.dp))

            RotuloCampo("Título da OS")
            OutlinedTextField(
                vm.titulo, { vm.titulo = it }, Modifier.fillMaxWidth(),
                singleLine = true, shape = forma, colors = camposBrancos()
            )
            Spacer(Modifier.height(12.dp))

            // Figma: 1ª coluna = área (Frame 10)
            RotuloCampo("Área")
            CampoSelecao(vm.area, OpcoesOS.areas, { vm.area = it })
            Spacer(Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(Modifier.weight(1f)) {
                    RotuloCampo("Skill")
                    CampoSelecao(vm.skill, OpcoesOS.skills, { vm.skill = it })
                }
                Column(Modifier.weight(1f)) {
                    RotuloCampo("Data da Atividade")
                    CampoData(vm.data, { vm.data = it })
                }
            }
            Spacer(Modifier.height(12.dp))

            RotuloCampo("Descrição da Atividade")
            OutlinedTextField(
                vm.descricao, { vm.descricao = it }, Modifier.fillMaxWidth().heightIn(min = 180.dp),
                shape = forma, colors = camposBrancos()
            )
            Spacer(Modifier.height(16.dp))

            // "Enviar o Arquivo": etiqueta escura + caixa de anexo
            Text(
                "Enviar o Arquivo", color = Color.White, fontSize = 10.sp,
                modifier = Modifier.background(TextoSuave, RoundedCornerShape(4.dp)).padding(horizontal = 6.dp, vertical = 2.dp)
            )
            Spacer(Modifier.height(8.dp))
            Row(
                Modifier.fillMaxWidth().heightIn(min = 72.dp)
                    .background(Color.White, forma).border(1.dp, Borda, forma)
                    .clickable { seletor.launch(arrayOf("*/*")) }
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.AttachFile, null, tint = if (vm.arquivoNome == null) TextoSuave else Roxo)
                Spacer(Modifier.width(8.dp))
                Text(
                    vm.arquivoNome ?: "Toque para anexar um arquivo",
                    Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis,
                    color = if (vm.arquivoNome == null) TextoSuave else Navy, fontSize = 13.sp
                )
                if (vm.arquivoNome != null) {
                    IconButton(onClick = { vm.removerAnexo() }) { Icon(Icons.Filled.Close, "Remover anexo", tint = TextoSuave) }
                }
            }

            vm.erro?.let {
                Spacer(Modifier.height(12.dp))
                Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
            }
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = { vm.enviar() }, enabled = !vm.carregando,
                modifier = Modifier.fillMaxWidth().height(52.dp), shape = forma,
                colors = ButtonDefaults.buttonColors(containerColor = Navy)
            ) {
                if (vm.carregando) CircularProgressIndicator(Modifier.size(20.dp), Color.White, strokeWidth = 2.dp)
                else Text("ENVIAR", fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    if (vm.enviada) {
        AlertDialog(
            onDismissRequest = aoConcluir,
            title = { Text("OS enviada!", fontWeight = FontWeight.Bold, color = Navy) },
            text = { Text("Sua ordem de serviço foi registrada com sucesso.", textAlign = TextAlign.Start) },
            confirmButton = { TextButton(onClick = aoConcluir) { Text("OK", color = Roxo) } },
            containerColor = Color.White
        )
    }
}
