package com.movilplace.app.presentation.seller

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.movilplace.app.core.network.ProductDto
import com.movilplace.app.core.network.PublicacionRequestDto
import com.movilplace.app.core.network.RetrofitClient
import com.movilplace.app.core.theme.PrimaryGreen
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManagePublicationsScreen(storeId: Int, storeName: String, navController: NavController) {
    var products by remember { mutableStateOf<List<ProductDto>>(emptyList()) }
    var selectedProduct by remember { mutableStateOf<ProductDto?>(null) }
    var precio by remember { mutableStateOf("") }
    var stock by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(true) }
    var isSubmitting by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    fun loadProducts() {
        scope.launch {
            isLoading = true
            try {
                val res = RetrofitClient.apiService.getProducts()
                if (res.isSuccessful) {
                    products = res.body() ?: emptyList()
                    if (products.isNotEmpty()) selectedProduct = products[0]
                }
            } catch (_: Exception) {
            } finally {
                isLoading = false
            }
        }
    }

    LaunchedEffect(Unit) {
        loadProducts()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Inventario - $storeName", color = MaterialTheme.colorScheme.onPrimary) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PrimaryGreen)
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else {
                Column(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text("Publicar o Actualizar Oferta", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = PrimaryGreen)

                    // Product Selector Dropdown / list
                    Text("Selecciona un Producto:", fontWeight = FontWeight.Bold)
                    DropdownMenuSelector(
                        products = products,
                        selectedProduct = selectedProduct,
                        onSelected = { selectedProduct = it }
                    )

                    OutlinedTextField(
                        value = precio,
                        onValueChange = { precio = it },
                        label = { Text("Precio (S/.)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = stock,
                        onValueChange = { stock = it },
                        label = { Text("Stock disponible") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (message != null) {
                        Text(text = message!!, color = PrimaryGreen, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            val prod = selectedProduct
                            val p = precio.toDoubleOrNull()
                            val s = stock.toIntOrNull()
                            if (prod == null || p == null || s == null) {
                                message = "Por favor ingrese precio y stock válidos"
                                return@Button
                            }
                            isSubmitting = true
                            message = null
                            scope.launch {
                                try {
                                    val res = RetrofitClient.apiService.publishProduct(
                                        PublicacionRequestDto(
                                            negocioId = storeId,
                                            productoId = prod.id,
                                            precio = p,
                                            stock = s,
                                            disponibilidad = if (s > 0) "disponible" else "agotado"
                                        )
                                    )
                                    if (res.isSuccessful) {
                                        message = "¡Producto publicado/actualizado con éxito!"
                                        precio = ""
                                        stock = ""
                                    } else {
                                        message = "Error al publicar producto"
                                    }
                                } catch (e: Exception) {
                                    message = "Error: ${e.localizedMessage}"
                                } finally {
                                    isSubmitting = false
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                        enabled = !isSubmitting
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary)
                        } else {
                            Text("Guardar Oferta", fontSize = 16.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DropdownMenuSelector(
    products: List<ProductDto>,
    selectedProduct: ProductDto?,
    onSelected: (ProductDto) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(selectedProduct?.let { "${it.nombre} (${it.presentacion ?: ""})" } ?: "Seleccionar producto")
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.fillMaxWidth(0.85f)
        ) {
            products.forEach { prod ->
                DropdownMenuItem(
                    text = { Text("${prod.nombre} (${prod.presentacion ?: ""})") },
                    onClick = {
                        onSelected(prod)
                        expanded = false
                    }
                )
            }
        }
    }
}
