# Reglas ProGuard para el Himnario.
# kotlinx.serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.**
-keepclassmembers class com.himnario.iglesia.data.export.** {
    *** Companion;
}
-keepclasseswithmembers class com.himnario.iglesia.data.export.** {
    kotlinx.serialization.KSerializer serializer(...);
}
