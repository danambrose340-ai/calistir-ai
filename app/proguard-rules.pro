# Keep JNI entry points (Rust crypto core).
-keepclasseswithmembernames class * { native <methods>; }
-keep class ai.calistir.core.crypto.jni.** { *; }
# Do not strip line numbers: crash triage stays local.
-keepattributes SourceFile,LineNumberTable
