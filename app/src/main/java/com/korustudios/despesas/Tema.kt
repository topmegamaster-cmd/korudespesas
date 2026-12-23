package com.korustudios.despesas

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Cores = lightColorScheme(
    primary = Color(0xFF8B5CF6),
    secondary = Color(0xFFEC4899),
    tertiary = Color(0xFFF97316),
    background = Color(0xFFFFF7ED),
    surface = Color(0xFFFFF7ED)
)

@Composable
fun KoruTema(conteudo: @Composable () -> Unit) =
    MaterialTheme(colorScheme = Cores, content = conteudo)
