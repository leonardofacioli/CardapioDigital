package com.example.cardapiodigital

import androidx.lifecycle.SavedStateHandle
import com.example.cardapiodigital.dados.Fonte
import com.example.cardapiodigital.dados.lerCardapio
import com.example.cardapiodigital.ui.CardapioViewModel
import com.example.cardapiodigital.ui.Catalogo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class CardapioTest {
    private val principal = StandardTestDispatcher()

    @Before fun preparar() { Dispatchers.setMain(principal) }
    @After fun encerrar() { Dispatchers.resetMain() }

    private fun pratos(fonte: Fonte) = lerCardapio(checkNotNull(
        javaClass.classLoader?.getResourceAsStream(fonte.arquivo)
    ).bufferedReader().use { it.readText() })

    @Test fun JSON_real_tem_opcionais_e_ids_unicos() {
        val salada = pratos(Fonte.CASA).single { it.id == 3 }
        assertEquals(1990, salada.precoCentavos)
        assertNull(salada.alergenicos)
        assertNull(salada.tempoPreparoMin)
        val duplicado = """[{"id":1,"nome":"A","categoria":"C","descricao":"D","precoCentavos":100,"ilustracao":"a"},{"id":1,"nome":"B","categoria":"C","descricao":"D","precoCentavos":100,"ilustracao":"b"}]"""
        assertThrows(IllegalArgumentException::class.java) { lerCardapio(duplicado) }
    }

    @Test fun recupera_de_erro_e_de_lista_vazia_e_ignora_leitura_cancelada() = runTest(principal) {
        val vm = CardapioViewModel({ fonte, lenta ->
            if (lenta) delay(1000)
            pratos(fonte)
        }, SavedStateHandle())
        assertEquals(Catalogo.Carregando, vm.estado.value.catalogo)
        advanceUntilIdle()
        assertTrue(vm.estado.value.catalogo is Catalogo.Disponivel)
        vm.abrirCardapio(Fonte.INVALIDA)
        advanceUntilIdle()
        assertEquals(Catalogo.Erro, vm.estado.value.catalogo)
        vm.abrirCardapio(Fonte.VAZIA)
        advanceUntilIdle()
        assertEquals(Catalogo.Vazio, vm.estado.value.catalogo)
        vm.abrirCardapio(Fonte.INVALIDA, demonstrarEspera = true)
        runCurrent()
        vm.abrirCardapio()
        advanceUntilIdle()
        assertTrue(vm.estado.value.catalogo is Catalogo.Disponivel)
    }

    @Test fun erro_de_arquivo_ausente_tambem_tem_feedback() = runTest(principal) {
        val vm = CardapioViewModel({ _, _ -> throw IOException() }, SavedStateHandle())
        advanceUntilIdle()
        assertEquals(Catalogo.Erro, vm.estado.value.catalogo)
    }

    @Test fun pedido_calcula_em_centavos_limita_quantidade_e_restaura_estado() = runTest(principal) {
        val salvo = SavedStateHandle()
        fun modelo() = CardapioViewModel({ fonte, _ -> pratos(fonte) }, salvo)
        val vm = modelo()
        advanceUntilIdle()
        vm.adicionar(9999)
        repeat(22) { vm.adicionar(2) }
        assertEquals(mapOf(2 to 20), vm.estado.value.quantidades)
        repeat(18) { vm.diminuir(2) }
        vm.adicionar(3)
        assertEquals(8570L, vm.estado.value.linhas.sumOf { it.subtotalCentavos })
        val restaurado = modelo()
        advanceUntilIdle()
        assertEquals(mapOf(2 to 2, 3 to 1), restaurado.estado.value.quantidades)
        restaurado.remover(2)
        restaurado.diminuir(3)
        assertTrue(restaurado.estado.value.linhas.isEmpty())
    }
}
