# Deen Islam — R8/ProGuard rules
# Ktor, OkHttp and kotlinx.serialization ship their own consumer rules.
# Keep only the app's serializers and navigation route classes.
-keepattributes *Annotation*, InnerClasses, Signature, Exceptions, EnclosingMethod
-keep class com.deenislam.app.** { *; }
-dontwarn org.slf4j.**
-dontwarn io.ktor.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
