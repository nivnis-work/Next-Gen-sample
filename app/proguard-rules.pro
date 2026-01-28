# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.kts.

# Keep Ktor serialization classes
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

# Keep serializable classes
-keep,includedescriptorclasses class com.example.nextgendemo.model.**$$serializer { *; }
-keepclassmembers class com.example.nextgendemo.model.** {
    *** Companion;
}
-keepclasseswithmembers class com.example.nextgendemo.model.** {
    kotlinx.serialization.KSerializer serializer(...);
}
