package com.example.cardapiodigital.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cardapiodigital.dados.Fonte
import com.example.cardapiodigital.modelo.Prato
import java.io.IOException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CardapioViewModel(
    private val carregar: suspend (Fonte, Boolean) -> List<Prato>,
    private val salvo: SavedStateHandle
) : ViewModel() {
    private val mutavel = MutableStateFlow(EstadoCardapio(quantidades = restaurarPedido()))
    val estado = mutavel.asStateFlow()
    private var leitura: Job? = null

    init { abrirCardapio() }

    fun abrirCardapio(fonte: Fonte = Fonte.CASA, demonstrarEspera: Boolean = false) {
        leitura?.cancel()
        mutavel.value = mutavel.value.copy(catalogo = Catalogo.Carregando)
        leitura = viewModelScope.launch {
            val catalogo = try {
                val pratos = carregar(fonte, demonstrarEspera)
                if (pratos.isEmpty()) Catalogo.Vazio else Catalogo.Disponivel(pratos)
            } catch (_: IOException) {
                Catalogo.Erro
            } catch (_: IllegalArgumentException) {
                // Inclui SerializationException (JSON inválido) e os dados que falham na validação.
                Catalogo.Erro
            }
            mutavel.value = mutavel.value.copy(catalogo = catalogo)
        }
    }

    fun adicionar(id: Int) {
        val atual = mutavel.value
        val catalogo = atual.catalogo as? Catalogo.Disponivel ?: return
        if (id !in catalogo.porId) return
        val qtd = atual.quantidades[id] ?: 0
        if (qtd < LIMITE_POR_PRATO) definirQuantidade(id, qtd + 1)
    }

    fun diminuir(id: Int) {
        val qtd = mutavel.value.quantidades[id] ?: return
        definirQuantidade(id, qtd - 1)
    }

    fun remover(id: Int) = definirQuantidade(id, 0)

    private fun definirQuantidade(id: Int, qtd: Int) {
        val atual = mutavel.value
        val novas = if (qtd == 0) atual.quantidades - id else atual.quantidades + (id to qtd)
        mutavel.value = atual.copy(quantidades = novas)
        // Tipos simples aceitos pelo estado salvo do Android, sem guardar descrições ou preços.
        salvo["pedido"] = novas.flatMap { (chave, valor) -> listOf(chave, valor) }.toIntArray()
    }

    private fun restaurarPedido(): Map<Int, Int> {
        val pares = salvo.get<IntArray>("pedido") ?: return emptyMap()
        return buildMap {
            for (i in 0 until pares.lastIndex step 2) {
                val id = pares[i]
                val qtd = pares[i + 1]
                if (id > 0 && qtd in 1..LIMITE_POR_PRATO) put(id, qtd)
            }
        }
    }
}
