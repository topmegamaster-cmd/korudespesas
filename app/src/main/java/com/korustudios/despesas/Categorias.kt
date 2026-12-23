package com.korustudios.despesas

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

private val categorias = listOf(
    "Aluguel" to "🏠", "Luz" to "💡", "Água" to "💧",
    "Telefone" to "📱", "Internet" to "🌐", "Gás" to "🔥",
    "Mercado" to "🛒", "Transporte" to "🚌", "Saúde" to "💊",
    "Lazer" to "🎉", "Roupas" to "👕", "Pet" to "🐾",
    "Escola" to "📚", "Lanche" to "🍔", "Outros" to "📦"
)

@Composable
fun GradeCategorias(selecionada: String, aoSelecionar: (String) -> Unit) {
    val cores = MaterialTheme.colorScheme
    val gradiente = Brush.linearGradient(listOf(cores.primary, cores.secondary, cores.tertiary))

    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Categoria", style = MaterialTheme.typography.titleMedium)
        categorias.chunked(3).forEach { linha ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                linha.forEach { (nome, icone) ->
                    val marcada = nome == selecionada
                    Box(
                        Modifier
                            .weight(1f)
                            .height(80.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (marcada) gradiente else SolidColor(cores.surfaceVariant))
                            .selectable(selected = marcada, role = Role.RadioButton) { aoSelecionar(nome) }
                            .padding(4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "$icone\n$nome" + if (marcada) " ✓" else "",
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (marcada) FontWeight.Bold else FontWeight.Normal,
                            color = if (marcada) Color.White else cores.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
