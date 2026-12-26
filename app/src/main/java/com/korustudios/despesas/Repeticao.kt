package com.korustudios.despesas

import java.time.LocalDate
import java.time.YearMonth

/** Modelo de uma conta que repete todo mês. */
data class Serie(
    val id: String,
    val dia: Int,
    val proximo: YearMonth,
    val descricao: String,
    val categoria: String,
    val centavos: Long,
    val pagamento: String
)

/** O dia no mês pedido; em meses curtos vale o último dia. */
fun diaNoMes(mes: YearMonth, dia: Int): LocalDate = mes.atDay(minOf(dia, mes.lengthOfMonth()))

/** Cria as contas que faltam, até o mês que vem, e devolve a série já avançada. */
fun gerar(serie: Serie, hoje: LocalDate): Pair<List<Despesa>, Serie> {
    val limite = YearMonth.from(hoje).plusMonths(1)
    val novas = generateSequence(serie.proximo) { it.plusMonths(1) }
        .takeWhile { it <= limite }
        .map {
            Despesa(
                serie.descricao, serie.categoria, serie.centavos, serie.pagamento,
                diaNoMes(it, serie.dia), hoje, null, serie.id
            )
        }
        .toList()
    return novas to serie.copy(proximo = serie.proximo.plusMonths(novas.size.toLong()))
}
