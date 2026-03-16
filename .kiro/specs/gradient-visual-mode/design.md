# Documento de Diseño: Modo Visual Gradiente

## Overview

Este diseño implementa un tercer modo visual para la aplicación ZzzZ: el modo Gradiente. Este modo proporciona una experiencia visual moderna y atractiva mediante el uso de gradientes de color suaves y vibrantes en todas las fichas y elementos de la UI.

### Objetivos de Diseño

1. **Extensibilidad**: Aprovechar la arquitectura existente de modos visuales para añadir el modo Gradiente sin modificar código existente
2. **Estabilidad Absoluta**: Preservar toda la funcionalidad de los modos Clásico y Neon
3. **Experiencia Visual Cohesiva**: Aplicar gradientes a toda la UI (fichas, tablero, título, botones, tarjetas)
4. **Rendimiento**: Mantener 60 FPS con renderizado eficiente de gradientes
5. **Contraste Automático**: Calcular colores de texto que garanticen legibilidad sobre gradientes

### Principios Arquitectónicos

- **Strategy Pattern**: El modo Gradiente es una nueva estrategia intercambiable
- **Composition over Inheritance**: Usar composición para combinar comportamientos
- **Single Responsibility**: Cada componente tiene una única razón para cambiar
- **Open/Closed**: Abierto a extensión (nuevo modo), cerrado a modificación de modos existentes
- **DRY**: Reutilizar funciones de cálculo de contraste y generación de gradientes

## Architecture

### Diagrama de Arquitectura

```mermaid
graph TB
    subgraph "Capa de Presentación"
        PJ[PantallaJuego]
        FC[FichaComposable]
        TC[TableroComposable]
        BMV[BotonModoVisual]
    end
    
    subgraph "Sistema de Modos Visuales"
        MV[ModoVisual sealed interface]
        MC[ModoClasico]
        MN[ModoNeon]
        MG[ModoGradiente - NUEVO]
        RMV[RenderizadorModoVisual]
        PG[PaletaGradientes - NUEVO]
        CC[CalculadorContraste - NUEVO]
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
    PJ --> BMV
    FC --> RMV
    TC --> RMV
    RMV --> MV
    MV --> MC
    MV --> MN
    MV --> MG
    MG --> PG
    MG --> CC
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

2. **Renderizado con Gradiente**:
   - `FichaComposable` recibe el modo visual actual
   - `RenderizadorModoVisual` detecta ModoVisual.Gradiente
   - `RenderizarFichaGradiente` obtiene el gradiente de `PaletaGradientes`
   - `CalculadorContraste` determina el color de texto óptimo
   - Se renderiza la ficha con gradiente de fondo y texto contrastado

3. **Cambio de Modo (Ciclo de 3 Modos)**:
   - Usuario presiona `BotonModoVisual`
   - Ciclo: Clásico → Neon → Gradiente → Clásico
   - `TemaViewModel` actualiza el repositorio
   - DataStore persiste el cambio
   - Recomposición automática aplica el nuevo modo con animación

### Capas y Responsabilidades

#### Capa de Dominio
- **ModoVisual.Gradiente**: Nuevo data object que representa el modo Gradiente
- **TemaRepositorio**: Sin cambios (ya soporta cualquier ModoVisual)

#### Capa de Datos
- **TemaRepositorioImpl**: Sin cambios (ya persiste cualquier ModoVisual por id)
- **DataStore**: Sin cambios (almacena el id "gradiente")

#### Capa de Presentación
- **RenderizadorModoVisual**: Extendido con `RenderizarFichaGradiente()`
- **PaletaGradientes**: Nueva utilidad para obtener gradientes por valor de ficha
- **CalculadorContraste**: Nueva utilidad para calcular colores de texto
- **FichaComposable**: Sin cambios (ya delega a RenderizadorModoVisual)
- **TableroComposable**: Extendido para aplicar gradiente de fondo
- **PantallaJuego**: Extendido para aplicar gradientes a toda la UI
- **BotonModoVisual**: Extendido con `IconoGradiente()` y ciclo de 3 modos

## Components and Interfaces

### 1. ModoVisual.Gradiente (Extensión del Sealed Interface)

```kotlin
package com.buenhijogames.zzzz.dominio.modelo

import androidx.annotation.Keep
import androidx.annotation.StringRes
import com.buenhijogames.zzzz.R

@Keep
sealed interface ModoVisual {
    val id: String
    @get:StringRes
    val nombreRes: Int
    
    @Keep
    data object Clasico : ModoVisual {
        override val id = "clasico"
        override val nombreRes = R.string.visual_mode_classic
    }
    
    @Keep
    data object Neon : ModoVisual {
        override val id = "neon"
        override val nombreRes = R.string.visual_mode_neon
    }
    
    // NUEVO: Modo Gradiente
    @Keep
    data object Gradiente : ModoVisual {
        override val id = "gradiente"
        override val nombreRes = R.string.visual_mode_gradient
    }
    
    companion object {
        fun fromId(id: String): ModoVisual = when (id) {
            Clasico.id -> Clasico
            Neon.id -> Neon
            Gradiente.id -> Gradiente  // NUEVO
            else -> Clasico
        }
        
        fun valores(): List<ModoVisual> = listOf(Clasico, Neon, Gradiente)  // EXTENDIDO
    }
}
```

### 2. PaletaGradientes (Nueva Utilidad)

```kotlin
package com.buenhijogames.zzzz.presentacion.pantalla.componentes

import androidx.annotation.Keep
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * Paleta de gradientes para el modo visual Gradiente.
 * Cada valor de ficha tiene un gradiente único y visualmente distintivo.
 */
@Keep
object PaletaGradientes {
    
    /**
     * Obtiene el gradiente correspondiente a un valor de ficha.
     * Para valores 1-11: gradientes predefinidos
     * Para valores >11: gradientes generados dinámicamente con interpolación HSL
     */
    fun obtenerGradienteParaValor(valor: Int): Brush {
        return when (valor) {
            1 -> Brush.linearGradient(
                colors = listOf(
                    Color(0xFFE3F2FD),  // Azul muy claro
                    Color(0xFFBBDEFB)   // Azul claro
                )
            )
            2 -> Brush.linearGradient(
                colors = listOf(
                    Color(0xFFFFF9C4),  // Amarillo claro
                    Color(0xFFFFF59D)   // Amarillo
                )
            )
            3 -> Brush.linearGradient(
                colors = listOf(
                    Color(0xFFFFCCBC),  // Naranja claro
                    Color(0xFFFFAB91)   // Naranja
                )
            )
            4 -> Brush.linearGradient(
                colors = listOf(
                    Color(0xFFFF8A80),  // Rojo claro
                    Color(0xFFFF5252)   // Rojo
                )
            )
            5 -> Brush.linearGradient(
                colors = listOf(
                    Color(0xFFEA80FC),  // Púrpura claro
                    Color(0xFFE040FB)   // Púrpura
                )
            )
            6 -> Brush.linearGradient(
                colors = listOf(
                    Color(0xFFB388FF),  // Violeta claro
                    Color(0xFF7C4DFF)   // Violeta
                )
            )
            7 -> Brush.linearGradient(
                colors = listOf(
                    Color(0xFF8C9EFF),  // Índigo claro
                    Color(0xFF536DFE)   // Índigo
                )
            )
            8 -> Brush.linearGradient(
                colors = listOf(
                    Color(0xFF82B1FF),  // Azul medio claro
                    Color(0xFF448AFF)   // Azul medio
                )
            )
            9 -> Brush.linearGradient(
                colors = listOf(
                    Color(0xFF80D8FF),  // Cyan claro
                    Color(0xFF40C4FF)   // Cyan
                )
            )
            10 -> Brush.linearGradient(
                colors = listOf(
                    Color(0xFF84FFFF),  // Turquesa claro
                    Color(0xFF18FFFF)   // Turquesa
                )
            )
            11 -> Brush.linearGradient(
                colors = listOf(
                    Color(0xFFA7FFEB),  // Verde agua claro
                    Color(0xFF64FFDA)   // Verde agua
                )
            )
            else -> {
                // Para valores mayores a 11, generar gradientes dinámicamente
                // usando interpolación HSL para mantener armonía visual
                val hue1 = ((valor - 1) * 30f) % 360f
                val hue2 = (hue1 + 30f) % 360f
                
                Brush.linearGradient(
                    colors = listOf(
                        Color.hsl(hue1, 0.7f, 0.75f),
                        Color.hsl(hue2, 0.7f, 0.65f)
                    )
                )
            }
        }
    }
    
    /**
     * Obtiene el gradiente para el fondo del tablero.
     * Sutil para no competir visualmente con las fichas.
     */
    fun obtenerGradienteTablero(esOscuro: Boolean): Brush {
        return if (esOscuro) {
            Brush.linearGradient(
                colors = listOf(
                    Color(0xFF1A1A2E),  // Azul oscuro profundo
                    Color(0xFF16213E)   // Azul oscuro
                )
            )
        } else {
            Brush.linearGradient(
                colors = listOf(
                    Color(0xFFF5F5F5),  // Gris muy claro
                    Color(0xFFE0E0E0)   // Gris claro
                )
            )
        }
    }
    
    /**
     * Obtiene el gradiente para el fondo de la pantalla de juego.
     * Diferente al del tablero para crear separación visual.
     */
    fun obtenerGradienteFondoPantalla(esOscuro: Boolean): Brush {
        return if (esOscuro) {
            Brush.linearGradient(
                colors = listOf(
                    Color(0xFF0F0F1E),  // Casi negro con tinte azul
                    Color(0xFF1A1A2E)   // Azul oscuro profundo
                )
            )
        } else {
            Brush.linearGradient(
                colors = listOf(
                    Color(0xFFFFFFFF),  // Blanco
                    Color(0xFFF5F5F5)   // Gris muy claro
                )
            )
        }
    }
    
    /**
     * Obtiene el gradiente para el título "ZzzZ".
     * Vibrante y llamativo.
     */
    fun obtenerGradienteTitulo(): Brush {
        return Brush.linearGradient(
            colors = listOf(
                Color(0xFFFF6B6B),  // Rojo coral
                Color(0xFFFFD93D),  // Amarillo dorado
                Color(0xFF6BCF7F)   // Verde menta
            )
        )
    }
    
    /**
     * Obtiene el gradiente para el texto del nivel.
     * Complementario al título.
     */
    fun obtenerGradienteNivel(): Brush {
        return Brush.linearGradient(
            colors = listOf(
                Color(0xFF4ECDC4),  // Turquesa
                Color(0xFF556FB5)   // Azul índigo
            )
        )
    }
    
    /**
     * Obtiene el gradiente para tarjetas de puntuación.
     * Sutil para no competir con el contenido.
     */
    fun obtenerGradienteTarjeta(esOscuro: Boolean): Brush {
        return if (esOscuro) {
            Brush.linearGradient(
                colors = listOf(
                    Color(0xFF2C2C3E),  // Gris azulado oscuro
                    Color(0xFF3A3A4E)   // Gris azulado
                )
            )
        } else {
            Brush.linearGradient(
                colors = listOf(
                    Color(0xFFFFFFFF),  // Blanco
                    Color(0xFFF0F0F5)   // Gris muy claro con tinte azul
                )
            )
        }
    }
    
    /**
     * Obtiene gradientes únicos para cada botón de acción.
     */
    fun obtenerGradienteBotonDeshacer(): Brush {
        return Brush.linearGradient(
            colors = listOf(
                Color(0xFF667EEA),  // Azul
                Color(0xFF64B5F6)   // Cyan
            )
        )
    }
    
    fun obtenerGradienteBotonNuevoJuego(): Brush {
        return Brush.linearGradient(
            colors = listOf(
                Color(0xFF66BB6A),  // Verde
                Color(0xFF9CCC65)   // Lima
            )
        )
    }
    
    fun obtenerGradienteBotonPartidasGuardadas(): Brush {
        return Brush.linearGradient(
            colors = listOf(
                Color(0xFFAB47BC),  // Púrpura
                Color(0xFFEC407A)   // Magenta
            )
        )
    }
    
    fun obtenerGradienteBotonMenu(): Brush {
        return Brush.linearGradient(
            colors = listOf(
                Color(0xFFFF7043),  // Naranja
                Color(0xFFFFCA28)   // Amarillo
            )
        )
    }
}
```

### 3. CalculadorContraste (Nueva Utilidad)

```kotlin
package com.buenhijogames.zzzz.presentacion.pantalla.componentes

import androidx.annotation.Keep
import androidx.compose.ui.graphics.Color

/**
 * Utilidad para calcular colores de texto con contraste óptimo sobre gradientes.
 * Implementa el algoritmo de luminosidad relativa según WCAG 2.0.
 */
@Keep
object CalculadorContraste {
    
    /**
     * Calcula el color de texto óptimo (blanco o negro) para un gradiente.
     * Usa la luminosidad promedio de los colores del gradiente.
     * 
     * @param colores Lista de colores que componen el gradiente
     * @return Color.White si el fondo es oscuro, Color.Black si es claro
     */
    fun obtenerColorTextoParaGradiente(colores: List<Color>): Color {
        val luminosidadPromedio = colores.map { calcularLuminosidad(it) }.average()
        return if (luminosidadPromedio < 0.5f) Color.White else Color.Black
    }
    
    /**
     * Calcula la luminosidad relativa de un color según WCAG 2.0.
     * Fórmula: L = 0.2126 * R + 0.7152 * G + 0.0722 * B
     * donde R, G, B son valores linealizados (gamma-corrected).
     * 
     * @param color Color a analizar
     * @return Luminosidad en el rango [0, 1]
     */
    private fun calcularLuminosidad(color: Color): Float {
        val r = linealizarComponente(color.red)
        val g = linealizarComponente(color.green)
        val b = linealizarComponente(color.blue)
        
        return 0.2126f * r + 0.7152f * g + 0.0722f * b
    }
    
    /**
     * Linealiza un componente de color (gamma correction).
     * Convierte de sRGB a espacio lineal.
     */
    private fun linealizarComponente(componente: Float): Float {
        return if (componente <= 0.03928f) {
            componente / 12.92f
        } else {
            Math.pow(((componente + 0.055) / 1.055).toDouble(), 2.4).toFloat()
        }
    }
    
    /**
     * Obtiene el color de texto para un valor de ficha específico.
     * Extrae los colores del gradiente y calcula el contraste.
     */
    fun obtenerColorTextoParaValor(valor: Int): Color {
        // Extraer colores del gradiente
        val colores = when (valor) {
            1 -> listOf(Color(0xFFE3F2FD), Color(0xFFBBDEFB))
            2 -> listOf(Color(0xFFFFF9C4), Color(0xFFFFF59D))
            3 -> listOf(Color(0xFFFFCCBC), Color(0xFFFFAB91))
            4 -> listOf(Color(0xFFFF8A80), Color(0xFFFF5252))
            5 -> listOf(Color(0xFFEA80FC), Color(0xFFE040FB))
            6 -> listOf(Color(0xFFB388FF), Color(0xFF7C4DFF))
            7 -> listOf(Color(0xFF8C9EFF), Color(0xFF536DFE))
            8 -> listOf(Color(0xFF82B1FF), Color(0xFF448AFF))
            9 -> listOf(Color(0xFF80D8FF), Color(0xFF40C4FF))
            10 -> listOf(Color(0xFF84FFFF), Color(0xFF18FFFF))
            11 -> listOf(Color(0xFFA7FFEB), Color(0xFF64FFDA))
            else -> {
                val hue1 = ((valor - 1) * 30f) % 360f
                val hue2 = (hue1 + 30f) % 360f
                listOf(
                    Color.hsl(hue1, 0.7f, 0.75f),
                    Color.hsl(hue2, 0.7f, 0.65f)
                )
            }
        }
        
        return obtenerColorTextoParaGradiente(colores)
    }
}
```

### 4. RenderizadorModoVisual (Extendido)

```kotlin
// Añadir al archivo existente RenderizadorModoVisual.kt

/**
 * Renderiza una ficha según el modo visual activo.
 * Ahora incluye soporte para modo Gradiente.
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
        ModoVisual.Clasico -> RenderizarFichaClasica(...)
        ModoVisual.Neon -> RenderizarFichaNeon(...)
        ModoVisual.Gradiente -> RenderizarFichaGradiente(  // NUEVO
            ficha = ficha,
            etiqueta = etiqueta,
            esOscuro = esOscuro,
            tamanoFuente = tamanoFuente,
            modifier = modifier
        )
    }
}


/**
 * Renderizado con gradientes - fichas con fondos de gradiente y texto contrastado.
 * NUEVA FUNCIÓN para modo Gradiente.
 */
@Keep
@Composable
private fun RenderizarFichaGradiente(
    ficha: Ficha?,
    etiqueta: String,
    esOscuro: Boolean,
    tamanoFuente: TextUnit,
    modifier: Modifier
) {
    // Animación de color suave para transiciones
    val colorFondoAnimado by animateColorAsState(
        targetValue = if (ficha != null) Color.Transparent else {
            if (esOscuro) Color(0xFF0A0A0A) else Color(0xFFF5F5F5)
        },
        animationSpec = tween(durationMillis = 200),
        label = "colorFondoGradiente"
    )
    
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        if (ficha != null) {
            // Canvas para dibujar el gradiente y el borde
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(8.dp))
            ) {
                val gradiente = PaletaGradientes.obtenerGradienteParaValor(ficha.valor)
                val radio = 8.dp.toPx()
                
                // Dibujar fondo con gradiente
                drawRoundRect(
                    brush = gradiente,
                    cornerRadius = CornerRadius(radio, radio)
                )
                
                // Dibujar borde sutil con brillo
                val colorBorde = if (esOscuro) {
                    Color.White.copy(alpha = 0.3f)
                } else {
                    Color.Black.copy(alpha = 0.3f)
                }
                
                drawRoundRect(
                    color = colorBorde,
                    cornerRadius = CornerRadius(radio, radio),
                    style = Stroke(width = 2.dp.toPx())
                )
            }
            
            // Texto con color calculado para contraste óptimo
            val colorTexto = CalculadorContraste.obtenerColorTextoParaValor(ficha.valor)
            Text(
                text = etiqueta,
                color = colorTexto,
                fontSize = tamanoFuente,
                fontWeight = FontWeight.Bold
            )
        } else {
            // Celda vacía con fondo sólido
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(8.dp))
                    .background(colorFondoAnimado)
            )
        }
    }
}


/**
 * Obtiene el color/gradiente de fondo del tablero según el modo visual.
 * EXTENDIDO para soportar modo Gradiente.
 */
fun obtenerColorFondoTablero(modoVisual: ModoVisual, esOscuro: Boolean): Any {
    return when (modoVisual) {
        ModoVisual.Clasico -> {
            if (esOscuro) Color(0xFF4A4458) else Color(0xFFBBADA0)
        }
        ModoVisual.Neon -> {
            if (esOscuro) Color(0xFF000000) else Color(0xFF0D0D0D)
        }
        ModoVisual.Gradiente -> {  // NUEVO
            PaletaGradientes.obtenerGradienteTablero(esOscuro)
        }
    }
}
```

### 5. BotonModoVisual (Extendido)

```kotlin
// Modificar el archivo existente BotonModoVisual.kt

/**
 * Botón para alternar entre modos visuales.
 * EXTENDIDO para ciclo de 3 modos: Clásico → Neon → Gradiente → Clásico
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
                // Muestra icono de Neon (siguiente modo)
                IconoNeon(
                    color = MaterialTheme.colorScheme.primary,
                    size = 32.dp
                )
            }
            ModoVisual.Neon -> {
                // Muestra icono de Gradiente (siguiente modo) - NUEVO
                IconoGradiente(
                    color = MaterialTheme.colorScheme.primary,
                    size = 32.dp
                )
            }
            ModoVisual.Gradiente -> {  // NUEVO
                // Muestra icono de Clásico (siguiente modo)
                IconoClasico(
                    color = MaterialTheme.colorScheme.primary,
                    size = 32.dp
                )
            }
        }
    }
}

/**
 * Icono personalizado para modo Gradiente (cuadrado con gradiente diagonal).
 * NUEVA FUNCIÓN.
 */
@Keep
@Composable
fun IconoGradiente(
    color: Color,
    size: Dp,
    modifier: Modifier = Modifier,
    conCirculoNeon: Boolean = false
) {
    Canvas(
        modifier = modifier.size(size)
    ) {
        val padding = this.size.minDimension * 0.2f
        val cornerRadius = 8f
        
        // Círculo de neón si está habilitado (para modo Neon)
        if (conCirculoNeon) {
            val centerX = this.size.width / 2
            val centerY = this.size.height / 2
            val radioCirculo = this.size.minDimension / 2.2f
            val grosorBorde = 3f
            
            for (i in 2 downTo 1) {
                val grosorGlow = grosorBorde * (1 + i * 0.5f)
                val alphaGlow = 0.2f / i
                
                drawCircle(
                    color = color.copy(alpha = alphaGlow),
                    radius = radioCirculo,
                    center = Offset(centerX, centerY),
                    style = Stroke(width = grosorGlow)
                )
            }
            
            drawCircle(
                color = color,
                radius = radioCirculo,
                center = Offset(centerX, centerY),
                style = Stroke(width = grosorBorde)
            )
        }
        
        // Cuadrado con gradiente diagonal (3 colores)
        val gradiente = Brush.linearGradient(
            colors = listOf(
                Color(0xFFFF6B6B),  // Rojo coral
                Color(0xFFFFD93D),  // Amarillo dorado
                Color(0xFF6BCF7F)   // Verde menta
            ),
            start = Offset(padding, padding),
            end = Offset(this.size.width - padding, this.size.height - padding)
        )
        
        drawRoundRect(
            brush = gradiente,
            topLeft = Offset(padding, padding),
            size = Size(
                this.size.width - padding * 2,
                this.size.height - padding * 2
            ),
            cornerRadius = CornerRadius(cornerRadius, cornerRadius)
        )
    }
}
```

### 6. TemaViewModel (Extendido)

```kotlin
// Modificar la función alternarModoVisual() en TemaViewModel.kt

/**
 * Alterna entre los modos visuales en ciclo.
 * EXTENDIDO para ciclo de 3 modos: Clásico → Neon → Gradiente → Clásico
 */
fun alternarModoVisual() {
    viewModelScope.launch {
        val nuevoModo = when (modoVisual.value) {
            ModoVisual.Clasico -> ModoVisual.Neon
            ModoVisual.Neon -> ModoVisual.Gradiente  // NUEVO
            ModoVisual.Gradiente -> ModoVisual.Clasico  // NUEVO
        }
        temaRepositorio.establecerModoVisual(nuevoModo)
    }
}
```

## Data Models

### ModoVisual.Gradiente (Data Object)

```kotlin
@Keep
data object Gradiente : ModoVisual {
    override val id = "gradiente"
    override val nombreRes = R.string.visual_mode_gradient
}
```

**Propiedades:**
- `id`: "gradiente" (String) - Identificador único para persistencia
- `nombreRes`: R.string.visual_mode_gradient (Int) - Referencia a recurso localizado

### Extensiones de DataStore

**Sin cambios necesarios** - El sistema existente ya soporta cualquier id de ModoVisual.

**Valor persistido:** `"gradiente"`

**Deserialización:** `ModoVisual.fromId("gradiente")` → `ModoVisual.Gradiente`

### Sin Cambios en Room Database

Este feature NO requiere cambios en Room Database porque:
- El modo visual es una preferencia de UI
- Se persiste en DataStore (no en Room)
- No afecta datos de juego ni partidas guardadas

## Correctness Properties

*A property is a characteristic or behavior that should hold true across all valid executions of a system-essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.*

Basándome en el análisis de prework, he identificado las siguientes propiedades testeables:


### Property Reflection

Revisando todas las propiedades identificadas en el prework para eliminar redundancias:

**Propiedades de Gradientes (2.2, 2.3, 2.6):**
- 2.2: Retornar gradiente válido para valores 1-11
- 2.3: Cada gradiente tiene al menos 2 colores distintos
- 2.6: Generar gradientes para valores >11
- **Consolidación**: Estas pueden combinarse en una propiedad más general: "Para cualquier valor de ficha, obtenerGradienteParaValor() debe retornar un gradiente válido con al menos 2 colores distintos"

**Propiedades de Contraste (4.3, 4.4, 4.5):**
- 4.3: Luminosidad < 0.5 → Color.White
- 4.4: Luminosidad >= 0.5 → Color.Black
- 4.5: El texto usa el color calculado
- **Consolidación**: Estas pueden combinarse en una propiedad: "Para cualquier ficha, el color de texto debe ser White si luminosidad < 0.5, Black si >= 0.5"

**Propiedades de Tablero (6.2, 6.3):**
- 6.2: Gradiente oscuro cuando tema oscuro
- 6.3: Gradiente claro cuando tema claro
- **Consolidación**: Pueden combinarse: "El gradiente del tablero debe tener luminosidad apropiada según el tema"

**Propiedades de Contraste en UI (6.1.6, 6.1.8):**
- 6.1.6: Texto de tarjetas contrasta con gradiente
- 6.1.8: Iconos de botones contrastan con gradiente
- **Consolidación**: Pueden combinarse: "Para cualquier elemento de UI con gradiente, el texto/icono debe tener contraste adecuado"

**Propiedades de No-Regresión (11.1, 11.2, 11.3, 11.4, 11.5):**
- Todas verifican que los modos existentes no cambien
- **Consolidación**: Pueden combinarse en una propiedad general: "Para cualquier modo existente (Clásico, Neon), el comportamiento debe ser idéntico al anterior"

**Propiedades de Persistencia (12.1, 12.2, 12.3):**
- Todas son parte del round-trip de serialización
- **Consolidación**: Una sola propiedad de round-trip: "Serializar y deserializar ModoVisual.Gradiente debe preservar el valor"

**Propiedades de Estabilidad (15.1, 15.2, 15.3, 15.5, 15.6):**
- Todas verifican que el sistema no se rompa
- **Consolidación**: Pueden combinarse: "Activar modo Gradiente no debe afectar la lógica de juego ni causar crashes"

Después de la reflexión, las propiedades finales son:

### Property 1: Generación de Gradientes Válidos

*Para cualquier* valor de ficha (positivo), la función obtenerGradienteParaValor() debe retornar un Brush.linearGradient con al menos dos colores distintos.

**Validates: Requirements 2.2, 2.3, 2.6**

### Property 2: Contraste de Texto Automático

*Para cualquier* valor de ficha, el color de texto calculado debe ser Color.White cuando la luminosidad promedio del gradiente sea menor a 0.5, y Color.Black cuando sea mayor o igual a 0.5.

**Validates: Requirements 4.3, 4.4, 4.5**

### Property 3: Luminosidad del Gradiente del Tablero

*Para cualquier* tema (oscuro o claro), el gradiente del tablero debe tener una luminosidad promedio apropiada: menor a 0.3 para tema oscuro, mayor a 0.7 para tema claro.

**Validates: Requirements 6.2, 6.3**


### Property 4: Contraste en Elementos de UI

*Para cualquier* elemento de UI con fondo de gradiente (tarjetas, botones), el color del texto o icono debe tener un contraste adecuado (luminosidad opuesta al fondo).

**Validates: Requirements 6.1.6, 6.1.8**

### Property 5: Diferenciación de Gradientes

*Para cualquier* par de gradientes (fondo de pantalla, tablero), los colores deben ser diferentes para crear separación visual.

**Validates: Requirements 6.1.9**

### Property 6: Saturación de Botones

*Para cualquier* botón de acción, el gradiente debe tener una saturación promedio mayor a 0.5 para destacar sobre el fondo.

**Validates: Requirements 7.1.8**

### Property 7: Opacidad de Botones Deshabilitados

*Para cualquier* botón deshabilitado, el gradiente debe aplicarse con opacidad de 0.38f.

**Validates: Requirements 7.1.7**

### Property 8: Ciclo de Modos Visuales

*Para cualquier* modo visual actual, alternar el modo debe seguir el ciclo: Clásico → Neon → Gradiente → Clásico.

**Validates: Requirements 8.1, 8.2, 8.3**

### Property 9: Persistencia de Modo Visual

*Para cualquier* modo visual, serializar y luego deserializar debe preservar el valor original (round-trip property).

**Validates: Requirements 8.4, 12.1, 12.2, 12.3**

### Property 10: Preservación del Estado de Juego

*Para cualquier* cambio de modo visual, el estado de la partida (tablero, puntuación, historial) debe permanecer sin cambios.

**Validates: Requirements 8.5, 15.6**

### Property 11: Preservación de Animaciones Existentes

*Para cualquier* ficha con animación de movimiento o fusión, cambiar al modo Gradiente debe preservar el comportamiento de la animación.

**Validates: Requirements 9.4**

### Property 12: No Regresión de Modos Existentes

*Para cualquier* modo existente (Clásico, Neon), el comportamiento de renderizado debe ser idéntico antes y después de añadir el modo Gradiente.

**Validates: Requirements 11.1, 11.2, 11.3, 11.4, 11.5**

### Property 13: Estabilidad del Sistema

*Para cualquier* operación de juego (mover, deshacer, nuevo juego, guardar), activar el modo Gradiente no debe causar crashes ni afectar la lógica de juego.

**Validates: Requirements 15.1, 15.2, 15.3, 15.5**

## Error Handling

### Manejo de Valores de Ficha Inválidos

**Escenario**: Se intenta obtener un gradiente para un valor de ficha inválido (≤0 o no numérico).

**Estrategia**: 
- La función `obtenerGradienteParaValor()` debe manejar valores ≤0 retornando un gradiente por defecto
- Para valores muy grandes (>1000), usar el algoritmo de interpolación HSL con módulo para evitar overflow

**Implementación**:
```kotlin
fun obtenerGradienteParaValor(valor: Int): Brush {
    val valorSeguro = valor.coerceAtLeast(1)  // Mínimo 1
    // ... resto de la lógica
}
```

### Manejo de Deserialización Fallida

**Escenario**: DataStore contiene un id de modo visual corrupto o desconocido.

**Estrategia**:
- `ModoVisual.fromId()` ya implementa fallback a `ModoVisual.Clasico`
- No se requieren cambios adicionales

**Implementación existente**:
```kotlin
fun fromId(id: String): ModoVisual = when (id) {
    Clasico.id -> Clasico
    Neon.id -> Neon
    Gradiente.id -> Gradiente
    else -> Clasico  // Fallback seguro
}
```


### Manejo de Colores Inválidos en Cálculo de Contraste

**Escenario**: Se intenta calcular contraste para una lista vacía de colores.

**Estrategia**:
- Validar que la lista de colores no esté vacía
- Retornar Color.White como valor por defecto seguro

**Implementación**:
```kotlin
fun obtenerColorTextoParaGradiente(colores: List<Color>): Color {
    if (colores.isEmpty()) return Color.White
    val luminosidadPromedio = colores.map { calcularLuminosidad(it) }.average()
    return if (luminosidadPromedio < 0.5f) Color.White else Color.Black
}
```

### Manejo de Errores de Renderizado

**Escenario**: Fallo al renderizar un gradiente en Canvas.

**Estrategia**:
- Compose maneja automáticamente errores de renderizado
- Si un gradiente falla, el sistema debe degradar gracefully a un color sólido
- Logging de errores para debugging

**Implementación**:
```kotlin
try {
    drawRoundRect(brush = gradiente, ...)
} catch (e: Exception) {
    // Fallback a color sólido
    drawRoundRect(color = Color.Gray, ...)
    Log.e("RenderizadorGradiente", "Error al renderizar gradiente", e)
}
```

## Testing Strategy

### Enfoque Dual de Testing

Este feature requiere tanto unit tests como property-based tests para cobertura completa:

**Unit Tests**: 
- Ejemplos específicos de gradientes para valores conocidos
- Casos de borde (valor 1, valor 11, valor 12)
- Ejemplos de cálculo de contraste
- Ciclo de alternancia de modos
- Deserialización de id "gradiente"

**Property-Based Tests**:
- Generación de gradientes válidos para cualquier valor
- Cálculo de contraste para cualquier combinación de colores
- Persistencia round-trip para cualquier modo
- Preservación de estado para cualquier operación

### Configuración de Property-Based Testing

**Biblioteca**: Usar Kotest Property Testing para Kotlin

**Configuración**:
```kotlin
dependencies {
    testImplementation("io.kotest:kotest-property:5.5.5")
    testImplementation("io.kotest:kotest-runner-junit5:5.5.5")
}
```

**Iteraciones mínimas**: 100 por test (debido a randomización)

**Formato de tags**:
```kotlin
// Feature: gradient-visual-mode, Property 1: Generación de Gradientes Válidos
@Test
fun `property - obtenerGradienteParaValor retorna gradiente válido para cualquier valor`() {
    checkAll(100, Arb.int(1..10000)) { valor ->
        val gradiente = PaletaGradientes.obtenerGradienteParaValor(valor)
        // Verificar que el gradiente tiene al menos 2 colores
        // (esto requiere introspección del Brush, puede ser difícil)
    }
}
```

### Unit Tests Específicos

**Test de Gradientes Predefinidos**:
```kotlin
@Test
fun `obtenerGradienteParaValor retorna gradientes específicos para valores 1-11`() {
    val gradiente1 = PaletaGradientes.obtenerGradienteParaValor(1)
    val gradiente11 = PaletaGradientes.obtenerGradienteParaValor(11)
    
    assertNotNull(gradiente1)
    assertNotNull(gradiente11)
}
```

**Test de Contraste**:
```kotlin
@Test
fun `obtenerColorTextoParaGradiente retorna blanco para colores oscuros`() {
    val coloresOscuros = listOf(Color(0xFF1A1A1A), Color(0xFF2A2A2A))
    val colorTexto = CalculadorContraste.obtenerColorTextoParaGradiente(coloresOscuros)
    
    assertEquals(Color.White, colorTexto)
}

@Test
fun `obtenerColorTextoParaGradiente retorna negro para colores claros`() {
    val coloresClaros = listOf(Color(0xFFF0F0F0), Color(0xFFFFFFFF))
    val colorTexto = CalculadorContraste.obtenerColorTextoParaGradiente(coloresClaros)
    
    assertEquals(Color.Black, colorTexto)
}
```

**Test de Ciclo de Modos**:
```kotlin
@Test
fun `alternarModoVisual cicla correctamente entre los tres modos`() = runTest {
    val viewModel = TemaViewModel(mockRepositorio)
    
    // Clásico → Neon
    viewModel.alternarModoVisual()
    assertEquals(ModoVisual.Neon, viewModel.modoVisual.value)
    
    // Neon → Gradiente
    viewModel.alternarModoVisual()
    assertEquals(ModoVisual.Gradiente, viewModel.modoVisual.value)
    
    // Gradiente → Clásico
    viewModel.alternarModoVisual()
    assertEquals(ModoVisual.Clasico, viewModel.modoVisual.value)
}
```

**Test de Deserialización**:
```kotlin
@Test
fun `fromId retorna Gradiente para id gradiente`() {
    val modo = ModoVisual.fromId("gradiente")
    assertEquals(ModoVisual.Gradiente, modo)
}

@Test
fun `fromId retorna Clasico para id desconocido`() {
    val modo = ModoVisual.fromId("desconocido")
    assertEquals(ModoVisual.Clasico, modo)
}
```

**Test de Persistencia**:
```kotlin
@Test
fun `modo Gradiente se persiste y restaura correctamente`() = runTest {
    val repositorio = TemaRepositorioImpl(context)
    
    // Guardar
    repositorio.establecerModoVisual(ModoVisual.Gradiente)
    
    // Restaurar
    val modoRestaurado = repositorio.modoVisual.first()
    assertEquals(ModoVisual.Gradiente, modoRestaurado)
}
```

### Tests de UI (Compose)

**Test de Renderizado**:
```kotlin
@Test
fun `RenderizadorFicha renderiza correctamente en modo Gradiente`() {
    composeTestRule.setContent {
        RenderizadorFicha(
            ficha = Ficha(valor = 5, id = 1),
            etiqueta = "E",
            modoVisual = ModoVisual.Gradiente,
            esOscuro = false,
            tamanoFuente = 24.sp
        )
    }
    
    composeTestRule.onNodeWithText("E").assertExists()
}
```

**Test de Botón de Modo**:
```kotlin
@Test
fun `BotonModoVisual muestra IconoGradiente cuando modo es Neon`() {
    composeTestRule.setContent {
        BotonModoVisual(
            modoActual = ModoVisual.Neon,
            onCambiarModo = {}
        )
    }
    
    // Verificar que se renderiza el icono de gradiente
    // (esto puede requerir tags de test en los composables)
}
```

### Tests de No-Regresión

**Test de Preservación de Modos Existentes**:
```kotlin
@Test
fun `modo Clasico renderiza igual que antes`() {
    // Capturar screenshot del modo Clásico antes de cambios
    // Comparar con screenshot después de añadir modo Gradiente
    // Usar Screenshot Testing (Paparazzi o similar)
}

@Test
fun `modo Neon renderiza igual que antes`() {
    // Similar al test anterior para modo Neon
}
```

### Consideraciones de Rendimiento

**Benchmarking de Renderizado**:
```kotlin
@Test
fun `renderizado de gradientes mantiene 60 FPS`() {
    // Usar Jetpack Compose Benchmark
    // Medir tiempo de recomposición con modo Gradiente
    // Verificar que no exceda 16ms por frame
}
```

**Profiling de Memoria**:
- Verificar que los gradientes no causan memory leaks
- Monitorear uso de memoria durante cambios de modo
- Usar Android Profiler para análisis

## Consideraciones de Rendimiento

### Optimización de Renderizado de Gradientes

**Problema**: Los gradientes pueden ser costosos de renderizar, especialmente con múltiples fichas.

**Soluciones**:

1. **Caching de Gradientes**:
```kotlin
object PaletaGradientes {
    private val cacheGradientes = mutableMapOf<Int, Brush>()
    
    fun obtenerGradienteParaValor(valor: Int): Brush {
        return cacheGradientes.getOrPut(valor) {
            // Generar gradiente solo si no está en cache
            generarGradiente(valor)
        }
    }
}
```

2. **Lazy Initialization**: Los gradientes se crean solo cuando se necesitan

3. **Recomposición Inteligente**: Usar `remember` y `derivedStateOf` para evitar recálculos innecesarios


### Optimización de Cálculo de Contraste

**Problema**: Calcular luminosidad para cada ficha puede ser costoso.

**Soluciones**:

1. **Pre-cálculo de Colores de Texto**:
```kotlin
object CalculadorContraste {
    private val cacheColoresTexto = mutableMapOf<Int, Color>()
    
    fun obtenerColorTextoParaValor(valor: Int): Color {
        return cacheColoresTexto.getOrPut(valor) {
            // Calcular solo si no está en cache
            calcularColorTexto(valor)
        }
    }
}
```

2. **Simplificación del Algoritmo**: Para valores 1-11, usar colores pre-calculados en lugar de calcular dinámicamente

### Optimización de Animaciones

**Problema**: Animar transiciones de gradientes puede causar jank.

**Soluciones**:

1. **Animación de Opacidad en lugar de Colores**: Más eficiente que animar gradientes completos

2. **Duración Corta**: 200ms es suficiente para transición suave sin impacto en rendimiento

3. **Hardware Acceleration**: Compose usa GPU automáticamente para renderizado de Canvas

### Métricas de Rendimiento Objetivo

- **Frame Time**: < 16ms (60 FPS)
- **Tiempo de Recomposición**: < 5ms por ficha
- **Uso de Memoria**: < 10MB adicionales para cache de gradientes
- **Tiempo de Cálculo de Contraste**: < 1ms por ficha

### Profiling y Monitoreo

**Herramientas**:
- Android Studio Profiler para CPU y memoria
- Jetpack Compose Layout Inspector para recomposiciones
- Systrace para análisis de frames

**Métricas a Monitorear**:
- Número de recomposiciones por cambio de modo
- Tiempo de renderizado de Canvas
- Uso de memoria durante juego prolongado
- Frame drops durante animaciones

## Diagramas de Flujo

### Flujo de Renderizado de Ficha con Gradiente

```mermaid
flowchart TD
    A[FichaComposable] --> B{ModoVisual?}
    B -->|Clásico| C[RenderizarFichaClasica]
    B -->|Neon| D[RenderizarFichaNeon]
    B -->|Gradiente| E[RenderizarFichaGradiente]
    
    E --> F[Obtener Gradiente]
    F --> G{Valor <= 11?}
    G -->|Sí| H[Gradiente Predefinido]
    G -->|No| I[Generar con HSL]
    
    H --> J[Calcular Color Texto]
    I --> J
    
    J --> K[Calcular Luminosidad]
    K --> L{Luminosidad < 0.5?}
    L -->|Sí| M[Color.White]
    L -->|No| N[Color.Black]
    
    M --> O[Renderizar Canvas]
    N --> O
    
    O --> P[Dibujar Gradiente]
    P --> Q[Dibujar Borde]
    Q --> R[Renderizar Texto]
```

### Flujo de Alternancia de Modos

```mermaid
flowchart TD
    A[Usuario presiona BotonModoVisual] --> B{Modo Actual?}
    B -->|Clásico| C[Cambiar a Neon]
    B -->|Neon| D[Cambiar a Gradiente]
    B -->|Gradiente| E[Cambiar a Clásico]
    
    C --> F[TemaViewModel.alternarModoVisual]
    D --> F
    E --> F
    
    F --> G[TemaRepositorio.establecerModoVisual]
    G --> H[DataStore.edit]
    H --> I[Persistir nuevo modo]
    
    I --> J[Flow emite nuevo valor]
    J --> K[Recomposición de UI]
    K --> L[Animación de transición 200ms]
    L --> M[UI actualizada con nuevo modo]
```

### Flujo de Cálculo de Contraste

```mermaid
flowchart TD
    A[Necesitar Color de Texto] --> B[obtenerColorTextoParaValor]
    B --> C{Valor en cache?}
    C -->|Sí| D[Retornar desde cache]
    C -->|No| E[Extraer colores del gradiente]
    
    E --> F[Para cada color]
    F --> G[Linealizar componentes RGB]
    G --> H[Calcular luminosidad]
    H --> I[Promediar luminosidades]
    
    I --> J{Promedio < 0.5?}
    J -->|Sí| K[Color.White]
    J -->|No| L[Color.Black]
    
    K --> M[Guardar en cache]
    L --> M
    M --> N[Retornar color]
    D --> N
```

## Localización de Recursos

### Recursos de String

Se deben añadir los siguientes recursos en todos los idiomas soportados:

**values/strings.xml** (Inglés):
```xml
<string name="visual_mode_gradient">Gradient</string>
```

**values-es/strings.xml** (Español):
```xml
<string name="visual_mode_gradient">Gradiente</string>
```

**values-ar/strings.xml** (Árabe):
```xml
<string name="visual_mode_gradient">متدرج</string>
```

**values-de/strings.xml** (Alemán):
```xml
<string name="visual_mode_gradient">Farbverlauf</string>
```

**values-fr/strings.xml** (Francés):
```xml
<string name="visual_mode_gradient">Dégradé</string>
```

**values-it/strings.xml** (Italiano):
```xml
<string name="visual_mode_gradient">Gradiente</string>
```

**values-pt/strings.xml** (Portugués):
```xml
<string name="visual_mode_gradient">Gradiente</string>
```

**values-ru/strings.xml** (Ruso):
```xml
<string name="visual_mode_gradient">Градиент</string>
```

**values-ja/strings.xml** (Japonés):
```xml
<string name="visual_mode_gradient">グラデーション</string>
```

**values-ko/strings.xml** (Coreano):
```xml
<string name="visual_mode_gradient">그라데이션</string>
```

**values-zh/strings.xml** (Chino):
```xml
<string name="visual_mode_gradient">渐变</string>
```

**values-hi/strings.xml** (Hindi):
```xml
<string name="visual_mode_gradient">ग्रेडिएंट</string>
```

## Protección ProGuard

### Reglas de ProGuard

Añadir al archivo `proguard-rules.pro`:

```proguard
# Mantener ModoVisual.Gradiente
-keep class com.buenhijogames.zzzz.dominio.modelo.ModoVisual$Gradiente { *; }

# Mantener funciones de PaletaGradientes
-keep class com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaGradientes { *; }

# Mantener funciones de CalculadorContraste
-keep class com.buenhijogames.zzzz.presentacion.pantalla.componentes.CalculadorContraste { *; }

# Mantener función RenderizarFichaGradiente
-keep class com.buenhijogames.zzzz.presentacion.pantalla.componentes.RenderizadorModoVisualKt {
    public static void RenderizarFichaGradiente(...);
}

# Mantener función IconoGradiente
-keep class com.buenhijogames.zzzz.presentacion.pantalla.componentes.BotonModoVisualKt {
    public static void IconoGradiente(...);
}
```

### Anotaciones @Keep

Todas las clases y funciones críticas ya están anotadas con `@Keep` en el diseño:
- `ModoVisual.Gradiente`
- `PaletaGradientes`
- `CalculadorContraste`
- `RenderizarFichaGradiente()`
- `IconoGradiente()`

## Plan de Implementación

### Fase 1: Modelo de Datos (1 archivo)

1. Modificar `ModoVisual.kt`:
   - Añadir `data object Gradiente`
   - Actualizar `fromId()`
   - Actualizar `valores()`

**Verificación**: Compilación exitosa, tests de deserialización pasan

### Fase 2: Paleta y Contraste (2 archivos nuevos)

2. Crear `PaletaGradientes.kt`:
   - Implementar gradientes para valores 1-11
   - Implementar generación dinámica para valores >11
   - Implementar gradientes para UI (tablero, pantalla, título, botones)

3. Crear `CalculadorContraste.kt`:
   - Implementar cálculo de luminosidad
   - Implementar selección de color de texto

**Verificación**: Tests unitarios de gradientes y contraste pasan

### Fase 3: Renderizado (1 archivo)

4. Modificar `RenderizadorModoVisual.kt`:
   - Añadir case `ModoVisual.Gradiente` en `RenderizadorFicha()`
   - Implementar `RenderizarFichaGradiente()`
   - Actualizar `obtenerColorFondoTablero()`

**Verificación**: Tests de renderizado pasan, UI muestra gradientes correctamente

### Fase 4: Controles de UI (2 archivos)

5. Modificar `BotonModoVisual.kt`:
   - Añadir case `ModoVisual.Neon` → mostrar `IconoGradiente()`
   - Añadir case `ModoVisual.Gradiente` → mostrar `IconoClasico()`
   - Implementar `IconoGradiente()`

6. Modificar `TemaViewModel.kt`:
   - Actualizar `alternarModoVisual()` para ciclo de 3 modos

**Verificación**: Tests de ciclo de modos pasan, botón alterna correctamente

### Fase 5: Adaptación de Pantalla Completa (1 archivo)

7. Modificar `PantallaJuego.kt`:
   - Aplicar gradiente de fondo cuando `ModoVisual.Gradiente`
   - Aplicar gradiente a título
   - Aplicar gradiente a texto de nivel
   - Aplicar gradientes a tarjetas
   - Aplicar gradientes a botones de acción

**Verificación**: Tests de UI completa pasan, toda la pantalla usa gradientes

### Fase 6: Localización (12 archivos)

8. Añadir `visual_mode_gradient` a todos los archivos `strings.xml`

**Verificación**: Compilación exitosa, strings aparecen en todos los idiomas

### Fase 7: Testing y Validación

9. Ejecutar suite completa de tests:
   - Unit tests
   - Property-based tests
   - UI tests
   - Tests de no-regresión

10. Profiling de rendimiento:
    - Verificar 60 FPS
    - Verificar uso de memoria
    - Verificar tiempo de recomposición

**Verificación**: Todos los tests pasan, métricas de rendimiento dentro de objetivos

### Fase 8: Documentación y Release

11. Actualizar documentación de usuario
12. Crear release notes
13. Build de release con ProGuard
14. Testing en dispositivos físicos

**Verificación**: Build de release funciona correctamente, no hay crashes

## Riesgos y Mitigaciones

### Riesgo 1: Rendimiento de Gradientes

**Descripción**: Renderizar múltiples gradientes puede causar frame drops.

**Probabilidad**: Media

**Impacto**: Alto (afecta experiencia de usuario)

**Mitigación**:
- Implementar caching de gradientes
- Profiling temprano en desarrollo
- Optimizar algoritmo de cálculo de contraste
- Considerar simplificar gradientes si es necesario

### Riesgo 2: Contraste Insuficiente

**Descripción**: El algoritmo de contraste puede no funcionar bien para todos los gradientes.

**Probabilidad**: Baja

**Impacto**: Alto (afecta legibilidad)

**Mitigación**:
- Testing exhaustivo con todos los valores de ficha
- Ajustar threshold de luminosidad si es necesario
- Añadir sombras al texto como fallback
- Testing con usuarios reales

### Riesgo 3: Incompatibilidad con Versiones Antiguas de Android

**Descripción**: Algunas APIs de gradientes pueden no estar disponibles en versiones antiguas.

**Probabilidad**: Baja

**Impacto**: Medio

**Mitigación**:
- Verificar compatibilidad de APIs usadas
- Testing en dispositivos con Android mínimo soportado
- Implementar fallbacks si es necesario

### Riesgo 4: Regresión de Modos Existentes

**Descripción**: Cambios en código compartido pueden afectar modos Clásico y Neon.

**Probabilidad**: Baja

**Impacto**: Alto

**Mitigación**:
- Tests de no-regresión exhaustivos
- Code review cuidadoso
- No modificar funciones existentes de renderizado
- Testing manual de todos los modos

### Riesgo 5: Problemas de Localización

**Descripción**: Traducciones incorrectas o faltantes.

**Probabilidad**: Media

**Impacto**: Bajo

**Mitigación**:
- Verificar todas las traducciones con hablantes nativos
- Testing en todos los idiomas soportados
- Fallback a inglés si falta traducción

## Conclusión

Este diseño implementa el modo visual Gradiente de manera extensible, manteniendo la estabilidad de los modos existentes y siguiendo los principios arquitectónicos establecidos. La implementación se divide en fases claras, con verificación en cada paso, y considera aspectos de rendimiento, testing, localización y protección de código.

El modo Gradiente proporciona una experiencia visual moderna y atractiva, con gradientes únicos para cada valor de ficha, contraste automático para legibilidad, y aplicación cohesiva en toda la UI. El sistema de caching y optimizaciones garantiza que el rendimiento se mantenga en 60 FPS, mientras que los tests exhaustivos (unit y property-based) aseguran la corrección y estabilidad del sistema.
