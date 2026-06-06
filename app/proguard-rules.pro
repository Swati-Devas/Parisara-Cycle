# Add project specific ProGuard rules here.
-keep class com.mindmatrix.parisara_cycle.data.db.entities.** { *; }
-keepclassmembers class * extends androidx.room.RoomDatabase { *; }
