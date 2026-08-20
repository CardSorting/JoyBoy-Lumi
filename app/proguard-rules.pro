# LUMI-JOY ProGuard Rules
-keepattributes JavascriptInterface
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}
-keep class com.lumi.joy.bridge.** { *; }
-keep class com.lumi.joy.model.** { *; }
