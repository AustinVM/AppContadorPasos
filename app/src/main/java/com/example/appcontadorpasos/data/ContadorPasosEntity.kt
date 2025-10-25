package com.example.appcontadorpasos.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_steps")
data class ContadorPasosEntity(
    @PrimaryKey
    val date: String, // Formato "YYYY-MM-DD"
    val steps: Int
)