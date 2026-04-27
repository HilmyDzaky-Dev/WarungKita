package com.example.warungkita.data.local.room

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.warungkita.data.local.entity.CartItem
import com.example.warungkita.data.local.entity.Product
import com.example.warungkita.data.local.entity.User

@Database(entities = [User::class, Product::class, CartItem::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appDao(): AppDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "warung_umkm_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
