package com.buenhijogames.zzzz.presentacion.pantalla.componentes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.buenhijogames.zzzz.R
import com.buenhijogames.zzzz.dominio.modelo.Ficha
import com.buenhijogames.zzzz.dominio.modelo.ModoVisual
import com.buenhijogames.zzzz.ui.theme.LocalEsModoOscuro

/**
 * Selector visual de modos con vista previa en vivo de fichas para cada tema.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectorModoVisualSheet(
    modoActual: ModoVisual,
    onSeleccionarModo: (ModoVisual) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val esOscuro = LocalEsModoOscuro.current
    val modos = ModoVisual.valores()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = stringResource(R.string.visual_mode_selector_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)
            )

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 148.dp),
                contentPadding = PaddingValues(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(modos, key = { it.id }) { modo ->
                    val seleccionado = modo == modoActual
                    TarjetaPreviewModoVisual(
                        modo = modo,
                        seleccionado = seleccionado,
                        esOscuro = esOscuro,
                        onClick = {
                            onSeleccionarModo(modo)
                            onDismiss()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun TarjetaPreviewModoVisual(
    modo: ModoVisual,
    seleccionado: Boolean,
    esOscuro: Boolean,
    onClick: () -> Unit
) {
    val fondoPreview = when (modo) {
        ModoVisual.BlancoPuro -> PaletaBlancoPuro.obtenerFondoPantalla(esOscuro)
        ModoVisual.Neon -> if (esOscuro) Color(0xFF000000) else Color(0xFFEAF0FA)
        ModoVisual.Galaxia -> PaletaGalaxia.obtenerFondoTablero(esOscuro)
        ModoVisual.Terminal -> PaletaTerminal.obtenerColorFondoPantalla(esOscuro)
        ModoVisual.Papel -> PaletaPapel.obtenerColorFondoTablero(esOscuro)
        ModoVisual.Retro -> PaletaRetro.obtenerColorFondoTablero(esOscuro)
        ModoVisual.Atardecer -> PaletaAtardecer.obtenerColorFondoTablero(esOscuro)
        ModoVisual.Oceano -> PaletaOceano.obtenerColorFondoTablero(esOscuro)
        ModoVisual.Bosque -> PaletaBosque.obtenerColorFondoTablero(esOscuro)
        ModoVisual.Dorado -> PaletaDorado.obtenerFondoPantalla(esOscuro)
        ModoVisual.Fantasia -> PaletaFantasia.obtenerColorFondoTablero(esOscuro)
        ModoVisual.Dibujos -> PaletaDibujos.obtenerColorFondoTablero(esOscuro)
        ModoVisual.CienciaFiccion -> PaletaCienciaFiccion.obtenerFondoTablero(esOscuro)
        ModoVisual.Vitral -> PaletaVitral.obtenerColorFondoTablero(esOscuro)
        ModoVisual.Steampunk -> PaletaSteampunk.obtenerColorFondoTablero(esOscuro)
        ModoVisual.Acuarela -> PaletaAcuarela.obtenerColorFondoTablero(esOscuro)
        ModoVisual.AltoContraste -> PaletaAltoContraste.obtenerColorFondoTablero(esOscuro)
        else -> obtenerColorFondoTablero(modo, esOscuro).let {
            if (it == Color.Transparent) MaterialTheme.colorScheme.surfaceVariant else it
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        border = if (seleccionado) {
            BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
        } else {
            BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        },
        colors = CardDefaults.cardColors(
            containerColor = if (seleccionado) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Mini vista previa con 2 fichas reales
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(fondoPreview),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RenderizadorFicha(
                        ficha = Ficha(id = 1L, valor = 1),
                        etiqueta = "A",
                        modoVisual = modo,
                        esOscuro = esOscuro,
                        tamanoFuente = 16.sp,
                        modifier = Modifier.size(46.dp)
                    )
                    RenderizadorFicha(
                        ficha = Ficha(id = 2L, valor = 5),
                        etiqueta = "E",
                        modoVisual = modo,
                        esOscuro = esOscuro,
                        tamanoFuente = 16.sp,
                        modifier = Modifier.size(46.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(modo.nombreRes),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (seleccionado) FontWeight.Bold else FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (seleccionado) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
