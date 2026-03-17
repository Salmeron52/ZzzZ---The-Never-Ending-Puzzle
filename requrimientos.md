# Requirements Document

## Introduction

Este documento define los requisitos para añadir un modo visual neon/OLED a la pantalla de juego de la aplicación Android ZzzZ. El modo neon proporcionará una experiencia visual alternativa con fichas transparentes y bordes de neón brillantes, optimizado para pantallas OLED. La implementación debe mantener la estabilidad absoluta para los miles de usuarios activos, preservar todos los datos existentes, y diseñarse de forma extensible para futuros modos visuales.

## Glossary

- **Sistema_Modo_Visual**: Componente que gestiona los diferentes modos de renderizado visual del juego
- **Modo_Neon**: Modo visual con fichas transparentes y bordes de neón en colores brillantes
- **Modo_Clasico**: Modo visual actual con fichas sólidas de colores
- **Ficha**: Elemento del juego que se muestra en el tablero con un valor numérico
- **Tablero**: Grid 4x4 que contiene las fichas del juego
- **DataStore**: Sistema de persistencia de preferencias de usuario usando AndroidX DataStore
- **Room_Database**: Base de datos local usando Room para almacenar partidas
- **ProGuard_R8**: Herramientas de ofuscación y optimización de código Android
- **Canvas**: API de renderizado de Jetpack Compose para dibujo personalizado
- **TemaRepositorio**: Repositorio que gestiona las preferencias de tema de la aplicación
- **Migracion_BD**: Proceso de actualización de esquema de base de datos sin pérdida de datos

## Requirements

### Requirement 1: Gestión de Modo Visual

**User Story:** Como usuario, quiero poder seleccionar entre diferentes modos visuales, para que pueda personalizar la apariencia del juego según mis preferencias.

#### Acceptance Criteria

1. THE Sistema_Modo_Visual SHALL mantener el Modo_Clasico como modo por defecto
2. THE Sistema_Modo_Visual SHALL soportar al menos dos modos: Modo_Clasico y Modo_Neon
3. THE Sistema_Modo_Visual SHALL diseñarse de forma extensible para añadir futuros modos visuales
4. THE Sistema_Modo_Visual SHALL persistir la selección del usuario en DataStore
5. WHEN la aplicación se inicia, THE Sistema_Modo_Visual SHALL cargar el modo visual previamente seleccionado
6. THE Sistema_Modo_Visual SHALL aplicar el modo visual a toda la pantalla de juego incluyendo Tablero y Fichas


### Requirement 2: Renderizado de Modo Neon

**User Story:** Como usuario, quiero ver fichas con bordes de neón brillantes sobre fondo transparente en modo neon, para que pueda disfrutar de una experiencia visual optimizada para pantallas OLED.

#### Acceptance Criteria

1. WHEN Modo_Neon está activo, THE Ficha SHALL renderizarse con fondo transparente
2. WHEN Modo_Neon está activo, THE Ficha SHALL mostrar un borde de neón brillante usando Canvas
3. WHEN Modo_Neon está activo, THE Ficha SHALL usar colores de neón distintos según su valor
4. WHEN Modo_Neon está activo, THE Tablero SHALL usar fondo negro o muy oscuro para optimizar OLED
5. WHEN Modo_Neon está activo, THE Ficha SHALL mantener el texto del valor visible con alto contraste
6. THE Modo_Neon SHALL aplicar efecto de brillo (glow) a los bordes de neón
7. THE Modo_Neon SHALL usar grosor de borde proporcional al tamaño de la Ficha

### Requirement 3: Preservación de Funcionalidad Existente

**User Story:** Como usuario existente, quiero que el modo clásico funcione exactamente igual que antes, para que mi experiencia de juego no se vea afectada.

#### Acceptance Criteria

1. WHEN Modo_Clasico está activo, THE Ficha SHALL renderizarse exactamente como en la versión anterior
2. THE Sistema_Modo_Visual SHALL NO modificar la lógica de movimiento de Fichas
3. THE Sistema_Modo_Visual SHALL NO modificar las animaciones de movimiento existentes
4. THE Sistema_Modo_Visual SHALL NO modificar las animaciones de fusión existentes
5. THE Sistema_Modo_Visual SHALL NO modificar las animaciones de aparición existentes
6. THE Sistema_Modo_Visual SHALL aplicar únicamente cambios visuales de renderizado
7. WHEN el usuario actualiza la aplicación, THE Sistema_Modo_Visual SHALL usar Modo_Clasico por defecto


### Requirement 4: Persistencia de Preferencias

**User Story:** Como usuario, quiero que mi selección de modo visual se guarde automáticamente, para que no tenga que configurarlo cada vez que abro la aplicación.

#### Acceptance Criteria

1. WHEN el usuario selecciona un modo visual, THE TemaRepositorio SHALL guardar la preferencia en DataStore
2. THE TemaRepositorio SHALL almacenar el modo visual como un valor enumerado
3. WHEN la aplicación se inicia, THE TemaRepositorio SHALL proporcionar el modo visual guardado
4. IF no existe preferencia guardada, THEN THE TemaRepositorio SHALL proporcionar Modo_Clasico como valor por defecto
5. THE TemaRepositorio SHALL exponer el modo visual como un Flow reactivo
6. THE TemaRepositorio SHALL permitir cambiar el modo visual en tiempo real sin reiniciar la aplicación

### Requirement 5: Protección contra Ofuscación

**User Story:** Como desarrollador, quiero que las clases relacionadas con modos visuales estén protegidas contra ProGuard/R8, para que la aplicación no crashee en producción.

#### Acceptance Criteria

1. THE Sistema_Modo_Visual SHALL usar anotación @Keep en enumeraciones de modo visual
2. THE Sistema_Modo_Visual SHALL usar anotación @Keep en clases de datos serializadas
3. THE Sistema_Modo_Visual SHALL añadir reglas ProGuard específicas para clases de renderizado
4. THE Sistema_Modo_Visual SHALL añadir reglas ProGuard para preservar nombres de preferencias en DataStore
5. THE Sistema_Modo_Visual SHALL verificar que las reglas ProGuard no afecten la serialización de preferencias


### Requirement 6: Migración de Base de Datos

**User Story:** Como usuario existente, quiero que mis partidas guardadas y progreso se mantengan intactos después de actualizar, para que no pierda ningún dato.

#### Acceptance Criteria

1. IF se añaden columnas a Room_Database, THEN THE Sistema_Modo_Visual SHALL implementar Migracion_BD apropiada
2. THE Migracion_BD SHALL preservar todos los datos existentes de partidas
3. THE Migracion_BD SHALL preservar todos los datos de partidas guardadas
4. THE Migracion_BD SHALL preservar todos los récords de puntuación
5. THE Sistema_Modo_Visual SHALL NO usar fallbackToDestructiveMigration
6. THE Sistema_Modo_Visual SHALL incrementar el número de versión de Room_Database si hay cambios de esquema
7. IF no hay cambios en Room_Database, THEN THE Sistema_Modo_Visual SHALL NO modificar la versión de base de datos

### Requirement 7: Interfaz de Usuario para Selección de Modo

**User Story:** Como usuario, quiero poder cambiar fácilmente entre modos visuales desde la pantalla de juego, para que pueda experimentar con diferentes estilos visuales.

#### Acceptance Criteria

1. THE Sistema_Modo_Visual SHALL proporcionar un control UI para cambiar el modo visual
2. THE Sistema_Modo_Visual SHALL ubicar el control cerca del botón de cambio de tema existente
3. WHEN el usuario cambia el modo visual, THE Sistema_Modo_Visual SHALL aplicar el cambio inmediatamente
4. THE Sistema_Modo_Visual SHALL mostrar un indicador visual del modo activo actual
5. THE Sistema_Modo_Visual SHALL usar iconografía clara y distintiva para cada modo
6. THE Sistema_Modo_Visual SHALL mantener consistencia visual con el diseño Material 3 existente


### Requirement 8: Compatibilidad con Tema Claro/Oscuro

**User Story:** Como usuario, quiero que el modo neon funcione correctamente tanto en tema claro como oscuro, para que tenga una experiencia consistente independientemente de mi preferencia de tema.

#### Acceptance Criteria

1. WHEN Modo_Neon está activo AND tema oscuro está activo, THE Sistema_Modo_Visual SHALL usar fondo negro puro para optimizar OLED
2. WHEN Modo_Neon está activo AND tema claro está activo, THE Sistema_Modo_Visual SHALL usar fondo muy oscuro con contraste suficiente
3. THE Modo_Neon SHALL ajustar la intensidad del brillo de neón según el tema activo
4. THE Modo_Neon SHALL mantener legibilidad del texto en ambos temas
5. THE Sistema_Modo_Visual SHALL funcionar independientemente de la preferencia de tema claro/oscuro
6. WHEN el usuario cambia entre tema claro y oscuro, THE Modo_Neon SHALL adaptarse automáticamente

### Requirement 9: Rendimiento y Estabilidad

**User Story:** Como usuario, quiero que el modo neon funcione de forma fluida sin afectar el rendimiento del juego, para que pueda disfrutar de una experiencia de juego sin interrupciones.

#### Acceptance Criteria

1. THE Modo_Neon SHALL mantener 60 FPS durante animaciones de movimiento
2. THE Modo_Neon SHALL NO incrementar el uso de memoria más de 5MB
3. THE Modo_Neon SHALL usar Canvas de forma eficiente sin recomposiciones innecesarias
4. THE Sistema_Modo_Visual SHALL NO causar memory leaks
5. THE Sistema_Modo_Visual SHALL NO causar crashes durante cambio de modo
6. THE Sistema_Modo_Visual SHALL funcionar correctamente en dispositivos con Android 8.0 (API 26) o superior
7. THE Modo_Neon SHALL optimizar el renderizado para minimizar consumo de batería en pantallas OLED


### Requirement 10: Arquitectura Extensible

**User Story:** Como desarrollador, quiero que la arquitectura de modos visuales sea extensible, para que pueda añadir fácilmente nuevos modos en el futuro sin refactorizar código existente.

#### Acceptance Criteria

1. THE Sistema_Modo_Visual SHALL usar un patrón de diseño que permita añadir nuevos modos sin modificar código existente
2. THE Sistema_Modo_Visual SHALL definir una interfaz o clase abstracta para modos visuales
3. THE Sistema_Modo_Visual SHALL encapsular la lógica de renderizado específica de cada modo
4. THE Sistema_Modo_Visual SHALL permitir que cada modo defina sus propios colores y estilos
5. THE Sistema_Modo_Visual SHALL permitir que cada modo defina sus propios parámetros de Canvas
6. THE Sistema_Modo_Visual SHALL usar inyección de dependencias para proporcionar el modo activo
7. THE Sistema_Modo_Visual SHALL documentar el proceso para añadir nuevos modos visuales

### Requirement 11: Testing y Verificación

**User Story:** Como desarrollador, quiero poder compilar y verificar incrementalmente los cambios desde Android Studio, para que pueda detectar problemas tempranamente durante el desarrollo.

#### Acceptance Criteria

1. THE Sistema_Modo_Visual SHALL compilar sin errores en Android Studio
2. THE Sistema_Modo_Visual SHALL pasar todas las verificaciones de lint de Android
3. THE Sistema_Modo_Visual SHALL permitir testing incremental de cada componente
4. THE Sistema_Modo_Visual SHALL proporcionar logs de debug para facilitar troubleshooting
5. THE Sistema_Modo_Visual SHALL incluir comentarios de código explicando decisiones de diseño
6. THE Sistema_Modo_Visual SHALL seguir las convenciones de código Kotlin existentes en el proyecto
7. THE Sistema_Modo_Visual SHALL usar nombres de variables y funciones en español consistentes con el código existente
