# Reglas ProGuard / R8 específicas de ZzzZ.
#
# Room, Hilt, Lifecycle, Compose, DataStore y Kotlin Coroutines ya incluyen
# sus propias consumer-rules oficiales en sus artefactos AAR.
# La serialización del tablero (Convertidores.kt) y de los modos visuales
# (ModoVisual.fromId) es completamente estática y no utiliza reflexión.

# Conservar archivo y número de línea para stack traces legibles en Play Console
# (junto con el archivo mapping.txt generado por R8).
-keepattributes SourceFile,LineNumberTable
