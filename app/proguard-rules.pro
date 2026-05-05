# Add project specific ProGuard rules here.

# Kotlinx serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}

-keep,includedescriptorclasses class com.productsave.mobile.**$$serializer { *; }
-keepclassmembers class com.productsave.mobile.** {
    *** Companion;
}
-keepclasseswithmembers class com.productsave.mobile.** {
    kotlinx.serialization.KSerializer serializer(...);
}
