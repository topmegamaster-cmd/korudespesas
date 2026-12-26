package com.korustudios.despesas

import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.foundation.text.KeyboardOptions
import java.util.Locale
import java.time.format.DateTimeFormatter
import java.time.YearMonth
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.runtime.saveable.rememberSaveable
import java.time.LocalDate
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.material3.AlertDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

@Composable
fun TelaInicio(aoCriarDespesa: () -> Unit, aoAbrirConfiguracoes: () -> Unit, aoAbrirPdf: (String) -> Unit, aoAbrirMeta: () -> Unit, aoEditar: (Int) -> Unit) {
    val contexto = LocalContext.current
    // Mês escolhido, como "AAAA-MM".
    var mesEscolhido by rememberSaveable { mutableStateOf(YearMonth.now().toString()) }
    val mes = YearMonth.parse(mesEscolhido)
    val atual = mes == YearMonth.now()
    var despesas by remember { mutableStateOf(despesasDoMes(contexto, mes).asReversed()) }
    val primeiro = remember { primeiroMes(contexto) }
    var repetidas by remember { mutableStateOf(seriesAtivas(contexto)) }
    fun mudarMes(novo: YearMonth) {
        mesEscolhido = novo.toString()
        despesas = despesasDoMes(contexto, novo).asReversed()
    }
    var futuras by remember { mutableStateOf(despesasFuturas(contexto)) }
    var escolhida by remember { mutableStateOf<Despesa?>(null) }
    val hoje = LocalDate.now()
    fun atualizar() {
        despesas = despesasDoMes(contexto, mes).asReversed()
        futuras = despesasFuturas(contexto)
        repetidas = seriesAtivas(contexto)
        escolhida = null
    }
    val total = despesas.sumOf { it.centavos }
    val pago = despesas.filter { it.pagaEm != null }.sumOf { it.centavos }
    var renda by remember { mutableStateOf(rendaMensal(contexto)) }
    var editandoRenda by rememberSaveable { mutableStateOf(false) }
    val usado = if (renda > 0) total.toFloat() / renda else 0f

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        LazyColumn(
            Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    Modifier.fillMaxWidth().padding(top = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Koru Despesas",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text("por Koru Studios", style = MaterialTheme.typography.bodySmall)
                    }
                    TextButton(onClick = aoAbrirConfiguracoes) { Text("Ajustes") }
                }
            }
            item {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    TextButton(
                        enabled = mes > primeiro,
                        onClick = { mudarMes(mes.minusMonths(1)) },
                        modifier = Modifier.semantics { contentDescription = "Mês anterior" }
                    ) { Text("◀") }
                    Text(
                        nomeDoMes(mes),
                        Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.titleMedium
                    )
                    TextButton(
                        enabled = !atual,
                        onClick = { mudarMes(mes.plusMonths(1)) },
                        modifier = Modifier.semantics { contentDescription = "Próximo mês" }
                    ) { Text("▶") }
                }
            }
            if (atual) item {
                Resumo(
                    "Renda do mês", renda.takeIf { it > 0 }, MaterialTheme.colorScheme.primary,
                    if (renda > 0) "Toque para alterar" else "Toque para informar",
                    aoTocar = { editandoRenda = true }
                )
            }
            item {
                Resumo(
                    "Total de despesas", total, MaterialTheme.colorScheme.secondary,
                    "Pago: ${reaisDe(pago)}  •  A pagar: ${reaisDe(total - pago)}"
                )
            }
            if (atual) item {
                Resumo("Sobrou", (renda - total).takeIf { renda > 0 }, MaterialTheme.colorScheme.tertiary)
            }
            if (atual) item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        if (renda > 0) "${(usado * 100).roundToInt()}% da renda usada neste mês"
                        else "Toque em Renda do mês para informar"
                    )
                    LinearProgressIndicator(
                        progress = { usado.coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(10.dp)
                    )
                }
            }
            item { Text(if (atual) "Últimas despesas" else "Despesas do mês", style = MaterialTheme.typography.titleMedium) }
            item {
                Text(
                    if (!atual && despesas.isEmpty()) "Nenhuma despesa neste mês"
                    else if (atual && despesas.isEmpty() && futuras.isEmpty()) "Nenhuma despesa ainda"
                    else "Toque em uma despesa para pagar, editar ou apagar",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            items(despesas) { despesa -> LinhaDespesa(despesa, hoje, despesa.serie in repetidas) { escolhida = despesa } }
            if (atual && futuras.isNotEmpty()) {
                item { Text("Próximos meses", style = MaterialTheme.typography.titleMedium) }
                items(futuras) { despesa -> LinhaDespesa(despesa, hoje, despesa.serie in repetidas) { escolhida = despesa } }
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { aoAbrirPdf(mesEscolhido) }, modifier = Modifier.weight(1f)) {
                Text("📄 PDF do Mês")
            }
            OutlinedButton(onClick = aoAbrirMeta, modifier = Modifier.weight(1f)) { Text("🎯 Meta") }
        }
        Button(
            onClick = aoCriarDespesa,
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) { Text("➕ Nova Despesa", style = MaterialTheme.typography.titleMedium) }
        // Espaço para ninguém tocar no anúncio sem querer.
        Spacer(Modifier.height(16.dp))
        Banner()
    }

    if (editandoRenda) {
        EditarRenda(
            atual = renda,
            aoSalvar = {
                salvarRenda(contexto, it)
                renda = it
                editandoRenda = false
            },
            aoFechar = { editandoRenda = false }
        )
    }

    escolhida?.let { despesa ->
        AlertDialog(
            onDismissRequest = { escolhida = null },
            title = { Text(despesa.descricao) },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(reaisDe(despesa.centavos), style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = {
                            alternarPagamento(contexto, despesa)
                            atualizar()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(if (despesa.pagaEm == null) "Marcar como paga" else "Desfazer pagamento") }
                    OutlinedButton(
                        onClick = {
                            escolhida = null
                            aoEditar(posicaoDe(contexto, despesa))
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Editar") }
                    if (despesa.serie in repetidas) {
                        TextButton(
                            onClick = {
                                pararRepeticao(contexto, despesa)
                                atualizar()
                            }
                        ) { Text("Parar de repetir") }
                    }
                    TextButton(
                        onClick = {
                            excluirDespesa(contexto, despesa)
                            atualizar()
                        }
                    ) { Text("Apagar", color = MaterialTheme.colorScheme.error) }
                }
            },
            confirmButton = { TextButton(onClick = { escolhida = null }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun LinhaDespesa(despesa: Despesa, hoje: LocalDate, repete: Boolean, aoTocar: () -> Unit) {
    val estado = situacao(despesa, hoje)
    val data = when (estado) {
        Situacao.PAGA -> "Paga em ${despesa.pagaEm?.format(DIA_MES)}"
        Situacao.PENDENTE -> "Vence ${despesa.vencimento.format(DIA_MES)}"
        Situacao.ATRASADA -> "Atrasada - venceu ${despesa.vencimento.format(DIA_MES)}"
    }
    Column(Modifier.clickable(onClick = aoTocar)) {
        Row(
            Modifier.fillMaxWidth().padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(despesa.descricao)
                Text(
                    "${estado.icone} $data" + if (repete) "  🔁" else "",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (estado == Situacao.ATRASADA) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(reaisDe(despesa.centavos), fontWeight = FontWeight.SemiBold)
        }
        HorizontalDivider()
    }
}

@Composable
private fun EditarRenda(atual: Long, aoSalvar: (Long) -> Unit, aoFechar: () -> Unit) {
    var texto by rememberSaveable {
        mutableStateOf(if (atual == 0L) "" else "%d,%02d".format(atual / 100, atual % 100))
    }
    // Campo vazio apaga a renda.
    val centavos = if (texto.isBlank()) 0L else lerRenda(texto)
    AlertDialog(
        onDismissRequest = aoFechar,
        title = { Text("Renda mensal") },
        text = {
            OutlinedTextField(
                value = texto,
                onValueChange = { texto = it },
                prefix = { Text("R$ ") },
                isError = centavos == null,
                supportingText = { if (centavos == null) Text("Digite um valor como 3000 ou 3000,50") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(enabled = centavos != null, onClick = { centavos?.let(aoSalvar) }) { Text("Salvar") }
        },
        dismissButton = { TextButton(onClick = aoFechar) { Text("Cancelar") } }
    )
}

/** Cartão de valor; com valor nulo, o campo fica vazio. */
@Composable
private fun Resumo(
    titulo: String,
    centavos: Long?,
    cor: Color,
    detalhe: String? = null,
    aoTocar: (() -> Unit)? = null
) =
    Card(Modifier.fillMaxWidth().then(if (aoTocar != null) Modifier.clickable(onClick = aoTocar) else Modifier)) {
        Column(Modifier.padding(16.dp)) {
            Text(titulo, style = MaterialTheme.typography.labelLarge)
            Text(
                centavos?.let(::reaisDe) ?: "—",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = cor
            )
            detalhe?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
        }
    }

fun nomeDoMes(mes: YearMonth): String =
    mes.format(DateTimeFormatter.ofPattern("MMMM 'de' yyyy", Locale.forLanguageTag("pt-BR")))
        .replaceFirstChar { it.uppercase() }
