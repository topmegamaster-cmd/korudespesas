package com.korustudios.despesas

import java.time.format.DateTimeFormatter
import java.time.ZoneOffset
import java.time.Instant
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DatePicker
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.withFrameNanos
import java.time.LocalDate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.remember
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Button
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private val teclas = listOf(
    listOf("1", "2", "3"),
    listOf("4", "5", "6"),
    listOf("7", "8", "9"),
    listOf(",", "0", "⌫")
)

@Composable
fun TelaNovaDespesa(aoVoltar: () -> Unit) {
    val contexto = LocalContext.current
    var digitado by rememberSaveable { mutableStateOf("") }
    var categoria by rememberSaveable { mutableStateOf("") }
    var pagamento by rememberSaveable { mutableStateOf("") }
    var vencimento by rememberSaveable { mutableStateOf("") }
    var jaPaguei by rememberSaveable { mutableStateOf(false) }
    var lida by rememberSaveable { mutableStateOf("") }
    var salvo by remember { mutableStateOf(false) }
    var abrirCalendario by rememberSaveable { mutableStateOf(false) }
    val rolagem = rememberScrollState()
    var irAoFim by rememberSaveable { mutableStateOf(false) }

    // Quando o código traz tudo, mostra o pagamento e o botão Salvar.
    LaunchedEffect(irAoFim) {
        if (irAoFim) {
            withFrameNanos { }
            rolagem.animateScrollTo(rolagem.maxValue)
            irAoFim = false
        }
    }

    fun avisar(texto: String) = Toast.makeText(contexto, texto, Toast.LENGTH_LONG).show()

    fun preencher(codigo: String) {
        val leitura = lerCodigo(codigo, LocalDate.now())
        if (leitura == null) {
            avisar("Código não reconhecido")
            return
        }
        // O que o código não traz fica como a pessoa deixou.
        val valor = leitura.centavos?.takeIf { it <= 999_999_999L }
        if (valor != null) digitado = "%d,%02d".format(valor / 100, valor % 100)
        if (leitura.categoria.isNotEmpty()) categoria = leitura.categoria
        if (leitura.pagamento.isNotEmpty()) pagamento = leitura.pagamento
        leitura.vencimento?.let { vencimento = it.toString() }
        lida = leitura.descricao
        irAoFim = valor != null && categoria.isNotEmpty()
        avisar(
            if (valor != null) "Valor preenchido. Confira e complete."
            else "Este código não traz o valor. Digite o valor."
        )
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rolagem).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TextButton(onClick = aoVoltar, modifier = Modifier.align(Alignment.Start)) { Text("Voltar") }
        Text("Nova Despesa", style = MaterialTheme.typography.titleLarge)
        Button(
            onClick = {
                abrirLeitor(contexto, ::preencher) {
                    avisar("Não foi possível abrir o leitor. Verifique a internet e tente de novo.")
                }
            },
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) { Text("📷 LER QR OU CÓDIGO DE BARRAS", style = MaterialTheme.typography.titleSmall) }
        Text(
            "Boleto, conta, Pix ou nota - confira antes de salvar",
            style = MaterialTheme.typography.bodySmall
        )
        Text(
            reaisDe(paraCentavos(digitado)),
            style = MaterialTheme.typography.displayMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        teclas.forEach { linha ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                linha.forEach { tecla ->
                    FilledTonalButton(
                        onClick = { digitado = digitar(digitado, tecla) },
                        modifier = Modifier.weight(1f).height(64.dp)
                            .semantics { if (tecla == "⌫") contentDescription = "Apagar" }
                    ) { Text(tecla, style = MaterialTheme.typography.headlineSmall) }
                }
            }
        }
        GradeCategorias(categoria) { categoria = it }
        Opcoes("Pagamento", listOf("Cartão" to "💳 Cartão", "Dinheiro" to "💵 Dinheiro", "Pix" to "⚡ Pix"), pagamento) {
            pagamento = it
        }
        val atalhos = listOf("Hoje", "Amanhã", "Dia 10", "Dia 20")
        // Data escolhida no calendário, guardada como "AAAA-MM-DD".
        val escolhida = vencimento.takeIf { "-" in it }?.let { LocalDate.parse(it) }
        val outro = if (escolhida != null) vencimento else "Outro"
        val rotuloOutro = escolhida?.let {
            val formato = if (it.year == LocalDate.now().year) "dd/MM" else "dd/MM/yy"
            "📅 " + it.format(DateTimeFormatter.ofPattern(formato))
        } ?: "📅 Outro dia"
        Opcoes("Vencimento", atalhos.map { it to it } + (outro to rotuloOutro), vencimento) {
            if (it == outro) abrirCalendario = true else vencimento = it
        }
        FilterChip(
            selected = jaPaguei,
            onClick = { jaPaguei = !jaPaguei },
            label = { Text(if (jaPaguei) "✅ Já paguei" else "Já paguei") },
            modifier = Modifier.align(Alignment.Start)
        )
        Button(
            enabled = !salvo,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            onClick = {
                val centavos = paraCentavos(digitado)
                val falta = when {
                    centavos == 0L -> "Digite o valor"
                    categoria.isEmpty() -> "Escolha a categoria"
                    pagamento.isEmpty() -> "Escolha o pagamento"
                    vencimento.isEmpty() -> "Escolha o vencimento"
                    else -> null
                }
                if (falta != null) {
                    Toast.makeText(contexto, falta, Toast.LENGTH_SHORT).show()
                } else {
                    salvo = true
                    val hoje = LocalDate.now()
                    val descricao = lida.ifEmpty { categoria }
                    salvarDespesa(
                        contexto,
                        Despesa(
                            descricao, categoria, centavos, pagamento,
                            dataDeVencimento(vencimento, hoje), hoje, if (jaPaguei) hoje else null
                        )
                    )
                    Toast.makeText(contexto, "Despesa salva!", Toast.LENGTH_SHORT).show()
                    aoVoltar()
                }
            }
        ) { Text("Salvar Despesa ✓", style = MaterialTheme.typography.titleMedium) }
    }

    if (abrirCalendario) {
        Calendario(
            aoEscolher = {
                vencimento = it.toString()
                abrirCalendario = false
            },
            aoFechar = { abrirCalendario = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Calendario(aoEscolher: (LocalDate) -> Unit, aoFechar: () -> Unit) {
    val estado = rememberDatePickerState()
    DatePickerDialog(
        onDismissRequest = aoFechar,
        confirmButton = {
            TextButton(
                enabled = estado.selectedDateMillis != null,
                onClick = {
                    // O calendário devolve a meia-noite em UTC.
                    estado.selectedDateMillis?.let {
                        aoEscolher(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate())
                    }
                }
            ) { Text("OK") }
        },
        dismissButton = { TextButton(onClick = aoFechar) { Text("Cancelar") } }
    ) { DatePicker(state = estado) }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Opcoes(
    titulo: String,
    opcoes: List<Pair<String, String>>,
    selecionada: String,
    aoSelecionar: (String) -> Unit
) {
    Column(Modifier.fillMaxWidth()) {
        Text(titulo, style = MaterialTheme.typography.titleMedium)
        FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            opcoes.forEach { (valor, rotulo) ->
                FilterChip(
                    selected = valor == selecionada,
                    onClick = { aoSelecionar(valor) },
                    label = { Text(rotulo) }
                )
            }
        }
    }
}
