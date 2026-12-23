package com.korustudios.despesas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { KoruTema { App() } }
    }
}

@Composable
fun App() {
    val nav = rememberNavController()
    Scaffold { margem ->
        NavHost(nav, startDestination = "Inicio", modifier = Modifier.padding(margem)) {
            composable("Inicio") {
                TelaInicio(
                    aoCriarDespesa = { nav.navigate("NovaDespesa") { launchSingleTop = true } },
                    aoAbrirConfiguracoes = { nav.navigate("Configuracoes") { launchSingleTop = true } },
                    aoAbrirPdf = { nav.navigate("PdfDoMes") { launchSingleTop = true } },
                    aoAbrirMeta = { nav.navigate("Meta") { launchSingleTop = true } }
                )
            }
            composable("NovaDespesa") { TelaNovaDespesa { nav.popBackStack("Inicio", false) } }
            composable("PdfDoMes") { TelaPdf { nav.popBackStack("Inicio", false) } }
            composable("Meta") { TelaMeta { nav.popBackStack("Inicio", false) } }
            composable("Configuracoes") { TelaSecundaria("Configurações") { nav.popBackStack("Inicio", false) } }
        }
    }
}

@Composable
private fun TelaSecundaria(titulo: String, voltar: () -> Unit) =
    Tela(titulo) { TextButton(onClick = voltar) { Text("Voltar") } }

@Composable
private fun Tela(titulo: String, acoes: @Composable () -> Unit) =
    Column(
        Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(titulo, style = MaterialTheme.typography.headlineMedium)
        acoes()
    }
