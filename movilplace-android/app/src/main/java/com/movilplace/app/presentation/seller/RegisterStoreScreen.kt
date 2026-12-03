package com.movilplace.app.presentation.seller

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.android.gms.location.LocationServices
import com.movilplace.app.core.network.NegocioRequestDto
import com.movilplace.app.core.network.RetrofitClient
import com.movilplace.app.core.theme.PrimaryGreen
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterStoreScreen(userId: Int, navController: NavController) {
    var nombre by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var ruc by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var whatsapp by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var direccion by remember { mutableStateOf("") }
    var distrito by remember { mutableStateOf("Pucallpa") }
    var latitud by remember { mutableStateOf<Double?>(null) }
    var longitud by remember { mutableStateOf<Double?>(null) }
    var locationStatus by remember { mutableStateOf("Ubicación GPS no obtenida") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            try {
                fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                    if (location != null) {
                        latitud = location.latitude
                        longitud = location.longitude
                        locationStatus = "GPS Obtener con éxito: Lat ${location.latitude}, Lng ${location.longitude}"
                    } else {
                        locationStatus = "No se pudo obtener la ubicación actual. Active el GPS."
                    }
                }
            } catch (e: SecurityException) {
                locationStatus = "Error de permisos GPS: ${e.message}"
            }
        } else {
            locationStatus = "Permiso de ubicación denegado"
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Registrar Negocio / Tienda", color = MaterialTheme.colorScheme.onPrimary) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PrimaryGreen)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Información de tu Tienda", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = PrimaryGreen)

            OutlinedTextField(value = nombre, onValueChange = { nombre = it }, label = { Text("Nombre del Negocio *") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = descripcion, onValueChange = { descripcion = it }, label = { Text("Descripción") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = ruc, onValueChange = { ruc = it }, label = { Text("RUC (Opcional)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = telefono, onValueChange = { telefono = it }, label = { Text("Teléfono") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = whatsapp, onValueChange = { whatsapp = it }, label = { Text("WhatsApp para Pedidos *") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = correo, onValueChange = { correo = it }, label = { Text("Correo Electrónico") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = direccion, onValueChange = { direccion = it }, label = { Text("Dirección *") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = distrito, onValueChange = { distrito = it }, label = { Text("Distrito / Ciudad") }, modifier = Modifier.fillMaxWidth())

            Spacer(modifier = Modifier.height(4.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Geolocalización GPS", fontWeight = FontWeight.Bold, color = PrimaryGreen)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(locationStatus, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            if (context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                                fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                                    if (location != null) {
                                        latitud = location.latitude
                                        longitud = location.longitude
                                        locationStatus = "GPS Obtenido: Lat ${location.latitude}, Lng ${location.longitude}"
                                    } else {
                                        locationStatus = "Ubicación no disponible. Encienda el GPS."
                                    }
                                }
                            } else {
                                locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                    ) {
                        Text("Obtener Ubicación GPS Actual")
                    }
                }
            }

            if (errorMessage != null) {
                Text(text = errorMessage!!, color = MaterialTheme.colorScheme.error)
            }

            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = {
                    if (nombre.isBlank() || whatsapp.isBlank() || direccion.isBlank()) {
                        errorMessage = "Por favor complete los campos obligatorios (*)"
                        return@Button
                    }
                    isLoading = true
                    errorMessage = null
                    scope.launch {
                        try {
                            val response = RetrofitClient.apiService.registerStore(
                                NegocioRequestDto(
                                    nombre = nombre,
                                    descripcion = descripcion.ifBlank { null },
                                    ruc = ruc.ifBlank { null },
                                    telefono = telefono.ifBlank { null },
                                    whatsapp = whatsapp,
                                    correo = correo.ifBlank { null },
                                    direccion = direccion,
                                    distrito = distrito,
                                    latitud = latitud,
                                    longitud = longitud,
                                    usuarioId = userId
                                )
                            )
                            if (response.isSuccessful) {
                                navController.popBackStack()
                            } else {
                                val err = response.errorBody()?.string() ?: "Error ${response.code()}"
                                errorMessage = "Servidor: $err"
                            }
                        } catch (e: Exception) {
                            errorMessage = "Error de conexión: ${e.localizedMessage}"
                        } finally {
                            isLoading = false
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary)
                } else {
                    Text("Registrar Negocio", fontSize = 16.sp)
                }
            }
        }
    }
}
