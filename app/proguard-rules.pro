# Reglas ProGuard para Balaxys Scan - Release Privada

# Retrofit y OkHttp
-keepattributes Signature, InnerClasses, EnclosingMethod, RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations
-keep interface com.authvex.BalaxysScan.data.api.ApiService { *; }
-keepclassmembers interface com.authvex.BalaxysScan.data.api.ApiService { *; }
-dontwarn retrofit2.**
-dontwarn okhttp3.**
-dontwarn okio.**

# Kotlin Serialization - Reglas específicas para evitar errores de cast y tipos parametrizados
-keep @kotlinx.serialization.Serializable class com.authvex.BalaxysScan.data.api.** { *; }
-keep class com.authvex.BalaxysScan.data.api.**$$serializer { *; }
-keepclassmembers class com.authvex.BalaxysScan.data.api.** {
    *** Companion;
    *** serializer(...);
}
-keepclassmembers class * {
    @kotlinx.serialization.SerialName <fields>;
}

# ML Kit Document Scanner
-keep class com.google.mlkit.vision.documentscanner.** { *; }

# Mantener nombres de ViewModels y sus constructores para el ViewModelFactory
-keepclassmembers class * extends androidx.lifecycle.ViewModel {
    public <init>(...);
}

# Kotlin Coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepclassmembers class kotlinx.coroutines.android.HandlerContext {
    private val handler;
}
