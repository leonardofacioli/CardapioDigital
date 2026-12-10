package com.example.cardapiodigital.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.cardapiodigital.modelo.LinhaPedido
import com.example.cardapiodigital.modelo.moeda

@Composable
internal fun TelaPedido(
    estado: EstadoCardapio, adicionar: (Int) -> Unit, diminuir: (Int) -> Unit,
    remover: (Int) -> Unit, voltar: () -> Unit, inicio: () -> Unit, tentar: () -> Unit
) {
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        BarraVoltar(voltar)
        ComCatalogo(estado.catalogo, tentar) {
            val linhas = estado.linhas
            if (linhas.isEmpty()) {
                EstadoCentral("Seu pedido está vazio", "Escolha um prato do cardápio para começar.",
                    "Escolher pratos", inicio)
            } else {
                LazyColumn(contentPadding = PaddingValues(vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    item { Selo("SABOR DA CASA  /  COMANDA"); Titulo("Meu pedido") }
                    items(linhas, key = { it.prato.id }) { linha ->
                        LinhaDoPedido(linha, { adicionar(linha.prato.id) }, { diminuir(linha.prato.id) },
                            { remover(linha.prato.id) })
                    }
                    item {
                        HorizontalDivider()
                        Column(Modifier.fillMaxWidth().padding(vertical = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Selo("TOTAL DO PEDIDO")
                            Text(moeda(linhas.sumOf { it.subtotalCentavos }),
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            Text("Simulação: nenhum pedido é enviado à cozinha.")
                            OutlinedButton(inicio) { Text("Continuar escolhendo") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LinhaDoPedido(linha: LinhaPedido, mais: () -> Unit, menos: () -> Unit, excluir: () -> Unit) {
    OutlinedCard(Modifier.fillMaxWidth(), colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(linha.prato.nome, style = MaterialTheme.typography.titleLarge)
            Text("Subtotal: " + moeda(linha.subtotalCentavos))
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = menos, modifier = Modifier.semantics {
                    contentDescription = "Diminuir " + linha.prato.nome
                }) { Text("−", style = MaterialTheme.typography.titleLarge) }
                Text(linha.quantidade.toString(), fontWeight = FontWeight.Bold)
                IconButton(onClick = mais, enabled = linha.quantidade < LIMITE_POR_PRATO,
                    modifier = Modifier.semantics { contentDescription = "Aumentar " + linha.prato.nome }) {
                    Text("+", style = MaterialTheme.typography.titleLarge)
                }
                TextButton(onClick = excluir, modifier = Modifier.semantics {
                    contentDescription = "Remover " + linha.prato.nome
                }) { Text("Remover") }
            }
        }
    }
}
