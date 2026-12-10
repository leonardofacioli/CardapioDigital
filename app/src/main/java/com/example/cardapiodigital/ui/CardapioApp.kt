package com.example.cardapiodigital.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import kotlinx.serialization.Serializable

@Serializable data object Cardapio : NavKey
@Serializable data class Detalhes(val pratoId: Int) : NavKey
@Serializable data object Pedido : NavKey

@Composable
fun CardapioApp(modelo: CardapioViewModel) {
    val estado by modelo.estado.collectAsStateWithLifecycle()
    val pilha = rememberNavBackStack(Cardapio)
    fun ir(rota: NavKey) { if (pilha.lastOrNull() != rota) pilha.add(rota) }
    fun voltar() { if (pilha.size > 1) pilha.removeAt(pilha.lastIndex) }
    fun inicio() { while (pilha.size > 1) pilha.removeAt(pilha.lastIndex) }

    MaterialTheme(colorScheme = CoresDaCasa) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            NavDisplay(
                modifier = Modifier.fillMaxSize().safeDrawingPadding(),
                backStack = pilha,
                onBack = { voltar() },
                entryProvider = entryProvider {
                    entry<Cardapio> {
                        TelaCardapio(estado, { ir(Detalhes(it)) }, { ir(Pedido) },
                            { modelo.abrirCardapio(it, demonstrarEspera = true) },
                            { modelo.abrirCardapio() })
                    }
                    entry<Detalhes> { rota ->
                        TelaDetalhes(estado, rota.pratoId, { modelo.adicionar(rota.pratoId) },
                            { ir(Pedido) }, { voltar() }, { modelo.abrirCardapio() })
                    }
                    entry<Pedido> {
                        TelaPedido(estado, modelo::adicionar, modelo::diminuir, modelo::remover,
                            { voltar() }, { inicio() }, { modelo.abrirCardapio() })
                    }
                }
            )
        }
    }
}
