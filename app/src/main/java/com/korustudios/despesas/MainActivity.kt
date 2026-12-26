package com.korustudios.despesas

import java.time.YearMonth
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { KoruTema { App() } }
        Anuncios.iniciar(this)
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
                    aoAbrirPdf = { nav.navigate("PdfDoMes/$it") { launchSingleTop = true } },
                    aoAbrirMeta = { nav.navigate("Meta") { launchSingleTop = true } },
                    aoEditar = { nav.navigate("Editar/$it") { launchSingleTop = true } }
                )
            }
            composable("NovaDespesa") { TelaNovaDespesa { nav.popBackStack("Inicio", false) } }
            composable("Editar/{posicao}") { entrada ->
                val posicao = entrada.arguments?.getString("posicao")?.toIntOrNull() ?: -1
                TelaNovaDespesa(editar = posicao) { nav.popBackStack("Inicio", false) }
            }
            composable("PdfDoMes/{mes}") { entrada ->
                val mes = entrada.arguments?.getString("mes")?.let { YearMonth.parse(it) } ?: YearMonth.now()
                TelaPdf(mes) { nav.popBackStack("Inicio", false) }
            }
            composable("Meta") { TelaMeta { nav.popBackStack("Inicio", false) } }
            composable("Configuracoes") { TelaConfiguracoes { nav.popBackStack("Inicio", false) } }
        }
    }
}
