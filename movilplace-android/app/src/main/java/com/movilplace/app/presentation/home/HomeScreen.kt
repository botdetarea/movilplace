package com.movilplace.app.presentation.home

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.movilplace.app.core.network.CategoriaDto
import com.movilplace.app.core.network.PublicacionDto
import com.movilplace.app.core.network.RetrofitClient
import com.movilplace.app.core.network.WhatsappLogRequest
import com.movilplace.app.core.theme.PrimaryGreen
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(userName: String, role: String, userId: Int, navController: NavController) {
    var searchQuery by remember { mutableStateOf("") }
    var categories by remember { mutableStateOf<List<CategoriaDto>>(emptyList()) }
    var publications by remember { mutableStateOf<List<PublicacionDto>>(emptyList()) }
    var selectedCategory by remember { mutableStateOf<Int?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    fun loadData() {
        scope.launch {
            isLoading = true
            try {
                val catRes = RetrofitClient.apiService.getCategories()
                if (catRes.isSuccessful) categories = catRes.body() ?: emptyList()

                val pubRes = RetrofitClient.apiService.getPublications(query = searchQuery.ifBlank { null }, categoriaId = selectedCategory)
                if (pubRes.isSuccessful) publications = pubRes.body() ?: emptyList()
            } catch (_: Exception) {
            } finally {
                isLoading = false
            }
        }
    }

    LaunchedEffect(searchQuery, selectedCategory) {
        loadData()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("MovilPlace - Pucallpa", color = MaterialTheme.colorScheme.onPrimary) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PrimaryGreen),
                actions = {
                    if (role == "vendedor" || role == "admin") {
                        TextButton(onClick = { navController.navigate("seller_dashboard/$userName/$userId") }) {
                            Text("Mi Negocio", color = MaterialTheme.colorScheme.onPrimary)
                        }
                    }
                    TextButton(onClick = { navController.navigate("welcome") { popUpTo(0) { inclusive = true } } }) {
                        Text("Salir", color = MaterialTheme.colorScheme.onPrimary)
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
            Text("Hola, $userName 👋", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Buscar productos en Pucallpa...") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(12.dp))

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text("Todos") }
                    )
                }
                items(categories) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat.id,
                        onClick = { selectedCategory = cat.id },
                        label = { Text(cat.nombre) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))

            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = PrimaryGreen)
                }
            } else if (publications.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No se encontraron productos disponibles.")
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(publications) { pub ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    navController.navigate("compare/${pub.productoId}/${pub.productoNombre}")
                                },
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(text = pub.productoNombre, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Text(text = "S/ ${pub.precio}", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = PrimaryGreen)
                                }
                                if (!pub.presentacion.isNullOrBlank()) {
                                    Text(text = "Presentación: ${pub.presentacion}", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(text = "🏪 Tienda: ${pub.negocioNombre}", fontSize = 14.sp)
                                Text(text = "📍 Dirección: ${pub.direccionNegocio}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedButton(onClick = {
                                        navController.navigate("compare/${pub.productoId}/${pub.productoNombre}")
                                    }) {
                                        Text("🔍 Comparar Precios")
                                    }

                                    Button(
                                        onClick = {
                                            scope.launch {
                                                try {
                                                    RetrofitClient.apiService.logWhatsapp(
                                                        WhatsappLogRequest(userId, pub.idPublicacion, pub.whatsappNegocio ?: "999999999")
                                                    )
                                                } catch (_: Exception) {}
                                            }
                                            val message = "Hola ${pub.negocioNombre}, vi su producto *${pub.productoNombre}* a *S/ ${pub.precio}* en MovilPlace y estoy interesado."
                                            val url = "https://wa.me/51${pub.whatsappNegocio}?text=${Uri.encode(message)}"
                                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                            context.startActivity(intent)
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                                    ) {
                                        Text("💬 WhatsApp")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
