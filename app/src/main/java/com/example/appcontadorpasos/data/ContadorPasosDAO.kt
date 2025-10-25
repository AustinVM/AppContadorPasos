package com.example.appcontadorpasos.data

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface ContadorPasosDAO {
    // Upsert = Inserta si no existe, actualiza si existe
    @Upsert
    suspend fun upsert(contadorPasosEntity: ContadorPasosEntity)

    // Obtiene los datos de un día específico (para la UI principal)
    @Query("SELECT * FROM daily_steps WHERE date = :date")
    fun getStepsForDate(date: String): Flow<ContadorPasosEntity?>

    // Obtiene todo el historial (para el gráfico)
    @Query("SELECT * FROM daily_steps ORDER BY date DESC")
    fun getAllSteps(): Flow<List<ContadorPasosEntity>>
}