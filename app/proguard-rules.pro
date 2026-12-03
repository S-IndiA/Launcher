# ProGuard / R8 keep rules for mini-Launcher

# Keep launcher data models used with JSON/XML backup and handover serialization
-keep class com.minimal.launcher.data.** { *; }

# Keep Android AppWidget host and FileProvider components
-keep class android.appwidget.** { *; }
-keep class androidx.core.content.FileProvider { *; }

# Keep Parcelable and ViewModel constructors
-keepclassmembers class * implements android.os.Parcelable {
    public static final ** CREATOR;
}
-keepclassmembers class * extends androidx.lifecycle.ViewModel {
    <init>(...);
}

# Preserve line numbers for readable crash stack traces without exposing debug flags
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
