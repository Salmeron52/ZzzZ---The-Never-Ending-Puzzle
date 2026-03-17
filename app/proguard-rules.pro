# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile

# ========== ZzzZ Game Rules ==========

# Room Database
-keep class com.buenhijogames.zzzz.datos.local.** { *; }
-keep class * extends androidx.room.RoomDatabase
-keepclassmembers class * extends androidx.room.RoomDatabase {
    public static ** INSTANCE;
}

# Modelos de dominio
-keep class com.buenhijogames.zzzz.dominio.modelo.** { *; }

# Hilt
-keep class dagger.hilt.** { *; }
-keep class javax.inject.** { *; }
-keep class * extends dagger.hilt.android.internal.managers.ComponentSupplier { *; }
-keep class * implements dagger.hilt.internal.GeneratedComponent { *; }
-keepclasseswithmembers class * {
    @dagger.hilt.* <methods>;
}
-keepclasseswithmembers class * {
    @javax.inject.* <fields>;
}
-keepclasseswithmembers class * {
    @javax.inject.* <init>(...);
}

# ViewModels
-keep class * extends androidx.lifecycle.ViewModel { *; }
-keep class com.buenhijogames.zzzz.presentacion.viewmodel.** { *; }

# Kotlin
-keep class kotlin.Metadata { *; }
-dontwarn kotlin.**

# Coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepclassmembers class kotlinx.coroutines.** {
    volatile <fields>;
}


# ========== Modo Visual (Neon/OLED/Gradiente/Cristal) ==========

# Mantener ModoVisual sealed interface y sus implementaciones
-keep class com.buenhijogames.zzzz.dominio.modelo.ModoVisual { *; }
-keep class com.buenhijogames.zzzz.dominio.modelo.ModoVisual$** { *; }

# Preservar nombres de claves de DataStore para modo visual
-keepclassmembers class com.buenhijogames.zzzz.datos.repositorio.TemaRepositorioImpl$PreferencesKeys {
    public static final *** MODO_VISUAL;
}

# Mantener funciones de Canvas personalizadas para renderizado
-keep class com.buenhijogames.zzzz.presentacion.pantalla.componentes.RenderizadorModoVisualKt { *; }
-keep class com.buenhijogames.zzzz.presentacion.pantalla.componentes.BotonModoVisualKt { *; }

# Mantener paletas de colores para modos visuales
-keep class com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaCristal { *; }
-keep class com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaGradientes { *; }
-keep class com.buenhijogames.zzzz.presentacion.pantalla.componentes.CalculadorContraste { *; }

# Preservar anotaciones @Keep
-keep class androidx.annotation.Keep
-keep @androidx.annotation.Keep class * { *; }
-keepclasseswithmembers class * {
    @androidx.annotation.Keep <methods>;
}
-keepclasseswithmembers class * {
    @androidx.annotation.Keep <fields>;
}
-keepclasseswithmembers class * {
    @androidx.annotation.Keep <init>(...);
}
