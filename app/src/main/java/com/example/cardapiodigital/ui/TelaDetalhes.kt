package com.example.cardapiodigital.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.cardapiodigital.modelo.moeda

@Composable
internal fun TelaDetalhes(
    estado: EstadoCardapio, pratoId: Int, adicionar: () -> Unit, pedido: () -> Unit,
    voltar: () -> Unit, tentar: () -> Unit
) {
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        BarraVoltar(voltar)
        ComCatalogo(estado.catalogo, tentar) { dados ->
            val prato = dados.porId[pratoId]
            if (prato == null) {
                EstadoCentral("Prato indisponível", "Este item não está no cardápio.", "Voltar ao cardápio", voltar)
            } else {
                val qtd = estado.quantidades[pratoId] ?: 0
                Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Ilustracao(prato.ilustracao, Modifier.fillMaxWidth().height(160.dp))
                    Selo(prato.categoria)
                    Titulo(prato.nome)
                    Text(moeda(prato.precoCentavos.toLong()), style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Text(prato.descricao)
                    HorizontalDivider()
                    Selo("PREPARO")
                    Text(prato.tempoPreparoMin?.let { "Cerca de $it min" } ?: "Tempo não informado")
                    Selo("ALERGÊNICOS")
                    Text(prato.alergenicos ?: "Informação não fornecida")
                    HorizontalDivider()
                    Text("No seu pedido: $qtd de $LIMITE_POR_PRATO")
                    Button(adicionar, modifier = Modifier.fillMaxWidth(), enabled = qtd < LIMITE_POR_PRATO) {
                        Text(if (qtd == LIMITE_POR_PRATO) "Limite por prato atingido" else "Adicionar ao pedido")
                    }
                    OutlinedButton(pedido, modifier = Modifier.fillMaxWidth()) { Text("Ver meu pedido") }
                }
            }
        }
    }
}
