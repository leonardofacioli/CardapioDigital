package com.example.cardapiodigital

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import java.util.concurrent.TimeUnit
import com.example.cardapiodigital.modelo.moeda
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "pt-rBR-w411dp-h891dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class FluxoComposeTest {
    @get:Rule val tela = createAndroidComposeRule<MainActivity>()

    private fun aguardar(texto: String) {
        tela.waitUntil(TimeUnit.SECONDS.toMillis(20)) {
            tela.onAllNodesWithText(texto).fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test fun pizza_vai_dos_detalhes_ao_pedido_e_volta_ao_cardapio() {
        aguardar("Pizza Margherita")
        tela.onNodeWithText("Pizza Margherita").performClick()
        tela.onNodeWithText("Adicionar ao pedido").performScrollTo().performClick()
        tela.onNodeWithText("Ver meu pedido").performScrollTo().performClick()
        tela.onNodeWithContentDescription("Aumentar Pizza Margherita").performClick()
        tela.onNodeWithText(moeda(6580)).assertExists()
        tela.onNodeWithContentDescription("Remover Pizza Margherita").performClick()
        tela.onNodeWithText("Seu pedido está vazio").assertExists()
        tela.onNodeWithText("Escolher pratos").performClick()
        tela.onNodeWithText("Cardápio do dia").assertExists()
    }

    @Test fun recriar_activity_preserva_rota_e_pedido_e_voltar_revela_cardapio() {
        aguardar("Pizza Margherita")
        tela.onNodeWithText("Pizza Margherita").performClick()
        tela.onNodeWithText("Adicionar ao pedido").performScrollTo().performClick()
        tela.activityRule.scenario.recreate()
        aguardar("No seu pedido: 1 de 20")
        tela.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        aguardar("Meu pedido (1)")
    }

    @Test fun fontes_de_demonstracao_exibem_erros_e_permitem_recuperacao() {
        aguardar("Cardápio do dia")
        tela.onNodeWithText("Demonstração").performClick()
        tela.onNodeWithText("Falha de leitura").performClick()
        aguardar("Não foi possível abrir o cardápio")
        tela.onNodeWithText("Tentar novamente").performClick()
        aguardar("Cardápio do dia")
        tela.onNodeWithText("Demonstração").performClick()
        tela.onNodeWithText("Cardápio vazio").performClick()
        aguardar("Sem pratos no momento")
        tela.onNodeWithText("Abrir cardápio da casa").performClick()
        aguardar("Pizza Margherita")
    }
}
