package com.example.cardapiodigital.dados

import android.content.res.AssetManager
import com.example.cardapiodigital.modelo.Prato
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

enum class Fonte(val arquivo: String) {
    CASA("cardapio.json"),
    VAZIA("cardapio_vazio.json"),
    INVALIDA("cardapio_invalido.json")
}

class CardapioRepository(private val assets: AssetManager) {
    suspend fun carregar(fonte: Fonte, demonstrarEspera: Boolean = false): List<Prato> =
        withContext(Dispatchers.IO) {
            // Apenas o menu de demonstração pede esta pausa; o acesso ao arquivo é real.
            if (demonstrarEspera) delay(900)
            val texto = assets.open(fonte.arquivo).bufferedReader(Charsets.UTF_8).use { it.readText() }
            lerCardapio(texto)
        }
}

internal fun lerCardapio(texto: String): List<Prato> {
    val pratos = Json.decodeFromString<List<Prato>>(texto)
    require(pratos.all { it.id > 0 && it.nome.isNotBlank() && it.precoCentavos >= 0 })
    require(pratos.all { it.tempoPreparoMin == null || it.tempoPreparoMin > 0 })
    require(pratos.distinctBy { it.id }.size == pratos.size) { "IDs repetidos no cardápio." }
    return pratos
}
