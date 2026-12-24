package com.korustudios.despesas

import android.content.Context
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning

/** Abre o leitor do Google (QR e código de barras de boleto). Não pede permissão de câmera. */
fun abrirLeitor(contexto: Context, aoLer: (String) -> Unit, aoFalhar: () -> Unit) {
    val opcoes = GmsBarcodeScannerOptions.Builder()
        .setBarcodeFormats(Barcode.FORMAT_QR_CODE, Barcode.FORMAT_ITF)
        .enableAutoZoom()
        .build()
    GmsBarcodeScanning.getClient(contexto, opcoes).startScan()
        .addOnSuccessListener { aoLer(it.rawValue.orEmpty()) }
        .addOnFailureListener { aoFalhar() }
}
