package com.korustudios.despesas

import java.time.YearMonth
import java.time.LocalDate
import android.content.Context
import android.content.Intent
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.time.format.DateTimeFormatter

const val NOME_PDF = "koru-despesas.pdf"
const val RODAPE = "Feito com Koru Despesas • Koru Studios"
val DIA_MES: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM")

fun escreverPdf(despesas: List<Despesa>, saida: OutputStream, mes: YearMonth = YearMonth.now()) {
    val documento = PdfDocument()
    val normal = Paint().apply { textSize = 11f }
    val negrito = Paint(normal).apply { typeface = Typeface.DEFAULT_BOLD }
    val titulo = Paint(negrito).apply { textSize = 18f }
    val porPagina = 35
    val paginas = despesas.chunked(porPagina).ifEmpty { listOf(emptyList()) }

    paginas.forEachIndexed { indice, linhas ->
        val pagina = documento.startPage(PdfDocument.PageInfo.Builder(595, 842, indice + 1).create())
        val tela = pagina.canvas
        fun linha(y: Float, a: String, b: String, c: String, s: String, d: String, tinta: Paint) {
            tela.drawText(a, 40f, y, tinta)
            tela.drawText(b, 140f, y, tinta)
            tela.drawText(c, 310f, y, tinta)
            tela.drawText(s, 390f, y, tinta)
            tela.drawText(d, 465f, y, tinta)
        }
        tela.drawText("Despesas - ${nomeDoMes(mes)}", 40f, 50f, titulo)
        linha(85f, "Categoria", "Descrição", "Vencimento", "Situação", "Valor", negrito)
        var y = 105f
        linhas.forEach {
            linha(
                y, it.categoria, it.descricao, it.vencimento.format(DIA_MES),
                situacao(it, LocalDate.now()).nome, reaisDe(it.centavos), normal
            )
            y += 19f
        }
        if (indice == paginas.lastIndex) {
            tela.drawText("Total: ${reaisDe(despesas.sumOf { it.centavos })}", 40f, y + 14f, negrito)
        }
        tela.drawText(RODAPE, 40f, 815f, normal)
        documento.finishPage(pagina)
    }
    try {
        documento.writeTo(saida)
    } finally {
        documento.close()
    }
}

fun compartilharPdf(contexto: Context, despesas: List<Despesa>, mes: YearMonth) {
    val arquivo = File(contexto.cacheDir, NOME_PDF)
    arquivo.outputStream().use { escreverPdf(despesas, it, mes) }
    val endereco = FileProvider.getUriForFile(contexto, "${contexto.packageName}.arquivos", arquivo)
    val envio = Intent(Intent.ACTION_SEND)
        .setType("application/pdf")
        .putExtra(Intent.EXTRA_STREAM, endereco)
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    contexto.startActivity(Intent.createChooser(envio, "Compartilhar PDF"))
}

fun imprimirPdf(contexto: Context, despesas: List<Despesa>, mes: YearMonth) {
    val adaptador = object : PrintDocumentAdapter() {
        override fun onLayout(
            antigos: PrintAttributes?, novos: PrintAttributes, cancelar: CancellationSignal?,
            resposta: LayoutResultCallback, extras: Bundle?
        ) {
            val info = PrintDocumentInfo.Builder(NOME_PDF)
                .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT).build()
            resposta.onLayoutFinished(info, true)
        }

        override fun onWrite(
            paginas: Array<out PageRange>, destino: ParcelFileDescriptor,
            cancelar: CancellationSignal?, resposta: WriteResultCallback
        ) {
            try {
                FileOutputStream(destino.fileDescriptor).use { escreverPdf(despesas, it, mes) }
                resposta.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
            } catch (erro: Exception) {
                resposta.onWriteFailed(erro.message)
            }
        }
    }
    val impressao = contexto.getSystemService(Context.PRINT_SERVICE) as PrintManager
    impressao.print("Koru Despesas", adaptador, null)
}
