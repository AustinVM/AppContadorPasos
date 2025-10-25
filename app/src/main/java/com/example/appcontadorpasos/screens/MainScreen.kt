package com.example.appcontadorpasos.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.appcontadorpasos.services.ContadorPasosService
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.example.appcontadorpasos.viewmodel.MainViewModel

@OptIn(ExperimentalPermissionsApi::class, ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    mainViewModel: MainViewModel = viewModel(),
    onNavigateToHistory: () -> Unit
) {
    val context = LocalContext.current
    val steps by mainViewModel.stepsToday.collectAsState()

    //Manejo de Permisos
    //El permiso es diferente según la versión de Android
    val permissionName = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        Manifest.permission.ACTIVITY_RECOGNITION
    } else {
        "com.google.android.gms.permission.ACTIVITY_RECOGNITION"
    }

    val permissionState = rememberPermissionState(permission = permissionName)

    // 2. Efecto para iniciar el servicio si el permiso está concedido
    LaunchedEffect(permissionState.status) {
        if (permissionState.status.isGranted) {
            startStepCounterService(context)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mi Podómetro") },
                actions = {
                    Button(onClick = onNavigateToHistory) {
                        Text("Historial")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            if (permissionState.status.isGranted) {
                // Vista principal (permiso concedido)
                Text("Pasos de Hoy", style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(16.dp))

                //
                Text(
                    text = "$steps",
                    fontSize = 72.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

            } else {
                // Vista de solicitud de permiso
                Text(
                    "Permiso requerido",
                    style = MaterialTheme.typography.headlineSmall
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Esta app necesita acceso a tu actividad física para contar pasos."
                )
                Spacer(Modifier.height(16.dp))
                Button(onClick = { permissionState.launchPermissionRequest() }) {
                    Text("Conceder Permiso")
                }
            }
        }
    }
}

// Función helper para iniciar el servicio
private fun startStepCounterService(context: Context) {
    val intent = Intent(context, ContadorPasosService::class.java)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        context.startForegroundService(intent)
    } else {
        context.startService(intent)
    }
}