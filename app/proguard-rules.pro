-keep class nolambda.stream.siaran.NativeBridge { *; }
-keep class nolambda.stream.siaran.privilege.** { *; }
-keep class rikka.shizuku.** { *; }
-keepclasseswithmembernames class * {
    native <methods>;
}
-dontwarn android.webkit.**
-dontwarn rikka.shizuku.**
