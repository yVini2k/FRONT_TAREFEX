package com.tarefex.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tarefex.app.ui.components.*
import com.tarefex.app.ui.theme.*
import com.tarefex.app.viewmodel.RecompensasViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecompensasScreen(vm: RecompensasViewModel, aoAbrirCarrinho: () -> Unit) {
    val state by vm.state.collectAsState()
    val noCarrinho by vm.carrinho.itens.collectAsState()
    // Recarrega toda vez que a tela abre (inclusive ao voltar do carrinho): saldo e lista ficam atualizados.
    LaunchedEffect(Unit) { vm.carregar() }

    TelaPadrao("Recompensas") {
        EstadoTela(state, vm::carregar) { dados ->
            val saldo = dados.saldo
            val totalCarrinho = noCarrinho.sumOf { it.custo }
            TarefexCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Você tem", fontSize = 12.sp, color = TextoSuave)
                        Text("${saldo.fmt()} pts", fontSize = 26.sp, fontWeight = FontWeight.Bold)
                        if (noCarrinho.isNotEmpty()) {
                            Text("No carrinho: ${totalCarrinho.fmt()} pts", fontSize = 11.sp, color = Roxo)
                        }
                    }
                    IconButton(onClick = aoAbrirCarrinho) {
                        BadgedBox(badge = { if (noCarrinho.isNotEmpty()) Badge { Text("${noCarrinho.size}") } }) {
                            Icon(Icons.Filled.ShoppingCart, "Abrir carrinho", tint = Navy)
                        }
                    }
                }
            }
            TarefexCard {
                dados.recompensas.filter { !it.resgatada }.forEach { r ->
                    val naLista = noCarrinho.any { it.id == r.id }
                    val cabe = totalCarrinho + r.custo <= saldo
                    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(r.titulo, fontSize = 14.sp)
                            Text("${r.custo.fmt()} pts", fontSize = 11.sp, color = TextoSuave)
                        }
                        if (naLista) {
                            OutlinedButton(
                                onClick = { vm.carrinho.remover(r.id) },
                                contentPadding = PaddingValues(horizontal = 12.dp)
                            ) { Text("Remover", fontSize = 12.sp, color = Roxo) }
                        } else {
                            OutlinedButton(
                                onClick = { vm.carrinho.adicionar(r) }, enabled = r.disponivel && cabe,
                                contentPadding = PaddingValues(horizontal = 12.dp)
                            ) { Text(if (!r.disponivel) "Indisponível" else if (!cabe) "Sem saldo" else "Adicionar", fontSize = 12.sp) }
                        }
                    }
                }
            }
        }
    }
}
