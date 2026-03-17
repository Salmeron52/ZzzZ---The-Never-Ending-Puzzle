# Diseño Técnico: Modo Visual Cristal (Glassmorphism)

## 1. Visión General del Diseño

El modo Cristal implementa un estilo glassmorphism moderno inspirado en iOS, utilizando la arquitectura extensible de modos visuales existente. El diseño se centra en crear fichas semi-transparentes con bordes brillantes y colores pastel, manteniendo legibilidad perfecta y rendimiento óptimo.

## 2. Arquitectura del Sistema

### 2.1 Diagrama de Componentes

```
┌─────────────────────────────────────────────────────────────┐
│                     PantallaJuego                           │
│  ┌─────────────────────────────────────────────────────┐   │
│  │           EncabezadoJuego                           │   │
│  │  - Título con efecto cristal                        │   │
│  │  - Nivel con color pastel                           │   │
│  │  - Tarjetas glassmorphism                           │   │
│  │  - BotonModoVisual (IconoCristal)                   │   │
│  └─────────────────────────────────────────────────────┘   │
│  ┌─────────────────────────────────────────────────────┐   │
│  │           TableroComposable                         │   │
│  │  └─> RenderizadorModoVisual                        │   │
│  │       └─> RenderizarFichaCristal()                 │   │
│  │            - PaletaCristal                          │   │
│  │            - CalculadorContraste                    │   │
│  └─────────────────────────────────────────────────────┘   │
│  ┌─────────────────────────────────────────────────────┐   │
│  │           PieJuego                                  │   │
│  │  - Botones con glassmorphism                        │   │
│  │  - IconButtonConCirculoNeon (adaptado)             │   │
│  └─────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
         │                    │                    │
         ▼                    ▼                    ▼
┌──────────────┐    ┌──────────────┐    ┌──────────────┐
│ ModoVisual   │    │ PaletaCristal│    │ Calculador   │
│   .Cristal   │    │              │    │  Contraste   │
└──────────────┘    └──────────────┘    └──────────────┘
         │
         ▼
┌──────────────────────────────────────────────────────┐
│              TemaViewModel                           │
│  - alternarModoVisual()                              │
│  - Ciclo: Clásico → Neon → Gradiente → Cristal     │
└──────────────────────────────────────────────────────┘
         │
         ▼
┌──────────────────────────────────────────────────────┐
│              TemaRepositorio                         │
│  - DataStore persistence                             │
│  - Serialización: "cristal"                          │
└──────────────────────────────────────────────────────┘
```

### 2.2 Flujo de Datos

```
Usuario toca botón modo visual
         │
         ▼
TemaViewModel.alternarModoVisual()
         │
         ▼
Determina siguiente modo (Cristal)
         │
         ▼
TemaRepositorio.establecerModoVisual(Cristal)
         │
         ▼
DataStore guarda "cristal"
         │
         ▼
StateFlow emite ModoVisual.Cristal
         │
         ▼
PantallaJuego recompone con nuevo modo
         │
         ├─> EncabezadoJuego aplica colores cristal
         ├─> TableroComposable → RenderizarFichaCristal()
         └─> PieJuego aplica glassmorphism a botones
```

## 3. Diseño Detallado de Componentes

### 3.1 Modelo de Dominio

#### ModoVisual.kt

```kotlin
sealed interface ModoVisual {
    val id: String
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
    
    @Keep
    data object Gradiente : ModoVisual {
        override val id = "gradiente"
        override val nombreRes = R.string.visual_mode_gradient
    }
    
    @Keep
    data object Cristal : ModoVisual {  // NUEVO
        override val id = "cristal"
        override val nombreRes = R.string.visual_mode_crystal
    }
    
    companion object {
        fun fromId(id: String): ModoVisual = when (id) {
            "clasico" -> Clasico
            "neon" -> Neon
            "gradiente" -> Gradiente
            "cristal" -> Cristal  // NUEVO
            else -> Clasico
        }
        
        fun valores(): List<ModoVisual> = listOf(
            Clasico, Neon, Gradiente, Cristal  // NUEVO
        )
    }
}
```

### 3.2 Paleta de Colores Cristal

#### PaletaCristal.kt

```kotlin
@Keep
object PaletaCristal {
    
    // Colores pastel base para cada valor
    private val coloresPastel = mapOf(
        1 to Color(0xFFB3D9FF),   // Azul pastel
        2 to Color(0xFFFFF4B3),   // Amarillo pastel
        3 to Color(0xFFFFD9B3),   // Melocotón pastel
        4 to Color(0xFFFFB3D9),   // Rosa pastel
        5 to Color(0xFFE6B3FF),   // Lavanda pastel
        6 to Color(0xFFD9B3FF),   // Lila pastel
        7 to Color(0xFFB3C2FF),   // Índigo pastel
        8 to Color(0xFFB3E6FF),   // Celeste pastel
        9 to Color(0xFFB3FFF4),   // Aqua pastel
        10 to Color(0xFFB3FFD9),  // Menta pastel
        11 to Color(0xFFD9FFB3)   // Verde pastel
    )
    
    /**
     * Obtiene el color pastel base para un valor de ficha.
     * Para valores >11, genera colores dinámicamente con HSL.
     */
    fun obtenerColorCristalParaValor(valor: Int): Color {
        return coloresPastel[valor] ?: run {
            // Generación dinámica para valores >11
            val hue = ((valor - 1) * 30f) % 360f
            Color.hsl(hue, saturation = 0.3f, lightness = 0.85f)
        }
    }
    
    /**
     * Obtiene el alpha del fondo según el valor.
     * Valores más altos tienen mayor opacidad para mejor legibilidad.
     */
    fun obtenerAlphaFondo(valor: Int): Float {
        return when {
            valor <= 3 -> 0.15f
            valor <= 7 -> 0.20f
            else -> 0.25f
        }
    }
    
    /**
     * Obtiene el alpha del borde según el valor.
     * Bordes más visibles en valores altos.
     */
    fun obtenerAlphaBorde(valor: Int): Float {
        return when {
            valor <= 3 -> 0.4f
            valor <= 7 -> 0.5f
            else -> 0.6f
        }
    }
    
    /**
     * Obtiene el color del borde brillante según el tema.
     */
    fun obtenerColorBordeCristal(esOscuro: Boolean): Color {
        return if (esOscuro) {
            Color.White
        } else {
            Color(0xFF666666)  // Gris medio
        }
    }
    
    /**
     * Obtiene el color de fondo para celdas vacías.
     */
    fun obtenerColorCeldaVacia(esOscuro: Boolean): Color {
        return if (esOscuro) {
            Color.White.copy(alpha = 0.05f)
        } else {
            Color.Black.copy(alpha = 0.05f)
        }
    }
    
    /**
     * Obtiene el color de borde para celdas vacías.
     */
    fun obtenerColorBordeCeldaVacia(esOscuro: Boolean): Color {
        return if (esOscuro) {
            Color.White.copy(alpha = 0.1f)
        } else {
            Color.Black.copy(alpha = 0.1f)
        }
    }
    
    // Colores para UI
    
    fun obtenerColorFondoPantalla(esOscuro: Boolean): Color {
        return if (esOscuro) {
            Color(0xFF0A0A0A).copy(alpha = 0.95f)
        } else {
            Color(0xFFFAFAFA).copy(alpha = 0.95f)
        }
    }
    
    fun obtenerColorTitulo(): Color {
        return Color(0xFF6B9FFF).copy(alpha = 0.9f)  // Azul brillante
    }
    
    fun obtenerColorNivel(): Color {
        return Color(0xFFFF6B9F).copy(alpha = 0.85f)  // Rosa brillante
    }
    
    fun obtenerColorTarjeta(esOscuro: Boolean): Color {
        return if (esOscuro) {
            Color.White.copy(alpha = 0.2f)
        } else {
            Color.Black.copy(alpha = 0.15f)
        }
    }
    
    fun obtenerColorBordeTarjeta(esOscuro: Boolean): Color {
        return if (esOscuro) {
            Color.White.copy(alpha = 0.5f)
        } else {
            Color.Black.copy(alpha = 0.3f)
        }
    }
    
    // Colores para botones de acción
    
    fun obtenerColorBotonDeshacer(): Color {
        return Color(0xFFB3D9FF)  // Azul pastel
    }
    
    fun obtenerColorBotonNuevoJuego(): Color {
        return Color(0xFFD9FFB3)  // Verde pastel
    }
    
    fun obtenerColorBotonPartidasGuardadas(): Color {
        return Color(0xFFE6B3FF)  // Lavanda pastel
    }
    
    fun obtenerColorBotonMenu(): Color {
        return Color(0xFFFFD9B3)  // Melocotón pastel
    }
}
```

### 3.3 Renderizado de Fichas

#### RenderizadorModoVisual.kt - RenderizarFichaCristal()

```kotlin
@Keep
@Composable
private fun RenderizarFichaCristal(
    ficha: Ficha?,
    etiqueta: String,
    esOscuro: Boolean,
    tamanoFuente: TextUnit,
    modifier: Modifier = Modifier
) {
    // Animación de color de fondo
    val colorFondoTarget = if (ficha != null) {
        PaletaCristal.obtenerColorCristalParaValor(ficha.valor)
            .copy(alpha = PaletaCristal.obtenerAlphaFondo(ficha.valor))
    } else {
        PaletaCristal.obtenerColorCeldaVacia(esOscuro)
    }
    
    val colorFondo by animateColorAsState(
        targetValue = colorFondoTarget,
        animationSpec = tween(durationMillis = 200),
        label = "colorFondoCristal"
    )
    
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        if (ficha != null) {
            // Ficha con glassmorphism
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(8.dp))
            ) {
                val cornerRadius = CornerRadius(8.dp.toPx())
                
                // Fondo semi-transparente
                drawRoundRect(
                    color = colorFondo,
                    cornerRadius = cornerRadius
                )
                
                // Borde brillante
                val colorBorde = PaletaCristal.obtenerColorBordeCristal(esOscuro)
                    .copy(alpha = PaletaCristal.obtenerAlphaBorde(ficha.valor))
                
                drawRoundRect(
                    color = colorBorde,
                    cornerRadius = cornerRadius,
                    style = Stroke(width = 2.dp.toPx())
                )
            }
            
            // Texto con contraste automático
            val colorTexto = CalculadorContraste.obtenerColorTextoParaColor(
                PaletaCristal.obtenerColorCristalParaValor(ficha.valor)
            )
            
            Text(
                text = etiqueta,
                fontSize = tamanoFuente,
                fontWeight = FontWeight.Bold,
                color = colorTexto
            )
        } else {
            // Celda vacía
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(8.dp))
            ) {
                val cornerRadius = CornerRadius(8.dp.toPx())
                
                // Fondo muy sutil
                drawRoundRect(
                    color = colorFondo,
                    cornerRadius = cornerRadius
                )
                
                // Borde casi invisible
                drawRoundRect(
                    color = PaletaCristal.obtenerColorBordeCeldaVacia(esOscuro),
                    cornerRadius = cornerRadius,
                    style = Stroke(width = 1.dp.toPx())
                )
            }
        }
    }
}
```

### 3.4 Icono de Modo Cristal

#### BotonModoVisual.kt - IconoCristal()

```kotlin
@Composable
fun IconoCristal(
    color: Color,
    size: Dp,
    modifier: Modifier = Modifier,
    conCirculoNeon: Boolean = false
) {
    Canvas(
        modifier = modifier.size(size)
    ) {
        val centerX = this.size.width / 2
        val centerY = this.size.height / 2
        val padding = this.size.minDimension * 0.2f
        val cornerRadius = 8f
        
        // Círculo de neón si está habilitado
        if (conCirculoNeon) {
            val radioCirculo = this.size.minDimension / 2.2f
            val grosorBorde = 3f
            
            // Efecto glow (2 capas)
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
            
            // Círculo principal
            drawCircle(
                color = color,
                radius = radioCirculo,
                center = Offset(centerX, centerY),
                style = Stroke(width = grosorBorde)
            )
        }
        
        // Cuadrado con efecto cristal (relleno semi-transparente + borde brillante)
        
        // Relleno semi-transparente
        drawRoundRect(
            color = color.copy(alpha = 0.2f),
            topLeft = Offset(padding, padding),
            size = Size(
                this.size.width - padding * 2,
                this.size.height - padding * 2
            ),
            cornerRadius = CornerRadius(cornerRadius, cornerRadius)
        )
        
        // Borde brillante
        drawRoundRect(
            color = color.copy(alpha = 0.8f),
            topLeft = Offset(padding, padding),
            size = Size(
                this.size.width - padding * 2,
                this.size.height - padding * 2
            ),
            cornerRadius = CornerRadius(cornerRadius, cornerRadius),
            style = Stroke(width = 3f)
        )
    }
}
```

### 3.5 Adaptación de PantallaJuego

#### Cambios en PantallaJuego.kt

```kotlin
// Fondo de pantalla
val colorFondo = when (modoVisual) {
    ModoVisual.Clasico -> MaterialTheme.colorScheme.background
    ModoVisual.Neon -> if (esOscuro) Color(0xFF000000) else Color(0xFF0D0D0D)
    ModoVisual.Gradiente -> /* gradiente */
    ModoVisual.Cristal -> PaletaCristal.obtenerColorFondoPantalla(esOscuro)  // NUEVO
}

// Título
val colorTitulo = when (modoVisual) {
    ModoVisual.Clasico -> MaterialTheme.colorScheme.primary
    ModoVisual.Neon -> Color(0xFF00FFFF)
    ModoVisual.Gradiente -> /* gradiente */
    ModoVisual.Cristal -> PaletaCristal.obtenerColorTitulo()  // NUEVO
}

// Nivel
val colorNivel = when (modoVisual) {
    ModoVisual.Clasico -> MaterialTheme.colorScheme.secondary
    ModoVisual.Neon -> Color(0xFFFF00FF)
    ModoVisual.Gradiente -> /* gradiente */
    ModoVisual.Cristal -> PaletaCristal.obtenerColorNivel()  // NUEVO
}

// Tarjetas con glassmorphism
if (modoVisual == ModoVisual.Cristal) {
    Box(
        modifier = modifier
            .background(
                PaletaCristal.obtenerColorTarjeta(esOscuro),
                shape = RoundedCornerShape(12.dp)
            )
            .border(
                width = 1.dp,
                color = PaletaCristal.obtenerColorBordeTarjeta(esOscuro),
                shape = RoundedCornerShape(12.dp)
            )
    ) {
        // Contenido de tarjeta
    }
} else {
    // Tarjetas normales
}

// Botones con glassmorphism
if (modoVisual == ModoVisual.Cristal) {
    Box(
        modifier = Modifier
            .size(56.dp)
            .background(
                colorBoton.copy(alpha = 0.25f),
                shape = CircleShape
            )
            .border(
                width = 2.dp,
                color = colorBoton.copy(alpha = 0.6f),
                shape = CircleShape
            )
            .clickable(onClick = onClick)
    ) {
        // Icono
    }
} else {
    // Botones normales
}
```

### 3.6 TemaViewModel

#### Actualización del ciclo de modos

```kotlin
fun alternarModoVisual() {
    viewModelScope.launch {
        val nuevoModo = when (modoVisual.value) {
            ModoVisual.Clasico -> ModoVisual.Neon
            ModoVisual.Neon -> ModoVisual.Gradiente
            ModoVisual.Gradiente -> ModoVisual.Cristal  // NUEVO
            ModoVisual.Cristal -> ModoVisual.Clasico    // NUEVO
        }
        temaRepositorio.establecerModoVisual(nuevoModo)
    }
}
```

## 4. Propiedades de Corrección

### 4.1 Propiedades de Renderizado

**P1: Transparencia Consistente**
```
∀ ficha con valor v:
  alpha_fondo(v) ∈ [0.15, 0.25]
  alpha_borde(v) ∈ [0.4, 0.6]
```

**P2: Colores Pastel**
```
∀ color c en PaletaCristal:
  saturación(c) ≤ 0.4
  luminosidad(c) ≥ 0.80
```

**P3: Contraste de Texto**
```
∀ ficha f:
  contraste(texto(f), fondo(f)) ≥ 4.5:1  (WCAG AA)
```

**P4: Bordes Visibles**
```
∀ ficha f con valor v:
  grosor_borde(f) ∈ [1dp, 2dp]
  alpha_borde(f) > 0.3
```

### 4.2 Propiedades de Ciclo de Modos

**P5: Ciclo Completo**
```
alternar(Clasico) = Neon
alternar(Neon) = Gradiente
alternar(Gradiente) = Cristal
alternar(Cristal) = Clasico
```

**P6: Persistencia**
```
∀ modo m:
  guardar(m) → cargar() = m
```

**P7: Serialización**
```
serializar(Cristal) = "cristal"
deserializar("cristal") = Cristal
```

### 4.3 Propiedades de Preservación

**P8: No Modificación de Modos Existentes**
```
∀ modo m ∈ {Clasico, Neon, Gradiente}:
  renderizado_antes(m) = renderizado_después(m)
```

**P9: No Modificación de Lógica de Juego**
```
∀ movimiento mov:
  resultado_antes(mov) = resultado_después(mov)
```

**P10: No Pérdida de Datos**
```
∀ partida p:
  datos_antes(p) = datos_después(p)
```

### 4.4 Propiedades de Rendimiento

**P11: Frame Rate**
```
∀ frame f:
  tiempo_renderizado(f) < 16ms
  fps ≥ 60
```

**P12: Animaciones Fluidas**
```
∀ transición t:
  duración(t) = 200ms
  sin_frame_drops(t) = true
```

## 5. Estrategia de Testing

### 5.1 Testing Manual

#### Test 1: Activación del Modo Cristal
1. Abrir app en modo Clásico
2. Tocar botón de modo visual 3 veces
3. Verificar que se activa modo Cristal
4. **Esperado:** Fichas con efecto glassmorphism, bordes brillantes

#### Test 2: Ciclo de Modos
1. Iniciar en modo Clásico
2. Alternar modo 4 veces
3. Verificar secuencia: Clásico → Neon → Gradiente → Cristal → Clásico
4. **Esperado:** Ciclo completo funciona correctamente

#### Test 3: Legibilidad de Texto
1. Activar modo Cristal
2. Jugar hasta obtener fichas de valores 1-11
3. Verificar legibilidad del texto en cada ficha
4. **Esperado:** Texto perfectamente legible en todas las fichas

#### Test 4: Tema Claro/Oscuro
1. Activar modo Cristal en tema oscuro
2. Cambiar a tema claro
3. Verificar apariencia en ambos temas
4. **Esperado:** Colores se adaptan correctamente

#### Test 5: Persistencia
1. Activar modo Cristal
2. Cerrar app completamente
3. Reabrir app
4. **Esperado:** Modo Cristal se restaura

#### Test 6: Rendimiento
1. Activar modo Cristal
2. Jugar partida completa
3. Observar fluidez de animaciones
4. **Esperado:** 60 FPS constantes, sin lag

#### Test 7: Preservación de Modos Existentes
1. Probar modo Clásico
2. Probar modo Neon
3. Probar modo Gradiente
4. **Esperado:** Todos se ven exactamente igual que antes

### 5.2 Testing Automatizado (Opcional)

```kotlin
@Test
fun `modo cristal se serializa correctamente`() {
    val modo = ModoVisual.Cristal
    val id = modo.id
    val deserializado = ModoVisual.fromId(id)
    
    assertEquals("cristal", id)
    assertEquals(ModoVisual.Cristal, deserializado)
}

@Test
fun `ciclo de modos incluye cristal`() {
    val modos = ModoVisual.valores()
    
    assertTrue(modos.contains(ModoVisual.Cristal))
    assertEquals(4, modos.size)
}

@Test
fun `colores pastel tienen saturación baja`() {
    for (valor in 1..11) {
        val color = PaletaCristal.obtenerColorCristalParaValor(valor)
        // Verificar que es un color pastel (saturación baja, luminosidad alta)
        // Nota: Compose Color no expone HSL directamente
    }
}

@Test
fun `alpha de fondo está en rango válido`() {
    for (valor in 1..20) {
        val alpha = PaletaCristal.obtenerAlphaFondo(valor)
        assertTrue(alpha in 0.15f..0.25f)
    }
}

@Test
fun `alpha de borde está en rango válido`() {
    for (valor in 1..20) {
        val alpha = PaletaCristal.obtenerAlphaBorde(valor)
        assertTrue(alpha in 0.4f..0.6f)
    }
}
```

## 6. Consideraciones de Implementación

### 6.1 Limitaciones de Canvas

- **No hay backdrop blur nativo:** Simular glassmorphism con transparencias
- **No hay efectos de desenfoque:** Usar bordes brillantes para compensar
- **Overdraw:** Minimizar capas superpuestas para rendimiento

### 6.2 Optimizaciones

- Reutilizar `CalculadorContraste` existente
- Cachear colores calculados cuando sea posible
- Usar `animateColorAsState` para transiciones suaves
- Minimizar recomposiciones innecesarias

### 6.3 Compatibilidad

- Funciona en Android 7.0+ (API 24+)
- No requiere APIs específicas de versiones nuevas
- Compatible con todos los dispositivos soportados

## 7. Plan de Rollout

### Fase 1: Implementación Core (Tareas 1-6)
- Modelo de dominio
- PaletaCristal
- RenderizarFichaCristal
- Compilación y verificación

### Fase 2: UI Completa (Tareas 7-11)
- BotonModoVisual con IconoCristal
- TemaViewModel con ciclo de 4 modos
- Adaptación de PantallaJuego
- Compilación y verificación

### Fase 3: Localización y Testing (Tareas 12-19)
- Strings en 12 idiomas
- ProGuard rules
- Testing manual exhaustivo
- Verificación de preservación de modos existentes

## 8. Métricas de Éxito

- ✅ Modo Cristal funciona sin crashes
- ✅ Ciclo de 4 modos funciona correctamente
- ✅ Texto legible en todas las fichas (contraste ≥ 4.5:1)
- ✅ 60 FPS constantes
- ✅ Modos existentes sin cambios
- ✅ Preferencia se guarda y restaura
- ✅ Compila sin errores ni warnings
- ✅ Usuarios reportan experiencia visual positiva

## 9. Riesgos y Mitigaciones

| Riesgo | Probabilidad | Impacto | Mitigación |
|--------|--------------|---------|------------|
| Texto ilegible en fichas claras | Media | Alto | Usar CalculadorContraste, ajustar alpha |
| Rendimiento degradado | Baja | Alto | Optimizar overdraw, minimizar capas |
| Confusión con modo Gradiente | Media | Medio | Usar colores pastel distintivos |
| Apariencia diferente en temas | Media | Medio | Probar exhaustivamente ambos temas |

## 10. Conclusión

El diseño del modo Cristal aprovecha la arquitectura extensible existente y reutiliza componentes como `CalculadorContraste`. La implementación se centra en crear un efecto glassmorphism elegante mediante transparencias y bordes brillantes, sin depender de efectos de desenfoque no soportados nativamente. El diseño garantiza legibilidad, rendimiento y preservación completa de los modos existentes.
