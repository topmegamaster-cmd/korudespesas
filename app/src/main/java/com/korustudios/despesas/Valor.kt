package com.korustudios.despesas

import java.text.NumberFormat
import java.util.Locale

private const val MAX_INTEIROS = 7 // até R$ 9.999.999,99

/** Aplica uma tecla ao texto digitado. Teclas: "0" a "9", "," e "⌫". */
fun digitar(atual: String, tecla: String): String = when {
    tecla == "⌫" -> atual.dropLast(1)
    tecla == "," -> if ("," in atual) atual else atual.ifEmpty { "0" } + ","
    "," in atual -> if (atual.substringAfter(",").length < 2) atual + tecla else atual
    atual == "0" -> tecla
    atual.length < MAX_INTEIROS -> atual + tecla
    else -> atual
}

/** Converte o texto digitado em centavos: "12,5" vira 1250. */
fun paraCentavos(texto: String): Long {
    val inteiros = texto.substringBefore(",").toLongOrNull() ?: 0L
    val decimais = texto.substringAfter(",", "").padEnd(2, '0').toLong()
    return inteiros * 100 + decimais
}

fun reaisDe(centavos: Long): String =
    NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR")).format(centavos / 100.0)
