package com.korustudios.despesas

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import java.io.ByteArrayOutputStream
import java.time.LocalDate
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class FluxoTest {
    @get:Rule val app = createAndroidComposeRule<MainActivity>()

    private fun toca(texto: String, parcial: Boolean = false) =
        app.onNodeWithText(texto, substring = parcial).performClick()
    private fun rolaEToca(texto: String, parcial: Boolean = false) =
        app.onNodeWithText(texto, substring = parcial).performScrollTo().performClick()
    private fun existe(texto: String) =
        app.onAllNodesWithText(texto, substring = true).fetchSemanticsNodes().isNotEmpty()
    private fun naLista(texto: String) =
        app.onNode(hasScrollToNodeAction()).performScrollToNode(hasText(texto, substring = true))
    private fun passo(nome: String) = android.util.Log.i("KORU", "OK: $nome")

    @Test fun fluxoCompleto() {
        // Telas abrem e voltam
        toca("Ajustes"); toca("Voltar")
        toca("Meta", true); toca("Voltar")
        toca("PDF do Mês", true); toca("Voltar")
        toca("Nova Despesa", true); toca("Voltar")
        passo("navegacao")

        // Salvar uma despesa, com calendário cancelado no caminho
        toca("Nova Despesa", true)
        toca("8"); toca("0")
        rolaEToca("Pet", true)
        rolaEToca("Pix", true)
        rolaEToca("Outro dia", true); toca("Cancelar")
        rolaEToca("Hoje")
        rolaEToca("Salvar Despesa", true)
        app.waitForIdle()
        assertTrue("salvar não pode abrir anúncio", !existe("Anúncio"))
        naLista("Pet")
        passo("salvar")

        // Leitor: sem Google Play Services no emulador, não pode travar
        toca("Nova Despesa", true)
        toca("LER QR OU CÓDIGO", true)
        app.waitForIdle()
        Thread.sleep(3000)
        passo("leitor")
        androidx.test.espresso.Espresso.pressBack()
        app.waitForIdle()

        // Conta do mês seguinte: marcar como paga e apagar
        toca("Nova Despesa", true)
        toca("5")
        rolaEToca("Luz", true)
        rolaEToca("Cartão", true)
        rolaEToca("Dia 10")
        rolaEToca("Salvar Despesa", true)
        app.waitForIdle()
        naLista("Próximos meses")
        naLista("Luz")
        app.onNodeWithText("Luz").performClick()
        toca("Marcar como paga")
        app.waitForIdle()
        naLista("Paga em")
        naLista("Luz")
        app.onNodeWithText("Luz").performClick()
        toca("Apagar")
        app.waitForIdle()
        assertTrue("despesa apagada", !existe("Luz"))
        passo("pagar e apagar")

        // PDF: um vídeo libera só o botão usado
        toca("PDF do Mês", true)
        toca("Ver PDF na tela", true)
        rolaEToca("Salvar - 1 vídeo", true)
        app.waitUntil(15_000) {
            app.onAllNodes(hasText("Fechar e Liberar") and isEnabled()).fetchSemanticsNodes().isNotEmpty()
        }
        toca("Fechar e Liberar")
        assertTrue(existe("Salvar - Liberado hoje"))
        assertTrue(existe("Imprimir - 1 vídeo"))
        assertTrue(existe("Compartilhar - 1 vídeo"))
        rolaEToca("Voltar")
        passo("pdf")

        // Renda e exclusão dos dados
        toca("Ajustes")
        rolaEToca("Excluir meus dados")
        toca("Excluir")
        app.waitForIdle()
        assertTrue(existe("Nenhuma despesa ainda"))
        passo("excluir")
    }

    @Test fun pdfComVariasPaginas() {
        val hoje = LocalDate.now()
        val saida = ByteArrayOutputStream()
        escreverPdf(List(80) { Despesa("Luz", "Luz", 100, "Pix", hoje, hoje) }, saida)
        assertTrue(saida.toByteArray().decodeToString(0, 4) == "%PDF")
    }
}
