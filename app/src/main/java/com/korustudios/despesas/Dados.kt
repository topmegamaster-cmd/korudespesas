package com.korustudios.despesas

import android.content.Context
import java.io.File
import java.time.LocalDate
import java.time.YearMonth
import org.json.JSONArray
import org.json.JSONObject

data class Despesa(
    val descricao: String,
    val categoria: String,
    val centavos: Long,
    val pagamento: String,
    val vencimento: LocalDate,
    val criada: LocalDate,
    val pagaEm: LocalDate? = null
)

enum class Situacao(val icone: String, val nome: String) {
    PAGA("✅", "Paga"), PENDENTE("⏳", "Pendente"), ATRASADA("⚠️", "Atrasada")
}

fun situacao(despesa: Despesa, hoje: LocalDate): Situacao = when {
    despesa.pagaEm != null -> Situacao.PAGA
    despesa.vencimento < hoje -> Situacao.ATRASADA
    else -> Situacao.PENDENTE
}

/** Paga conta no mês do pagamento; pendente, no do vencimento; atrasada fica no mês atual. */
fun mesDaDespesa(despesa: Despesa, hoje: LocalDate): YearMonth =
    despesa.pagaEm?.let { YearMonth.from(it) }
        ?: maxOf(YearMonth.from(despesa.vencimento), YearMonth.from(hoje))

// Renda de exemplo até a pessoa informar a dela em Configurações.
const val RENDA_EXEMPLO = 300_000L

/** "Hoje", "Amanhã", "Dia N" ou uma data "AAAA-MM-DD" do calendário. Se o dia N já passou, vale o do mês seguinte. */
fun dataDeVencimento(opcao: String, hoje: LocalDate): LocalDate = when (opcao) {
    "Hoje" -> hoje
    "Amanhã" -> hoje.plusDays(1)
    else -> if (!opcao.startsWith("Dia ")) LocalDate.parse(opcao) else {
        val dia = opcao.removePrefix("Dia ").toInt()
        val mes = if (dia < hoje.dayOfMonth) hoje.plusMonths(1) else hoje
        mes.withDayOfMonth(dia)
    }
}

private fun preferencias(contexto: Context) =
    contexto.getSharedPreferences("koru", Context.MODE_PRIVATE)

private fun carregarTodas(contexto: Context): List<Despesa> {
    val texto = preferencias(contexto).getString("despesas", null) ?: return emptyList()
    val lista = JSONArray(texto)
    return List(lista.length()) { i ->
        val o = lista.getJSONObject(i)
        Despesa(
            o.getString("descricao"), o.getString("categoria"), o.getLong("centavos"),
            o.getString("pagamento"), LocalDate.parse(o.getString("vencimento")),
            LocalDate.parse(o.getString("criada")),
            o.optString("pagaEm").takeIf { it.isNotEmpty() }?.let { LocalDate.parse(it) }
        )
    }
}

private fun gravar(contexto: Context, despesas: List<Despesa>) {
    val lista = JSONArray()
    despesas.forEach {
        lista.put(
            JSONObject()
                .put("descricao", it.descricao).put("categoria", it.categoria)
                .put("centavos", it.centavos).put("pagamento", it.pagamento)
                .put("vencimento", it.vencimento.toString()).put("criada", it.criada.toString())
                .putOpt("pagaEm", it.pagaEm?.toString())
        )
    }
    preferencias(contexto).edit().putString("despesas", lista.toString()).apply()
}

fun despesasDoMes(contexto: Context, mes: YearMonth = YearMonth.now()): List<Despesa> {
    val hoje = LocalDate.now()
    return carregarTodas(contexto).filter { mesDaDespesa(it, hoje) == mes }
}

/** Até onde dá para voltar: 12 meses, ou o mês da despesa mais antiga, se for antes. */
fun primeiroMes(contexto: Context): YearMonth {
    val hoje = LocalDate.now()
    val umAnoAtras = YearMonth.from(hoje).minusMonths(12)
    return minOf(carregarTodas(contexto).minOfOrNull { mesDaDespesa(it, hoje) } ?: umAnoAtras, umAnoAtras)
}

/** Contas pendentes que vencem nos próximos meses, da mais próxima para a mais distante. */
fun despesasFuturas(contexto: Context): List<Despesa> {
    val hoje = LocalDate.now()
    return carregarTodas(contexto)
        .filter { mesDaDespesa(it, hoje) > YearMonth.from(hoje) }
        .sortedBy { it.vencimento }
}

/** Marca como paga hoje, ou desfaz o pagamento. */
fun alternarPagamento(contexto: Context, despesa: Despesa) {
    val todas = carregarTodas(contexto).toMutableList()
    val posicao = todas.indexOf(despesa)
    if (posicao < 0) return
    todas[posicao] = despesa.copy(pagaEm = if (despesa.pagaEm == null) LocalDate.now() else null)
    gravar(contexto, todas)
}

fun salvarDespesa(contexto: Context, despesa: Despesa) =
    gravar(contexto, carregarTodas(contexto) + despesa)

/** Apaga só uma despesa (se houver iguais, só a primeira). */
fun excluirDespesa(contexto: Context, despesa: Despesa) =
    gravar(contexto, carregarTodas(contexto) - despesa)

/** Posição na lista gravada, usada para editar. Devolve -1 se não existir. */
fun posicaoDe(contexto: Context, despesa: Despesa): Int = carregarTodas(contexto).indexOf(despesa)

fun despesaEm(contexto: Context, posicao: Int): Despesa? = carregarTodas(contexto).getOrNull(posicao)

fun atualizarDespesa(contexto: Context, posicao: Int, despesa: Despesa) {
    val todas = carregarTodas(contexto).toMutableList()
    if (posicao !in todas.indices) return
    todas[posicao] = despesa
    gravar(contexto, todas)
}

fun rendaMensal(contexto: Context): Long = preferencias(contexto).getLong("renda", RENDA_EXEMPLO)

fun salvarRenda(contexto: Context, centavos: Long) =
    preferencias(contexto).edit().putLong("renda", centavos).apply()

/** Apaga tudo; a renda fica zerada. */
fun excluirDados(contexto: Context) {
    preferencias(contexto).edit().clear().putLong("renda", 0L).apply()
    File(contexto.cacheDir, NOME_PDF).delete()
}

fun liberadoHoje(contexto: Context, acao: String): Boolean =
    preferencias(contexto).getString("video_$acao", null) == LocalDate.now().toString()

fun liberarHoje(contexto: Context, acao: String) =
    preferencias(contexto).edit().putString("video_$acao", LocalDate.now().toString()).apply()
