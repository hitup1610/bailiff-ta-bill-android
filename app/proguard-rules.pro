# Keep JavaScript interface methods from obfuscation
-keepattributes JavascriptInterface
-keepclassmembers class in.gov.gujarat.bailiff.MainActivity$AndroidBridge {
    @android.webkit.JavascriptInterface <methods>;
}
