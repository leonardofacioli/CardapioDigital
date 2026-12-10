package com.example.cardapiodigital.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.cardapiodigital.BuildConfig
import com.example.cardapiodigital.dados.Fonte
import com.example.cardapiodigital.modelo.Prato
import com.example.cardapiodigital.modelo.moeda

@Composable
internal fun TelaCardapio(
    estado: EstadoCardapio, detalhes: (Int) -> Unit, pedido: () -> Unit,
    demonstrar: (Fonte) -> Unit, tentar: () -> Unit
) {
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Selo("SABOR DA CASA")
            if (BuildConfig.DEBUG) MenuDemonstracao(demonstrar)
        }
        HorizontalDivider()
        ComCatalogo(estado.catalogo, tentar) { dados ->
            LazyColumn(contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item {
                    Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                        Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Selo("COZINHA DA CASA")
                            Titulo("Cardápio do dia")
                            Text("Escolha um prato e monte seu pedido.")
                            val unidades = estado.quantidades.values.sum()
                            FilledTonalButton(onClick = pedido) {
                                Text(if (unidades == 0) "Meu pedido" else "Meu pedido ($unidades)")
                            }
                        }
                    }
                }
                item { Selo("PRATOS  /  " + dados.pratos.size.toString().padStart(2, '0')) }
                items(dados.pratos, key = { it.id }) { prato ->
                    CartaoPrato(prato, { detalhes(prato.id) })
                }
            }
        }
    }
}

@Composable
private fun CartaoPrato(prato: Prato, abrir: () -> Unit) {
    OutlinedCard(onClick = abrir, modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Ilustracao(prato.ilustracao, Modifier.size(82.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Selo(prato.categoria)
                Text(prato.nome, style = MaterialTheme.typography.titleLarge,
                    fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold)
                Text(moeda(prato.precoCentavos.toLong()), color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold)
            }
            Text("›", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleLarge)
        }
    }
}

@Composable
private fun MenuDemonstracao(selecionar: (Fonte) -> Unit) {
    var aberto by remember { mutableStateOf(false) }
    Box {
        TextButton(onClick = { aberto = true }) { Text("Demonstração") }
        DropdownMenu(expanded = aberto, onDismissRequest = { aberto = false }) {
            for ((nome, fonte) in listOf("Cardápio da casa" to Fonte.CASA,
                "Cardápio vazio" to Fonte.VAZIA, "Falha de leitura" to Fonte.INVALIDA)) {
                DropdownMenuItem(text = { Text(nome) }, onClick = { aberto = false; selecionar(fonte) })
            }
        }
    }
}
