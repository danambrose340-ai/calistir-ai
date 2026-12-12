# Keep JNI entry points (Rust crypto core).
-keepclasseswithmembernames class * { native <methods>; }
-keep class ai.calistir.core.crypto.jni.** { *; }
# Do not strip line numbers: crash triage stays local.
-keepattributes SourceFile,LineNumberTable

# Test-only annotation stubs (androidx.test references, not shipped)
# Please add these rules to your existing keep rules in order to suppress warnings.
# This is generated automatically by the Android Gradle plugin.
-dontwarn com.google.errorprone.annotations.CanIgnoreReturnValue
-dontwarn com.google.errorprone.annotations.MustBeClosed