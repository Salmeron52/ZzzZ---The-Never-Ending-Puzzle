# Design Document: Neon OLED Game Mode

## Overview

Este diseño implementa un sistema extensible de modos visuales para la aplicación ZzzZ, comenzando con dos modos: Clásico (actual) y Neon (nuevo). El modo Neon proporciona una experiencia visual optimizada para pantallas OLED con fichas transparentes y bordes de neón brillantes.

### Objetivos de Diseño

1. **Extensibilidad**: Arquitectura que permite añadir nuevos modos visuales sin modificar código existente
2. **Estabilidad Absoluta**: Preservar toda la funcionalidad existente y datos de usuarios
3. **Rendimiento**: Mantener 60 FPS con renderizado Canvas eficiente
4. **Separación de Responsabilidades**: Aislar cambios visuales de la lógica de juego

### Principios Arquitectónicos

- **Strategy Pattern**: Cada modo visual es una estrategia intercambiable
- **Composition over Inheritance**: Usar composición para combinar comportamientos
- **Single Responsibility**: Cada componente tiene una única razón para cambiar
- **Open/Closed**: Abierto a extensión (nuevos modos), cerrado a modificación

## Architecture

### Diagrama de Arquitectura

```mermaid
graph TB
    subgraph "Capa de Presentación"
        PJ[PantallaJuego]
        FC[FichaComposable]
        TC[TableroComposable]
    end
    
    subgraph "Sistema de Modos Visuales"
        MV[ModoVisual sealed interface]
        MC[ModoClasico]
        MN[ModoNeon]
        RMV[RenderizadorModoVisual]
    end
    
    subgraph "Capa de Dominio"
        TR[TemaRepositorio]
        F[Ficha]
    end
    
    subgraph "Capa de Datos"
        TRI[TemaRepositorioImpl]
        DS[DataStore]
    end
    
    PJ --> FC
    PJ --> TC
    FC --> RMV
    TC --> RMV
    RMV --> MV
    MV --> MC
    MV --> MN
    PJ --> TR
    TR --> TRI
    TRI --> DS
    FC --> F
```

### Flujo de Datos

1. **Inicialización**: 
   - `TemaRepositorio` carga el modo visual desde DataStore
   - `TemaViewModel` expone el modo como Flow reactivo
   - `PantallaJuego` observa el modo y lo propaga a composables hijos

2. **Renderizado**:
   - `FichaComposable` recibe el modo visual actual
   - `RenderizadorModoVisual` selecciona la estrategia apropiada
   - La estrategia específica (ModoClasico/ModoNeon) renderiza la ficha

3. **Cambio de Modo**:
   - Usuario interactúa con control UI
   - `TemaViewModel` actualiza el repositorio
   - DataStore persiste el cambio
   - Recomposición automática aplica el nuevo modo

### Capas y Responsabilidades

#### Capa de Dominio
- **ModoVisual**: Interface sellada que define el contrato para modos visuales
- **TemaRepositorio**: Interface extendida para gestionar modo visual
- Modelos de dominio existentes (Ficha) sin modificaciones

#### Capa de Datos
- **TemaRepositorioImpl**: Implementación extendida con persistencia de modo visual
- **DataStore**: Almacenamiento de preferencias (sin cambios en Room)

#### Capa de Presentación
- **RenderizadorModoVisual**: Componente que aplica la estrategia de renderizado
- **FichaComposable**: Modificado para usar RenderizadorModoVisual
- **TableroComposable**: Modificado para aplicar fondo según modo
- **TemaViewModel**: Extendido para gestionar modo visual

## Components and Interfaces

### 1. ModoVisual (Sealed Interface)

```kotlin
package com.buenhijogames.zzzz.dominio.modelo

import androidx.annotation.Keep

/**
 * Representa los diferentes modos visuales disponibles en el juego.
 * Sealed interface para garantizar exhaustividad en when expressions.
 */
@Keep
sealed interface ModoVisual {
    val id: String
    val nombre: String
    
    @Keep
    data object Clasico : ModoVisual {
        override val id = "clasico"
        override val nombre = "Clásico"
    }
    
    @Keep
    data object Neon : ModoVisual {
        override val id = "neon"
        override val nombre = "Neon"
    }
    
    companion object {
        fun fromId(id: String): ModoVisual = when (id) {
            Clasico.id -> Clasico
            Neon.id -> Neon
            else -> Clasico // Fallback seguro
        }
        
        fun valores(): List<ModoVisual> = listOf(Clasico, Neon)
    }
}
```

### 2. TemaRepositorio (Extended Interface)

```kotlin
package com.buenhijogames.zzzz.dominio.repositorio

import com.buenhijogames.zzzz.dominio.modelo.ModoVisual
import kotlinx.coroutines.flow.Flow

interface TemaRepositorio {
    val esTemaOscuro: Flow<Boolean>
    suspend fun establecerTemaOscuro(esOscuro: Boolean)
    
    // Nuevas funciones para modo visual
    val modoVisual: Flow<ModoVisual>
    suspend fun establecerModoVisual(modo: ModoVisual)
}
```

### 3. TemaRepositorioImpl (Extended Implementation)

```kotlin
package com.buenhijogames.zzzz.datos.repositorio

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.buenhijogames.zzzz.dominio.modelo.ModoVisual
import com.buenhijogames.zzzz.dominio.repositorio.TemaRepositorio
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "ajustes")

class TemaRepositorioImpl @Inject constructor(
    private val context: Context
) : TemaRepositorio {

    private object PreferencesKeys {
        val ES_TEMA_OSCURO = booleanPreferencesKey("es_tema_oscuro")
        val MODO_VISUAL = stringPreferencesKey("modo_visual")
    }

    override val esTemaOscuro: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[PreferencesKeys.ES_TEMA_OSCURO] ?: true
        }

    override suspend fun establecerTemaOscuro(esOscuro: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.ES_TEMA_OSCURO] = esOscuro
        }
    }
    
    override val modoVisual: Flow<ModoVisual> = context.dataStore.data
        .map { preferences ->
            val modoId = preferences[PreferencesKeys.MODO_VISUAL] ?: ModoVisual.Clasico.id
            ModoVisual.fromId(modoId)
        }
    
    override suspend fun establecerModoVisual(modo: ModoVisual) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.MODO_VISUAL] = modo.id
        }
    }
}
```

### 4. TemaViewModel (Extended)

```kotlin
package com.buenhijogames.zzzz.presentacion.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.buenhijogames.zzzz.dominio.modelo.ModoVisual
import com.buenhijogames.zzzz.dominio.repositorio.TemaRepositorio
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TemaViewModel @Inject constructor(
    private val temaRepositorio: TemaRepositorio
) : ViewModel() {

    val esTemaOscuro: StateFlow<Boolean> = temaRepositorio.esTemaOscuro
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = true
        )
    
    val modoVisual: StateFlow<ModoVisual> = temaRepositorio.modoVisual
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ModoVisual.Clasico
        )

    fun cambiarTema() {
        viewModelScope.launch {
            temaRepositorio.establecerTemaOscuro(!esTemaOscuro.value)
        }
    }
    
    fun cambiarModoVisual(modo: ModoVisual) {
        viewModelScope.launch {
            temaRepositorio.establecerModoVisual(modo)
        }
    }
    
    fun alternarModoVisual() {
        viewModelScope.launch {
            val nuevoModo = when (modoVisual.value) {
                ModoVisual.Clasico -> ModoVisual.Neon
                ModoVisual.Neon -> ModoVisual.Clasico
            }
            temaRepositorio.establecerModoVisual(nuevoModo)
        }
    }
}
```

### 5. RenderizadorModoVisual (Composable)

```kotlin
package com.buenhijogames.zzzz.presentacion.pantalla.componentes

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.PaintingStyle
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.buenhijogames.zzzz.dominio.modelo.Ficha
import com.buenhijogames.zzzz.dominio.modelo.ModoVisual
import com.buenhijogames.zzzz.ui.theme.CeldaVacia
import com.buenhijogames.zzzz.ui.theme.CeldaVaciaOscura
import com.buenhijogames.zzzz.ui.theme.obtenerColorFicha
import com.buenhijogames.zzzz.ui.theme.obtenerColorTextoFicha

/**
 * Renderiza una ficha según el modo visual activo.
 */
@Composable
fun RenderizadorFicha(
    ficha: Ficha?,
    etiqueta: String,
    modoVisual: ModoVisual,
    esOscuro: Boolean,
    tamanoFuente: TextUnit,
    modifier: Modifier = Modifier
) {
    when (modoVisual) {
        ModoVisual.Clasico -> RenderizarFichaClasica(
            ficha = ficha,
            etiqueta = etiqueta,
            esOscuro = esOscuro,
            tamanoFuente = tamanoFuente,
            modifier = modifier
        )
        ModoVisual.Neon -> RenderizarFichaNeon(
            ficha = ficha,
            etiqueta = etiqueta,
            esOscuro = esOscuro,
            tamanoFuente = tamanoFuente,
            modifier = modifier
        )
    }
}

/**
 * Renderizado clásico (actual) - fichas sólidas con colores.
 */
@Composable
private fun RenderizarFichaClasica(
    ficha: Ficha?,
    etiqueta: String,
    esOscuro: Boolean,
    tamanoFuente: TextUnit,
    modifier: Modifier
) {
    val colorFondo = if (ficha != null) {
        obtenerColorFicha(ficha.valor, esOscuro)
    } else {
        if (esOscuro) CeldaVaciaOscura else CeldaVacia
    }
    
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .padding(4.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(colorFondo),
        contentAlignment = Alignment.Center
    ) {
        if (ficha != null) {
            val colorTexto = obtenerColorTextoFicha(ficha.valor, esOscuro)
            Text(
                text = etiqueta,
                color = colorTexto,
                fontSize = tamanoFuente,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/**
 * Renderizado neon - fichas transparentes con bordes brillantes.
 */
@Composable
private fun RenderizarFichaNeon(
    ficha: Ficha?,
    etiqueta: String,
    esOscuro: Boolean,
    tamanoFuente: TextUnit,
    modifier: Modifier
) {
    val colorFondo = if (ficha != null) {
        Color.Transparent
    } else {
        if (esOscuro) Color(0xFF0A0A0A) else Color(0xFF1A1A1A)
    }
    
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        if (ficha != null) {
            // Canvas para borde de neón con efecto glow
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(8.dp))
            ) {
                val colorNeon = obtenerColorNeon(ficha.valor)
                val grosorBorde = size.minDimension * 0.04f // 4% del tamaño
                val radio = 8.dp.toPx()
                
                // Efecto glow (múltiples capas con opacidad decreciente)
                for (i in 3 downTo 1) {
                    val grosorGlow = grosorBorde * (1 + i * 0.5f)
                    val alphaGlow = 0.15f / i
                    
                    drawRoundRect(
                        color = colorNeon.copy(alpha = alphaGlow),
                        cornerRadius = CornerRadius(radio, radio),
                        style = Stroke(width = grosorGlow)
                    )
                }
                
                // Borde principal brillante
                drawRoundRect(
                    color = colorNeon,
                    cornerRadius = CornerRadius(radio, radio),
                    style = Stroke(width = grosorBorde)
                )
            }
            
            // Texto con color de neón
            Text(
                text = etiqueta,
                color = obtenerColorNeon(ficha.valor),
                fontSize = tamanoFuente,
                fontWeight = FontWeight.Bold
            )
        } else {
            // Celda vacía con fondo oscuro
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(8.dp))
                    .background(colorFondo)
            )
        }
    }
}

/**
 * Obtiene el color de neón para una ficha según su valor.
 * Colores brillantes optimizados para OLED.
 */
private fun obtenerColorNeon(valor: Int): Color {
    return when (valor) {
        1 -> Color(0xFF00FFFF)  // Cyan brillante
        2 -> Color(0xFF00FF00)  // Verde neón
        3 -> Color(0xFFFFFF00)  // Amarillo brillante
        4 -> Color(0xFFFF00FF)  // Magenta
        5 -> Color(0xFFFF0080)  // Rosa neón
        6 -> Color(0xFF0080FF)  // Azul brillante
        7 -> Color(0xFF80FF00)  // Lima
        8 -> Color(0xFFFF8000)  // Naranja neón
        9 -> Color(0xFF8000FF)  // Púrpura
        10 -> Color(0xFFFF0040) // Rojo neón
        else -> {
            // Para valores mayores, ciclar con variaciones
            val hue = ((valor - 1) * 30f) % 360f
            Color.hsl(hue, 1.0f, 0.6f)
        }
    }
}

/**
 * Obtiene el color de fondo del tablero según el modo visual.
 */
fun obtenerColorFondoTablero(modoVisual: ModoVisual, esOscuro: Boolean): Color {
    return when (modoVisual) {
        ModoVisual.Clasico -> {
            if (esOscuro) Color(0xFF4A4458) else Color(0xFFBBADA0)
        }
        ModoVisual.Neon -> {
            if (esOscuro) Color(0xFF000000) else Color(0xFF0D0D0D)
        }
    }
}
```

### 6. FichaComposable (Modified)

```kotlin
package com.buenhijogames.zzzz.presentacion.pantalla.componentes

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.unit.sp
import com.buenhijogames.zzzz.dominio.caso_uso.ConversorLetras
import com.buenhijogames.zzzz.dominio.modelo.Ficha
import com.buenhijogames.zzzz.dominio.modelo.ModoVisual

/**
 * Composable que representa una celda del tablero (vacía o con ficha).
 * Incluye animaciones de aparición para fichas nuevas y efecto pop para fusiones.
 * Ahora soporta diferentes modos visuales.
 */
@Composable
fun FichaComposable(
    ficha: Ficha?,
    conversorLetras: ConversorLetras,
    modoVisual: ModoVisual,
    esOscuro: Boolean,
    modifier: Modifier = Modifier
) {
    // Estado de escala animada
    var targetScale by remember { mutableFloatStateOf(if (ficha == null) 0.95f else 1f) }
    
    // Animación de aparición para fichas nuevas
    LaunchedEffect(ficha?.id) {
        if (ficha != null && ficha.esNueva) {
            targetScale = 0f
            targetScale = 1f
        } else if (ficha != null && ficha.fusionada) {
            targetScale = 1.25f
            kotlinx.coroutines.delay(180)
            targetScale = 1f
        } else {
            targetScale = if (ficha != null) 1f else 0.95f
        }
    }
    
    val escala by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = tween(durationMillis = 300),
        label = "escala"
    )

    val etiqueta = if (ficha != null) conversorLetras.obtenerEtiqueta(ficha.valor) else ""
    
    val tamanoFuente = when {
        etiqueta.length <= 1 -> 32.sp
        etiqueta.length == 2 -> 26.sp
        etiqueta.length == 3 -> 20.sp
        else -> 16.sp
    }

    RenderizadorFicha(
        ficha = ficha,
        etiqueta = etiqueta,
        modoVisual = modoVisual,
        esOscuro = esOscuro,
        tamanoFuente = tamanoFuente,
        modifier = modifier.scale(escala)
    )
}
```

### 7. Control UI para Selección de Modo

```kotlin
package com.buenhijogames.zzzz.presentacion.pantalla.componentes

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import com.buenhijogames.zzzz.R
import com.buenhijogames.zzzz.dominio.modelo.ModoVisual

/**
 * Botón para alternar entre modos visuales.
 */
@Composable
fun BotonModoVisual(
    modoActual: ModoVisual,
    onCambiarModo: () -> Unit,
    modifier: Modifier = Modifier
) {
    IconButton(
        onClick = onCambiarModo,
        modifier = modifier.size(48.dp)
    ) {
        when (modoActual) {
            ModoVisual.Clasico -> {
                // Icono para indicar que se puede cambiar a Neon
                IconoNeon(
                    color = MaterialTheme.colorScheme.primary,
                    size = 32.dp
                )
            }
            ModoVisual.Neon -> {
                // Icono para indicar que se puede cambiar a Clásico
                IconoClasico(
                    color = MaterialTheme.colorScheme.primary,
                    size = 32.dp
                )
            }
        }
    }
}

/**
 * Icono personalizado para modo Neon (estrella con rayos).
 */
@Composable
fun IconoNeon(
    color: Color,
    size: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier
) {
    androidx.compose.foundation.Canvas(
        modifier = modifier.size(size)
    ) {
        val centerX = this.size.width / 2
        val centerY = this.size.height / 2
        val radius = this.size.minDimension / 3
        
        // Círculo central
        drawCircle(
            color = color,
            radius = radius / 2,
            center = androidx.compose.ui.geometry.Offset(centerX, centerY)
        )
        
        // Rayos (8 líneas desde el centro)
        for (i in 0 until 8) {
            val angle = (i * 45f) * (Math.PI / 180f).toFloat()
            val startX = centerX + kotlin.math.cos(angle) * radius * 0.6f
            val startY = centerY + kotlin.math.sin(angle) * radius * 0.6f
            val endX = centerX + kotlin.math.cos(angle) * radius * 1.5f
            val endY = centerY + kotlin.math.sin(angle) * radius * 1.5f
            
            drawLine(
                color = color,
                start = androidx.compose.ui.geometry.Offset(startX, startY),
                end = androidx.compose.ui.geometry.Offset(endX, endY),
                strokeWidth = 3f
            )
        }
    }
}

/**
 * Icono personalizado para modo Clásico (cuadrado simple).
 */
@Composable
fun IconoClasico(
    color: Color,
    size: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier
) {
    androidx.compose.foundation.Canvas(
        modifier = modifier.size(size)
    ) {
        val padding = this.size.minDimension * 0.2f
        drawRoundRect(
            color = color,
            topLeft = androidx.compose.ui.geometry.Offset(padding, padding),
            size = androidx.compose.ui.geometry.Size(
                this.size.width - padding * 2,
                this.size.height - padding * 2
            ),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(8f, 8f),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4f)
        )
    }
}
```

## Data Models

### ModoVisual (Sealed Interface)

```kotlin
sealed interface ModoVisual {
    val id: String
    val nombre: String
}
```

**Propiedades:**
- `id`: Identificador único para persistencia (String)
- `nombre`: Nombre legible para UI (String)

**Implementaciones:**
- `ModoVisual.Clasico`: Modo visual actual con fichas sólidas
- `ModoVisual.Neon`: Modo visual con bordes de neón y transparencias

### Extensiones de DataStore

**Nueva clave de preferencia:**
```kotlin
val MODO_VISUAL = stringPreferencesKey("modo_visual")
```

**Valor por defecto:** `"clasico"`

**Valores válidos:** `"clasico"`, `"neon"`

### Sin Cambios en Room Database

Este feature NO requiere cambios en el esquema de Room Database porque:
- El modo visual es una preferencia de UI, no datos de juego
- Se persiste en DataStore junto con otras preferencias de tema
- No afecta a partidas guardadas ni récords

Por lo tanto:
- NO se incrementa la versión de BaseDatosJuego
- NO se crean migraciones de Room
- NO se modifican entidades existentes

