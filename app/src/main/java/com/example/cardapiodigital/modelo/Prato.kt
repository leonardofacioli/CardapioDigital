package com.example.cardapiodigital.modelo

import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale
import kotlinx.serialization.Serializable

@Serializable
data class Prato(
    val id: Int,
    val nome: String,
    val categoria: String,
    val descricao: String,
    val precoCentavos: Int,
    val ilustracao: String,
    val alergenicos: String? = null,
    val tempoPreparoMin: Int? = null
)

fun moeda(centavos: Long): String =
    NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"))
        .format(BigDecimal.valueOf(centavos, 2))

data class LinhaPedido(val prato: Prato, val quantidade: Int) {
    val subtotalCentavos: Long get() = prato.precoCentavos.toLong() * quantidade
}
