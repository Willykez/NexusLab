# NexusLab ProGuard / R8 rules for optimization, minification, and shrinking.
# Combined with proguard-android-optimize.txt, R8 full mode, and isShrinkResources = true.

# Enable aggressive R8 bytecode optimizations to reduce APK size.
-allowaccessmodification
-repackageclasses

# Strip verbose, debug, and info log calls from release builds.
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
    public static int i(...);
    public static boolean isLoggable(java.lang.String, int);
}

# Preserve readable line numbers for crash stack traces while hiding source filenames.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Keep Room database subclass constructors required for reflective instantiation.
-keep class * extends androidx.room.RoomDatabase {
    <init>();
}

# Keep Room-generated implementations intact when obfuscated.
-keep class **_Impl {
    <init>();
}

# Preserve enum value lookup methods used when reading persisted status strings.
-keepclassmembers enum com.example.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Keep classes/members explicitly annotated with @Keep.
-keep @androidx.annotation.Keep class * { *; }
-keepclassmembers class * {
    @androidx.annotation.Keep *;
}

# Suppress harmless warnings from unused optional references in transitive deps.
-dontwarn java.lang.instrument.**
-dontwarn javax.annotation.**
-dontwarn org.slf4j.**
-dontwarn okhttp3.internal.platform.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
