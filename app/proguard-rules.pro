# Add project specific ProGuard rules here.
-keep class com.mindmatrix.togalu_gombe.data.db.entities.** { *; }
-keepclassmembers class * extends androidx.room.RoomDatabase { *; }
