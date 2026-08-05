# Add project specific ProGuard rules here.
# By default, the flags in this file are appended to flags specified
# in /Users/android/sdk/tools/proguard/proguard-android.txt
# You can edit the include path and change the file name in build.gradle.

# Keep JavascriptInterface methods from being obfuscated or stripped by R8/ProGuard
-keepattributes JavascriptInterface
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}
