package com.apimanagement.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.apimanagement.models.ApiModel
import com.apimanagement.models.UserModel
import com.apimanagement.models.ConsumerModel

@Database(
    entities = [ApiModel::class, UserModel::class, ConsumerModel::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun apiDao(): ApiDao
    abstract fun userDao(): UserDao
    abstract fun consumerDao(): ConsumerDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "api_management_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
