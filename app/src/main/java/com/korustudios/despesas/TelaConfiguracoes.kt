package com.korustudios.despesas

import android.app.Activity
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

private const val PRIVACIDADE =
    "Suas despesas e sua renda ficam gravadas neste aparelho. O app não as envia " +
        "para a Koru Studios. Os anúncios são do Google AdMob, que pode coletar o identificador " +
        "de publicidade e dados do aparelho. Se o backup do Android estiver ativado, elas podem ser incluídas nele. " +
        "O PDF só sai do app quando você salva, imprime ou compartilha. " +
        "A foto da conta é lida no aparelho e apagada em seguida. O leitor de texto do Google " +
        "(ML Kit) pode enviar ao Google dados técnicos de uso."

@Composable
fun TelaConfiguracoes(aoVoltar: () -> Unit) {
    val contexto = LocalContext.current
    var renda by rememberSaveable {
        val atual = rendaMensal(contexto)
        mutableStateOf(if (atual == 0L) "" else "%d,%02d".format(atual / 100, atual % 100))
    }
    var janela by rememberSaveable { mutableStateOf("") }
    fun avisar(texto: String) = Toast.makeText(contexto, texto, Toast.LENGTH_SHORT).show()

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TextButton(onClick = aoVoltar, modifier = Modifier.align(Alignment.Start)) { Text("Voltar") }
        Text("Configurações", style = MaterialTheme.typography.titleLarge)
        OutlinedTextField(
            value = renda,
            onValueChange = { renda = it },
            label = { Text("Renda mensal") },
            prefix = { Text("R$ ") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                val centavos = lerRenda(renda)
                if (centavos == null) {
                    avisar("Digite um valor como 3000 ou 3000,50")
                } else {
                    salvarRenda(contexto, centavos)
                    avisar("Renda salva!")
                }
            }
        ) { Text("Salvar renda") }
        OutlinedButton(onClick = { avisar("Em breve") }, modifier = Modifier.fillMaxWidth()) {
            Text("Remover anúncios")
        }
        OutlinedButton(onClick = { janela = "privacidade" }, modifier = Modifier.fillMaxWidth()) {
            Text("Privacidade")
        }
        val tela = contexto as? Activity
        if (tela != null && Anuncios.precisaDeOpcoesDePrivacidade(tela)) {
            OutlinedButton(
                onClick = { Anuncios.abrirOpcoesDePrivacidade(tela) },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Privacidade dos anúncios") }
        }
        OutlinedButton(onClick = { janela = "excluir" }, modifier = Modifier.fillMaxWidth()) {
            Text("Excluir meus dados", color = MaterialTheme.colorScheme.error)
        }
        OutlinedButton(onClick = { janela = "sobre" }, modifier = Modifier.fillMaxWidth()) {
            Text("Sobre Koru Despesas")
        }
    }

    when (janela) {
        "privacidade" -> Aviso("Privacidade", PRIVACIDADE) { janela = "" }
        "sobre" -> {
            val versao = contexto.packageManager.getPackageInfo(contexto.packageName, 0).versionName
            Aviso("Koru Despesas", "Versão $versao\npor Koru Studios") { janela = "" }
        }
        "excluir" -> AlertDialog(
            onDismissRequest = { janela = "" },
            title = { Text("Excluir meus dados?") },
            text = { Text("As despesas e a renda serão apagadas. Não dá para desfazer.") },
            confirmButton = {
                TextButton(onClick = {
                    janela = ""
                    excluirDados(contexto)
                    avisar("Dados excluídos")
                    aoVoltar()
                }) { Text("Excluir", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { janela = "" }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun Aviso(titulo: String, texto: String, aoFechar: () -> Unit) =
    AlertDialog(
        onDismissRequest = aoFechar,
        title = { Text(titulo) },
        text = { Text(texto) },
        confirmButton = { TextButton(onClick = aoFechar) { Text("Fechar") } }
    )
