# TODO — Próximas integraciones con Google Play Console (ZzzZ)

Este documento guarda las integraciones que dependen de configuración externa en **Google Play Console** para retomarlas en cuanto quieras publicar o preparar la siguiente versión.

---

## 1. Google Play Games Services (Ranking global y logros en la nube)

### Qué necesitaremos hacer en Google Play Console
- [ ] Activar **Google Play Games Services** para `com.buenhijogames.zzzz`.
- [ ] Obtener el **ID de aplicación de Play Games** (`games_ids.xml` / `app_id`).
- [ ] Registrar las huellas **SHA-1** (clave de subida / Play App Signing y debug para pruebas locales).
- [ ] Crear las **tablas de clasificación (Leaderboards)** en Play Console y anotar sus IDs:
  - Ranking **Reto Diario** (4×4 diario).
  - Rankings por nivel de dificultad (`Normal`, `Difícil`, `Experto`, `Maestro`, `Imposible`).
- [ ] Crear los **Logros (Achievements)** y anotar sus IDs:
  - Primera `Z`, primera `AA`, primera `AAA`, primera `AAAA` y `ZzzZ`.
  - Completar racha de 7 días jugando.
  - Alcanzar 1.000 fusiones acumuladas.

### Qué implementaremos en el código Android
- [ ] Añadir dependencia `com.google.android.gms:play-services-games-v2` en `app/build.gradle.kts`.
- [ ] Declarar `meta-data` de `com.google.android.gms.games.APP_ID` en `AndroidManifest.xml`.
- [ ] Crear `GestorPlayGames.kt` (inicio de sesión silencioso al arrancar, envío automático de puntuaciones al superar récord o terminar Reto Diario, desbloqueo de logros al saltar hitos).
- [ ] Añadir botón de **Ranking Global** y **Logros** en `PantallaProgreso` / `PantallaMenu` (solo en Modo Moderno).

---

## 2. Google Play In-App Review (Valoración nativa dentro de la app)

### Qué implementaremos en el código Android
- [ ] Añadir dependencia `com.google.android.play:review-ktx` en `app/build.gradle.kts`.
- [ ] Crear `GestorValoracionInApp.kt` usando `ReviewManagerFactory.create(context)`.
- [ ] Disparar el diálogo nativo de 5 estrellas en el momento emocional óptimo (por ejemplo, justo después de celebrar un hito `GRANDE` o batir un récord tras al menos 3 partidas jugadas), con enfriamiento para no molestar al usuario.
- [ ] Mantener el botón actual de Play Store como respaldo directo.

### Cómo probarlo
- [ ] Subir un AAB a la **pista de pruebas internas** o **Internal App Sharing** de Google Play Console (la API de In-App Review no muestra el diálogo en APKs instalados manualmente por USB sin pasar por Play Store).

---

## 3. Versión de escritorio para PC (Windows, Linux y macOS) — Compose Multiplatform

### Arquitectura objetivo (reutilizando ~85–90% del código actual)
- [ ] Estabilizar y publicar primero la versión `2.6` en Android.
- [ ] Reorganizar el proyecto en una rama dedicada con **Kotlin / Compose Multiplatform**:
  - `shared`: lógica (`ReglasJuego`, `ConversorLetras`, `DetectorHitos`), los 22 `ModoVisual` + UI en Compose/Canvas, y motor de síntesis PCM (27 melodías al mover + 8 instrumentos + 4 músicas relajantes).
  - `androidApp`: app Android actual (Room, DataStore, Widget, `FileProvider`, Play Games e In-App Review).
  - `desktopApp`: app nativa JVM para Windows, Linux y macOS.

### Adaptaciones específicas para PC
- [ ] Sustituir **Hilt** en el módulo común por inyección manual ligera o **Koin**.
- [ ] Salida de audio en PC mediante `javax.sound.sampled.SourceDataLine` (incluido en el JDK estándar, 0 dependencias).
- [ ] Persistencia local en PC (partidas guardadas, récords y preferencias en `AppData` / `~/.config/zzzz` / `~/Library/Application Support/ZzzZ`).
- [ ] Migrar los 14 `strings.xml` a **Compose Multiplatform Resources**.
- [ ] Compartir tablero en PC: guardar PNG en disco y/o copiar al portapapeles del sistema.
- [ ] Configurar empaquetado nativo con Gradle (JVM embebida): `.msi`/`.exe` (Windows), `.deb`/`.rpm` (Linux) y `.dmg` (macOS).
- [ ] *(Opcional)* Valorar target **Web (Kotlin/Wasm)** para jugar desde el navegador sin instalación.

---

## 4. Catálogo musical ampliado (de 36 a 100 → 300+ obras maestras de Dominio Público)

### Arquitectura escalable y ligera (~20–40 KB por cada 100 obras)
- [ ] Migrar las partituras a un archivo compacto en `app/src/main/assets/melodias.txt` (formato `id|categoria|notas`) para crecer hasta 300+ obras sin inflar el APK ni el bytecode DEX.
- [ ] Añadir **buscador instantáneo** en la pestaña *Melodías* de `PanelAudioSheet` (por título o compositor) + categoría adicional *Ópera/Ballet*.
- [ ] Añadir nuevas tandas curadas (verificando 100% Dominio Público, autores fallecidos hace >70 años) y localizar sus títulos en los 14 idiomas:
  - **Tanda 1 (~64 obras → 100 total)**: Chopin (*Nocturno Op. 9 n.º 2*, *Vals del Minuto*), Liszt (*Sueño de Amor*, *La Campanella*), Schubert (*Ave María*, *Serenata*), Debussy (*Clair de Lune*), Satie (*Gymnopédie n.º 1*), Grieg (*Gruta del rey de la montaña*, *La Mañana*), Bizet (*Carmen*), Verdi (*La Traviata*, *Rigoletto*, *Aida*), Rossini (*Barbero de Sevilla*, *Guillermo Tell*), Offenbach (*Can-Can*), Handel (*Aleluya*), Mendelssohn (*Marcha Nupcial*), Saint-Saëns (*El Cisne*), Tárrega (*Recuerdos de la Alhambra*), Albéniz (*Asturias*), y folclore de España, Latinoamérica, Europa y Asia.
  - **Tandas 2 y 3 (→ 200 / 300+ obras)**: ampliar gradualmente sin perder fidelidad melódica.

---

## Recordatorio rápido
Cuando quieras ponerte con esto, solo tienes que decirme **"Vamos con el TODO de Play Games e In-App Review"** y te guiaré paso a paso en Play Console mientras conecto el código en la app.
