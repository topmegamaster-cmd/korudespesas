package com.korustudios.despesas

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.io.File

private fun arquivoDaFoto(contexto: Context) = File(contexto.cacheDir, "fotos/conta.jpg")

/** Endereço onde a câmera do celular vai gravar a foto. */
fun enderecoDaFoto(contexto: Context): Uri {
    val arquivo = arquivoDaFoto(contexto)
    arquivo.parentFile?.mkdirs()
    return FileProvider.getUriForFile(contexto, "${contexto.packageName}.arquivos", arquivo)
}

fun apagarFoto(contexto: Context) {
    arquivoDaFoto(contexto).delete()
}

/** Lê o texto da imagem no próprio aparelho. */
fun reconhecer(imagem: InputImage, aoLer: (List<Trecho>) -> Unit, aoFalhar: () -> Unit) {
    val leitor = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    leitor.process(imagem)
        .addOnSuccessListener { texto ->
            aoLer(texto.textBlocks.flatMap { it.lines }.mapNotNull { linha ->
                linha.boundingBox?.let { Trecho(linha.text, it.left, it.top, it.right, it.bottom) }
            })
        }
        .addOnFailureListener { aoFalhar() }
        .addOnCompleteListener { leitor.close() }
}

fun lerFoto(contexto: Context, aoLer: (ContaLida) -> Unit, aoFalhar: () -> Unit) {
    val imagem = runCatching { InputImage.fromFilePath(contexto, enderecoDaFoto(contexto)) }.getOrNull()
    if (imagem == null) {
        apagarFoto(contexto)
        aoFalhar()
        return
    }
    reconhecer(
        imagem,
        aoLer = {
            apagarFoto(contexto)
            aoLer(lerConta(it))
        },
        aoFalhar = {
            apagarFoto(contexto)
            aoFalhar()
        }
    )
}
