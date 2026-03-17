# Requisitos: Modo Visual Cristal (Glassmorphism)

## 1. Visión General

Implementar un cuarto modo visual para ZzzZ llamado "Cristal" que utiliza el estilo glassmorphism moderno inspirado en iOS. Este modo proporciona una experiencia visual elegante y sofisticada mediante fichas semi-transparentes con efecto de vidrio esmerilado, bordes brillantes sutiles y colores pastel translúcidos.

## 2. Objetivos

- Añadir un modo visual premium con estética glassmorphism
- Mantener legibilidad perfecta del texto en todas las fichas
- Crear una experiencia visual moderna y elegante
- Preservar completamente los modos existentes (Clásico, Neon, Gradiente)
- Mantener rendimiento óptimo (60 FPS)

## 3. Requisitos Funcionales

### 3.1 Modelo de Dominio

**REQ-3.1.1:** Extender `ModoVisual` sealed interface con `data object Cristal`
- Configurar `id = "cristal"`
- Configurar `nombreRes = R.string.visual_mode_crystal`
- Aplicar anotación `@Keep` para protección ProGuard

**REQ-3.1.2:** Actualizar función `fromId()` para incluir deserialización de "cristal"

**REQ-3.1.3:** Actualizar función `valores()` para incluir `Cristal` en la lista

### 3.2 Renderizado de Fichas con Glassmorphism

**REQ-3.2.1:** Crear función `RenderizarFichaCristal()` en `RenderizadorModoVisual.kt`

**REQ-3.2.2:** Implementar efecto glassmorphism en fichas:
- Fondo semi-transparente con alpha 0.15-0.25
- Borde brillante sutil (1-2dp, alpha 0.4-0.6)
- Sin desenfoque de fondo (blur no soportado nativamente en Canvas)
- Esquinas redondeadas (8dp)

**REQ-3.2.3:** Paleta de colores pastel translúcidos para fichas:
- Valor 1: Azul pastel (0xFFB3D9FF)
- Valor 2: Amarillo pastel (0xFFFFF4B3)
- Valor 3: Melocotón pastel (0xFFFFD9B3)
- Valor 4: Rosa pastel (0xFFFFB3D9)
- Valor 5: Lavanda pastel (0xFFE6B3FF)
- Valor 6: Lila pastel (0xFFD9B3FF)
- Valor 7: Índigo pastel (0xFFB3C2FF)
- Valor 8: Celeste pastel (0xFFB3E6FF)
- Valor 9: Aqua pastel (0xFFB3FFF4)
- Valor 10: Menta pastel (0xFFB3FFD9)
- Valor 11: Verde pastel (0xFFD9FFB3)
- Valores >11: Generación dinámica con HSL (saturación 0.3, luminosidad 0.85)

**REQ-3.2.4:** Contraste automático de texto:
- Reutilizar `CalculadorContraste` existente
- Calcular contraste considerando el fondo semi-transparente
- Garantizar legibilidad en temas claro y oscuro

**REQ-3.2.5:** Animaciones suaves:
- Transición de color de fondo: 200ms
- Transición de borde: 200ms
- Mantener animaciones de movimiento y fusión existentes

**REQ-3.2.6:** Renderizado de celdas vacías:
- Fondo semi-transparente muy sutil (alpha 0.05)
- Borde casi invisible (alpha 0.1)

### 3.3 Paleta de Colores Cristal

**REQ-3.3.1:** Crear `PaletaCristal.kt` con funciones para obtener colores:
- `obtenerColorCristalParaValor(valor: Int): Color` - Color base pastel
- `obtenerColorBordeCristal(esOscuro: Boolean): Color` - Color de borde brillante
- `obtenerAlphaFondo(valor: Int): Float` - Alpha del fondo (0.15-0.25)
- `obtenerAlphaBorde(valor: Int): Float` - Alpha del borde (0.4-0.6)

**REQ-3.3.2:** Colores para elementos de UI:
- Fondo de pantalla: Semi-transparente con tinte sutil
- Título: Color brillante con alpha reducido
- Nivel: Color complementario translúcido
- Tarjetas: Glassmorphism con borde brillante
- Botones: Glassmorphism con colores pastel

### 3.4 Ciclo de Alternancia de Modos

**REQ-3.4.1:** Actualizar `TemaViewModel.alternarModoVisual()`:
- Ciclo: Clásico → Neon → Gradiente → Cristal → Clásico

**REQ-3.4.2:** Persistencia con DataStore:
- Serializar como "cristal"
- Deserializar correctamente
- Fallback a Clásico si id desconocido

### 3.5 Botón de Modo Visual

**REQ-3.5.1:** Crear `IconoCristal()` en `BotonModoVisual.kt`:
- Cuadrado con efecto de cristal
- Borde brillante
- Relleno semi-transparente
- Opcional: círculo de neón cuando está en modo Neon

**REQ-3.5.2:** Actualizar lógica de alternancia:
- Modo Gradiente muestra `IconoCristal()` (siguiente modo)
- Modo Cristal muestra `IconoClasico()` (siguiente modo)

### 3.6 Adaptación de UI Completa

**REQ-3.6.1:** Fondo de pantalla:
- Color base con alpha 0.95
- Tinte sutil según tema (azul claro si oscuro, blanco si claro)

**REQ-3.6.2:** Título "ZzzZ":
- Color brillante con alpha 0.9
- Efecto de brillo sutil

**REQ-3.6.3:** Texto del nivel:
- Color complementario con alpha 0.85

**REQ-3.6.4:** Iconos de tema (sol/luna):
- Color pastel brillante

**REQ-3.6.5:** Tarjetas de puntuación:
- Fondo glassmorphism (alpha 0.2)
- Borde brillante (alpha 0.5)
- Texto con contraste adecuado

**REQ-3.6.6:** Botones de acción:
- Cada botón con color pastel único
- Fondo glassmorphism (alpha 0.25)
- Borde brillante (alpha 0.6)
- Iconos con color contrastante

### 3.7 Localización

**REQ-3.7.1:** Añadir string `visual_mode_crystal` en 12 idiomas:
- Inglés: "Crystal"
- Español: "Cristal"
- Árabe: "كريستال"
- Alemán: "Kristall"
- Francés: "Cristal"
- Italiano: "Cristallo"
- Portugués: "Cristal"
- Ruso: "Кристалл"
- Japonés: "クリスタル"
- Coreano: "크리스탈"
- Chino: "水晶"
- Hindi: "क्रिस्टल"

## 4. Requisitos No Funcionales

### 4.1 Rendimiento

**REQ-4.1.1:** Mantener 60 FPS en dispositivos de gama media

**REQ-4.1.2:** Animaciones fluidas sin frame drops

**REQ-4.1.3:** Tiempo de renderizado de ficha < 16ms

### 4.2 Compatibilidad

**REQ-4.2.1:** Funcionar en Android 7.0+ (API 24+)

**REQ-4.2.2:** Soportar temas claro y oscuro

**REQ-4.2.3:** Adaptarse a diferentes tamaños de pantalla

### 4.3 Accesibilidad

**REQ-4.3.1:** Contraste de texto cumplir WCAG 2.0 AA (mínimo 4.5:1)

**REQ-4.3.2:** Texto legible en todas las fichas

**REQ-4.3.3:** Colores distinguibles para usuarios con daltonismo

### 4.4 Estabilidad

**REQ-4.4.1:** NO modificar lógica de juego existente

**REQ-4.4.2:** NO modificar Room Database

**REQ-4.4.3:** Preservar modos Clásico, Neon y Gradiente sin cambios

**REQ-4.4.4:** NO perder datos de usuario en actualización

**REQ-4.4.5:** Compilar sin errores ni warnings

### 4.5 Mantenibilidad

**REQ-4.5.1:** Código documentado con comentarios

**REQ-4.5.2:** Arquitectura extensible para futuros modos

**REQ-4.5.3:** Separación de responsabilidades clara

**REQ-4.5.4:** Reutilizar utilidades existentes cuando sea posible

## 5. Restricciones Técnicas

### 5.1 Limitaciones de Android Canvas

**RESTRICCIÓN-5.1.1:** Canvas no soporta backdrop blur nativo
- Solución: Simular glassmorphism con transparencias y bordes brillantes

**RESTRICCIÓN-5.1.2:** Efectos de desenfoque requieren RenderScript (deprecated) o RenderEffect (API 31+)
- Solución: NO usar desenfoque, enfocarse en transparencias y colores

### 5.2 Compatibilidad con ProGuard

**RESTRICCIÓN-5.2.1:** Aplicar `@Keep` a todas las clases y funciones del modo Cristal

**RESTRICCIÓN-5.2.2:** Añadir reglas ProGuard específicas

### 5.3 Persistencia

**RESTRICCIÓN-5.3.1:** Usar SOLO DataStore para preferencias de modo visual

**RESTRICCIÓN-5.3.2:** NO modificar esquema de Room Database

## 6. Criterios de Aceptación

### 6.1 Funcionalidad

- ✅ Modo Cristal se activa correctamente
- ✅ Ciclo de 4 modos funciona: Clásico → Neon → Gradiente → Cristal → Clásico
- ✅ Fichas muestran efecto glassmorphism
- ✅ Toda la UI está adaptada al modo Cristal
- ✅ Preferencia se guarda y restaura correctamente

### 6.2 Visual

- ✅ Fichas tienen apariencia de vidrio esmerilado
- ✅ Bordes brillantes sutiles
- ✅ Colores pastel translúcidos
- ✅ Texto perfectamente legible
- ✅ Estética moderna y elegante

### 6.3 Rendimiento

- ✅ 60 FPS constantes
- ✅ Animaciones fluidas
- ✅ Sin lag ni stuttering

### 6.4 Estabilidad

- ✅ Modos Clásico, Neon y Gradiente sin cambios
- ✅ Sin crashes ni errores
- ✅ Datos de usuario preservados
- ✅ Compila sin errores

### 6.5 Localización

- ✅ Nombre del modo en 12 idiomas
- ✅ Strings correctamente formateados

## 7. Fuera de Alcance

- ❌ Desenfoque de fondo real (backdrop blur)
- ❌ Efectos de refracción complejos
- ❌ Animaciones de partículas
- ❌ Efectos 3D
- ❌ Modificación de lógica de juego
- ❌ Nuevos niveles de dificultad
- ❌ Cambios en Room Database

## 8. Dependencias

- Compose UI (ya incluido)
- DataStore (ya incluido)
- CalculadorContraste.kt (ya existe, reutilizar)
- Arquitectura de modos visuales existente

## 9. Riesgos y Mitigaciones

### Riesgo 1: Legibilidad del texto en fichas semi-transparentes
**Mitigación:** Usar CalculadorContraste y ajustar alpha según valor de ficha

### Riesgo 2: Rendimiento con múltiples capas semi-transparentes
**Mitigación:** Optimizar alpha values y minimizar overdraw

### Riesgo 3: Apariencia diferente en temas claro/oscuro
**Mitigación:** Probar exhaustivamente en ambos temas y ajustar colores

### Riesgo 4: Confusión con modo Gradiente
**Mitigación:** Usar colores pastel distintivos y efecto glassmorphism claro

## 10. Notas de Implementación

- Inspirarse en el diseño de iOS 15+ para glassmorphism
- Mantener consistencia con modos existentes
- Priorizar legibilidad sobre estética
- Probar en dispositivos reales, no solo emulador
- Compilar incrementalmente después de cada tarea
