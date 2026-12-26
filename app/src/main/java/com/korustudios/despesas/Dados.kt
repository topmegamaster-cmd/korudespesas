package com.korustudios.despesas

import java.util.UUID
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
    val pagaEm: LocalDate? = null,
    // Liga as contas que repetem todo mês; vazio nas demais.
    val serie: String = ""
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

private fun ler(contexto: Context): List<Despesa> {
    val texto = preferencias(contexto).getString("despesas", null) ?: return emptyList()
    val lista = JSONArray(texto)
    return List(lista.length()) { i ->
        val o = lista.getJSONObject(i)
        Despesa(
            o.getString("descricao"), o.getString("categoria"), o.getLong("centavos"),
            o.getString("pagamento"), LocalDate.parse(o.getString("vencimento")),
            LocalDate.parse(o.getString("criada")),
            o.optString("pagaEm").takeIf { it.isNotEmpty() }?.let { LocalDate.parse(it) },
            o.optString("serie")
        )
    }
}

private fun gravar(contexto: Context, despesas: List<Despesa>, series: Collection<Serie>? = null) {
    val lista = JSONArray()
    despesas.forEach {
        lista.put(
            JSONObject()
                .put("descricao", it.descricao).put("categoria", it.categoria)
                .put("centavos", it.centavos).put("pagamento", it.pagamento)
                .put("vencimento", it.vencimento.toString()).put("criada", it.criada.toString())
                .putOpt("pagaEm", it.pagaEm?.toString())
                .put("serie", it.serie)
        )
    }
    val edicao = preferencias(contexto).edit().putString("despesas", lista.toString())
    if (series != null) {
        val modelos = JSONArray()
        series.forEach {
            modelos.put(
                JSONObject()
                    .put("id", it.id).put("dia", it.dia).put("proximo", it.proximo.toString())
                    .put("descricao", it.descricao).put("categoria", it.categoria)
                    .put("centavos", it.centavos).put("pagamento", it.pagamento)
            )
        }
        edicao.putString("series", modelos.toString())
    }
    edicao.apply()
}

private fun lerSeries(contexto: Context): Map<String, Serie> {
    val lista = JSONArray(preferencias(contexto).getString("series", "[]"))
    return List(lista.length()) { i ->
        val o = lista.getJSONObject(i)
        Serie(
            o.getString("id"), o.getInt("dia"), YearMonth.parse(o.getString("proximo")),
            o.getString("descricao"), o.getString("categoria"), o.getLong("centavos"),
            o.getString("pagamento")
        )
    }.associateBy { it.id }
}

/** Lê as despesas, criando antes as contas repetidas que já estão na hora. */
private fun carregarTodas(contexto: Context): List<Despesa> {
    val todas = ler(contexto)
    val hoje = LocalDate.now()
    val geradas = lerSeries(contexto).values.map { gerar(it, hoje) }
    val novas = geradas.flatMap { it.first }
    if (novas.isEmpty()) return todas
    return (todas + novas).also { gravar(contexto, it, geradas.map { par -> par.second }) }
}

fun seriesAtivas(contexto: Context): Set<String> = lerSeries(contexto).keys

/** Contas em aberto da mesma série que vencem depois desta. */
private fun posterior(outra: Despesa, base: Despesa) =
    outra.serie == base.serie && outra.pagaEm == null && outra.vencimento > base.vencimento

/** Para de repetir e apaga as contas futuras em aberto. Esta continua na lista. */
fun pararRepeticao(contexto: Context, despesa: Despesa) {
    val todas = carregarTodas(contexto).filterNot { posterior(it, despesa) }
    gravar(contexto, todas, (lerSeries(contexto) - despesa.serie).values)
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

/** Apaga só uma despesa (se houver iguais, só a primeira). */
fun excluirDespesa(contexto: Context, despesa: Despesa) =
    gravar(contexto, carregarTodas(contexto) - despesa)

/** Posição na lista gravada, usada para editar. Devolve -1 se não existir. */
fun posicaoDe(contexto: Context, despesa: Despesa): Int = carregarTodas(contexto).indexOf(despesa)

fun despesaEm(contexto: Context, posicao: Int): Despesa? = carregarTodas(contexto).getOrNull(posicao)

/**
 * Grava uma despesa nova (posição -1) ou editada. Numa conta que repete, a mudança vale para ela
 * e para as seguintes que ainda não foram pagas.
 */
fun salvarDespesa(contexto: Context, despesa: Despesa, repete: Boolean = false, posicao: Int = -1) {
    val todas = carregarTodas(contexto).toMutableList()
    val series = lerSeries(contexto).toMutableMap()
    val anterior = todas.getOrNull(posicao)
    val ativa = anterior?.let { series[it.serie] }
    val id = if (repete) ativa?.id ?: UUID.randomUUID().toString() else ""
    val nova = despesa.copy(serie = id)
    if (anterior == null) todas.add(nova) else todas[posicao] = nova

    if (repete) {
        // Se a data não mudou, mantém o dia da série (ex.: 31 mesmo num mês de 30).
        val dia = if (ativa != null && anterior.vencimento == nova.vencimento) ativa.dia
        else nova.vencimento.dayOfMonth
        val proximo = ativa?.proximo
            ?: maxOf(YearMonth.from(nova.vencimento).plusMonths(1), YearMonth.now())
        series[id] = Serie(
            id, dia, proximo, nova.descricao, nova.categoria, nova.centavos, nova.pagamento
        )
        if (ativa != null) todas.replaceAll {
            if (!posterior(it, anterior)) it else it.copy(
                descricao = nova.descricao, categoria = nova.categoria, centavos = nova.centavos,
                pagamento = nova.pagamento, vencimento = diaNoMes(YearMonth.from(it.vencimento), dia)
            )
        }
    } else if (ativa != null) {
        series.remove(ativa.id)
        todas.removeAll { posterior(it, anterior) }
    }
    gravar(contexto, todas, series.values)
    // Cria já a conta do mês que vem.
    carregarTodas(contexto)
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
