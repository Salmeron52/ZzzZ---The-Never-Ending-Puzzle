# Plan Maestro de Evolución — ZzzZ: The Never-Ending Puzzle

> **Objetivo central**: Transformar **ZzzZ** en un puzzle de **gran belleza visual y sensorial** que sorprenda al usuario en cada pantalla, sin perder jamás la compatibilidad con sus partidas guardadas ni la opción de volver al **Modo Tradicional**.

---

## Principios innegociables en todas las fases

1. **Una rama Git por cada cambio/fase** (`master` intacta como respaldo).
2. **Cero pérdida de datos al actualizar**: Room v5 intacto (o migraciones explícitas sin `fallbackToDestructiveMigration`), DataStore puramente aditivo.
3. **100% Responsivo + `rememberSaveable`**: soporte completo para móviles, plegables (cerrado y desplegado), tablets, multiventana y cualquier orientación.
4. **Modo Tradicional vs. Modo Moderno**: las novedades extra viven en **Modo Moderno**; el **Modo Tradicional** conserva la experiencia 4×4 limpia con todos los modos visuales.
5. **Internacionalización completa**: los **14 idiomas** (`en, es, ar, bn, de, fr, hi, it, ja, ko, pt, ru, zh, zh-rTW`).
6. **Verificación obligatoria antes de cada commit**: `.\gradlew.bat testDebugUnitTest assembleDebug` (y `assembleRelease` con R8 al cerrar cada fase).

---

## Fase 0 — Rediseño Visual Integral: Toda la App Tematizada (Prioridad Máxima)

> **Problema actual**: hoy los 18 modos visuales (*Burbuja*, *Blanco Puro*, *Fantasía*, *Dibujos*, *Ciencia Ficción*, *Dorado*, *Neón*, etc.) solo transforman la pantalla de juego; el Menú Principal, Partidas Guardadas, Información y los botones/diálogos siguen usando componentes Material genéricos y planos ("aburridos").

### 0.1 Sistema unificado `EstiloVisualApp`
Crear una capa central de tokens de diseño que devuelva, para cada `(ModoVisual, esOscuro)`:
- **Fondo de pantalla**: gradiente, color sólido o lienzo decorativo sutil (ej. pompas flotantes suaves en *Burbuja*, estrellas lentas en *Galaxia*, rejilla HUD en *Ciencia Ficción*, líneas finas en *Blanco Puro*, chispas en *Fantasía*).
- **Botones temáticos (`BotonTematicoZzzZ`)**:
  - *Burbuja*: botones translúcidos redondeados con reflejo especular de pompa de jabón.
  - *Blanco Puro*: botones minimalistas de línea nítida (fondo blanco puro en claro / carbón puro en oscuro + borde fino contrastado).
  - *Dibujos*: botones estilo cómic con contorno negro grueso, sombra dura desplazada y destello pop.
  - *Fantasía / Dorado*: marco dorado doble con tipografía Serif y brillo cálido.
  - *Ciencia Ficción*: botones octogonales biselados a 45° con borde de energía y fuente Monospace.
  - *Neón*: contorno brillante con efecto glow sobre OLED.
  - *Retro / Terminal*: bordes rectos 0.dp, bisel arcade o marco fósforo CRT + fuente Monospace.
  - *Papel*: hoja cálida con pliegue origami en la esquina.
  - *Cristal*: glassmorphism translúcido con borde luminoso.
- **Tarjetas y barras superiores temáticas (`TarjetaTematicaZzzZ`, `TopBarTematicaZzzZ`)**: adaptan forma, borde, elevación, tipografía y colores al modo activo.

### 0.2 Pantallas a transformar
- [ ] **`PantallaMenu`**: fondo temático, logo `ZzzZ` estilizado con el modo activo, selector `Tradicional | Moderno` y chips `3×3..6×6` tematizados, botones de nivel con personalidad visual (no cajas genéricas), y barra superior coherente.
- [ ] **`PantallaPartidasGuardadas`**: `TopAppBar`, tarjetas de partida estilizadas con el modo activo, indicador de letra máxima renderizado con `RenderizadorFicha` real y **mini-vista previa del tablero** en cada tarjeta.
- [ ] **`PantallaAyuda`**: `TopAppBar`, tarjetas de soporte/actualizaciones/instrucciones tematizadas y **ficha gigante `ZzzZ` renderizada con el modo visual activo** (si estás en *Burbuja* es una gran pompa `ZzzZ`; en *Blanco Puro* es minimalista de borde fino; en *Fantasía* es una gema arcana, etc.).
- [ ] **Diálogos y BottomSheets**: `DialogoSeleccionNivel`, `DialogoConfirmacion`, `OverlayFinJuego` y `SelectorModoVisualSheet` armonizados con el tema activo.
- [ ] **Micro-animaciones de pulido**: rebote elástico suave al pulsar botones (`spring`), transiciones suaves de color al cambiar de modo visual o claro/oscuro (`animateColorAsState`), y partículas ambientales muy ligeras opcionales.

---

## Fase 1 — Audio Ambiental Relajante y Sonidos Temáticos

- [ ] **Motor musical procedimental (`GestorMusica.kt`)**:
  - Síntesis ligera en streaming (`AudioTrack.MODE_STREAM`, 0 KB extra, 100% libre de derechos).
  - **4 melodías relajantes seleccionables**:
    1. *Noche Zen* (piano suave pentatónico).
    2. *Brisa Marina* (acordes flotantes lentos).
    3. *Lluvia de Estrellas* (celesta / caja de música cristalina).
    4. *Bosque Sereno* (progresión armónica grave y cálida).
  - **Por defecto empieza desactivada (`musicaHabilitada = false`)**.
  - Pausa automática al pasar la app a segundo plano (`ON_PAUSE`) y reanudación limpia en `ON_RESUME`.
- [ ] **Panel de Audio (`PanelAudioSheet.kt`)**:
  - Interruptor ON/OFF + **slider de volumen independiente (`0%–100%`)** para **Efectos de sonido (SFX)**.
  - Interruptor ON/OFF + **slider de volumen independiente (`0%–100%`)** para **Música de fondo**.
  - Selector de melodía con previsualización instantánea.
  - Persistencia completa en DataStore.
- [ ] **Sonidos de fusión temáticos por modo visual**:
  - *Burbuja / Océano* → burbuja/gota de agua suave.
  - *Retro / Terminal* → tono 8-bit chiptune.
  - *Fantasía / Cristal / Galaxia* → campanilla brillante.
  - *Ciencia Ficción* → pulso holográfico.
  - *Resto* → marimba pentatónica ascendente.

---

## Fase 2 — Jugabilidad, Progresión y Retención

- [ ] **Álbum / Colección de Letras (`PantallaColeccion.kt`)**:
  - Galería visual donde se iluminan todas las letras e hitos descubiertos (`A…Z`, `AA`, `AZ`, `ZA`, `AAA`… `ZzzZ`) renderizados con el modo visual activo, con medallas de hitos y porcentaje de descubrimiento.
- [ ] **Pantalla de Estadísticas Personales (`PantallaEstadisticas.kt`)**:
  - Partidas jugadas, total de fusiones, mejor ficha alcanzada por cada tamaño (`3×3`, `4×4`, `5×5`, `6×6`), récords por nivel y racha de días consecutivos.
- [ ] **Reto Diario (Daily Challenge)**:
  - Semilla determinista por fecha (`yyyyMMdd`) para que el tablero inicial y las apariciones sean compartibles cada día, con botón de compartir resultado diario + imagen.
- [ ] **Deshacer múltiple en Modo Moderno**:
  - Historial de los últimos **5 movimientos** en Modo Moderno (manteniendo 1 solo paso en Modo Tradicional).
- [ ] **Modo Contrarreloj (2 min) y Comodín Salvavidas**:
  - Opción de partida rápida de 2 minutos.
  - Comodín opcional (1 uso por partida) para eliminar una ficha bloqueada en partidas largas.
- [ ] **Tutorial interactivo de 10 segundos**:
  - En la primera partida del usuario, superposición sutil con flechas animadas ("Desliza para fusionar `A + A = B`") que desaparece automáticamente al primer movimiento.

---

## Fase 3 — Nuevos Temas Visuales Memorables

Todos con versión **claro** y **oscuro** completamente diferenciadas, icono propio, soporte en `EstiloVisualApp`, `CompartirTablero` y 14 idiomas:

- [ ] **Vitral (Vidriera)**: mosaico luminoso estilo catedral con líneas de plomo y luz traslúcida.
- [ ] **Steampunk**: latón, cobre, remaches en esquinas y estética mecánica vintage.
- [ ] **Acuarela**: pinceladas orgánicas suaves sobre papel con textura ligera.
- [ ] **Alto Contraste / Accesible (Daltonismo)**: además del color de alto contraste, micro-patrones geométricos sutiles distintos según el valor de la ficha.

---

## Fase 4 — Crecimiento y Ecosistema Google Play

- [ ] **Google Play In-App Review**:
  - Invitación nativa de valoración justo tras una gran celebración (`AA`, `AAA`) o un nuevo récord, con enfriamiento inteligente (máximo 1 vez cada 30 días y solo tras varias partidas).
- [ ] **Google Play Games Services**:
  - Logros oficiales (`Z`, `AA`, `AZ`, `ZA`, `AAA`, `AAAA`, `ZzzZ`) y tablas de clasificación globales por tamaño (`3×3`, `4×4`, `5×5`, `6×6`).
- [ ] **Widget de pantalla de inicio (Glance)**:
  - Widget minimalista que muestra tu mejor ficha actual, tu puntuación y un botón directo para continuar la partida.

---

## Orden recomendado de ejecución (rama a rama)

1. `feat/diseno-tematico-global` → **Fase 0** (el mayor salto de belleza visual inmediata en toda la app).
2. `feat/musica-relajante-y-volumenes` → **Fase 1** (4 melodías + sliders + SFX temáticos).
3. `feat/coleccion-y-estadisticas` → **Fase 2A** (Álbum de letras + Estadísticas + Deshacer múltiple).
4. `feat/reto-diario-y-tutorial` → **Fase 2B** (Reto Diario + Tutorial interactivo + Contrarreloj/Comodín).
5. `feat/temas-vitral-steampunk-acuarela` → **Fase 3** (4 temas artísticos + modo daltónico).
6. `feat/play-services-y-widget` → **Fase 4** (In-App Review + Play Games + Widget).
