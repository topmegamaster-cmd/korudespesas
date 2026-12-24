package com.korustudios.despesas

import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.abs

/** O que foi possível tirar do código. Campos vazios ou nulos ficam para a pessoa completar. */
data class Leitura(
    val descricao: String,
    val centavos: Long? = null,
    val vencimento: LocalDate? = null,
    val categoria: String = "",
    val pagamento: String = ""
)

/** Entende boleto, conta de consumo, QR Pix e QR de nota fiscal. Devolve null se não reconhecer. */
fun lerCodigo(codigo: String, hoje: LocalDate): Leitura? {
    val texto = codigo.trim()
    return when {
        texto.length == 44 && texto.all { it in '0'..'9' } ->
            if (texto[0] == '8') contaDeConsumo(texto) else boleto(texto, hoje)
        texto.startsWith("000201") -> qrPix(texto)
        texto.startsWith("http", ignoreCase = true) && Regex("""\d{44}""").containsMatchIn(texto) ->
            Leitura("Nota fiscal")
        else -> null
    }
}

// Soma do módulo 11, com pesos de 2 a 9 a partir da direita.
private fun somaComPesos(digitos: String) =
    digitos.reversed().mapIndexed { i, c -> c.digitToInt() * (2 + i % 8) }.sum()

private fun modulo10(digitos: String): Int {
    val soma = digitos.reversed().mapIndexed { i, c ->
        val produto = c.digitToInt() * (if (i % 2 == 0) 2 else 1)
        produto / 10 + produto % 10
    }.sum()
    return (10 - soma % 10) % 10
}

private fun boleto(codigo: String, hoje: LocalDate): Leitura? {
    val calculado = (11 - somaComPesos(codigo.removeRange(4, 5)) % 11).let { if (it >= 10) 1 else it }
    if (calculado != codigo[4].digitToInt()) return null
    val fator = codigo.substring(5, 9).toLong()
    // O fator de vencimento voltou a 1000 em 22/02/2025: fica a data mais próxima de hoje.
    val vencimento = if (fator == 0L) null else listOf(
        LocalDate.of(1997, 10, 7).plusDays(fator),
        LocalDate.of(2025, 2, 22).plusDays(fator - 1000)
    ).minBy { abs(ChronoUnit.DAYS.between(hoje, it)) }
    return Leitura("Boleto", codigo.substring(9, 19).toLong().takeIf { it > 0 }, vencimento)
}

private fun contaDeConsumo(codigo: String): Leitura? {
    val tipo = codigo[2]
    val semDigito = codigo.removeRange(3, 4)
    val calculado = when (tipo) {
        '6', '8' -> modulo10(semDigito)
        '7', '9' -> (somaComPesos(semDigito) % 11).let { if (it < 2) 0 else if (it == 10) 1 else 11 - it }
        else -> return null
    }
    if (calculado != codigo[3].digitToInt()) return null
    // Só os tipos 6 e 8 trazem o valor em reais.
    val centavos = if (tipo == '6' || tipo == '8') codigo.substring(4, 15).toLong().takeIf { it > 0 } else null
    return when (codigo[1]) {
        '2' -> Leitura("Conta de água", centavos, categoria = "Água")
        '3' -> Leitura("Conta de luz ou gás", centavos)
        '4' -> Leitura("Conta de telefone ou internet", centavos)
        else -> Leitura("Conta", centavos)
    }
}

private fun qrPix(codigo: String): Leitura? {
    // Formato: identificador (2), tamanho (2) e valor.
    val campos = mutableMapOf<String, String>()
    var i = 0
    while (i + 4 <= codigo.length) {
        val tamanho = codigo.substring(i + 2, i + 4).toIntOrNull() ?: return null
        if (i + 4 + tamanho > codigo.length) return null
        campos[codigo.substring(i, i + 2)] = codigo.substring(i + 4, i + 4 + tamanho)
        i += 4 + tamanho
    }
    if (campos["26"]?.contains("br.gov.bcb.pix", ignoreCase = true) != true) return null
    val centavos = campos["54"]?.toBigDecimalOrNull()?.movePointRight(2)?.toLong()?.takeIf { it > 0 }
    val nome = campos["59"]?.trim().orEmpty()
    return Leitura(nome.ifEmpty { "Pix" }, centavos, pagamento = "Pix")
}
