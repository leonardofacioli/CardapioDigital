package com.example.cardapiodigital.ui

import com.example.cardapiodigital.modelo.LinhaPedido
import com.example.cardapiodigital.modelo.Prato

const val LIMITE_POR_PRATO = 20

sealed interface Catalogo {
    data object Carregando : Catalogo
    data object Vazio : Catalogo
    data object Erro : Catalogo
    data class Disponivel(val pratos: List<Prato>) : Catalogo {
        // Cria o índice só quando a carga termina; a tela de detalhes consulta pelo ID.
        val porId: Map<Int, Prato> = pratos.associateBy { it.id }
    }
}

data class EstadoCardapio(
    val catalogo: Catalogo = Catalogo.Carregando,
    val quantidades: Map<Int, Int> = emptyMap()
) {
    val linhas: List<LinhaPedido>
        get() {
            val dados = catalogo as? Catalogo.Disponivel ?: return emptyList()
            return quantidades.mapNotNull { (id, qtd) ->
                dados.porId[id]?.let { LinhaPedido(it, qtd) }
            }
        }
}
