package com.skybet.crash.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.skybet.crash.data.model.User

@Database(
    entities = [User::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract val getUserDao: UserDao

}