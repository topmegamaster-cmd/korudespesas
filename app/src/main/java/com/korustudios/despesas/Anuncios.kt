package com.korustudios.despesas

import android.app.Activity
import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform

private const val SALVAMENTOS_POR_ANUNCIO = 4

/** Banner, tela cheia e vídeo premiado do AdMob. */
object Anuncios {
    var liberados by mutableStateOf(false)
        private set
    private var iniciado = false
    private var telaCheia: InterstitialAd? = null
    var premiado: RewardedAd? = null
        private set
    private var carregandoPremiado = false

    /** Pede o consentimento (quando a lei exige) e só então liga os anúncios. */
    fun iniciar(tela: Activity) {
        val consentimento = UserMessagingPlatform.getConsentInformation(tela)
        consentimento.requestConsentInfoUpdate(
            tela,
            ConsentRequestParameters.Builder().build(),
            {
                UserMessagingPlatform.loadAndShowConsentFormIfRequired(tela) {
                    if (consentimento.canRequestAds()) ligar(tela.applicationContext)
                }
            },
            { erro -> Log.w("KORU", "consentimento: ${erro.message}") }
        )
        // Nos testes, o ID de app do Google não tem formulário de consentimento.
        if (BuildConfig.DEBUG || consentimento.canRequestAds()) ligar(tela.applicationContext)
    }

    private fun ligar(contexto: Context) {
        if (iniciado) return
        iniciado = true
        MobileAds.initialize(contexto) {}
        liberados = true
        carregarTelaCheia(contexto)
        carregarPremiado(contexto)
    }

    fun precisaDeOpcoesDePrivacidade(contexto: Context): Boolean =
        UserMessagingPlatform.getConsentInformation(contexto).privacyOptionsRequirementStatus ==
            ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED

    fun abrirOpcoesDePrivacidade(tela: Activity) =
        UserMessagingPlatform.showPrivacyOptionsForm(tela) {}

    private fun carregarTelaCheia(contexto: Context) {
        InterstitialAd.load(
            contexto, BuildConfig.ANUNCIO_TELA_CHEIA, AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(anuncio: InterstitialAd) {
                    telaCheia = anuncio
                }
                override fun onAdFailedToLoad(erro: LoadAdError) {
                    telaCheia = null
                    Log.w("KORU", "tela cheia: ${erro.message}")
                }
            }
        )
    }

    private fun carregarPremiado(contexto: Context) {
        if (premiado != null || carregandoPremiado) return
        carregandoPremiado = true
        RewardedAd.load(
            contexto, BuildConfig.ANUNCIO_PREMIADO, AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(anuncio: RewardedAd) {
                    premiado = anuncio
                    carregandoPremiado = false
                }
                override fun onAdFailedToLoad(erro: LoadAdError) {
                    carregandoPremiado = false
                    Log.w("KORU", "premiado: ${erro.message}")
                }
            }
        )
    }

    /** Conta cada despesa nova e mostra a tela cheia no máximo 1 vez a cada 4. */
    fun aposSalvar(tela: Activity) {
        val guardado = tela.getSharedPreferences("anuncios", Context.MODE_PRIVATE)
        val vezes = guardado.getInt("salvamentos", 0) + 1
        val anuncio = telaCheia
        if (vezes < SALVAMENTOS_POR_ANUNCIO || anuncio == null) {
            guardado.edit().putInt("salvamentos", vezes).apply()
            if (anuncio == null && iniciado) carregarTelaCheia(tela.applicationContext)
            return
        }
        guardado.edit().putInt("salvamentos", 0).apply()
        telaCheia = null
        anuncio.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() = carregarTelaCheia(tela.applicationContext)
        }
        anuncio.show(tela)
    }

    /** Só libera se o vídeo for assistido até ganhar a recompensa. */
    fun mostrarPremiado(tela: Activity, aoGanhar: () -> Unit) {
        val anuncio = premiado
        if (anuncio == null) {
            if (iniciado) carregarPremiado(tela.applicationContext)
            Toast.makeText(
                tela, "Vídeo ainda não disponível. Verifique a internet e tente de novo.",
                Toast.LENGTH_LONG
            ).show()
            return
        }
        premiado = null
        anuncio.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() = carregarPremiado(tela.applicationContext)
            override fun onAdFailedToShowFullScreenContent(erro: AdError) =
                carregarPremiado(tela.applicationContext)
        }
        anuncio.show(tela) { aoGanhar() }
    }
}

@Composable
fun Banner() {
    if (!Anuncios.liberados) return
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val contexto = LocalContext.current
        val largura = maxWidth.value.toInt()
        val anuncio = remember(largura) {
            AdView(contexto).apply {
                adUnitId = BuildConfig.ANUNCIO_BANNER
                setAdSize(AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(contexto, largura))
                loadAd(AdRequest.Builder().build())
            }
        }
        DisposableEffect(anuncio) { onDispose { anuncio.destroy() } }
        AndroidView({ anuncio }, Modifier.fillMaxWidth().height((anuncio.adSize?.height ?: 50).dp))
    }
}
