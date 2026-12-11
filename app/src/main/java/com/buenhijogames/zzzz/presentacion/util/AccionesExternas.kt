package com.buenhijogames.zzzz.presentacion.util

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.buenhijogames.zzzz.BuildConfig

/**
 * Utilidades para acciones externas: contacto con el desarrollador y valoración en Google Play.
 */
object AccionesExternas {
    const val EMAIL_DESARROLLADOR = "buenhijogames@gmail.com"
    const val URL_VALORAR_APP =
        "https://play.google.com/store/apps/details?id=com.buenhijogames.zzzz&hl=es_419"
    const val URL_DESARROLLADOR =
        "https://play.google.com/store/apps/dev?id=5600754157337799725&utm_source=emea_Med"

    /**
     * Abre la página de la app en Google Play para que el usuario pueda valorarla.
     */
    fun abrirValoracionApp(context: Context): Boolean {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(URL_VALORAR_APP)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        }
    }

    /**
     * Abre el cliente de correo para contactar con el desarrollador.
     * Si no hay cliente de correo disponible, copia el email al portapapeles y llama a [onEmailCopiado].
     */
    fun contactarDesarrollador(
        context: Context,
        asunto: String = "ZzzZ v${BuildConfig.VERSION_NAME}",
        onEmailCopiado: () -> Unit = {}
    ) {
        val uri = Uri.parse(
            "mailto:$EMAIL_DESARROLLADOR?subject=${Uri.encode(asunto)}"
        )
        val intent = Intent(Intent.ACTION_SENDTO, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            copiarAlPortapapeles(context, EMAIL_DESARROLLADOR)
            onEmailCopiado()
        }
    }

    /**
     * Abre la ficha de ZzzZ en Google Play Store (o en el navegador como fallback)
     * para comprobar e instalar actualizaciones disponibles.
     */
    fun buscarActualizaciones(context: Context): Boolean {
        val marketIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("market://details?id=${context.packageName}")
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(marketIntent)
            true
        } catch (_: ActivityNotFoundException) {
            abrirValoracionApp(context)
        }
    }

    /**
     * Abre una URL externa de forma segura.
     */
    fun abrirUrl(context: Context, url: String): Boolean {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        }
    }

    private fun copiarAlPortapapeles(context: Context, texto: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText("email", texto))
    }
}
