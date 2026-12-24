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
    val criada: LocalDate
)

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
            LocalDate.parse(o.getString("criada"))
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
        )
    }
    preferencias(contexto).edit().putString("despesas", lista.toString()).apply()
}

fun despesasDoMes(contexto: Context): List<Despesa> =
    carregarTodas(contexto).filter { YearMonth.from(it.criada) == YearMonth.now() }

fun salvarDespesa(contexto: Context, despesa: Despesa) =
    gravar(contexto, carregarTodas(contexto) + despesa)

/** Apaga só uma despesa (se houver iguais, só a primeira). */
fun excluirDespesa(contexto: Context, despesa: Despesa) =
    gravar(contexto, carregarTodas(contexto) - despesa)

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
