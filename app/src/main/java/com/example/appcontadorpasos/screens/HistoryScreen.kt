package com.example.appcontadorpasos.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.patrykandpatrick.vico.compose.axis.horizontal.rememberBottomAxis
import com.patrykandpatrick.vico.compose.axis.vertical.rememberStartAxis
import com.patrykandpatrick.vico.compose.chart.Chart
import com.patrykandpatrick.vico.compose.chart.column.columnChart
import com.patrykandpatrick.vico.core.axis.AxisPosition
import com.patrykandpatrick.vico.core.axis.formatter.AxisValueFormatter
import com.patrykandpatrick.vico.core.entry.ChartEntryModelProducer
import com.patrykandpatrick.vico.core.entry.entryOf
import com.example.appcontadorpasos.viewmodel.HistoryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    historyViewModel: HistoryViewModel = viewModel(),
    onNavigateBack: () -> Unit
) {
    val historyList by historyViewModel.stepHistory.collectAsState()

    // 1. Preparar los datos para el gráfico Vico
    // Vico necesita un ChartEntryModelProducer
    val modelProducer = remember { ChartEntryModelProducer() }

    LaunchedEffect(historyList) {
        // Vico espera (x, y). Usaremos el índice como X y los pasos como Y.
        // Lo invertimos para que los días más recientes (índice 0) salgan al final del gráfico
        val entries = historyList.reversed().mapIndexed { index, stepData ->
            entryOf(index.toFloat(), stepData.steps.toFloat())
        }
        modelProducer.setEntries(entries)
    }

    // 2. Formateador para el eje X (mostrar la fecha)
    val bottomAxisValueFormatter = AxisValueFormatter<AxisPosition.Horizontal.Bottom> { value, _ ->
        // Usamos el índice (value) para buscar la fecha en la lista (invertida)
        val index = value.toInt()
        val historyListReversed = historyList.reversed()
        if (index >= 0 && index < historyListReversed.size) {
            // Formatear la fecha "YYYY-MM-DD" a "MM-DD" para que quepa
            historyListReversed[index].date.substring(5)
        } else {
            ""
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Historial de Pasos") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            if (historyList.isEmpty()) {
                Text("Aún no hay datos históricos.")
            } else {
                //
                Chart(
                    chart = columnChart(),
                    chartModelProducer = modelProducer,
                    startAxis = rememberStartAxis(), // Eje Y (Pasos)
                    bottomAxis = rememberBottomAxis( // Eje X (Fechas)
                        valueFormatter = bottomAxisValueFormatter,
                        guideline = null // Ocultar líneas guía verticales
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                )
            }
        }
    }
}