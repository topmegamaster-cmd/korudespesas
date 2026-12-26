package com.korustudios.despesas

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import java.time.format.DateTimeFormatter
import java.time.ZoneOffset
import java.time.Instant
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DatePicker
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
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
fun TelaNovaDespesa(editar: Int = -1, aoVoltar: () -> Unit) {
    val contexto = LocalContext.current
    // Despesa sendo editada; nulo quando é uma nova.
    val original = remember { despesaEm(contexto, editar) }
    var digitado by rememberSaveable {
        mutableStateOf(original?.let { "%d,%02d".format(it.centavos / 100, it.centavos % 100) } ?: "")
    }
    var categoria by rememberSaveable { mutableStateOf(original?.categoria ?: "") }
    var pagamento by rememberSaveable { mutableStateOf(original?.pagamento ?: "") }
    var vencimento by rememberSaveable { mutableStateOf(original?.vencimento?.toString() ?: "") }
    var jaPaguei by rememberSaveable { mutableStateOf(original?.pagaEm != null) }
    var repete by rememberSaveable {
        mutableStateOf(original != null && original.serie in seriesAtivas(contexto))
    }
    var lendo by remember { mutableStateOf(false) }
    var salvo by remember { mutableStateOf(false) }
    var abrirCalendario by rememberSaveable { mutableStateOf(false) }
    val rolagem = rememberScrollState()

    fun avisar(texto: String) = Toast.makeText(contexto, texto, Toast.LENGTH_LONG).show()

    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { tirou ->
        if (!tirou) {
            apagarFoto(contexto)
            return@rememberLauncherForActivityResult
        }
        lendo = true
        lerFoto(
            contexto,
            aoLer = { conta ->
                lendo = false
                conta.centavos?.let { digitado = "%d,%02d".format(it / 100, it % 100) }
                conta.vencimento?.let { vencimento = it.toString() }
                avisar(
                    when {
                        conta.centavos != null && conta.vencimento != null -> "Confira o valor e o vencimento."
                        conta.centavos != null -> "Achei só o valor. Escolha o vencimento."
                        conta.vencimento != null -> "Achei só o vencimento. Digite o valor."
                        else -> "Não consegui ler. Tente outra foto, com boa luz."
                    }
                )
            },
            aoFalhar = {
                lendo = false
                avisar("Não foi possível ler a foto.")
            }
        )
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rolagem).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TextButton(onClick = aoVoltar, modifier = Modifier.align(Alignment.Start)) { Text("Voltar") }
        Text(if (original == null) "Nova Despesa" else "Editar Despesa", style = MaterialTheme.typography.titleLarge)
        Button(
            enabled = !lendo,
            onClick = {
                runCatching { camera.launch(enderecoDaFoto(contexto)) }
                    .onFailure { avisar("Não foi possível abrir a câmera.") }
            },
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Text(
                if (lendo) "Lendo a foto..." else "📷 FOTOGRAFAR CONTA",
                style = MaterialTheme.typography.titleMedium
            )
        }
        Text(
            "Pega o valor e o vencimento - confira antes de salvar",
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
        FilterChip(
            selected = repete,
            onClick = { repete = !repete },
            label = { Text(if (repete) "🔁 Repete todo mês ✓" else "🔁 Repete todo mês") },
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
                    // Ao editar, mantém a data do lançamento, a do pagamento e a descrição.
                    val nova = Despesa(
                        if (original?.categoria == categoria) original.descricao else categoria,
                        categoria, centavos, pagamento,
                        dataDeVencimento(vencimento, hoje), original?.criada ?: hoje,
                        if (jaPaguei) original?.pagaEm ?: hoje else null
                    )
                    salvarDespesa(contexto, nova, repete, if (original == null) -1 else editar)
                    if (original == null) (contexto as? Activity)?.let(Anuncios::aposSalvar)
                    Toast.makeText(
                        contexto,
                        if (original == null) "Despesa salva!" else "Despesa atualizada!",
                        Toast.LENGTH_SHORT
                    ).show()
                    aoVoltar()
                }
            }
        ) { Text(if (original == null) "Salvar Despesa ✓" else "Salvar alterações ✓", style = MaterialTheme.typography.titleMedium) }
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
