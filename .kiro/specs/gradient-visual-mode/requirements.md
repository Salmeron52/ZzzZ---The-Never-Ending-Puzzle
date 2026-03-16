# Documento de Requisitos

## Introducción

Este documento especifica los requisitos para añadir un nuevo modo visual "Gradiente" al juego ZzzZ. El modo Gradiente renderizará las fichas del juego con gradientes de color suaves y únicos para cada valor de ficha, proporcionando una experiencia visual atractiva mientras mantiene la estabilidad del sistema existente.

El sistema actual ya soporta múltiples modos visuales (Clásico y Neon) mediante una arquitectura extensible basada en sealed interface. Este nuevo modo se integrará sin modificar los modos existentes ni la lógica de juego.

## Glosario

- **Sistema_Modo_Gradiente**: El nuevo modo visual que renderiza fichas con gradientes de color
- **ModoVisual**: Sealed interface que define los modos visuales disponibles en el juego
- **Ficha**: Elemento del juego con un valor numérico (2, 4, 8, 16, 32, 64, 128, 256, 512, 1024, 2048, etc.)
- **RenderizadorModoVisual**: Componente que renderiza fichas según el modo visual activo
- **BotonModoVisual**: Componente UI que permite alternar entre modos visuales
- **DataStore**: Sistema de persistencia usado para guardar preferencias del usuario
- **Gradiente_Lineal**: Gradiente que transiciona colores en línea recta (vertical, horizontal o diagonal)
- **Paleta_Gradientes**: Conjunto de definiciones de gradientes, uno por cada valor de ficha
- **Color_Texto_Contraste**: Color del texto (blanco o negro) seleccionado según el contraste con el gradiente de fondo
- **Icono_Gradiente**: Representación visual del modo Gradiente en el botón de alternancia
- **Animacion_Transicion**: Animación suave al cambiar entre modos visuales
- **ProGuard**: Herramienta de ofuscación de código Android
- **Recurso_String**: Cadena de texto localizada en múltiples idiomas

## Requisitos

### Requisito 1: Extensión del Modelo de Datos

**User Story:** Como desarrollador, quiero extender el sealed interface ModoVisual con un nuevo data object Gradiente, para que el sistema pueda reconocer y manejar el nuevo modo visual.

#### Criterios de Aceptación

1. EL Sistema_Modo_Gradiente DEBERÁ añadir un data object Gradiente al sealed interface ModoVisual
2. EL data object Gradiente DEBERÁ tener un id con valor "gradiente"
3. EL data object Gradiente DEBERÁ tener un nombreRes que referencie R.string.visual_mode_gradient
4. EL data object Gradiente DEBERÁ estar anotado con @Keep para protección de ProGuard
5. LA función ModoVisual.fromId() DEBERÁ retornar ModoVisual.Gradiente CUANDO reciba el id "gradiente"
6. LA función ModoVisual.valores() DEBERÁ incluir ModoVisual.Gradiente en la lista retornada

### Requisito 2: Definición de Paleta de Gradientes

**User Story:** Como desarrollador, quiero definir una paleta de gradientes única para cada valor de ficha, para que cada ficha tenga una apariencia visual distintiva.

#### Criterios de Aceptación

1. EL Sistema_Modo_Gradiente DEBERÁ definir una función obtenerGradienteParaValor() que acepte un valor de Ficha
2. LA función obtenerGradienteParaValor() DEBERÁ retornar un Brush.linearGradient para cada valor de ficha del 1 al 11
3. PARA CADA valor de ficha, EL gradiente DEBERÁ usar al menos dos colores distintos
4. LOS gradientes DEBERÁN usar colores visualmente diferenciables entre valores consecutivos
5. LOS gradientes DEBERÁN tener transiciones suaves sin bandas visibles
6. CUANDO el valor de ficha sea mayor a 11, EL Sistema_Modo_Gradiente DEBERÁ generar gradientes dinámicamente usando interpolación HSL

### Requisito 3: Renderizado de Fichas con Gradiente

**User Story:** Como jugador, quiero ver las fichas con gradientes de color suaves, para que el juego tenga una apariencia visual atractiva.

#### Criterios de Aceptación

1. EL RenderizadorModoVisual DEBERÁ implementar una función RenderizarFichaGradiente()
2. CUANDO ModoVisual sea Gradiente, EL RenderizadorFicha DEBERÁ invocar RenderizarFichaGradiente()
3. LA función RenderizarFichaGradiente() DEBERÁ aplicar el gradiente correspondiente al valor de la Ficha como fondo
4. LA función RenderizarFichaGradiente() DEBERÁ renderizar el texto del valor de la Ficha sobre el gradiente
5. LA función RenderizarFichaGradiente() DEBERÁ usar esquinas redondeadas de 8.dp
6. LA función RenderizarFichaGradiente() DEBERÁ mantener el padding de 4.dp entre fichas
7. LA función RenderizarFichaGradiente() DEBERÁ mantener la relación de aspecto 1:1 de las fichas

### Requisito 4: Contraste de Texto

**User Story:** Como jugador, quiero que el texto de las fichas sea legible sobre los gradientes, para que pueda identificar fácilmente el valor de cada ficha.

#### Criterios de Aceptación

1. EL Sistema_Modo_Gradiente DEBERÁ implementar una función obtenerColorTextoGradiente()
2. LA función obtenerColorTextoGradiente() DEBERÁ calcular la luminosidad promedio del gradiente
3. CUANDO la luminosidad promedio sea menor a 0.5, LA función DEBERÁ retornar Color.White
4. CUANDO la luminosidad promedio sea mayor o igual a 0.5, LA función DEBERÁ retornar Color.Black
5. EL texto de la Ficha DEBERÁ usar el Color_Texto_Contraste calculado
6. EL texto de la Ficha DEBERÁ usar FontWeight.Bold para mejorar la legibilidad

### Requisito 5: Bordes con Brillo Sutil

**User Story:** Como jugador, quiero que las fichas tengan bordes sutiles con brillo, para que las fichas se distingan claramente del fondo del tablero.

#### Criterios de Aceptación

1. LA función RenderizarFichaGradiente() DEBERÁ dibujar un borde alrededor de cada Ficha
2. EL borde DEBERÁ tener un grosor de 2.dp
3. EL borde DEBERÁ usar un color semi-transparente con alpha de 0.3
4. EL color del borde DEBERÁ ser blanco CUANDO el tema sea oscuro
5. EL color del borde DEBERÁ ser negro CUANDO el tema sea claro

### Requisito 6: Fondo del Tablero con Gradiente

**User Story:** Como jugador, quiero que el fondo del tablero tenga un gradiente suave, para que la experiencia visual sea cohesiva.

#### Criterios de Aceptación

1. LA función obtenerColorFondoTablero() DEBERÁ retornar un Brush.linearGradient CUANDO ModoVisual sea Gradiente
2. EL gradiente del tablero DEBERÁ usar colores oscuros CUANDO el tema sea oscuro
3. EL gradiente del tablero DEBERÁ usar colores claros CUANDO el tema sea claro
4. EL gradiente del tablero DEBERÁ ser sutil para no competir visualmente con las fichas
5. EL gradiente del tablero DEBERÁ transicionar de arriba hacia abajo

### Requisito 6.1: Adaptación de Toda la Pantalla de Juego

**User Story:** Como jugador, quiero que toda la pantalla de juego (título, nivel, tarjetas, iconos, botones) esté adaptada al modo Gradiente, para que la experiencia visual sea completamente cohesiva.

#### Criterios de Aceptación

1. CUANDO ModoVisual sea Gradiente, EL fondo de PantallaJuego DEBERÁ usar un gradiente suave de fondo
2. CUANDO ModoVisual sea Gradiente, EL título "ZzzZ" DEBERÁ usar un gradiente de colores vibrantes
3. CUANDO ModoVisual sea Gradiente, EL texto del nivel DEBERÁ usar un gradiente complementario
4. CUANDO ModoVisual sea Gradiente, LOS iconos de tema (sol/luna) DEBERÁN usar colores con gradiente
5. CUANDO ModoVisual sea Gradiente, LAS tarjetas de puntuación y récord DEBERÁN tener fondo con gradiente sutil
6. CUANDO ModoVisual sea Gradiente, EL texto de las tarjetas DEBERÁ usar colores que contrasten con el gradiente
7. CUANDO ModoVisual sea Gradiente, LOS botones de acción (deshacer, nuevo juego, partidas guardadas, menú) DEBERÁN tener fondos con gradiente
8. CUANDO ModoVisual sea Gradiente, LOS iconos de los botones de acción DEBERÁN usar colores que contrasten con el gradiente del botón
9. EL gradiente del fondo de pantalla DEBERÁ ser diferente al gradiente del tablero para crear separación visual
10. TODOS los gradientes de la UI DEBERÁN ser armoniosos entre sí usando una paleta de colores coherente

### Requisito 7: Icono del Modo Gradiente

**User Story:** Como jugador, quiero ver un icono distintivo para el modo Gradiente, para que pueda identificar y seleccionar este modo fácilmente.

#### Criterios de Aceptación

1. EL BotonModoVisual DEBERÁ implementar una función IconoGradiente()
2. LA función IconoGradiente() DEBERÁ dibujar un cuadrado con gradiente diagonal
3. EL Icono_Gradiente DEBERÁ usar al menos tres colores en el gradiente
4. EL Icono_Gradiente DEBERÁ tener un tamaño de 32.dp
5. CUANDO ModoVisual sea Neon, EL BotonModoVisual DEBERÁ mostrar IconoGradiente() para indicar el siguiente modo
6. CUANDO ModoVisual sea Gradiente, EL BotonModoVisual DEBERÁ mostrar IconoClasico() para indicar el siguiente modo

### Requisito 7.1: Botones de Acción con Gradiente

**User Story:** Como jugador, quiero que los botones de acción tengan gradientes visuales, para que la interfaz sea completamente cohesiva con el modo Gradiente.

#### Criterios de Aceptación

1. CUANDO ModoVisual sea Gradiente, EL wrapper IconButtonConCirculoNeon DEBERÁ aplicar gradientes a los botones de acción
2. EL botón de deshacer DEBERÁ tener un gradiente único (ej: azul a cyan)
3. EL botón de nuevo juego DEBERÁ tener un gradiente único (ej: verde a lima)
4. EL botón de partidas guardadas DEBERÁ tener un gradiente único (ej: púrpura a magenta)
5. EL botón de menú DEBERÁ tener un gradiente único (ej: naranja a amarillo)
6. LOS iconos de los botones DEBERÁN usar color blanco o negro según el contraste con el gradiente
7. CUANDO un botón esté deshabilitado, SU gradiente DEBERÁ tener opacidad reducida (0.38f)
8. LOS gradientes de los botones DEBERÁN ser más vibrantes que los gradientes del fondo para destacar

### Requisito 8: Ciclo de Alternancia de Modos

**User Story:** Como jugador, quiero alternar entre los tres modos visuales en secuencia, para que pueda explorar todas las opciones visuales disponibles.

#### Criterios de Aceptación

1. CUANDO el usuario presione BotonModoVisual Y ModoVisual sea Clasico, EL sistema DEBERÁ cambiar a ModoVisual.Neon
2. CUANDO el usuario presione BotonModoVisual Y ModoVisual sea Neon, EL sistema DEBERÁ cambiar a ModoVisual.Gradiente
3. CUANDO el usuario presione BotonModoVisual Y ModoVisual sea Gradiente, EL sistema DEBERÁ cambiar a ModoVisual.Clasico
4. EL cambio de modo DEBERÁ persistirse en DataStore inmediatamente
5. EL cambio de modo DEBERÁ aplicarse a todas las fichas visibles sin reiniciar la partida

### Requisito 9: Animaciones de Transición

**User Story:** Como jugador, quiero que las transiciones entre modos visuales sean suaves, para que la experiencia sea fluida y agradable.

#### Criterios de Aceptación

1. CUANDO el usuario cambie a ModoVisual.Gradiente, LAS fichas DEBERÁN animar la transición durante 200ms
2. LA Animacion_Transicion DEBERÁ usar tween como especificación de animación
3. LA Animacion_Transicion DEBERÁ aplicarse al cambio de fondo de las fichas
4. LA Animacion_Transicion DEBERÁ preservar el comportamiento existente de animaciones de movimiento de fichas
5. NO DEBERÁ haber parpadeos o saltos visuales durante la transición

### Requisito 10: Localización de Strings

**User Story:** Como jugador internacional, quiero ver el nombre del modo Gradiente en mi idioma, para que pueda entender la interfaz en mi lengua nativa.

#### Criterios de Aceptación

1. EL sistema DEBERÁ añadir el Recurso_String "visual_mode_gradient" en values/strings.xml con valor "Gradient"
2. EL sistema DEBERÁ añadir el Recurso_String "visual_mode_gradient" en values-es/strings.xml con valor "Gradiente"
3. EL sistema DEBERÁ añadir el Recurso_String "visual_mode_gradient" en values-ar/strings.xml con valor "متدرج"
4. EL sistema DEBERÁ añadir el Recurso_String "visual_mode_gradient" en values-de/strings.xml con valor "Farbverlauf"
5. EL sistema DEBERÁ añadir el Recurso_String "visual_mode_gradient" en values-fr/strings.xml con valor "Dégradé"
6. EL sistema DEBERÁ añadir el Recurso_String "visual_mode_gradient" en values-it/strings.xml con valor "Gradiente"
7. EL sistema DEBERÁ añadir el Recurso_String "visual_mode_gradient" en values-pt/strings.xml con valor "Gradiente"
8. EL sistema DEBERÁ añadir el Recurso_String "visual_mode_gradient" en values-ru/strings.xml con valor "Градиент"
9. EL sistema DEBERÁ añadir el Recurso_String "visual_mode_gradient" en values-ja/strings.xml con valor "グラデーション"
10. EL sistema DEBERÁ añadir el Recurso_String "visual_mode_gradient" en values-ko/strings.xml con valor "그라데이션"
11. EL sistema DEBERÁ añadir el Recurso_String "visual_mode_gradient" en values-zh/strings.xml con valor "渐变"
12. EL sistema DEBERÁ añadir el Recurso_String "visual_mode_gradient" en values-hi/strings.xml con valor "ग्रेडिएंट"

### Requisito 11: Preservación de Modos Existentes

**User Story:** Como jugador existente, quiero que los modos Clásico y Neon sigan funcionando exactamente igual, para que mi experiencia actual no se vea afectada.

#### Criterios de Aceptación

1. EL sistema NO DEBERÁ modificar la función RenderizarFichaClasica()
2. EL sistema NO DEBERÁ modificar la función RenderizarFichaNeon()
3. EL sistema NO DEBERÁ modificar la función obtenerColorNeon()
4. EL sistema NO DEBERÁ modificar las animaciones existentes de los modos Clásico y Neon
5. CUANDO ModoVisual sea Clasico o Neon, EL comportamiento DEBERÁ ser idéntico al anterior a esta implementación

### Requisito 12: Compatibilidad con DataStore

**User Story:** Como desarrollador, quiero que el modo Gradiente se persista usando DataStore, para mantener la consistencia con el sistema de persistencia existente.

#### Criterios de Aceptación

1. EL sistema DEBERÁ serializar ModoVisual.Gradiente usando su propiedad id
2. EL sistema DEBERÁ deserializar el id "gradiente" a ModoVisual.Gradiente
3. CUANDO el usuario cierre y reabra la aplicación, EL ModoVisual.Gradiente DEBERÁ restaurarse correctamente
4. EL sistema NO DEBERÁ usar Room Database para persistir el modo visual
5. SI el id "gradiente" no puede deserializarse, EL sistema DEBERÁ usar ModoVisual.Clasico como fallback

### Requisito 13: Protección ProGuard

**User Story:** Como desarrollador, quiero que el código del modo Gradiente esté protegido contra ofuscación, para que la aplicación funcione correctamente en builds de release.

#### Criterios de Aceptación

1. EL data object ModoVisual.Gradiente DEBERÁ estar anotado con @Keep
2. LA función obtenerGradienteParaValor() DEBERÁ estar anotada con @Keep
3. LA función RenderizarFichaGradiente() DEBERÁ estar anotada con @Keep
4. LA función IconoGradiente() DEBERÁ estar anotada con @Keep
5. CUANDO la aplicación se compile en modo release con ProGuard, EL modo Gradiente DEBERÁ funcionar correctamente

### Requisito 14: Compilación Incremental

**User Story:** Como desarrollador, quiero que los cambios sean compilables incrementalmente, para que pueda verificar el progreso sin compilaciones completas costosas.

#### Criterios de Aceptación

1. CADA modificación de archivo DEBERÁ compilar sin errores en Android Studio
2. EL sistema NO DEBERÁ introducir dependencias circulares
3. EL sistema NO DEBERÁ requerir cambios en archivos de configuración de Gradle
4. CUANDO se añada ModoVisual.Gradiente, EL proyecto DEBERÁ compilar sin errores
5. CUANDO se añadan los recursos de strings, EL proyecto DEBERÁ compilar sin errores

### Requisito 15: Estabilidad y No Regresión

**User Story:** Como usuario existente, quiero que la aplicación siga siendo estable, para que no experimente crashes o bugs después de la actualización.

#### Criterios de Aceptación

1. EL sistema NO DEBERÁ modificar la lógica de juego existente
2. EL sistema NO DEBERÁ modificar el sistema de puntuación
3. EL sistema NO DEBERÁ modificar el sistema de guardado de partidas
4. EL sistema NO DEBERÁ modificar Room Database ni sus entidades
5. CUANDO se active ModoVisual.Gradiente, LA aplicación NO DEBERÁ generar crashes
6. CUANDO se alterne entre modos visuales, LA aplicación NO DEBERÁ perder el estado de la partida
7. EL sistema DEBERÁ mantener la compatibilidad con todas las versiones de Android soportadas actualmente
