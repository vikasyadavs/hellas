# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.

# Keep Room entities
-keep class com.smarttodo.app.data.models.** { *; }

# Keep Google API models
-keep class com.google.api.client.** { *; }
-keep class com.google.api.services.** { *; }

# Keep Retrofit models (if used later)
-keepattributes Signature, InnerClasses, EnclosingMethod
-keepattributes RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations
-keepclassmembers,allowshrinking,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}
-dontwarn org.codehaus.mojos.**
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn javax.annotation.**
-dontwarn org.conscrypt.**
-keepnames class okhttp3.internal.publicsuffix.PublicSuffixDatabase

# Firebase (if added later)
-keep class com.google.firebase.** { *; }
-keep class com.google.android.gms.** { *; }
