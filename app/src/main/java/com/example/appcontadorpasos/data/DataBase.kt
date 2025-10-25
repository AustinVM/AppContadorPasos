package com.example.appcontadorpasos.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [ContadorPasosEntity::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun stepDao(): ContadorPasosDAO
}