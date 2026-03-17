# Plan de Implementación: Modo Visual Cristal (Glassmorphism)

## Resumen

Este plan implementa el cuarto modo visual para ZzzZ: el modo Cristal con estilo glassmorphism inspirado en iOS. Este modo proporciona una experiencia visual elegante mediante fichas semi-transparentes con bordes brillantes y colores pastel. La implementación aprovecha la arquitectura extensible existente, preservando completamente los modos Clásico, Neon y Gradiente.

## Tareas

- [x] 1. Extender modelo de dominio con modo Cristal
  - Añadir `data object Cristal` al sealed interface `ModoVisual` en `dominio/modelo/ModoVisual.kt`
  - Configurar `id = "cristal"` y `nombreRes = R.string.visual_mode_crystal`
  - Actualizar función `fromId()` para incluir case "cristal" → `ModoVisual.Cristal`
  - Actualizar función `valores()` para incluir `Cristal` en la lista retornada
  - Aplicar anotación `@Keep` al data object para protección ProGuard
  - _Requirements: 3.1.1, 3.1.2, 3.1.3_

- [x] 2. Crear utilidad de paleta de colores cristal
  - [x] 2.1 Crear archivo `PaletaCristal.kt` en `presentacion/pantalla/componentes/`
    - Crear object `PaletaCristal` con anotación `@Keep`
    - Definir mapa de colores pastel para valores 1-11
    - Implementar función `obtenerColorCristalParaValor(valor: Int): Color`
    - _Requirements: 3.2.3_

  - [x] 2.2 Implementar funciones de alpha
    - Implementar `obtenerAlphaFondo(valor: Int): Float` (retorna 0.15-0.25)
    - Implementar `obtenerAlphaBorde(valor: Int): Float` (retorna 0.4-0.6)
    - _Requirements: 3.2.2, 3.3.1_
  
  - [x] 2.3 Implementar funciones de colores de borde
    - Implementar `obtenerColorBordeCristal(esOscuro: Boolean): Color`
    - Implementar `obtenerColorCeldaVacia(esOscuro: Boolean): Color`
    - Implementar `obtenerColorBordeCeldaVacia(esOscuro: Boolean): Color`
    - _Requirements: 3.2.2, 3.2.6, 3.3.1_
  
  - [x] 2.4 Implementar colores para elementos de UI
    - Implementar `obtenerColorFondoPantalla(esOscuro: Boolean): Color`
    - Implementar `obtenerColorTitulo(): Color`
    - Implementar `obtenerColorNivel(): Color`
    - Implementar `obtenerColorTarjeta(esOscuro: Boolean): Color`
    - Implementar `obtenerColorBordeTarjeta(esOscuro: Boolean): Color`
    - _Requirements: 3.3.2, 3.6.1, 3.6.2, 3.6.3, 3.6.5_
  
  - [x] 2.5 Implementar colores para botones de acción
    - Implementar `obtenerColorBotonDeshacer(): Color`
    - Implementar `obtenerColorBotonNuevoJuego(): Color`
    - Implementar `obtenerColorBotonPartidasGuardadas(): Color`
    - Implementar `obtenerColorBotonMenu(): Color`
    - _Requirements: 3.3.2, 3.6.6_

- [x] 3. Checkpoint - Compilar y verificar utilidades
  - Compilar proyecto en Android Studio
  - Verificar que no hay errores de sintaxis ni imports faltantes
  - Verificar que las funciones de PaletaCristal compilan correctamente
  - Preguntar al usuario si hay dudas o problemas

- [x] 4. Extender RenderizadorModoVisual con renderizado cristal
  - [x] 4.1 Añadir case para modo Cristal en función `RenderizadorFicha()`
    - Modificar archivo `RenderizadorModoVisual.kt`
    - Añadir case `ModoVisual.Cristal` en el when statement
    - Delegar a nueva función `RenderizarFichaCristal()`
    - _Requirements: 3.2.1_
  
  - [x] 4.2 Implementar función `RenderizarFichaCristal()`
    - Crear función composable privada con anotación `@Keep`
    - Añadir parámetros: `ficha`, `etiqueta`, `esOscuro`, `tamanoFuente`, `modifier`
    - Implementar animación de color de fondo con `animateColorAsState()` (200ms)
    - Usar `Box` con `aspectRatio(1f)` y `padding(4.dp)`
    - _Requirements: 3.2.1, 3.2.5_

  - [x] 4.3 Implementar renderizado con Canvas para fichas con valor
    - Usar `Canvas` con `Modifier.fillMaxSize().clip(RoundedCornerShape(8.dp))`
    - Obtener color base con `PaletaCristal.obtenerColorCristalParaValor(ficha.valor)`
    - Aplicar alpha con `PaletaCristal.obtenerAlphaFondo(ficha.valor)`
    - Dibujar fondo semi-transparente con `drawRoundRect()`
    - Obtener color de borde con `PaletaCristal.obtenerColorBordeCristal(esOscuro)`
    - Aplicar alpha de borde con `PaletaCristal.obtenerAlphaBorde(ficha.valor)`
    - Dibujar borde brillante con `drawRoundRect(style = Stroke(width = 2.dp.toPx()))`
    - _Requirements: 3.2.2, 3.2.3_
  
  - [x] 4.4 Renderizar texto con contraste automático
    - Obtener color de texto con `CalculadorContraste.obtenerColorTextoParaColor()`
    - Renderizar `Text` con color calculado, `fontSize = tamanoFuente`, `fontWeight = FontWeight.Bold`
    - _Requirements: 3.2.4_
  
  - [x] 4.5 Implementar renderizado de celdas vacías
    - Para `ficha == null`, usar `Canvas` con fondo muy sutil
    - Color de fondo: `PaletaCristal.obtenerColorCeldaVacia(esOscuro)`
    - Color de borde: `PaletaCristal.obtenerColorBordeCeldaVacia(esOscuro)`
    - Borde de 1dp
    - _Requirements: 3.2.6_
  
  - [x] 4.6 Actualizar función `obtenerColorFondoTablero()`
    - Añadir case `ModoVisual.Cristal` que retorna color sutil
    - Preservar cases existentes para Clásico, Neon y Gradiente sin modificaciones
    - _Requirements: 3.3.2_

- [x] 5. Checkpoint - Compilar y verificar renderizado de fichas
  - Compilar proyecto en Android Studio
  - Verificar que RenderizadorModoVisual compila sin errores
  - Verificar que no hay warnings de Compose
  - Preguntar al usuario si hay dudas o problemas

- [x] 6. Extender BotonModoVisual para ciclo de 4 modos
  - [x] 6.1 Actualizar lógica de alternancia en `BotonModoVisual()`
    - Modificar archivo `BotonModoVisual.kt`
    - Añadir case `ModoVisual.Gradiente` que muestra `IconoCristal()` (siguiente modo)
    - Añadir case `ModoVisual.Cristal` que muestra `IconoClasico()` (siguiente modo)
    - Preservar cases existentes para Clásico y Neon
    - _Requirements: 3.5.2_
  
  - [x] 6.2 Implementar composable `IconoCristal()`
    - Crear función composable con anotación `@Keep`
    - Añadir parámetros: `color`, `size`, `modifier`, `conCirculoNeon = false`
    - Usar `Canvas` con tamaño especificado
    - Si `conCirculoNeon` es true, dibujar círculo de neón con efecto glow (2 capas)
    - Dibujar cuadrado con relleno semi-transparente (alpha 0.2)
    - Dibujar borde brillante (alpha 0.8, grosor 3dp)
    - Usar `drawRoundRect()` con `cornerRadius = 8f` y padding del 20% del tamaño
    - _Requirements: 3.5.1_

- [x] 7. Actualizar TemaViewModel para ciclo de 4 modos
  - Modificar función `alternarModoVisual()` en `TemaViewModel.kt`
  - Actualizar when statement: Clásico → Neon, Neon → Gradiente, Gradiente → Cristal, Cristal → Clásico
  - Preservar lógica de persistencia con `temaRepositorio.establecerModoVisual()`
  - _Requirements: 3.4.1, 3.4.2_

- [x] 8. Checkpoint - Compilar y verificar controles de UI
  - Compilar proyecto en Android Studio
  - Verificar que BotonModoVisual y TemaViewModel compilan sin errores
  - Verificar que el ciclo de alternancia funciona correctamente
  - Preguntar al usuario si hay dudas o problemas

- [x] 9. Adaptar PantallaJuego para modo Cristal
  - [x] 9.1 Aplicar color de fondo a la pantalla
    - Modificar archivo `PantallaJuego.kt`
    - Cuando `modoVisual == ModoVisual.Cristal`, aplicar `PaletaCristal.obtenerColorFondoPantalla(esOscuro)` al fondo
    - Preservar fondo existente para modos Clásico, Neon y Gradiente
    - _Requirements: 3.6.1_

  - [x] 9.2 Aplicar color al título "ZzzZ"
    - Cuando `modoVisual == ModoVisual.Cristal`, aplicar `PaletaCristal.obtenerColorTitulo()` al texto del título
    - _Requirements: 3.6.2_
  
  - [x] 9.3 Aplicar color al texto del nivel
    - Cuando `modoVisual == ModoVisual.Cristal`, aplicar `PaletaCristal.obtenerColorNivel()` al texto del nivel
    - _Requirements: 3.6.3_
  
  - [x] 9.4 Aplicar color a iconos de tema (sol/luna)
    - Cuando `modoVisual == ModoVisual.Cristal`, usar color pastel para iconos de tema
    - _Requirements: 3.6.4_
  
  - [x] 9.5 Aplicar glassmorphism a tarjetas de puntuación y récord
    - Cuando `modoVisual == ModoVisual.Cristal`, usar `Box` con:
      - Fondo: `PaletaCristal.obtenerColorTarjeta(esOscuro)`
      - Borde: `PaletaCristal.obtenerColorBordeTarjeta(esOscuro)` con grosor 1dp
      - Shape: `RoundedCornerShape(12.dp)`
    - Calcular color de texto con contraste adecuado usando `CalculadorContraste`
    - _Requirements: 3.6.5_
  
  - [x] 9.6 Aplicar glassmorphism a botones de acción
    - Cuando `modoVisual == ModoVisual.Cristal`, usar `Box` con:
      - Fondo semi-transparente (alpha 0.25) con color específico por botón
      - Borde brillante (alpha 0.6, grosor 2dp) con mismo color
      - Shape: `CircleShape`
    - Colores por botón:
      - Deshacer: `obtenerColorBotonDeshacer()`
      - Nuevo juego: `obtenerColorBotonNuevoJuego()`
      - Partidas guardadas: `obtenerColorBotonPartidasGuardadas()`
      - Menú: `obtenerColorBotonMenu()`
    - Calcular color de iconos con contraste adecuado
    - Aplicar opacidad reducida cuando botón esté deshabilitado
    - _Requirements: 3.6.6_

- [x] 10. Checkpoint - Compilar y verificar integración de UI completa
  - Compilar proyecto en Android Studio
  - Verificar que PantallaJuego compila sin errores
  - Verificar que todos los elementos de UI muestran efecto glassmorphism correctamente
  - Preguntar al usuario si hay dudas o problemas

- [x] 11. Añadir recursos de localización
  - [x] 11.1 Añadir string en inglés (values/strings.xml)
    - Añadir `<string name="visual_mode_crystal">Crystal</string>`
    - _Requirements: 3.7.1_
  
  - [x] 11.2 Añadir string en español (values-es/strings.xml)
    - Añadir `<string name="visual_mode_crystal">Cristal</string>`
    - _Requirements: 3.7.1_
  
  - [x] 11.3 Añadir string en árabe (values-ar/strings.xml)
    - Añadir `<string name="visual_mode_crystal">كريستال</string>`
    - _Requirements: 3.7.1_
  
  - [x] 11.4 Añadir string en alemán (values-de/strings.xml)
    - Añadir `<string name="visual_mode_crystal">Kristall</string>`
    - _Requirements: 3.7.1_
  
  - [x] 11.5 Añadir string en francés (values-fr/strings.xml)
    - Añadir `<string name="visual_mode_crystal">Cristal</string>`
    - _Requirements: 3.7.1_
  
  - [x] 11.6 Añadir string en italiano (values-it/strings.xml)
    - Añadir `<string name="visual_mode_crystal">Cristallo</string>`
    - _Requirements: 3.7.1_
  
  - [x] 11.7 Añadir string en portugués (values-pt/strings.xml)
    - Añadir `<string name="visual_mode_crystal">Cristal</string>`
    - _Requirements: 3.7.1_
  
  - [x] 11.8 Añadir string en ruso (values-ru/strings.xml)
    - Añadir `<string name="visual_mode_crystal">Кристалл</string>`
    - _Requirements: 3.7.1_
  
  - [x] 11.9 Añadir string en japonés (values-ja/strings.xml)
    - Añadir `<string name="visual_mode_crystal">クリスタル</string>`
    - _Requirements: 3.7.1_
  
  - [x] 11.10 Añadir string en coreano (values-ko/strings.xml)
    - Añadir `<string name="visual_mode_crystal">크리스탈</string>`
    - _Requirements: 3.7.1_
  
  - [x] 11.11 Añadir string en chino (values-zh/strings.xml)
    - Añadir `<string name="visual_mode_crystal">水晶</string>`
    - _Requirements: 3.7.1_
  
  - [x] 11.12 Añadir string en hindi (values-hi/strings.xml)
    - Añadir `<string name="visual_mode_crystal">क्रिस्टल</string>`
    - _Requirements: 3.7.1_

- [x] 12. Checkpoint - Compilar y verificar localización
  - Compilar proyecto en Android Studio
  - Verificar que todos los archivos de strings compilan sin errores
  - Verificar que el nombre del modo aparece correctamente en diferentes idiomas
  - Preguntar al usuario si hay dudas o problemas

- [x] 13. Añadir reglas ProGuard para protección de código
  - Modificar archivo `proguard-rules.pro`
  - Añadir regla para mantener `ModoVisual.Cristal`: `-keep class com.buenhijogames.zzzz.dominio.modelo.ModoVisual$Cristal { *; }`
  - Añadir regla para mantener `PaletaCristal`: `-keep class com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaCristal { *; }`
  - Añadir regla para mantener `RenderizarFichaCristal`: `-keep class com.buenhijogames.zzzz.presentacion.pantalla.componentes.RenderizadorModoVisualKt { public static void RenderizarFichaCristal(...); }`
  - Añadir regla para mantener `IconoCristal`: `-keep class com.buenhijogames.zzzz.presentacion.pantalla.componentes.BotonModoVisualKt { public static void IconoCristal(...); }`
  - Verificar que todas las anotaciones `@Keep` están aplicadas correctamente
  - _Requirements: 5.2.1, 5.2.2_

- [x] 14. Verificar preservación de modos existentes
  - Compilar proyecto y ejecutar en Android Studio
  - Verificar que modo Clásico se ve exactamente igual que antes (sin cambios visuales)
  - Verificar que modo Neon se ve exactamente igual que antes (sin cambios visuales)
  - Verificar que modo Gradiente se ve exactamente igual que antes (sin cambios visuales)
  - Verificar que funciones de renderizado no fueron modificadas
  - Verificar que animaciones de modos existentes funcionan igual que antes
  - _Requirements: 4.4.3_

- [x] 15. Verificar compatibilidad con DataStore
  - Cambiar a modo Cristal y verificar que se persiste correctamente
  - Cerrar y reabrir la aplicación, verificar que modo Cristal se restaura
  - Verificar que serialización usa el id "cristal"
  - Verificar que deserialización de "cristal" retorna `ModoVisual.Cristal`
  - Verificar que id desconocido hace fallback a `ModoVisual.Clasico`
  - Verificar que NO se usa Room Database para persistir modo visual
  - _Requirements: 3.4.2, 5.3.1, 5.3.2_

- [x] 16. Checkpoint - Verificar estabilidad y no regresión
  - Compilar proyecto en Android Studio
  - Verificar que NO se modificó lógica de juego (movimientos, fusiones, puntuación)
  - Verificar que NO se modificó sistema de guardado de partidas
  - Verificar que NO se modificó Room Database ni sus entidades
  - Verificar que NO se incrementó versión de base de datos
  - Verificar que cambio de modo visual NO afecta estado de partida actual
  - _Requirements: 4.4.1, 4.4.2, 4.4.4_
  - Preguntar al usuario si hay dudas o problemas

- [x] 17. Testing final y verificación de rendimiento
  - Compilar proyecto en modo release con ProGuard habilitado
  - Verificar que aplicación inicia correctamente
  - Verificar que modo Cristal se activa sin crashes
  - Verificar que ciclo de alternancia funciona: Clásico → Neon → Gradiente → Cristal → Clásico
  - Verificar que animaciones de transición son suaves (200ms)
  - Verificar que NO hay parpadeos o saltos visuales durante transiciones
  - Verificar que animaciones de movimiento de fichas funcionan en modo Cristal
  - Verificar que animaciones de fusión de fichas funcionan en modo Cristal
  - Verificar que renderizado mantiene 60 FPS (sin frame drops)
  - Verificar que contraste de texto es legible en todas las fichas
  - Verificar que efecto glassmorphism es visible y elegante
  - Verificar que bordes brillantes son sutiles pero visibles
  - _Requirements: 4.1.1, 4.1.2, 4.1.3, 4.3.1, 4.3.2, 4.3.3_

- [x] 18. Checkpoint final - Revisión completa
  - Compilar y ejecutar en Android Studio
  - Verificar que todos los requisitos están implementados
  - Verificar que no hay regresiones en funcionalidad existente
  - Verificar que los cuatro modos visuales funcionan correctamente
  - Verificar que toda la UI está adaptada al modo Cristal
  - Preguntar al usuario si desea realizar pruebas adicionales

## Notas

- Cada tarea está diseñada para ser compilable incrementalmente en Android Studio
- La prioridad absoluta es estabilidad: NO modificar lógica de juego ni modos existentes
- Los modos Clásico, Neon y Gradiente deben verse y funcionar exactamente igual que antes
- Todas las animaciones y gestos existentes deben preservarse intactos
- Las tareas de testing están integradas como checkpoints para validación temprana
- No se requieren migraciones de base de datos ya que solo se usa DataStore
- El diseño extensible permite añadir el modo Cristal sin refactorizar código existente
- Los colores pastel deben ser suaves y elegantes
- El contraste de texto debe garantizar legibilidad en todas las fichas
- Toda la UI (fichas, tablero, título, botones, tarjetas) debe estar adaptada al modo Cristal
- El efecto glassmorphism debe ser sutil pero visible
- Reutilizar `CalculadorContraste` existente para contraste de texto
