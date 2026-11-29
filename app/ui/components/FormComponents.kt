package com.tarefex.app.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tarefex.app.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private val formaCampo = RoundedCornerShape(12.dp)

@Composable
fun camposBrancos() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = androidx.compose.ui.graphics.Color.White,
    unfocusedContainerColor = androidx.compose.ui.graphics.Color.White,
    focusedBorderColor = Azul, unfocusedBorderColor = Borda,
    disabledContainerColor = androidx.compose.ui.graphics.Color.White,
    disabledBorderColor = Borda,
    disabledTextColor = Navy, disabledTrailingIconColor = TextoSuave
)

/** Rótulo pequeno cinza que aparece acima dos campos (estilo do Figma). */
@Composable
fun RotuloCampo(texto: String) {
    Text(texto, fontSize = 11.sp, color = TextoSuave, modifier = Modifier.padding(bottom = 4.dp))
}

/** Dropdown simples: campo somente leitura + DropdownMenu. */
@Composable
fun CampoSelecao(valor: String, opcoes: List<String>, aoEscolher: (String) -> Unit, modifier: Modifier = Modifier) {
    var aberto by remember { mutableStateOf(false) }
    Box(modifier) {
        OutlinedTextField(
            valor, {}, Modifier.fillMaxWidth().clickable { aberto = true },
            enabled = false, singleLine = true, shape = formaCampo, colors = camposBrancos(),
            trailingIcon = { Icon(Icons.Filled.KeyboardArrowDown, null) }
        )
        // camada transparente para capturar o clique (campo "disabled" não recebe toque)
        Box(Modifier.matchParentSize().clickable { aberto = true })
        DropdownMenu(aberto, { aberto = false }) {
            opcoes.forEach { o ->
                DropdownMenuItem(text = { Text(o) }, onClick = { aoEscolher(o); aberto = false })
            }
        }
    }
}

private fun formatoData() = SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR")).apply { timeZone = TimeZone.getTimeZone("UTC") }

/** Campo de data (dd/MM/yyyy) que abre o seletor de data do Material 3. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CampoData(valor: String, aoEscolher: (String) -> Unit, modifier: Modifier = Modifier) {
    var aberto by remember { mutableStateOf(false) }
    Box(modifier) {
        OutlinedTextField(
            valor, {}, Modifier.fillMaxWidth(),
            enabled = false, singleLine = true, shape = formaCampo, colors = camposBrancos(),
            trailingIcon = { Icon(Icons.Filled.CalendarMonth, null) }
        )
        Box(Modifier.matchParentSize().clickable { aberto = true })
    }
    if (aberto) {
        val inicial = runCatching { formatoData().parse(valor)?.time }.getOrNull()
        val estado = rememberDatePickerState(initialSelectedDateMillis = inicial)
        DatePickerDialog(
            onDismissRequest = { aberto = false },
            confirmButton = {
                TextButton(onClick = {
                    estado.selectedDateMillis?.let { aoEscolher(formatoData().format(Date(it))) }
                    aberto = false
                }) { Text("OK", color = Roxo) }
            },
            dismissButton = { TextButton(onClick = { aberto = false }) { Text("Cancelar", color = TextoSuave) } }
        ) { DatePicker(estado) }
    }
}
