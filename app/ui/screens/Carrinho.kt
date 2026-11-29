package com.tarefex.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tarefex.app.ui.components.*
import com.tarefex.app.ui.theme.*
import com.tarefex.app.viewmodel.CarrinhoViewModel

@Composable
fun CarrinhoScreen(vm: CarrinhoViewModel, aoVoltar: () -> Unit, aoConcluir: () -> Unit) {
    val itens by vm.itens.collectAsState()
    val total = itens.sumOf { it.custo }
    val saldo = vm.saldo
    val faltam = saldo != null && total > saldo
    val forma = RoundedCornerShape(12.dp)

    Column(Modifier.fillMaxSize().background(Lavanda)) {
        HeaderVoltar("Carrinho", aoVoltar)
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            TarefexCard {
                Text("Seu saldo", fontSize = 12.sp, color = TextoSuave)
                Text(if (saldo != null) "${saldo.fmt()} pts" else "...", fontSize = 26.sp, fontWeight = FontWeight.Bold)
            }

            if (itens.isEmpty()) {
                TarefexCard {
                    Column(Modifier.fillMaxWidth().padding(vertical = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Filled.ShoppingCart, null, tint = TextoSuave, modifier = Modifier.size(40.dp))
                        Spacer(Modifier.height(8.dp))
                        Text("Seu carrinho está vazio", fontWeight = FontWeight.Bold, color = Navy)
                        Text("Adicione recompensas para resgatar com seus pontos.", fontSize = 12.sp, color = TextoSuave)
                        Spacer(Modifier.height(12.dp))
                        OutlinedButton(onClick = aoVoltar) { Text("Ver recompensas", color = Roxo) }
                    }
                }
            } else {
                TarefexCard {
                    itens.forEachIndexed { i, r ->
                        if (i > 0) HorizontalDivider(color = Borda)
                        Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(r.titulo, fontSize = 14.sp)
                                Text("${r.custo.fmt()} pts", fontSize = 11.sp, color = TextoSuave)
                            }
                            IconButton(onClick = { vm.remover(r.id) }) {
                                Icon(Icons.Filled.Delete, "Remover ${r.titulo}", tint = TextoSuave)
                            }
                        }
                    }
                }
                TarefexCard {
                    LinhaValor("Total do resgate", "${total.fmt()} pts")
                    LinhaValor("Seu saldo", if (saldo != null) "${saldo.fmt()} pts" else "...")
                    HorizontalDivider(Modifier.padding(vertical = 8.dp), color = Borda)
                    LinhaValor(
                        "Saldo após o resgate",
                        if (saldo != null) "${(saldo - total).fmt()} pts" else "...",
                        cor = if (faltam) MaterialTheme.colorScheme.error else Verde, negrito = true
                    )
                    if (faltam) {
                        Spacer(Modifier.height(6.dp))
                        Text("Remova algum item: seus pontos não cobrem o total.", fontSize = 11.sp, color = MaterialTheme.colorScheme.error)
                    }
                }
            }

            vm.erro?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }

            if (itens.isNotEmpty()) {
                Button(
                    onClick = { vm.finalizar() }, enabled = !vm.carregando && saldo != null && !faltam,
                    modifier = Modifier.fillMaxWidth().height(52.dp), shape = forma,
                    colors = ButtonDefaults.buttonColors(containerColor = Navy)
                ) {
                    if (vm.carregando) CircularProgressIndicator(Modifier.size(20.dp), Color.White, strokeWidth = 2.dp)
                    else Text("FINALIZAR RESGATE", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (vm.concluido) {
        AlertDialog(
            onDismissRequest = aoConcluir,
            title = { Text("Resgate realizado!", fontWeight = FontWeight.Bold, color = Navy) },
            text = { Text("Suas recompensas foram resgatadas com sucesso.") },
            confirmButton = { TextButton(onClick = aoConcluir) { Text("OK", color = Roxo) } },
            containerColor = Color.White
        )
    }
}

@Composable
private fun LinhaValor(rotulo: String, valor: String, cor: Color = Navy, negrito: Boolean = false) {
    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
        Text(rotulo, Modifier.weight(1f), fontSize = 13.sp, color = TextoSuave)
        Text(valor, fontSize = 13.sp, color = cor, fontWeight = if (negrito) FontWeight.Bold else FontWeight.Normal)
    }
}
