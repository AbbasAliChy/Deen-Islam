# Deen Islam — ProGuard rules

# Keep the app itself (Compose + Supabase entry points are referenced dynamically in places).
-keep class com.deenislam.app.** { *; }

# kotlinx.serialization uses generated serializers looked up reflectively.
-keep class kotlinx.serialization.** { *; }
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Supabase-kt and Ktor load engines/serializers through reflection and ServiceLoader.
-keep class io.github.jan.supabase.** { *; }
-keep class io.ktor.client.engine.** { *; }
-keep class io.ktor.serialization.** { *; }

# Optional dependencies that are not present on Android.
-dontwarn io.ktor.**
-dontwarn io.github.jan.supabase.**
-dontwarn org.slf4j.**
-dontwarn java.lang.instrument.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
