package com.korustudios.despesas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

private val valoresMensais = listOf(10_000L, 20_000L, 30_000L, 50_000L, 100_000L)
private val metas = listOf("Reserva de emergência", "Viagem", "Moto/Carro", "Casa")
private val prazos = listOf(3, 6, 12, 24)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TelaMeta(aoVoltar: () -> Unit) {
    val contexto = LocalContext.current
    var mensal by rememberSaveable { mutableLongStateOf(0L) }
    var meta by rememberSaveable { mutableStateOf("") }
    var mostrar by rememberSaveable { mutableStateOf(false) }
    var pedindoVideo by rememberSaveable { mutableStateOf(false) }
    var liberado by remember { mutableStateOf(liberadoHoje(contexto, "Meta")) }
    val completo = mensal > 0 && meta.isNotEmpty()

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TextButton(onClick = aoVoltar, modifier = Modifier.align(Alignment.Start)) { Text("Voltar") }
        Text(
            "💰 Quanto vou ter se guardar?",
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center
        )
        Text("Guardar por mês", style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            valoresMensais.forEach {
                FilterChip(selected = mensal == it, onClick = { mensal = it }, label = { Text(reaisDe(it)) })
            }
        }
        Text("Minha meta", style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            metas.forEach {
                FilterChip(selected = meta == it, onClick = { meta = it }, label = { Text(it) })
            }
        }
        Button(
            enabled = completo,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            onClick = {
                liberado = liberadoHoje(contexto, "Meta")
                if (liberado) mostrar = true else pedindoVideo = true
            }
        ) { Text(if (liberado) "✅ Ver minha projeção - Liberado hoje" else "📊 Ver minha projeção - 1 vídeo") }
        if (!completo) Text("Escolha o valor e a meta", style = MaterialTheme.typography.bodySmall)

        if (mostrar && completo) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Meta: $meta", style = MaterialTheme.typography.titleMedium)
                    prazos.forEach { meses ->
                        HorizontalDivider()
                        Text("Você terá ${reaisDe(mensal * meses)} em $meses meses")
                    }
                    Text("Cálculo simples, sem juros.", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }

    if (pedindoVideo) {
        VideoSimulado(
            aoLiberar = {
                liberarHoje(contexto, "Meta")
                liberado = true
                mostrar = true
                pedindoVideo = false
            },
            aoCancelar = { pedindoVideo = false }
        )
    }
}
