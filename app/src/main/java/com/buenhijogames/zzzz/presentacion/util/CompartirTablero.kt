package com.buenhijogames.zzzz.presentacion.util

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.FileProvider
import com.buenhijogames.zzzz.dominio.caso_uso.ConversorLetras
import com.buenhijogames.zzzz.dominio.modelo.Ficha
import com.buenhijogames.zzzz.dominio.modelo.ModoVisual
import com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaAcuarela
import com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaAltoContraste
import com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaAtardecer
import com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaBlancoPuro
import com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaBosque
import com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaBurbuja
import com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaCaramelo
import com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaCienciaFiccion
import com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaCristal
import com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaDibujos
import com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaDorado
import com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaFantasia
import com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaGalaxia
import com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaOceano
import com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaPapel
import com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaRetro
import com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaSteampunk
import com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaTerminal
import com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaVitral
import com.buenhijogames.zzzz.ui.theme.CeldaVacia
import com.buenhijogames.zzzz.ui.theme.CeldaVaciaOscura
import com.buenhijogames.zzzz.ui.theme.obtenerColorFicha
import com.buenhijogames.zzzz.ui.theme.obtenerColorTextoFicha
import java.io.File
import java.io.FileOutputStream
import java.text.NumberFormat

/**
 * Genera una imagen PNG limpia y estilizada del estado actual del tablero
 * y abre el selector de compartir de Android junto con el texto y enlace a la app.
 */
object CompartirTablero {

    fun compartir(
        context: Context,
        tablero: List<List<Ficha?>>,
        puntuacion: Long,
        etiquetaNivel: String,
        etiquetaPuntos: String,
        etiquetaMejorFicha: String,
        fichaMaximaEtiqueta: String,
        textoMensaje: String,
        modoVisual: ModoVisual,
        esOscuro: Boolean,
        conversorLetras: ConversorLetras
    ) {
        val uriImagen = runCatching {
            val bitmap = renderizarTarjetaTablero(
                tablero = tablero,
                puntuacion = puntuacion,
                etiquetaNivel = etiquetaNivel,
                etiquetaPuntos = etiquetaPuntos,
                etiquetaMejorFicha = etiquetaMejorFicha,
                fichaMaximaEtiqueta = fichaMaximaEtiqueta,
                modoVisual = modoVisual,
                esOscuro = esOscuro,
                conversorLetras = conversorLetras
            )
            val carpeta = File(context.cacheDir, "shared").apply { mkdirs() }
            val archivo = File(carpeta, "zzzz_tablero.png")
            FileOutputStream(archivo).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
            }
            bitmap.recycle()
            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                archivo
            )
        }.getOrNull()

        val sendIntent = if (uriImagen != null) {
            Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uriImagen)
                putExtra(Intent.EXTRA_TEXT, textoMensaje)
                clipData = ClipData.newRawUri("ZzzZ", uriImagen)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        } else {
            Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, textoMensaje)
            }
        }

        context.startActivity(Intent.createChooser(sendIntent, null))
    }

    private fun renderizarTarjetaTablero(
        tablero: List<List<Ficha?>>,
        puntuacion: Long,
        etiquetaNivel: String,
        etiquetaPuntos: String,
        etiquetaMejorFicha: String,
        fichaMaximaEtiqueta: String,
        modoVisual: ModoVisual,
        esOscuro: Boolean,
        conversorLetras: ConversorLetras
    ): Bitmap {
        val width = 1080
        val height = 1340
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val (bgColor, boardBgColor, emptyCellColor, titleColor, subColor) = obtenerColoresBase(modoVisual, esOscuro)

        // 1. Fondo general
        canvas.drawColor(bgColor.toArgb())

        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        // 2. Título ZzzZ
        paint.color = titleColor.toArgb()
        paint.textAlign = Paint.Align.CENTER
        paint.typeface = obtenerTipografia(modoVisual, Typeface.BOLD)
        paint.textSize = 92f
        canvas.drawText("ZzzZ", width / 2f, 126f, paint)

        // Subtítulo nivel y tamaño
        paint.color = subColor.toArgb()
        paint.typeface = obtenerTipografia(modoVisual, Typeface.NORMAL)
        paint.textSize = 34f
        canvas.drawText(etiquetaNivel.uppercase(), width / 2f, 178f, paint)

        // 3. Tarjetas de Puntuación y Mejor Ficha
        val cardTop = 212f
        val cardBottom = 326f
        val leftCard = RectF(72f, cardTop, width / 2f - 16f, cardBottom)
        val rightCard = RectF(width / 2f + 16f, cardTop, width - 72f, cardBottom)

        val cardBg = if (modoVisual == ModoVisual.BlancoPuro) Color(0xFFFFFFFF) else emptyCellColor
        val radiusCard = if (modoVisual == ModoVisual.Retro || modoVisual == ModoVisual.Terminal) 0f else 24f

        paint.style = Paint.Style.FILL
        paint.color = cardBg.toArgb()
        canvas.drawRoundRect(leftCard, radiusCard, radiusCard, paint)
        canvas.drawRoundRect(rightCard, radiusCard, radiusCard, paint)

        if (modoVisual == ModoVisual.BlancoPuro || modoVisual == ModoVisual.Neon ||
            modoVisual == ModoVisual.Terminal || modoVisual == ModoVisual.Dorado
        ) {
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 4f
            paint.color = titleColor.toArgb()
            canvas.drawRoundRect(leftCard, radiusCard, radiusCard, paint)
            canvas.drawRoundRect(rightCard, radiusCard, radiusCard, paint)
            paint.style = Paint.Style.FILL
        }

        val scoreFormateado = NumberFormat.getNumberInstance().format(puntuacion)
        dibujarContenidoMiniTarjeta(canvas, paint, leftCard, etiquetaPuntos, scoreFormateado, titleColor, subColor, modoVisual)
        dibujarContenidoMiniTarjeta(canvas, paint, rightCard, etiquetaMejorFicha, fichaMaximaEtiqueta, titleColor, subColor, modoVisual)

        // 4. Tablero cuadrado centrado
        val gridSize = tablero.size.coerceIn(3, 6)
        val boardMargin = 72f
        val boardSize = width - boardMargin * 2f
        val boardTop = 368f
        val boardRect = RectF(boardMargin, boardTop, boardMargin + boardSize, boardTop + boardSize)
        val boardRadius = if (modoVisual == ModoVisual.Retro || modoVisual == ModoVisual.Terminal) 0f else 28f

        paint.style = Paint.Style.FILL
        paint.color = boardBgColor.toArgb()
        canvas.drawRoundRect(boardRect, boardRadius, boardRadius, paint)

        val innerPad = 18f
        val cellGap = 14f
        val cellSize = (boardSize - innerPad * 2f - cellGap * (gridSize - 1)) / gridSize
        val cellRadius = when (modoVisual) {
            ModoVisual.Retro, ModoVisual.Terminal -> 0f
            ModoVisual.Burbuja -> cellSize / 2f
            ModoVisual.Papel, ModoVisual.Dorado -> 14f
            else -> 20f
        }

        val esSoloBorde = modoVisual == ModoVisual.Neon ||
            modoVisual == ModoVisual.BlancoPuro ||
            modoVisual == ModoVisual.Terminal ||
            modoVisual == ModoVisual.Dorado

        for (fila in 0 until gridSize) {
            for (col in 0 until gridSize) {
                val left = boardRect.left + innerPad + col * (cellSize + cellGap)
                val top = boardRect.top + innerPad + fila * (cellSize + cellGap)
                val rect = RectF(left, top, left + cellSize, top + cellSize)
                val ficha = tablero.getOrNull(fila)?.getOrNull(col)

                if (ficha == null) {
                    paint.style = Paint.Style.FILL
                    paint.color = emptyCellColor.toArgb()
                    canvas.drawRoundRect(rect, cellRadius, cellRadius, paint)
                    if (modoVisual == ModoVisual.BlancoPuro) {
                        paint.style = Paint.Style.STROKE
                        paint.strokeWidth = 2.5f
                        paint.color = PaletaBlancoPuro.CeldaVaciaBorde.toArgb()
                        canvas.drawRoundRect(rect, cellRadius, cellRadius, paint)
                    }
                } else {
                    val (tileFill, tileText, tileBorder) = obtenerColoresFicha(ficha.valor, modoVisual, esOscuro)
                    paint.style = Paint.Style.FILL
                    paint.color = tileFill.toArgb()
                    canvas.drawRoundRect(rect, cellRadius, cellRadius, paint)

                    if (esSoloBorde && tileBorder != null) {
                        paint.style = Paint.Style.STROKE
                        paint.strokeWidth = (cellSize * 0.045f).coerceAtLeast(5f)
                        paint.color = tileBorder.toArgb()
                        canvas.drawRoundRect(rect, cellRadius, cellRadius, paint)
                    }

                    val etiqueta = conversorLetras.obtenerEtiqueta(ficha.valor)
                    paint.style = Paint.Style.FILL
                    paint.color = tileText.toArgb()
                    paint.textAlign = Paint.Align.CENTER
                    paint.typeface = obtenerTipografia(modoVisual, Typeface.BOLD)
                    paint.textSize = calcularTamanoTextoCelda(etiqueta, cellSize)
                    val fm = paint.fontMetrics
                    val textY = rect.centerY() - (fm.ascent + fm.descent) / 2f
                    canvas.drawText(etiqueta, rect.centerX(), textY, paint)
                }
            }
        }

        // 5. Pie de marca
        paint.style = Paint.Style.FILL
        paint.color = subColor.copy(alpha = 0.75f).toArgb()
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = 28f
        canvas.drawText("ZzzZ · The Never-Ending Puzzle", width / 2f, height - 48f, paint)

        return bitmap
    }

    private fun dibujarContenidoMiniTarjeta(
        canvas: Canvas,
        paint: Paint,
        rect: RectF,
        titulo: String,
        valor: String,
        titleColor: Color,
        subColor: Color,
        modoVisual: ModoVisual
    ) {
        paint.textAlign = Paint.Align.CENTER
        paint.typeface = obtenerTipografia(modoVisual, Typeface.NORMAL)
        paint.color = subColor.toArgb()
        paint.textSize = 26f
        canvas.drawText(titulo, rect.centerX(), rect.top + 42f, paint)

        paint.typeface = obtenerTipografia(modoVisual, Typeface.BOLD)
        paint.color = titleColor.toArgb()
        paint.textSize = if (valor.length > 8) 34f else 44f
        canvas.drawText(valor, rect.centerX(), rect.bottom - 24f, paint)
    }

    private fun calcularTamanoTextoCelda(etiqueta: String, cellSize: Float): Float {
        val factor = when {
            etiqueta.length <= 1 -> 0.46f
            etiqueta.length == 2 -> 0.36f
            etiqueta.length == 3 -> 0.28f
            else -> 0.22f
        }
        return (cellSize * factor).coerceIn(22f, 96f)
    }

    private fun obtenerTipografia(modoVisual: ModoVisual, style: Int): Typeface {
        val family = when (modoVisual) {
            ModoVisual.Retro, ModoVisual.Terminal -> Typeface.MONOSPACE
            ModoVisual.Papel, ModoVisual.Dorado -> Typeface.SERIF
            else -> Typeface.SANS_SERIF
        }
        return Typeface.create(family, style)
    }

    private data class ColoresBaseTarjeta(
        val fondo: Color,
        val tablero: Color,
        val celdaVacia: Color,
        val titulo: Color,
        val subtitulo: Color
    )

    private fun obtenerColoresBase(modoVisual: ModoVisual, esOscuro: Boolean): ColoresBaseTarjeta {
        return when (modoVisual) {
            ModoVisual.Neon -> ColoresBaseTarjeta(
                Color(0xFF000000), Color(0xFF080808), Color(0xFF141414),
                Color(0xFF00FFFF), Color(0xFFFF00FF)
            )
            ModoVisual.BlancoPuro -> ColoresBaseTarjeta(
                PaletaBlancoPuro.obtenerFondoPantalla(esOscuro),
                PaletaBlancoPuro.obtenerFondoTablero(esOscuro),
                PaletaBlancoPuro.obtenerCeldaVaciaFondo(esOscuro),
                PaletaBlancoPuro.obtenerColorTitulo(esOscuro),
                PaletaBlancoPuro.obtenerColorNivel(esOscuro)
            )
            ModoVisual.Galaxia -> ColoresBaseTarjeta(
                if (esOscuro) Color(0xFF0D0824) else Color(0xFFEDE7F6),
                PaletaGalaxia.obtenerFondoTablero(esOscuro),
                PaletaGalaxia.obtenerCeldaVacia(esOscuro),
                PaletaGalaxia.obtenerColorTitulo(esOscuro),
                PaletaGalaxia.obtenerColorNivel(esOscuro)
            )
            ModoVisual.Papel -> ColoresBaseTarjeta(
                PaletaPapel.obtenerColorFondoPantalla(esOscuro),
                PaletaPapel.obtenerColorFondoTablero(esOscuro),
                PaletaPapel.obtenerColorCeldaVacia(esOscuro),
                PaletaPapel.obtenerColorTitulo(esOscuro),
                PaletaPapel.obtenerColorNivel(esOscuro)
            )
            ModoVisual.Terminal -> ColoresBaseTarjeta(
                PaletaTerminal.obtenerColorFondoPantalla(esOscuro),
                PaletaTerminal.obtenerColorFondoTablero(esOscuro),
                PaletaTerminal.obtenerColorCeldaVacia(esOscuro),
                PaletaTerminal.obtenerColorPrimario(esOscuro),
                PaletaTerminal.obtenerColorSecundario(esOscuro)
            )
            ModoVisual.Atardecer -> ColoresBaseTarjeta(
                if (esOscuro) Color(0xFF261236) else Color(0xFFFFD8B8),
                PaletaAtardecer.obtenerColorFondoTablero(esOscuro),
                PaletaAtardecer.obtenerColorCeldaVacia(esOscuro),
                PaletaAtardecer.obtenerColorTitulo(esOscuro),
                PaletaAtardecer.obtenerColorNivel(esOscuro)
            )
            ModoVisual.Oceano -> ColoresBaseTarjeta(
                if (esOscuro) Color(0xFF032236) else Color(0xFFD4F4F9),
                PaletaOceano.obtenerColorFondoTablero(esOscuro),
                PaletaOceano.obtenerColorCeldaVacia(esOscuro),
                PaletaOceano.obtenerColorTitulo(esOscuro),
                PaletaOceano.obtenerColorNivel(esOscuro)
            )
            ModoVisual.Bosque -> ColoresBaseTarjeta(
                PaletaBosque.obtenerColorFondoPantalla(esOscuro),
                PaletaBosque.obtenerColorFondoTablero(esOscuro),
                PaletaBosque.obtenerColorCeldaVacia(esOscuro),
                PaletaBosque.obtenerColorTitulo(esOscuro),
                PaletaBosque.obtenerColorNivel(esOscuro)
            )
            ModoVisual.Dorado -> ColoresBaseTarjeta(
                PaletaDorado.obtenerFondoPantalla(esOscuro),
                PaletaDorado.obtenerFondoTablero(esOscuro),
                PaletaDorado.obtenerCeldaVacia(esOscuro),
                PaletaDorado.obtenerColorTitulo(esOscuro),
                PaletaDorado.obtenerColorNivel(esOscuro)
            )
            ModoVisual.Fantasia -> ColoresBaseTarjeta(
                if (esOscuro) Color(0xFF180C32) else Color(0xFFF3E8FF),
                PaletaFantasia.obtenerColorFondoTablero(esOscuro),
                PaletaFantasia.obtenerColorCeldaVacia(esOscuro),
                PaletaFantasia.obtenerColorTitulo(esOscuro),
                PaletaFantasia.obtenerColorNivel(esOscuro)
            )
            ModoVisual.Dibujos -> ColoresBaseTarjeta(
                PaletaDibujos.obtenerColorFondoPantalla(esOscuro),
                PaletaDibujos.obtenerColorFondoTablero(esOscuro),
                PaletaDibujos.obtenerColorCeldaVacia(esOscuro),
                PaletaDibujos.obtenerColorTitulo(esOscuro),
                PaletaDibujos.obtenerColorNivel(esOscuro)
            )
            ModoVisual.CienciaFiccion -> ColoresBaseTarjeta(
                if (esOscuro) Color(0xFF040E1C) else Color(0xFFEDF5FC),
                PaletaCienciaFiccion.obtenerFondoTablero(esOscuro),
                PaletaCienciaFiccion.obtenerCeldaVacia(esOscuro),
                PaletaCienciaFiccion.obtenerColorTitulo(esOscuro),
                PaletaCienciaFiccion.obtenerColorNivel(esOscuro)
            )
            ModoVisual.Vitral -> ColoresBaseTarjeta(
                if (esOscuro) Color(0xFF120E20) else Color(0xFFF3EFEA),
                PaletaVitral.obtenerColorFondoTablero(esOscuro),
                PaletaVitral.obtenerColorCeldaVacia(esOscuro),
                PaletaVitral.obtenerColorTitulo(esOscuro),
                PaletaVitral.obtenerColorNivel(esOscuro)
            )
            ModoVisual.Steampunk -> ColoresBaseTarjeta(
                if (esOscuro) Color(0xFF1A140D) else Color(0xFFF5ECDC),
                PaletaSteampunk.obtenerColorFondoTablero(esOscuro),
                PaletaSteampunk.obtenerColorCeldaVacia(esOscuro),
                PaletaSteampunk.obtenerColorTitulo(esOscuro),
                PaletaSteampunk.obtenerColorNivel(esOscuro)
            )
            ModoVisual.Acuarela -> ColoresBaseTarjeta(
                PaletaAcuarela.obtenerColorFondoPantalla(esOscuro),
                PaletaAcuarela.obtenerColorFondoTablero(esOscuro),
                PaletaAcuarela.obtenerColorCeldaVacia(esOscuro),
                PaletaAcuarela.obtenerColorTitulo(esOscuro),
                PaletaAcuarela.obtenerColorNivel(esOscuro)
            )
            ModoVisual.AltoContraste -> ColoresBaseTarjeta(
                PaletaAltoContraste.obtenerColorFondoPantalla(esOscuro),
                PaletaAltoContraste.obtenerColorFondoTablero(esOscuro),
                PaletaAltoContraste.obtenerColorCeldaVacia(esOscuro),
                PaletaAltoContraste.obtenerColorTitulo(esOscuro),
                PaletaAltoContraste.obtenerColorNivel(esOscuro)
            )
            ModoVisual.Retro -> ColoresBaseTarjeta(
                PaletaRetro.obtenerColorPantalla(esOscuro),
                PaletaRetro.obtenerColorFondoTablero(esOscuro),
                PaletaRetro.obtenerColorCeldaVacia(esOscuro),
                PaletaRetro.obtenerColorTextoPrincipal(esOscuro),
                PaletaRetro.obtenerColorTextoPrincipal(esOscuro)
            )
            else -> ColoresBaseTarjeta(
                if (esOscuro) Color(0xFF141218) else Color(0xFFFAF8EF),
                if (esOscuro) Color(0xFF3A3546) else Color(0xFFBBADA0),
                if (esOscuro) CeldaVaciaOscura else CeldaVacia,
                if (esOscuro) Color(0xFFE6E0E9) else Color(0xFF5D4037),
                if (esOscuro) Color(0xFFCAC4D0) else Color(0xFF776E65)
            )
        }
    }

    private fun obtenerColoresFicha(
        valor: Int,
        modoVisual: ModoVisual,
        esOscuro: Boolean
    ): Triple<Color, Color, Color?> {
        return when (modoVisual) {
            ModoVisual.Neon -> {
                val hue = ((valor - 1) * 36f) % 360f
                val neon = Color.hsl(hue, 1f, 0.58f)
                Triple(Color(0xFF000000), neon, neon)
            }
            ModoVisual.BlancoPuro -> {
                val borde = PaletaBlancoPuro.obtenerColorBorde(valor, esOscuro)
                Triple(PaletaBlancoPuro.obtenerFondoPantalla(esOscuro), borde, borde)
            }
            ModoVisual.Terminal -> {
                val fosforo = PaletaTerminal.obtenerColorFicha(valor, esOscuro)
                Triple(PaletaTerminal.obtenerColorFondoTablero(esOscuro), fosforo, fosforo)
            }
            ModoVisual.Dorado -> {
                val acento = PaletaDorado.obtenerColorAcento(valor, esOscuro)
                val fondo = if (esOscuro) Color(0xFF1A1712) else Color(0xFFFFFDF8)
                Triple(fondo, acento, acento)
            }
            ModoVisual.Fantasia -> {
                val gema = PaletaFantasia.obtenerColoresGema(valor).first()
                Triple(gema, Color(0xFFFFF8E1), PaletaFantasia.ColorMarcoOro)
            }
            ModoVisual.Dibujos -> {
                Triple(PaletaDibujos.obtenerColorFicha(valor), PaletaDibujos.ColorContornoComic, PaletaDibujos.ColorContornoComic)
            }
            ModoVisual.CienciaFiccion -> {
                val energia = PaletaCienciaFiccion.obtenerColorEnergia(valor, esOscuro)
                val fondo = if (esOscuro) Color(0xFF061629) else Color(0xFFF7FBFF)
                Triple(fondo, energia, energia)
            }
            ModoVisual.Vitral -> {
                val c = PaletaVitral.obtenerColoresVidrio(valor).first()
                Triple(c, Color(0xFFFFFBF0), PaletaVitral.ColorPlomo)
            }
            ModoVisual.Steampunk -> {
                val c = PaletaSteampunk.obtenerColoresMetal(valor).first()
                Triple(c, Color(0xFFFFF3DC), PaletaSteampunk.ColorLatonBorde)
            }
            ModoVisual.Acuarela -> {
                val (c1, _) = PaletaAcuarela.obtenerColoresAcuarela(valor, esOscuro)
                Triple(c1, if (esOscuro) Color(0xFFFFFBF5) else Color(0xFF2B3445), null)
            }
            ModoVisual.AltoContraste -> {
                Triple(
                    PaletaAltoContraste.obtenerColorFicha(valor),
                    PaletaAltoContraste.obtenerColorTextoFicha(valor),
                    PaletaAltoContraste.obtenerColorBorde(esOscuro)
                )
            }
            ModoVisual.Galaxia -> {
                val c = PaletaGalaxia.obtenerColoresGradienteFicha(valor).first()
                Triple(c, Color.White, null)
            }
            ModoVisual.Papel -> {
                Triple(
                    PaletaPapel.obtenerColorFicha(valor, esOscuro),
                    PaletaPapel.obtenerColorTextoFicha(esOscuro),
                    null
                )
            }
            ModoVisual.Atardecer -> {
                val c = PaletaAtardecer.obtenerColoresFicha(valor).first()
                Triple(c, Color.White, null)
            }
            ModoVisual.Oceano -> {
                Triple(PaletaOceano.obtenerColorFicha(valor), Color.White, null)
            }
            ModoVisual.Bosque -> {
                val c = PaletaBosque.obtenerColorFicha(valor, esOscuro)
                Triple(c, Color.White, null)
            }
            ModoVisual.Caramelo -> {
                Triple(PaletaCaramelo.obtenerColorCarameloParaValor(valor, esOscuro), Color.White, null)
            }
            ModoVisual.Burbuja -> {
                Triple(PaletaBurbuja.obtenerColorBurbujaParaValor(valor, esOscuro), Color.White, null)
            }
            ModoVisual.Cristal -> {
                val c = PaletaCristal.obtenerColorCristalParaValor(valor)
                Triple(c, Color(0xFF1C1B1F), null)
            }
            ModoVisual.Retro -> {
                Triple(PaletaRetro.obtenerColorBase(valor), Color.Black, null)
            }
            else -> {
                Triple(
                    obtenerColorFicha(valor, esOscuro),
                    obtenerColorTextoFicha(valor, esOscuro),
                    null
                )
            }
        }
    }
}
