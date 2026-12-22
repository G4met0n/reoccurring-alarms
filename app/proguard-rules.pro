# Keep Room database & entities intact under R8
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**
