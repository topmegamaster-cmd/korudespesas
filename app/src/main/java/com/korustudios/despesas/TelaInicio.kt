package com.korustudios.despesas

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
fun TelaInicio(aoCriarDespesa: () -> Unit, aoAbrirConfiguracoes: () -> Unit, aoAbrirPdf: () -> Unit, aoAbrirMeta: () -> Unit) {
    val contexto = LocalContext.current
    var despesas by remember { mutableStateOf(despesasDoMes(contexto).asReversed()) }
    var paraApagar by remember { mutableStateOf<Despesa?>(null) }
    val total = despesas.sumOf { it.centavos }
    val renda = remember { rendaMensal(contexto) }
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
            item { Resumo("Renda do mês", renda, MaterialTheme.colorScheme.primary) }
            item { Resumo("Total de despesas", total, MaterialTheme.colorScheme.secondary) }
            item { Resumo("Sobrou", renda - total, MaterialTheme.colorScheme.tertiary) }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        if (renda > 0) "${(usado * 100).roundToInt()}% da renda usada neste mês"
                        else "Informe sua renda em Ajustes"
                    )
                    LinearProgressIndicator(
                        progress = { usado.coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(10.dp)
                    )
                }
            }
            item { Text("Últimas despesas", style = MaterialTheme.typography.titleMedium) }
            item {
                Text(
                    if (despesas.isEmpty()) "Nenhuma despesa ainda" else "Toque em uma despesa para apagar",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            items(despesas) { despesa ->
                Column(Modifier.clickable(onClickLabel = "Apagar") { paraApagar = despesa }) {
                    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                        Text(despesa.descricao, Modifier.weight(1f))
                        Text(reaisDe(despesa.centavos), fontWeight = FontWeight.SemiBold)
                    }
                    HorizontalDivider()
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = aoAbrirPdf, modifier = Modifier.weight(1f)) { Text("📄 PDF do Mês") }
            OutlinedButton(onClick = aoAbrirMeta, modifier = Modifier.weight(1f)) { Text("🎯 Meta") }
        }
        Button(
            onClick = aoCriarDespesa,
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) { Text("➕ Nova Despesa", style = MaterialTheme.typography.titleMedium) }
        Spacer(Modifier.height(16.dp))
    }

    paraApagar?.let { despesa ->
        AlertDialog(
            onDismissRequest = { paraApagar = null },
            title = { Text("Apagar despesa?") },
            text = { Text("${despesa.descricao} - ${reaisDe(despesa.centavos)}") },
            confirmButton = {
                TextButton(onClick = {
                    excluirDespesa(contexto, despesa)
                    despesas = despesasDoMes(contexto).asReversed()
                    paraApagar = null
                }) { Text("Apagar", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { paraApagar = null }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun Resumo(titulo: String, centavos: Long, cor: Color) =
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(titulo, style = MaterialTheme.typography.labelLarge)
            Text(
                reaisDe(centavos),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = cor
            )
        }
    }
