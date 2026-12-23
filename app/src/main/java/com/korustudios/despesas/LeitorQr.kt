package com.korustudios.despesas

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class LeituraSimulada(val descricao: String, val valor: String, val categoria: String, val vencimento: String)

@Composable
fun LeitorQrSimulado(aoLer: (LeituraSimulada) -> Unit, aoFechar: () -> Unit) {
    BackHandler(onBack = aoFechar)
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Câmera simulada", style = MaterialTheme.typography.titleLarge)
        Box(
            Modifier.size(240.dp).border(4.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(24.dp)),
            contentAlignment = Alignment.Center
        ) { Text("Moldura do scanner") }
        Button(
            onClick = { aoLer(LeituraSimulada("Nota do Mercado", "342,50", "Mercado", "")) },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Simular Nota do Mercado") }
        Button(
            onClick = { aoLer(LeituraSimulada("Conta de Luz", "189,90", "Luz", "Dia 15")) },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Simular Conta de Luz") }
        TextButton(onClick = aoFechar) { Text("Fechar") }
    }
}
