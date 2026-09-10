# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile

-keep public class org.** {*;}
-keep public class sonas.griever.** {*;}
-keep public class griever.app.** {*;}
-dontwarn org.apache.**
-dontwarn sonas.griever.**
-dontwarn griever.app.**

-dontwarn com.google.android.gms.**
-keepattributes Signature
-keep class com.firebase.** { *; }
-keep class com.google.firebase.** { *; }
-dontwarn com.google.firebase.**
-keep class com.xiaonan.** { *; }
-dontwarn com.xiaonan.**
-keep class io.vov.vitamio.** { *; }
-keep class com.portsip.** {*;}