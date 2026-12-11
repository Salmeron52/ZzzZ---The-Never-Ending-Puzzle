---
name: agregar-melodias-zzzz
description: >-
  Añade nuevas tandas de hasta 10 melodías clásicas o tradicionales 100% de Dominio Público
  al catálogo de ZzzZ (app/src/main/assets/melodias_extra.txt), con títulos localizados en
  los 14 idiomas, verificación legal estricta, síntesis automática adaptada a los 22 modos
  visuales y tests unitarios obligatorios.
---

# Skill: Añadir Melodías de Dominio Público a ZzzZ (de 10 en 10)

Usa esta skill siempre que el usuario pida añadir nuevas canciones, melodías clásicas o tradicionales al catálogo de **ZzzZ** (`c:\android\zzzz`).

---

## 1. Reglas Legales Estrictas (CERO excepciones)

Antes de incluir cualquier obra en una tanda, verifica obligatoriamente:

1. **Dominio Público mundial garantizado**:
   - El compositor debe haber fallecido hace **más de 70 años** (fallecido en **1955 o antes**), **O**
   - Debe ser una melodía folclórica/tradicional de autor anónimo documentada antes de **1925**.
   - **Campo obligatorio `year=`**: año de composición o primera publicación (debe ser `<= 1925`, verificado automáticamente por `MelodiasMovimientoTest`).
2. **Prohibido**:
   - Bandas sonoras de cine/videojuegos modernos, pop/rock contemporáneo, arreglos modernos con derechos de autor o cualquier obra con dudas sobre su fecha de expiración.
   - Archivos MP3/WAV/MIDI descargados de terceros. Todo el audio se sintetiza en tiempo real en `GestorSonidos.reproducirNotaMelodia(...)`.

---

## 2. Reglas de Calidad Musical y Adaptación al Modo Visual

1. **Tamaño máximo de tanda**: **10 melodías por tanda** (o menos si una pieza es especialmente larga) para mantener fidelidad melódica real.
2. **Fidelidad melódica**:
   - Cada obra debe tener al menos **36 notas** (idealmente 40–70 notas) cubriendo el tema principal reconocible + respuesta/parte B.
   - Rango seguro de notas: `C3` a `F6` (130 Hz – 1400 Hz), duraciones entre `130` y `380` ms.
   - Notación científica admitida por `MelodiasMovimiento.parsearNotas`: `C4:200`, `Eb5:180`, `F#4:220` o `Fs4:220`.
3. **Adaptación automática a los 22 modos visuales**:
   - Al añadir la obra a `app/src/main/assets/melodias_extra.txt`, `JuegoViewModel` y `GestorSonidos.reproducirNotaMelodia` la reproducen automáticamente con el **instrumento del modo visual activo** (*Burbuja/Océano* = gota/marimba acuática, *Retro/Terminal* = 8-bit chiptune, *Fantasía/Cristal/Galaxia/Vitral* = celesta/arpa cristalina, *Ciencia Ficción/Neón* = sintetizador holográfico, *Steampunk/Dorado* = caja de música metálica, *Papel/Bosque/Acuarela* = kalimba/flauta cálida, *Dibujos/Caramelo* = xilófono pop, *Clásico/Blanco Puro/etc.* = piano eléctrico suave).
   - No es necesario modificar `GestorSonidos.kt` salvo que se quiera añadir un instrumento nuevo.
4. **Sin duplicados**:
   - Antes de elegir las 10 obras nuevas, leer los IDs ya presentes en `MelodiasMovimiento.kt` y en `app/src/main/assets/melodias_extra.txt`.

---

## 3. Formato Exacto en `app/src/main/assets/melodias_extra.txt`

Cada canción se añade al final de `app/src/main/assets/melodias_extra.txt` con exactamente estas claves (incluyendo los **14 idiomas**):

```text
[id_unico_snake_case]
cat=CLASICA
year=1832
en=English Title|Composer
es=Título en español|Compositor
fr=Titre en français|Compositeur
de=Titel auf Deutsch|Komponist
it=Titolo in italiano|Compositore
pt=Título em português|Compositor
ru=Название на русском|Композитор
zh=简体中文标题|作曲家
zh-TW=繁體中文標題|作曲家
ja=日本語タイトル|作曲家
ko=한국어 제목|작곡가
hi=हिन्दी शीर्षक|संगीतकार
bn=বাংলা শিরোনাম|সুরকার
ar=العنوان بالعربية|المؤلف
notes=Bb4:220 G5:300 F5:210 ...
```

Categorías válidas para `cat=`:
- `CLASICA` (música clásica europea, piano, sinfónica, ópera, ballet, guitarra clásica)
- `ASIA` (tradicional China, Japón, Corea, India)
- `MUNDO` (tradicional Rusia, Árabe, Europa folclórica, Latinoamérica, etc.)

---

## 4. Procedimiento de Ejecución y Verificación Obligatoria

1. **Comprobar catálogo actual**: listar los IDs ya existentes en `MelodiasMovimiento.kt` y `app/src/main/assets/melodias_extra.txt`.
2. **Crear rama Git dedicada** (si el usuario trabaja con ramas por cambio, p.ej. `feat/melodias-tanda-N`).
3. **Añadir las 10 obras** a `app/src/main/assets/melodias_extra.txt` en UTF-8 sin BOM, con todos los 14 idiomas y `year <= 1925`.
4. **Ejecutar tests y compilación**:
   ```powershell
   .\gradlew.bat testDebugUnitTest assembleDebug
   ```
   `MelodiasMovimientoTest` validará automáticamente:
   - Cero IDs duplicados entre `MelodiasMovimiento.kt` y `melodias_extra.txt`.
   - `year <= 1925` en todas las obras de `melodias_extra.txt`.
   - Presencia de los 14 idiomas en cada obra.
   - Mínimo 36 notas válidas y frecuencias en rango seguro en cada obra.
5. **Commit limpio** (y `push` si el usuario lo pide) informando del total acumulado de melodías en el catálogo y el listado de las 10 obras añadidas.
