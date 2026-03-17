# Implementation Plan: Neon OLED Game Mode

## Overview

Este plan implementa un sistema extensible de modos visuales para ZzzZ, comenzando con dos modos: Clásico (actual) y Neon (optimizado para OLED). La implementación prioriza estabilidad absoluta, preservando toda la funcionalidad existente y datos de usuarios. Cada tarea es incremental y verificable mediante compilación en Android Studio.

## Tasks

- [x] 1. Crear modelo de dominio para modos visuales
  - Crear sealed interface `ModoVisual` en `dominio/modelo/ModoVisual.kt`
  - Implementar `ModoVisual.Clasico` y `ModoVisual.Neon` como data objects
  - Añadir función `fromId()` para deserialización segura con fallback a Clásico
  - Añadir función `valores()` para listar todos los modos disponibles
  - Aplicar anotación `@Keep` para protección contra ProGuard/R8
  - _Requirements: 1.1, 1.2, 1.3, 5.1, 5.2_

- [x] 2. Extender repositorio de tema para gestionar modo visual
  - [x] 2.1 Extender interface `TemaRepositorio` en `dominio/repositorio/TemaRepositorio.kt`
    - Añadir propiedad `val modoVisual: Flow<ModoVisual>`
    - Añadir función `suspend fun establecerModoVisual(modo: ModoVisual)`
    - _Requirements: 1.4, 4.5_
  
  - [x] 2.2 Implementar persistencia en `TemaRepositorioImpl`
    - Añadir clave `MODO_VISUAL = stringPreferencesKey("modo_visual")` en DataStore
    - Implementar `modoVisual` Flow que mapea desde DataStore usando `ModoVisual.fromId()`
    - Implementar `establecerModoVisual()` que guarda `modo.id` en DataStore
    - Usar `ModoVisual.Clasico.id` como valor por defecto si no existe preferencia
    - Aplicar reglas ProGuard para preservar nombres de preferencias
    - _Requirements: 4.1, 4.2, 4.3, 4.4, 5.4_

- [x] 3. Extender TemaViewModel para exponer modo visual
  - Añadir `val modoVisual: StateFlow<ModoVisual>` usando `stateIn()` con valor inicial `ModoVisual.Clasico`
  - Implementar función `cambiarModoVisual(modo: ModoVisual)` que llama al repositorio
  - Implementar función `alternarModoVisual()` que alterna entre Clásico y Neon
  - Usar `viewModelScope` para lanzar coroutines
  - _Requirements: 1.5, 4.6_

- [x] 4. Checkpoint - Compilar y verificar capa de datos
  - Compilar proyecto en Android Studio
  - Verificar que no hay errores de sintaxis ni imports faltantes
  - Verificar que DataStore puede leer/escribir modo visual
  - Preguntar al usuario si hay dudas o problemas

- [x] 5. Crear componente de renderizado para modo visual
  - [x] 5.1 Crear archivo `RenderizadorModoVisual.kt` en `presentacion/pantalla/componentes/`
    - Implementar función composable `RenderizadorFicha()` que recibe `modoVisual` como parámetro
    - Usar `when (modoVisual)` para delegar a renderizador específico
    - Implementar función privada `RenderizarFichaClasica()` con lógica actual de FichaComposable
    - Preservar exactamente el comportamiento visual actual para modo clásico
    - _Requirements: 1.6, 3.1, 3.6, 10.3_
  
  - [x] 5.2 Implementar renderizado de modo Neon
    - Implementar función privada `RenderizarFichaNeon()` con Canvas
    - Usar `Color.Transparent` como fondo de fichas con valor
    - Usar `Color(0xFF0A0A0A)` o `Color(0xFF1A1A1A)` para celdas vacías según tema
    - Implementar función `obtenerColorNeon(valor: Int): Color` con paleta de 10 colores brillantes
    - Usar `drawRoundRect()` con `Stroke` para bordes de neón
    - Calcular grosor de borde como 4% del tamaño de la ficha
    - _Requirements: 2.1, 2.2, 2.3, 2.4, 2.5, 2.7_
  
  - [x] 5.3 Implementar efecto glow para bordes de neón
    - Dibujar 3 capas de borde con grosor creciente y opacidad decreciente
    - Usar alpha de 0.15f/i para cada capa i (de 3 a 1)
    - Dibujar borde principal brillante con color de neón completo
    - _Requirements: 2.6_
  
  - [x] 5.4 Implementar función `obtenerColorFondoTablero()`
    - Retornar color actual para `ModoVisual.Clasico`
    - Retornar `Color(0xFF000000)` para tema oscuro en `ModoVisual.Neon`
    - Retornar `Color(0xFF0D0D0D)` para tema claro en `ModoVisual.Neon`
    - _Requirements: 2.4, 8.1, 8.2_

- [x] 6. Modificar FichaComposable para usar RenderizadorModoVisual
  - Añadir parámetro `modoVisual: ModoVisual` a función `FichaComposable()`
  - Reemplazar lógica de renderizado con llamada a `RenderizadorFicha()`
  - Preservar todas las animaciones existentes (escala, aparición, fusión)
  - Preservar cálculo de tamaño de fuente según longitud de etiqueta
  - NO modificar lógica de animaciones ni estados
  - _Requirements: 3.2, 3.3, 3.4, 3.5_

- [x] 7. Checkpoint - Compilar y verificar renderizado
  - Compilar proyecto en Android Studio
  - Verificar que FichaComposable compila sin errores
  - Verificar que no hay warnings de Compose
  - Preguntar al usuario si hay dudas o problemas

- [x] 8. Crear componentes de UI para selección de modo
  - [x] 8.1 Crear archivo `BotonModoVisual.kt` en `presentacion/pantalla/componentes/`
    - Implementar composable `BotonModoVisual()` con parámetros `modoActual` y `onCambiarModo`
    - Usar `IconButton` con tamaño de 48.dp
    - Mostrar icono apropiado según modo actual
    - _Requirements: 7.1, 7.3, 7.4_
  
  - [x] 8.2 Implementar iconos personalizados para modos
    - Implementar composable `IconoNeon()` usando Canvas (círculo con 8 rayos)
    - Implementar composable `IconoClasico()` usando Canvas (cuadrado con borde)
    - Usar tamaño de 32.dp para iconos
    - Usar `MaterialTheme.colorScheme.primary` para color de iconos
    - _Requirements: 7.5, 7.6_

- [x] 9. Integrar control de modo visual en PantallaJuego
  - Añadir `temaViewModel: TemaViewModel` como parámetro de `PantallaJuego()`
  - Observar `temaViewModel.modoVisual` usando `collectAsState()`
  - Pasar `modoVisual` a todos los `FichaComposable` en el tablero
  - Añadir `BotonModoVisual` en la barra superior cerca del botón de tema
  - Conectar `onCambiarModo` con `temaViewModel.alternarModoVisual()`
  - Aplicar `obtenerColorFondoTablero()` al fondo del tablero
  - _Requirements: 1.6, 7.2, 7.3, 8.5_

- [x] 10. Modificar TableroComposable para aplicar fondo según modo
  - Añadir parámetro `modoVisual: ModoVisual` a `TableroComposable()`
  - Aplicar `obtenerColorFondoTablero(modoVisual, esOscuro)` al modifier de fondo
  - Preservar toda la lógica de layout y gestos existente
  - NO modificar detección de swipes ni animaciones
  - _Requirements: 1.6, 2.4, 3.2_

- [x] 11. Checkpoint - Compilar y verificar integración completa
  - Compilar proyecto en Android Studio
  - Verificar que PantallaJuego compila sin errores
  - Verificar que no hay errores de inyección de dependencias
  - Preguntar al usuario si hay dudas o problemas

- [x] 12. Añadir reglas ProGuard para protección de clases
  - Añadir reglas en `proguard-rules.pro` para mantener `ModoVisual` y sus implementaciones
  - Añadir reglas para preservar nombres de claves de DataStore
  - Añadir reglas para mantener funciones de Canvas personalizadas
  - Verificar que anotaciones `@Keep` están aplicadas correctamente
  - _Requirements: 5.1, 5.2, 5.3, 5.4, 5.5_

- [x] 13. Verificar compatibilidad con tema claro/oscuro
  - Verificar que modo Neon usa fondo negro puro en tema oscuro
  - Verificar que modo Neon usa fondo muy oscuro en tema claro
  - Verificar que texto de fichas mantiene legibilidad en ambos temas
  - Verificar que cambio de tema no afecta persistencia de modo visual
  - _Requirements: 8.1, 8.2, 8.3, 8.4, 8.5, 8.6_

- [x] 14. Verificar que no hay cambios en Room Database
  - Confirmar que NO se modificó `BaseDatosJuego.kt`
  - Confirmar que NO se incrementó versión de base de datos
  - Confirmar que NO se crearon migraciones
  - Confirmar que partidas guardadas no se ven afectadas
  - _Requirements: 6.6, 6.7_

- [x] 15. Testing final y verificación de estabilidad
  - Compilar proyecto en modo release con ProGuard habilitado
  - Verificar que aplicación inicia correctamente con modo Clásico por defecto
  - Verificar que cambio entre modos funciona sin crashes
  - Verificar que preferencia de modo persiste después de cerrar/abrir app
  - Verificar que animaciones de movimiento funcionan en ambos modos
  - Verificar que animaciones de fusión funcionan en ambos modos
  - Verificar que modo Clásico se ve exactamente igual que antes
  - _Requirements: 1.1, 3.1, 3.7, 9.4, 9.5, 9.6_

- [x] 16. Checkpoint final - Revisión completa
  - Compilar y ejecutar en Android Studio
  - Verificar que todos los requisitos están implementados
  - Verificar que no hay regresiones en funcionalidad existente
  - Preguntar al usuario si desea realizar pruebas adicionales

## Notes

- Cada tarea está diseñada para ser compilable incrementalmente en Android Studio
- La prioridad absoluta es estabilidad: NO modificar lógica de juego existente
- El modo Clásico debe verse y funcionar exactamente igual que antes
- Todas las animaciones y gestos existentes deben preservarse intactos
- Las tareas de testing están integradas como checkpoints para validación temprana
- No se requieren migraciones de base de datos ya que solo se usa DataStore
- El diseño extensible permite añadir futuros modos sin refactorizar código
