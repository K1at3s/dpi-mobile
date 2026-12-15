# Keep JNI entrypoints and serialization models invoked from libdpi_mobile_android.so
-keep class com.k1at3s.dpimobile.engine.** { *; }

# Keep kotlinx.serialization generated serializers and Companion metadata,
# plus line numbers for readable local crash diagnostics (last_crash.txt).
-keepattributes *Annotation*, InnerClasses, SourceFile, LineNumberTable
-dontnote kotlinx.serialization.AnnotationsKt
-keep,includedescriptorclasses class com.k1at3s.dpimobile.**$$serializer { *; }
-keepclassmembers class com.k1at3s.dpimobile.** {
    *** Companion;
}
-keepclasseswithmembers class com.k1at3s.dpimobile.** {
    kotlinx.serialization.KSerializer serializer(...);
}
