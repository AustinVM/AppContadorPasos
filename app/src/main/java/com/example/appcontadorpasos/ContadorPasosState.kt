package com.example.appcontadorpasos

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

object ContadorPasosState {
    private val _currentSteps = MutableStateFlow(0)
    val currentSteps: StateFlow<Int> = _currentSteps

    fun updateSteps(steps: Int) {
        _currentSteps.value = steps
    }
}