package com.example.appcontadorpasos.viewmodel

// HistoryViewModel.kt
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import com.example.appcontadorpasos.data.AppDatabase
import com.example.appcontadorpasos.data.ContadorPasosEntity

class HistoryViewModel(application: Application) : AndroidViewModel(application) {

    private val db = Room.databaseBuilder(
        application,
        AppDatabase::class.java, "step-counter-db"
    ).build()

    private val stepDao = db.stepDao()

    // Expone la lista histórica completa
    val stepHistory: StateFlow<List<ContadorPasosEntity>> = stepDao.getAllSteps()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
}