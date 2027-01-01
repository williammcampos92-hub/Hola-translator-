# Starter ProGuard/R8 rules for Elara (verify in Android Studio/CI before enabling isMinifyEnabled = true).

# Preserve line numbers for readable crash reports while stripping source filenames.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Preserve annotations, generics, and inner classes required by Firestore/Firebase reflection.
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# Keep BuildConfig and @Keep-annotated classes/members (including Firestore DTOs).
-keep class androidx.annotation.Keep
-keep @androidx.annotation.Keep class * { *; }
-keepclassmembers class * {
    @androidx.annotation.Keep *;
}

# Keep Firestore data models used for reflection-based deserialization.
-keep class com.example.data.FirestoreTranslation { *; }
-keep class com.example.data.FirestoreLessonProgress { *; }
-keep class com.example.data.FirestoreWeakSound { *; }
-keep class com.example.model.** { *; }

# Firebase Auth, App Check, Firestore & AI Logic
-keepclassmembers class * {
    @com.google.firebase.firestore.DocumentId *;
    @com.google.firebase.firestore.ServerTimestamp *;
    @com.google.firebase.firestore.PropertyName *;
}
-dontwarn com.google.firebase.**

# AndroidX Credentials & Google Sign-In
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }
-dontwarn androidx.credentials.**

# Google ML Kit (on-device translate & language ID)
-keep class com.google.mlkit.** { *; }
-keep class com.google.android.gms.internal.mlkit_** { *; }
-dontwarn com.google.mlkit.**

# Kotlin Coroutines
-dontwarn kotlinx.coroutines.**

# Room (still active via LessonProgressEntity; remove if Room is later decoupled)
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class * { *; }
