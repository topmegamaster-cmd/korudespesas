package com.korustudios.despesas

import java.text.Normalizer
import java.time.LocalDate
import kotlin.math.abs
import kotlin.math.min

/** Uma linha de texto da foto, com a posição dela. */
data class Trecho(val texto: String, val esquerda: Int, val topo: Int, val direita: Int, val base: Int)

/** O que foi achado na foto. Nulo quer dizer que a pessoa precisa preencher. */
data class ContaLida(val centavos: Long?, val vencimento: LocalDate?)

private val DATA = Regex("""(?<!\d)(\d{2})[/.](\d{2})[/.](\d{4}|\d{2})(?!\d)""")
private val DINHEIRO = Regex("""(?<![\d.,])(\d{1,3}(?:\.\d{3})+|\d{1,7}),(\d{2})(?![\d.,%])""")

// Da mais confiável para a menos.
private val ROTULOS_VALOR = listOf(
    "total a pagar", "valor a pagar", "valor do documento", "valor cobrado", "valor total", "total"
)

private fun simples(texto: String) =
    Normalizer.normalize(texto, Normalizer.Form.NFD).replace(Regex("""\p{Mn}"""), "").lowercase()

private fun datas(texto: String): List<LocalDate> = DATA.findAll(texto).mapNotNull {
    val (dia, mes, ano) = it.destructured
    val completo = if (ano.length == 2) 2000 + ano.toInt() else ano.toInt()
    runCatching { LocalDate.of(completo, mes.toInt(), dia.toInt()) }.getOrNull()
}.toList()

private fun valores(texto: String): List<Long> = DINHEIRO.findAll(texto).map {
    val (reais, centavos) = it.destructured
    reais.replace(".", "").toLong() * 100 + centavos.toLong()
}.filter { it in 1..999_999_999L }.toList()

/** Distância do rótulo até um trecho ao lado (mesma linha) ou logo abaixo; null se estiver longe. */
private fun distancia(rotulo: Trecho, outro: Trecho): Int? {
    val altura = (rotulo.base - rotulo.topo).coerceAtLeast(1)
    val meio = (outro.topo + outro.base) / 2
    if (meio in rotulo.topo..rotulo.base && outro.esquerda >= rotulo.direita - altura) {
        return (outro.esquerda - rotulo.direita).coerceAtLeast(0)
    }
    val abaixo = outro.topo - rotulo.base
    val alinhado = min(rotulo.direita, outro.direita) > maxOf(rotulo.esquerda, outro.esquerda)
    // Quem está abaixo perde para quem está na mesma linha.
    return if (alinhado && abaixo >= -altura / 2 && abaixo <= altura * 3) 10_000 + abs(abaixo) else null
}

private fun <T> pertoDe(trechos: List<Trecho>, rotulo: String, extrair: (String) -> List<T>): T? {
    trechos.filter { rotulo in simples(it.texto) && "subtotal" !in simples(it.texto) }.forEach { marca ->
        extrair(marca.texto).lastOrNull()?.let { return it }
        trechos.filter { it != marca }
            .mapNotNull { t -> extrair(t.texto).firstOrNull()?.let { v -> distancia(marca, t)?.let { it to v } } }
            .minByOrNull { it.first }
            ?.let { return it.second }
    }
    return null
}

fun lerConta(trechos: List<Trecho>): ContaLida {
    val vencimento = listOf("vencimento", "vence", "venc").firstNotNullOfOrNull { pertoDe(trechos, it, ::datas) }
        ?: trechos.flatMap { datas(it.texto) }.distinct().singleOrNull()
    val valor = ROTULOS_VALOR.firstNotNullOfOrNull { pertoDe(trechos, it, ::valores) }
        ?: trechos.filter { "r$" in simples(it.texto) }.flatMap { valores(it.texto) }.maxOrNull()
    return ContaLida(valor, vencimento)
}
