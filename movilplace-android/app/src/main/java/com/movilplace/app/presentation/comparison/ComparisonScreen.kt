package com.movilplace.app.presentation.comparison

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.movilplace.app.core.network.PublicacionDto
import com.movilplace.app.core.network.RetrofitClient
import com.movilplace.app.core.network.WhatsappLogRequest
import com.movilplace.app.core.theme.PrimaryGreen
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComparisonScreen(productId: Int, productName: String, userId: Int, navController: NavController) {
    var offers by remember { mutableStateOf<List<PublicacionDto>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    LaunchedEffect(productId) {
        scope.launch {
            try {
                val res = RetrofitClient.apiService.getProductOffers(productId)
                if (res.isSuccessful) {
                    offers = res.body() ?: emptyList()
                }
            } catch (_: Exception) {
            } finally {
                isLoading = false
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Comparar Precios", color = MaterialTheme.colorScheme.onPrimary) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver", tint = MaterialTheme.colorScheme.onPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PrimaryGreen)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text(text = productName, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = PrimaryGreen)
            Text(text = "Mostrando negocios ordenados del más barato al más caro en Pucallpa.", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(16.dp))

            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = PrimaryGreen)
                }
            } else if (offers.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No hay otras ofertas disponibles para este producto.")
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(offers) { offer ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = offer.negocioNombre, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Text(text = offer.direccionNegocio, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(text = "Stock: ${offer.stock} unidades", fontSize = 12.sp)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(text = "S/ ${offer.precio}", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = PrimaryGreen)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Button(
                                        onClick = {
                                            scope.launch {
                                                try {
                                                    RetrofitClient.apiService.logWhatsapp(
                                                        WhatsappLogRequest(userId, offer.idPublicacion, offer.whatsappNegocio ?: "999999999")
                                                    )
                                                } catch (_: Exception) {}
                                            }
                                            val message = "Hola ${offer.negocioNombre}, vi el producto *${offer.productoNombre}* a *S/ ${offer.precio}* en MovilPlace."
                                            val url = "https://wa.me/51${offer.whatsappNegocio}?text=${Uri.encode(message)}"
                                            val contextIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                            context.startActivity(contextIntent)
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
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
