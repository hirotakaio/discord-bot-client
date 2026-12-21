# Keep kotlinx.serialization classes and generated serializers
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class io.hirotaka.discordbotclient.data.**$$serializer { *; }
-keepclassmembers class io.hirotaka.discordbotclient.data.** {
    *** Companion;
}
-keepclasseswithmembers class io.hirotaka.discordbotclient.data.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# OkHttp
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn javax.annotation.**
-keepnames class okhttp3.internal.publicsuffix.PublicSuffixDatabase

# Tink / Security Crypto
-dontwarn com.google.errorprone.annotations.**
-dontwarn javax.annotation.**
