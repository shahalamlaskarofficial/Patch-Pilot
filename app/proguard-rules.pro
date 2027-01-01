# PatchPilot ProGuard / R8 Rules
-keepattributes Signature
-keepattributes *Annotation*
-keep class com.patchpilot.app.data.** { *; }
-dontwarn okhttp3.**
-dontwarn okio.**
