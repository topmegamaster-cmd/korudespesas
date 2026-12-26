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
        rolaEToca("⚡ Pix")
        rolaEToca("Outro dia", true); toca("Cancelar")
        rolaEToca("Hoje")
        rolaEToca("Salvar Despesa", true)
        app.waitForIdle()
        assertTrue("salvar não pode abrir anúncio", !existe("Anúncio"))
        naLista("Pet")
        passo("salvar")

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
        assertTrue(existe("Salvar - 1 vídeo"))
        assertTrue(!existe("Liberado hoje"))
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

    @Test fun leituraDeUmaContaDesenhada() {
        val imagem = android.graphics.Bitmap.createBitmap(1200, 900, android.graphics.Bitmap.Config.ARGB_8888)
        val tela = android.graphics.Canvas(imagem)
        tela.drawColor(android.graphics.Color.WHITE)
        val tinta = android.graphics.Paint().apply {
            color = android.graphics.Color.BLACK
            textSize = 40f
            isAntiAlias = true
        }
        tela.drawText("COMPANHIA DE ENERGIA", 60f, 80f, tinta)
        tela.drawText("Emissao 01/12/2026", 60f, 160f, tinta)
        tela.drawText("VENCIMENTO", 60f, 320f, tinta)
        tela.drawText("TOTAL A PAGAR", 700f, 320f, tinta)
        tela.drawText("10/01/2027", 60f, 390f, tinta)
        tela.drawText("R$ 189,90", 700f, 390f, tinta)

        var lida: ContaLida? = null
        var falhou = false
        reconhecer(
            com.google.mlkit.vision.common.InputImage.fromBitmap(imagem, 0),
            aoLer = {
                android.util.Log.i("KORU", "trechos: " + it.joinToString { t -> t.texto })
                lida = lerConta(it)
            },
            aoFalhar = { falhou = true }
        )
        app.waitUntil(30_000) { lida != null || falhou }
        org.junit.Assert.assertEquals(ContaLida(18990, LocalDate.of(2027, 1, 10)), lida)
    }

    @Test fun mesAnterior() {
        val antes = LocalDate.now().minusMonths(1).withDayOfMonth(10)
        salvarDespesa(app.activity, Despesa("Conta antiga", "Luz", 7700, "Pix", antes, antes, antes))
        app.activityRule.scenario.recreate()
        assertTrue("não aparece no mês atual", !existe("Conta antiga"))
        app.onNodeWithContentDescription("Mês anterior").performClick()
        app.waitForIdle()
        naLista("Conta antiga")
        app.onNode(hasScrollToNodeAction()).performScrollToNode(hasContentDescription("Próximo mês"))
        app.onNodeWithContentDescription("Próximo mês").performClick()
        app.waitForIdle()
        assertTrue("voltou ao mês atual", !existe("Conta antiga"))
        excluirDados(app.activity)
    }

    @Test fun editarDespesa() {
        excluirDados(app.activity)
        val hoje = LocalDate.now()
        salvarDespesa(app.activity, Despesa("Nota antiga", "Mercado", 1000, "Pix", hoje, hoje))
        app.activityRule.scenario.recreate()
        naLista("Nota antiga")
        app.onNodeWithText("Nota antiga").performClick()
        toca("Editar")
        app.waitForIdle()
        assertTrue(existe("Editar Despesa"))
        toca("⌫"); toca("⌫"); toca("⌫"); toca("⌫"); toca("⌫")
        toca("7")
        rolaEToca("Salvar alterações", true)
        app.waitForIdle()
        val depois = despesasDoMes(app.activity)
        org.junit.Assert.assertEquals(listOf(Despesa("Nota antiga", "Mercado", 700, "Pix", hoje, hoje)), depois)
        excluirDados(app.activity)
    }

    @Test fun contaQueRepeteEPdfDoMesAnterior() {
        excluirDados(app.activity)
        app.activityRule.scenario.recreate()
        toca("Nova Despesa", true)
        toca("9")
        rolaEToca("Internet", true)
        rolaEToca("⚡ Pix")
        rolaEToca("Hoje")
        rolaEToca("Repete todo mês", true)
        rolaEToca("Salvar Despesa", true)
        app.waitForIdle()
        org.junit.Assert.assertEquals(1, despesasDoMes(app.activity).size)
        org.junit.Assert.assertEquals(1, despesasFuturas(app.activity).size)
        // Editar o valor vale também para o mês seguinte
        val atual = despesasDoMes(app.activity).single()
        salvarDespesa(app.activity, atual.copy(centavos = 1500), true, posicaoDe(app.activity, atual))
        org.junit.Assert.assertEquals(1500L, despesasFuturas(app.activity).single().centavos)
        org.junit.Assert.assertEquals(1, despesasFuturas(app.activity).size)
        pararRepeticao(app.activity, despesasDoMes(app.activity).single())
        org.junit.Assert.assertEquals(0, despesasFuturas(app.activity).size)
        org.junit.Assert.assertEquals(1, despesasDoMes(app.activity).size)

        app.activityRule.scenario.recreate()
        app.onNodeWithContentDescription("Mês anterior").performClick()
        toca("PDF do Mês", true)
        app.waitForIdle()
        assertTrue(existe("PDF - "))
        toca("Ver PDF na tela", true)
        assertTrue(existe("Total: "))
        excluirDados(app.activity)
    }

    @Test fun anunciosDeTesteCarregam() {
        val limite = System.currentTimeMillis() + 90_000
        while (Anuncios.premiado == null && System.currentTimeMillis() < limite) Thread.sleep(1000)
        android.util.Log.i("KORU", "ligados=${Anuncios.liberados} premiado=${Anuncios.premiado != null}")
        assertTrue("SDK de anúncios ligado", Anuncios.liberados)
    }

    @Test fun rendaVaziaEditadaNoCartao() {
        excluirDados(app.activity)
        app.activityRule.scenario.recreate()
        assertTrue(existe("Toque para informar"))
        toca("Toque para informar")
        app.onNode(hasSetTextAction()).performTextInput("2500")
        toca("Salvar")
        app.waitForIdle()
        org.junit.Assert.assertEquals(250_000L, rendaMensal(app.activity))
        assertTrue(existe("Toque para alterar"))
        excluirDados(app.activity)
    }
}
