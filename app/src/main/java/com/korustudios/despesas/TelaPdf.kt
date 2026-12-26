package com.korustudios.despesas

import android.app.Activity
import java.time.YearMonth
import java.time.LocalDate
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun TelaPdf(mes: YearMonth, aoVoltar: () -> Unit) {
    val contexto = LocalContext.current
    val despesas = remember { despesasDoMes(contexto, mes) }
    var mostrar by rememberSaveable { mutableStateOf(false) }
    var liberados by remember {
        mutableStateOf(listOf("Salvar", "Imprimir", "Compartilhar").filter { liberadoHoje(contexto, it) }.toSet())
    }

    val salvarArquivo = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/pdf")
    ) { destino ->
        if (destino != null) {
            val ok = runCatching {
                contexto.contentResolver.openOutputStream(destino)!!.use { escreverPdf(despesas, it, mes) }
            }.isSuccess
            Toast.makeText(contexto, if (ok) "PDF salvo!" else "Não foi possível salvar", Toast.LENGTH_SHORT).show()
        }
    }

    fun executar(acao: String) {
        val ok = runCatching {
            when (acao) {
                "Salvar" -> salvarArquivo.launch("koru-despesas-$mes.pdf")
                "Imprimir" -> imprimirPdf(contexto, despesas, mes)
                else -> compartilharPdf(contexto, despesas, mes)
            }
        }.isSuccess
        if (!ok) Toast.makeText(contexto, "Não foi possível concluir", Toast.LENGTH_SHORT).show()
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TextButton(onClick = aoVoltar, modifier = Modifier.align(Alignment.Start)) { Text("Voltar") }
        Text("PDF - ${nomeDoMes(mes)}", style = MaterialTheme.typography.titleLarge)
        Button(onClick = { mostrar = true }, modifier = Modifier.fillMaxWidth()) {
            Text("👁️ Ver PDF na tela - GRÁTIS")
        }
        if (mostrar) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    LinhaTabela("Categoria", "Descrição", "Venc.", "", "Valor", true)
                    HorizontalDivider()
                    despesas.forEach {
                        LinhaTabela(
                            it.categoria, it.descricao, it.vencimento.format(DIA_MES),
                            situacao(it, LocalDate.now()).icone, reaisDe(it.centavos)
                        )
                    }
                    HorizontalDivider()
                    Text("Total: ${reaisDe(despesas.sumOf { it.centavos })}", fontWeight = FontWeight.Bold)
                    Text("✅ Paga  ⏳ Pendente  ⚠️ Atrasada", style = MaterialTheme.typography.bodySmall)
                    Text(RODAPE, style = MaterialTheme.typography.bodySmall)
                }
            }
            listOf("Salvar" to "💾", "Imprimir" to "🖨️", "Compartilhar" to "📤").forEach { (acao, icone) ->
                val liberado = acao in liberados
                OutlinedButton(
                    onClick = {
                        // Confere a data de novo: a liberação vale só no dia.
                        if (liberadoHoje(contexto, acao)) executar(acao)
                        else (contexto as? Activity)?.let { tela ->
                            Anuncios.mostrarPremiado(tela) {
                                liberarHoje(contexto, acao)
                                liberados = liberados + acao
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (liberado) "✅ $acao - Liberado hoje" else "$icone $acao - 1 vídeo ▶️")
                }
            }
        }
    }
}

@Composable
private fun LinhaTabela(a: String, b: String, c: String, s: String, d: String, titulo: Boolean = false) {
    val peso = if (titulo) FontWeight.Bold else FontWeight.Normal
    val estilo = MaterialTheme.typography.bodySmall
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(a, Modifier.weight(1.1f), style = estilo, fontWeight = peso)
        Text(b, Modifier.weight(1.2f), style = estilo, fontWeight = peso)
        Text(c, Modifier.weight(0.7f), style = estilo, fontWeight = peso)
        Text(s, Modifier.weight(0.3f), style = estilo)
        Text(d, Modifier.weight(1.1f), style = estilo, fontWeight = peso)
    }
}
