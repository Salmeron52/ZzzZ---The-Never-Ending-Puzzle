package com.buenhijogames.zzzz.presentacion.pantalla.componentes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.buenhijogames.zzzz.dominio.modelo.ModoVisual
import java.text.NumberFormat

/**
 * Tarjetas de puntuación adaptativas que se ajustan a números muy grandes y al modo visual activo.
 */
@Composable
fun TarjetasPuntuacionAdaptativas(
    puntuacion: Long,
    record: Long,
    tituloPuntuacion: String,
    tituloRecord: String,
    modoVisual: ModoVisual,
    esOscuro: Boolean
) {
    val maxDigitos = maxOf(puntuacion.toString().length, record.toString().length)
    val fontSize = when {
        maxDigitos <= 5 -> 20.sp
        maxDigitos <= 7 -> 18.sp
        maxDigitos <= 9 -> 15.sp
        maxDigitos <= 11 -> 13.sp
        else -> 11.sp
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TarjetaPuntuacionAdaptativa(
            titulo = tituloPuntuacion,
            valor = puntuacion,
            fontSize = fontSize,
            modoVisual = modoVisual,
            esOscuro = esOscuro,
            modifier = Modifier.weight(1f)
        )
        TarjetaPuntuacionAdaptativa(
            titulo = tituloRecord,
            valor = record,
            fontSize = fontSize,
            modoVisual = modoVisual,
            esOscuro = esOscuro,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun TarjetaPuntuacionAdaptativa(
    titulo: String,
    valor: Long,
    fontSize: TextUnit,
    modoVisual: ModoVisual,
    esOscuro: Boolean,
    modifier: Modifier = Modifier
) {
    val numeroFormateado = NumberFormat.getNumberInstance().format(valor)

    val (colorFondo, colorTexto) = when (modoVisual) {
        ModoVisual.Clasico ->
            MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer

        ModoVisual.Neon ->
            if (esOscuro) Color(0xFF0A0A0A) to Color(0xFF00FFFF)
            else Color(0xFFEAF0FA) to Color(0xFF0055AA)

        ModoVisual.Gradiente -> {
            val textoGradiente = if (esOscuro) Color(0xFFE0E0E0) else Color(0xFF2C2C3E)
            MaterialTheme.colorScheme.primaryContainer to textoGradiente
        }

        ModoVisual.Cristal -> {
            val colorTarjeta = PaletaCristal.obtenerColorTarjeta(esOscuro)
            val textoCalculado = CalculadorContraste.obtenerColorTextoParaGradiente(listOf(colorTarjeta))
            colorTarjeta to textoCalculado
        }

        ModoVisual.Caramelo -> {
            if (esOscuro) Color(0xFF4A1A3B) to Color.White
            else Color(0xFFFFB3BA) to Color(0xFF2D1B2E)
        }

        ModoVisual.Burbuja -> {
            val colorTarjeta = PaletaBurbuja.obtenerColorTarjeta(esOscuro)
            val textoCalculado = if (esOscuro) Color.White else Color(0xFF1E3B4D)
            colorTarjeta.copy(alpha = 0.6f) to textoCalculado
        }

        ModoVisual.Retro ->
            PaletaRetro.obtenerColorTarjeta(esOscuro) to PaletaRetro.obtenerColorTextoPrincipal(esOscuro)

        ModoVisual.BlancoPuro ->
            PaletaBlancoPuro.obtenerFondoPantalla(esOscuro) to PaletaBlancoPuro.obtenerColorTitulo(esOscuro)

        ModoVisual.Galaxia ->
            PaletaGalaxia.obtenerColorTarjeta(esOscuro) to PaletaGalaxia.obtenerColorTextoTarjeta(esOscuro)

        ModoVisual.Papel ->
            PaletaPapel.obtenerColorTarjeta(esOscuro) to PaletaPapel.obtenerColorTitulo(esOscuro)

        ModoVisual.Terminal ->
            PaletaTerminal.obtenerColorFondoTablero(esOscuro) to PaletaTerminal.obtenerColorPrimario(esOscuro)

        ModoVisual.Atardecer ->
            PaletaAtardecer.obtenerColorTarjeta(esOscuro) to PaletaAtardecer.obtenerColorTitulo(esOscuro)

        ModoVisual.Oceano ->
            PaletaOceano.obtenerColorTarjeta(esOscuro) to PaletaOceano.obtenerColorTitulo(esOscuro)

        ModoVisual.Bosque ->
            PaletaBosque.obtenerColorTarjeta(esOscuro) to PaletaBosque.obtenerColorTitulo(esOscuro)

        ModoVisual.Dorado ->
            PaletaDorado.obtenerColorTarjeta(esOscuro) to PaletaDorado.obtenerColorTitulo(esOscuro)

        ModoVisual.Fantasia ->
            PaletaFantasia.obtenerColorTarjeta(esOscuro) to PaletaFantasia.obtenerColorTitulo(esOscuro)

        ModoVisual.Dibujos ->
            PaletaDibujos.obtenerColorTarjeta(esOscuro) to PaletaDibujos.obtenerColorTitulo(esOscuro)

        ModoVisual.CienciaFiccion ->
            PaletaCienciaFiccion.obtenerColorTarjeta(esOscuro) to PaletaCienciaFiccion.obtenerColorTextoTarjeta(esOscuro)

        ModoVisual.Vitral ->
            PaletaVitral.obtenerColorTarjeta(esOscuro) to PaletaVitral.obtenerColorTitulo(esOscuro)

        ModoVisual.Steampunk ->
            PaletaSteampunk.obtenerColorTarjeta(esOscuro) to PaletaSteampunk.obtenerColorTitulo(esOscuro)

        ModoVisual.Acuarela ->
            PaletaAcuarela.obtenerColorTarjeta(esOscuro) to PaletaAcuarela.obtenerColorTitulo(esOscuro)

        ModoVisual.AltoContraste ->
            PaletaAltoContraste.obtenerColorTarjeta(esOscuro) to PaletaAltoContraste.obtenerColorTitulo(esOscuro)
    }

    when (modoVisual) {
        ModoVisual.Gradiente -> {
            Box(
                modifier = modifier.background(
                    brush = obtenerGradienteTarjeta(esOscuro),
                    shape = RoundedCornerShape(12.dp)
                )
            ) {
                ContenidoTarjetaPuntuacion(titulo, numeroFormateado, fontSize, colorTexto, null)
            }
        }

        ModoVisual.Cristal -> {
            Box(modifier = modifier) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val colorTarjeta = PaletaCristal.obtenerColorTarjeta(esOscuro)
                    val colorBorde = PaletaCristal.obtenerColorBordeTarjeta(esOscuro)
                    val radio = 12.dp.toPx()

                    drawRoundRect(
                        color = colorTarjeta,
                        cornerRadius = CornerRadius(radio, radio)
                    )
                    drawRoundRect(
                        color = colorBorde,
                        cornerRadius = CornerRadius(radio, radio),
                        style = Stroke(width = 1.dp.toPx())
                    )
                }
                ContenidoTarjetaPuntuacion(titulo, numeroFormateado, fontSize, colorTexto, null)
            }
        }

        else -> {
            val shape = when (modoVisual) {
                ModoVisual.Retro, ModoVisual.Terminal -> RoundedCornerShape(0.dp)
                ModoVisual.Papel -> RoundedCornerShape(6.dp)
                else -> CardDefaults.shape
            }
            val bordeTarjeta = when (modoVisual) {
                ModoVisual.BlancoPuro -> BorderStroke(1.5.dp, PaletaBlancoPuro.obtenerColorBordeUI(esOscuro))
                ModoVisual.Terminal -> BorderStroke(1.5.dp, PaletaTerminal.obtenerColorPrimario(esOscuro))
                ModoVisual.Dorado -> BorderStroke(1.5.dp, PaletaDorado.OroMedio)
                ModoVisual.Fantasia -> BorderStroke(1.5.dp, PaletaFantasia.ColorMarcoOro)
                ModoVisual.Dibujos -> BorderStroke(2.dp, PaletaDibujos.ColorContornoComic)
                ModoVisual.CienciaFiccion -> BorderStroke(1.5.dp, PaletaCienciaFiccion.obtenerColorTitulo(esOscuro))
                ModoVisual.Vitral -> BorderStroke(1.8.dp, PaletaVitral.ColorPlomo)
                ModoVisual.Steampunk -> BorderStroke(1.8.dp, PaletaSteampunk.ColorLatonBorde)
                ModoVisual.AltoContraste -> BorderStroke(2.dp, PaletaAltoContraste.obtenerColorBorde(esOscuro))
                else -> null
            }
            val fontFamily = when (modoVisual) {
                ModoVisual.Retro, ModoVisual.Terminal, ModoVisual.CienciaFiccion -> FontFamily.Monospace
                ModoVisual.Papel, ModoVisual.Dorado, ModoVisual.Fantasia, ModoVisual.Vitral, ModoVisual.Steampunk, ModoVisual.Acuarela -> FontFamily.Serif
                else -> null
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = colorFondo),
                shape = shape,
                border = bordeTarjeta,
                modifier = modifier
            ) {
                ContenidoTarjetaPuntuacion(titulo, numeroFormateado, fontSize, colorTexto, fontFamily)
            }
        }
    }
}

@Composable
private fun ContenidoTarjetaPuntuacion(
    titulo: String,
    numeroFormateado: String,
    fontSize: TextUnit,
    colorTexto: Color,
    fontFamily: FontFamily?
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = titulo,
            fontSize = 12.sp,
            color = colorTexto,
            textAlign = TextAlign.Center,
            fontFamily = fontFamily,
            maxLines = 1
        )
        Text(
            text = numeroFormateado,
            fontSize = fontSize,
            fontWeight = FontWeight.Bold,
            color = colorTexto,
            maxLines = 1,
            fontFamily = fontFamily,
            textAlign = TextAlign.Center
        )
    }
}
