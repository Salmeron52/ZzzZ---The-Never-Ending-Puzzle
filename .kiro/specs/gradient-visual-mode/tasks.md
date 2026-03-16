# Implementation Plan: Gradient Visual Mode

## Overview

Este plan implementa el tercer modo visual para ZzzZ: el modo Gradiente. Este modo proporciona una experiencia visual moderna mediante gradientes de color suaves y vibrantes en fichas y toda la UI. La implementación aprovecha la arquitectura extensible existente de modos visuales, preservando completamente los modos Clásico y Neon. Cada tarea es incremental, compilable y verificable en Android Studio.

## Tasks

- [x] 1. Extender modelo de dominio con modo Gradiente
  - Añadir `data object Gradiente` al sealed interface `ModoVisual` en `dominio/modelo/ModoVisual.kt`
  - Configurar `id = "gradiente"` y `nombreRes = R.string.visual_mode_gradient`
  - Actualizar función `fromId()` para incluir case "gradiente" → `ModoVisual.Gradiente`
  - Actualizar función `valores()` para incluir `Gradiente` en la lista retornada
  - Aplicar anotación `@Keep` al data object para protección ProGuard
  - _Requirements: 1.1, 1.2, 1.3, 1.5, 1.6, 13.1_

- [x] 2. Crear utilidad de paleta de gradientes
  - [x] 2.1 Crear archivo `PaletaGradientes.kt` en `presentacion/pantalla/componentes/`
    - Crear object `PaletaGradientes` con anotación `@Keep`
    - Implementar función `obtenerGradienteParaValor(valor: Int): Brush`
    - Definir gradientes predefinidos para valores 1-11 usando `Brush.linearGradient()`
    - Cada gradiente debe usar al menos 2 colores distintos y visualmente diferenciables
    - _Requirements: 2.1, 2.2, 2.3, 2.4, 2.5_

  - [x] 2.2 Implementar generación dinámica de gradientes para valores >11
    - Usar interpolación HSL con fórmula: `hue1 = ((valor - 1) * 30f) % 360f`
    - Calcular `hue2 = (hue1 + 30f) % 360f` para segundo color
    - Generar colores con `Color.hsl(hue, 0.7f, 0.75f)` para mantener armonía visual
    - _Requirements: 2.6_
  
  - [x] 2.3 Implementar gradientes para elementos de UI
    - Implementar `obtenerGradienteTablero(esOscuro: Boolean): Brush` con gradientes sutiles
    - Implementar `obtenerGradienteFondoPantalla(esOscuro: Boolean): Brush` diferente al del tablero
    - Implementar `obtenerGradienteTitulo(): Brush` con colores vibrantes (rojo coral, amarillo dorado, verde menta)
    - Implementar `obtenerGradienteNivel(): Brush` complementario al título (turquesa, azul índigo)
    - Implementar `obtenerGradienteTarjeta(esOscuro: Boolean): Brush` sutil para no competir con contenido
    - _Requirements: 6.1, 6.2, 6.3, 6.4, 6.5, 6.1.5, 6.1.9_
  
  - [x] 2.4 Implementar gradientes para botones de acción
    - Implementar `obtenerGradienteBotonDeshacer(): Brush` (azul a cyan)
    - Implementar `obtenerGradienteBotonNuevoJuego(): Brush` (verde a lima)
    - Implementar `obtenerGradienteBotonPartidasGuardadas(): Brush` (púrpura a magenta)
    - Implementar `obtenerGradienteBotonMenu(): Brush` (naranja a amarillo)
    - _Requirements: 7.1.2, 7.1.3, 7.1.4, 7.1.5, 7.1.8_

- [x] 3. Crear utilidad de cálculo de contraste
  - [x] 3.1 Crear archivo `CalculadorContraste.kt` en `presentacion/pantalla/componentes/`
    - Crear object `CalculadorContraste` con anotación `@Keep`
    - Implementar función privada `calcularLuminosidad(color: Color): Float` usando fórmula WCAG 2.0
    - Implementar función privada `linealizarComponente(componente: Float): Float` para gamma correction
    - _Requirements: 4.2_
  
  - [x] 3.2 Implementar cálculo de color de texto para gradientes
    - Implementar `obtenerColorTextoParaGradiente(colores: List<Color>): Color`
    - Calcular luminosidad promedio de todos los colores del gradiente
    - Retornar `Color.White` si luminosidad < 0.5f, `Color.Black` si >= 0.5f
    - Añadir validación para lista vacía (retornar `Color.White` como fallback)
    - _Requirements: 4.1, 4.3, 4.4_
  
  - [x] 3.3 Implementar función de conveniencia para valores de ficha
    - Implementar `obtenerColorTextoParaValor(valor: Int): Color`
    - Extraer colores del gradiente correspondiente al valor
    - Usar `obtenerColorTextoParaGradiente()` para calcular color óptimo
    - _Requirements: 4.5, 4.6_

- [x] 4. Checkpoint - Compilar y verificar utilidades
  - Compilar proyecto en Android Studio
  - Verificar que no hay errores de sintaxis ni imports faltantes
  - Verificar que las funciones de PaletaGradientes y CalculadorContraste compilan correctamente
  - Preguntar al usuario si hay dudas o problemas

- [x] 5. Extender RenderizadorModoVisual con renderizado de gradientes
  - [x] 5.1 Añadir case para modo Gradiente en función `RenderizadorFicha()`
    - Modificar archivo `RenderizadorModoVisual.kt`
    - Añadir case `ModoVisual.Gradiente` en el when statement
    - Delegar a nueva función `RenderizarFichaGradiente()`
    - _Requirements: 3.1, 3.2_
  
  - [x] 5.2 Implementar función `RenderizarFichaGradiente()`
    - Crear función composable privada con anotación `@Keep`
    - Añadir parámetros: `ficha`, `etiqueta`, `esOscuro`, `tamanoFuente`, `modifier`
    - Implementar animación de color de fondo con `animateColorAsState()` (200ms)
    - Usar `Box` con `aspectRatio(1f)` y `padding(4.dp)`
    - _Requirements: 3.3, 3.6, 3.7, 9.1, 9.2_

  - [x] 5.3 Implementar renderizado con Canvas para fichas con valor
    - Usar `Canvas` con `Modifier.fillMaxSize().clip(RoundedCornerShape(8.dp))`
    - Obtener gradiente con `PaletaGradientes.obtenerGradienteParaValor(ficha.valor)`
    - Dibujar fondo con `drawRoundRect(brush = gradiente, cornerRadius = CornerRadius(8.dp.toPx()))`
    - Calcular color de borde según tema: `Color.White.copy(alpha = 0.3f)` si oscuro, `Color.Black.copy(alpha = 0.3f)` si claro
    - Dibujar borde con `drawRoundRect(color = colorBorde, style = Stroke(width = 2.dp.toPx()))`
    - _Requirements: 3.4, 3.5, 5.1, 5.2, 5.3, 5.4, 5.5_
  
  - [x] 5.4 Renderizar texto con contraste automático
    - Obtener color de texto con `CalculadorContraste.obtenerColorTextoParaValor(ficha.valor)`
    - Renderizar `Text` con color calculado, `fontSize = tamanoFuente`, `fontWeight = FontWeight.Bold`
    - _Requirements: 4.5, 4.6_
  
  - [x] 5.5 Implementar renderizado de celdas vacías
    - Para `ficha == null`, usar `Box` con fondo sólido animado
    - Color de fondo: `Color(0xFF0A0A0A)` si oscuro, `Color(0xFFF5F5F5)` si claro
    - _Requirements: 3.3_
  
  - [x] 5.6 Actualizar función `obtenerColorFondoTablero()`
    - Añadir case `ModoVisual.Gradiente` que retorna `PaletaGradientes.obtenerGradienteTablero(esOscuro)`
    - Preservar cases existentes para Clásico y Neon sin modificaciones
    - _Requirements: 6.1, 6.2, 6.3, 6.4, 6.5, 11.1, 11.2, 11.3_

- [x] 6. Checkpoint - Compilar y verificar renderizado de fichas
  - Compilar proyecto en Android Studio
  - Verificar que RenderizadorModoVisual compila sin errores
  - Verificar que no hay warnings de Compose
  - Preguntar al usuario si hay dudas o problemas

- [x] 7. Extender BotonModoVisual para ciclo de 3 modos
  - [x] 7.1 Actualizar lógica de alternancia en `BotonModoVisual()`
    - Modificar archivo `BotonModoVisual.kt`
    - Añadir case `ModoVisual.Neon` que muestra `IconoGradiente()` (siguiente modo)
    - Añadir case `ModoVisual.Gradiente` que muestra `IconoClasico()` (siguiente modo)
    - Preservar case existente `ModoVisual.Clasico` que muestra `IconoNeon()`
    - _Requirements: 7.1, 7.2, 7.5, 8.1, 8.2, 8.3_
  
  - [x] 7.2 Implementar composable `IconoGradiente()`
    - Crear función composable con anotación `@Keep`
    - Añadir parámetros: `color`, `size`, `modifier`, `conCirculoNeon = false`
    - Usar `Canvas` con tamaño especificado
    - Si `conCirculoNeon` es true, dibujar círculo de neón con efecto glow (2 capas)
    - Dibujar cuadrado con gradiente diagonal usando 3 colores (rojo coral, amarillo dorado, verde menta)
    - Usar `drawRoundRect()` con `cornerRadius = 8f` y padding del 20% del tamaño
    - _Requirements: 7.3, 7.4, 7.5_

- [x] 8. Actualizar TemaViewModel para ciclo de 3 modos
  - Modificar función `alternarModoVisual()` en `TemaViewModel.kt`
  - Actualizar when statement: Clásico → Neon, Neon → Gradiente, Gradiente → Clásico
  - Preservar lógica de persistencia con `temaRepositorio.establecerModoVisual()`
  - _Requirements: 8.1, 8.2, 8.3, 8.4_

- [x] 9. Checkpoint - Compilar y verificar controles de UI
  - Compilar proyecto en Android Studio
  - Verificar que BotonModoVisual y TemaViewModel compilan sin errores
  - Verificar que el ciclo de alternancia funciona correctamente
  - Preguntar al usuario si hay dudas o problemas

- [x] 10. Adaptar PantallaJuego para modo Gradiente
  - [x] 10.1 Aplicar gradiente de fondo a la pantalla
    - Modificar archivo `PantallaJuego.kt`
    - Cuando `modoVisual == ModoVisual.Gradiente`, aplicar `PaletaGradientes.obtenerGradienteFondoPantalla(esOscuro)` al fondo
    - Preservar fondo existente para modos Clásico y Neon
    - _Requirements: 6.1.1, 6.1.9_

  - [x] 10.2 Aplicar gradiente al título "ZzzZ"
    - Cuando `modoVisual == ModoVisual.Gradiente`, aplicar `PaletaGradientes.obtenerGradienteTitulo()` al texto del título
    - Usar `Modifier.drawWithContent` o `TextStyle` con brush para aplicar gradiente
    - _Requirements: 6.1.2_
  
  - [x] 10.3 Aplicar gradiente al texto del nivel
    - Cuando `modoVisual == ModoVisual.Gradiente`, aplicar `PaletaGradientes.obtenerGradienteNivel()` al texto del nivel
    - _Requirements: 6.1.3_
  
  - [x] 10.4 Aplicar gradiente a iconos de tema (sol/luna)
    - Cuando `modoVisual == ModoVisual.Gradiente`, usar colores con gradiente para iconos de tema
    - _Requirements: 6.1.4_
  
  - [x] 10.5 Aplicar gradiente a tarjetas de puntuación y récord
    - Cuando `modoVisual == ModoVisual.Gradiente`, aplicar `PaletaGradientes.obtenerGradienteTarjeta(esOscuro)` al fondo de tarjetas
    - Calcular color de texto con contraste adecuado usando `CalculadorContraste`
    - _Requirements: 6.1.5, 6.1.6, 6.1.10_
  
  - [x] 10.6 Aplicar gradientes a botones de acción
    - Cuando `modoVisual == ModoVisual.Gradiente`, aplicar gradientes específicos a cada botón:
      - Botón deshacer: `obtenerGradienteBotonDeshacer()`
      - Botón nuevo juego: `obtenerGradienteBotonNuevoJuego()`
      - Botón partidas guardadas: `obtenerGradienteBotonPartidasGuardadas()`
      - Botón menú: `obtenerGradienteBotonMenu()`
    - Calcular color de iconos con contraste adecuado
    - Aplicar opacidad 0.38f a gradientes cuando botón esté deshabilitado
    - _Requirements: 6.1.7, 6.1.8, 7.1.1, 7.1.2, 7.1.3, 7.1.4, 7.1.5, 7.1.6, 7.1.7_

- [x] 11. Checkpoint - Compilar y verificar integración de UI completa
  - Compilar proyecto en Android Studio
  - Verificar que PantallaJuego compila sin errores
  - Verificar que todos los elementos de UI muestran gradientes correctamente
  - Preguntar al usuario si hay dudas o problemas

- [x] 12. Añadir recursos de localización
  - [x] 12.1 Añadir string en inglés (values/strings.xml)
    - Añadir `<string name="visual_mode_gradient">Gradient</string>`
    - _Requirements: 10.1_
  
  - [x] 12.2 Añadir string en español (values-es/strings.xml)
    - Añadir `<string name="visual_mode_gradient">Gradiente</string>`
    - _Requirements: 10.2_
  
  - [x] 12.3 Añadir string en árabe (values-ar/strings.xml)
    - Añadir `<string name="visual_mode_gradient">متدرج</string>`
    - _Requirements: 10.3_
  
  - [x] 12.4 Añadir string en alemán (values-de/strings.xml)
    - Añadir `<string name="visual_mode_gradient">Farbverlauf</string>`
    - _Requirements: 10.4_
  
  - [x] 12.5 Añadir string en francés (values-fr/strings.xml)
    - Añadir `<string name="visual_mode_gradient">Dégradé</string>`
    - _Requirements: 10.5_
  
  - [x] 12.6 Añadir string en italiano (values-it/strings.xml)
    - Añadir `<string name="visual_mode_gradient">Gradiente</string>`
    - _Requirements: 10.6_
  
  - [x] 12.7 Añadir string en portugués (values-pt/strings.xml)
    - Añadir `<string name="visual_mode_gradient">Gradiente</string>`
    - _Requirements: 10.7_
  
  - [x] 12.8 Añadir string en ruso (values-ru/strings.xml)
    - Añadir `<string name="visual_mode_gradient">Градиент</string>`
    - _Requirements: 10.8_
  
  - [x] 12.9 Añadir string en japonés (values-ja/strings.xml)
    - Añadir `<string name="visual_mode_gradient">グラデーション</string>`
    - _Requirements: 10.9_
  
  - [x] 12.10 Añadir string en coreano (values-ko/strings.xml)
    - Añadir `<string name="visual_mode_gradient">그라데이션</string>`
    - _Requirements: 10.10_
  
  - [x] 12.11 Añadir string en chino (values-zh/strings.xml)
    - Añadir `<string name="visual_mode_gradient">渐变</string>`
    - _Requirements: 10.11_
  
  - [x] 12.12 Añadir string en hindi (values-hi/strings.xml)
    - Añadir `<string name="visual_mode_gradient">ग्रेडिएंट</string>`
    - _Requirements: 10.12_

- [x] 13. Checkpoint - Compilar y verificar localización
  - Compilar proyecto en Android Studio
  - Verificar que todos los archivos de strings compilan sin errores
  - Verificar que el nombre del modo aparece correctamente en diferentes idiomas
  - Preguntar al usuario si hay dudas o problemas


- [ ] 14. Añadir reglas ProGuard para protección de código
  - Modificar archivo `proguard-rules.pro`
  - Añadir regla para mantener `ModoVisual.Gradiente`: `-keep class com.buenhijogames.zzzz.dominio.modelo.ModoVisual$Gradiente { *; }`
  - Añadir regla para mantener `PaletaGradientes`: `-keep class com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaGradientes { *; }`
  - Añadir regla para mantener `CalculadorContraste`: `-keep class com.buenhijogames.zzzz.presentacion.pantalla.componentes.CalculadorContraste { *; }`
  - Añadir regla para mantener `RenderizarFichaGradiente`: `-keep class com.buenhijogames.zzzz.presentacion.pantalla.componentes.RenderizadorModoVisualKt { public static void RenderizarFichaGradiente(...); }`
  - Añadir regla para mantener `IconoGradiente`: `-keep class com.buenhijogames.zzzz.presentacion.pantalla.componentes.BotonModoVisualKt { public static void IconoGradiente(...); }`
  - Verificar que todas las anotaciones `@Keep` están aplicadas correctamente
  - _Requirements: 13.1, 13.2, 13.3, 13.4, 13.5_

- [ ] 15. Verificar preservación de modos existentes
  - Compilar proyecto y ejecutar en Android Studio
  - Verificar que modo Clásico se ve exactamente igual que antes (sin cambios visuales)
  - Verificar que modo Neon se ve exactamente igual que antes (sin cambios visuales)
  - Verificar que función `RenderizarFichaClasica()` no fue modificada
  - Verificar que función `RenderizarFichaNeon()` no fue modificada
  - Verificar que función `obtenerColorNeon()` no fue modificada
  - Verificar que animaciones de modos Clásico y Neon funcionan igual que antes
  - _Requirements: 11.1, 11.2, 11.3, 11.4, 11.5_

- [ ] 16. Verificar compatibilidad con DataStore
  - Cambiar a modo Gradiente y verificar que se persiste correctamente
  - Cerrar y reabrir la aplicación, verificar que modo Gradiente se restaura
  - Verificar que serialización usa el id "gradiente"
  - Verificar que deserialización de "gradiente" retorna `ModoVisual.Gradiente`
  - Verificar que id desconocido hace fallback a `ModoVisual.Clasico`
  - Verificar que NO se usa Room Database para persistir modo visual
  - _Requirements: 12.1, 12.2, 12.3, 12.4, 12.5_

- [ ] 17. Checkpoint - Verificar estabilidad y no regresión
  - Compilar proyecto en Android Studio
  - Verificar que NO se modificó lógica de juego (movimientos, fusiones, puntuación)
  - Verificar que NO se modificó sistema de guardado de partidas
  - Verificar que NO se modificó Room Database ni sus entidades
  - Verificar que NO se incrementó versión de base de datos
  - Verificar que cambio de modo visual NO afecta estado de partida actual
  - Preguntar al usuario si hay dudas o problemas

- [ ] 18. Testing final y verificación de rendimiento
  - Compilar proyecto en modo release con ProGuard habilitado
  - Verificar que aplicación inicia correctamente
  - Verificar que modo Gradiente se activa sin crashes
  - Verificar que ciclo de alternancia funciona: Clásico → Neon → Gradiente → Clásico
  - Verificar que animaciones de transición son suaves (200ms)
  - Verificar que NO hay parpadeos o saltos visuales durante transiciones
  - Verificar que animaciones de movimiento de fichas funcionan en modo Gradiente
  - Verificar que animaciones de fusión de fichas funcionan en modo Gradiente
  - Verificar que renderizado mantiene 60 FPS (sin frame drops)
  - Verificar que contraste de texto es legible en todas las fichas
  - Verificar que gradientes de UI son armoniosos y cohesivos
  - _Requirements: 8.5, 9.1, 9.2, 9.3, 9.4, 9.5, 14.1, 14.2, 14.3, 14.4, 14.5, 15.5, 15.6, 15.7_

- [ ] 19. Checkpoint final - Revisión completa
  - Compilar y ejecutar en Android Studio
  - Verificar que todos los requisitos están implementados
  - Verificar que no hay regresiones en funcionalidad existente
  - Verificar que los tres modos visuales funcionan correctamente
  - Verificar que toda la UI está adaptada al modo Gradiente
  - Preguntar al usuario si desea realizar pruebas adicionales

## Notes

- Cada tarea está diseñada para ser compilable incrementalmente en Android Studio
- La prioridad absoluta es estabilidad: NO modificar lógica de juego ni modos existentes
- Los modos Clásico y Neon deben verse y funcionar exactamente igual que antes
- Todas las animaciones y gestos existentes deben preservarse intactos
- Las tareas de testing están integradas como checkpoints para validación temprana
- No se requieren migraciones de base de datos ya que solo se usa DataStore
- El diseño extensible permite añadir el modo Gradiente sin refactorizar código existente
- Los gradientes deben ser visualmente diferenciables entre valores consecutivos
- El contraste de texto debe garantizar legibilidad en todas las fichas
- Toda la UI (fichas, tablero, título, botones, tarjetas) debe estar adaptada al modo Gradiente
- Los gradientes de la UI deben ser armoniosos usando una paleta de colores coherente
