package com.movilplace.app.core.network

import kotlinx.serialization.Serializable
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

@Serializable
data class RegisterRequestDto(
    val nombre: String,
    val apellido: String,
    val correo: String,
    val contrasena: String,
    val telefono: String? = null,
    val rol: String = "comprador"
)

@Serializable
data class LoginRequestDto(
    val correo: String,
    val contrasena: String
)

@Serializable
data class AuthResponseDto(
    val token: String,
    val usuarioId: Int,
    val nombre: String,
    val apellido: String,
    val correo: String,
    val roles: List<String>
)

@Serializable
data class MessageResponseDto(
    val message: String,
    val success: Boolean
)

@Serializable
data class HealthResponseDto(
    val status: String,
    val database: String,
    val message: String
)

@Serializable
data class CategoriaDto(
    val id: Int,
    val nombre: String,
    val descripcion: String?,
    val imagen: String?
)

@Serializable
data class PublicacionDto(
    val idPublicacion: Int,
    val productoId: Int,
    val productoNombre: String,
    val presentacion: String?,
    val negocioId: Int,
    val negocioNombre: String,
    val whatsappNegocio: String?,
    val direccionNegocio: String,
    val precio: Double,
    val stock: Int,
    val disponibilidad: String
)

@Serializable
data class WhatsappLogRequest(
    val usuarioId: Int,
    val publicacionId: Int,
    val numeroWhatsapp: String
)

@Serializable
data class NegocioRequestDto(
    val nombre: String,
    val descripcion: String?,
    val ruc: String?,
    val telefono: String?,
    val whatsapp: String,
    val correo: String?,
    val direccion: String,
    val distrito: String?,
    val latitud: Double?,
    val longitud: Double?,
    val usuarioId: Int
)

@Serializable
data class NegocioResponseDto(
    val idNegocio: Int,
    val nombre: String,
    val descripcion: String?,
    val direccion: String,
    val whatsapp: String,
    val estado: String
)

@Serializable
data class ProductDto(
    val id: Int,
    val nombre: String,
    val presentacion: String?
)

@Serializable
data class PublicacionRequestDto(
    val negocioId: Int,
    val productoId: Int,
    val precio: Double,
    val stock: Int,
    val disponibilidad: String = "disponible"
)

interface ApiService {
    @GET("api/health")
    suspend fun checkHealth(): Response<HealthResponseDto>

    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequestDto): Response<AuthResponseDto>

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequestDto): Response<AuthResponseDto>

    @GET("api/categories")
    suspend fun getCategories(): Response<List<CategoriaDto>>

    @GET("api/publications")
    suspend fun getPublications(
        @Query("q") query: String? = null,
        @Query("categoriaId") categoriaId: Int? = null
    ): Response<List<PublicacionDto>>

    @GET("api/products/{id}/offers")
    suspend fun getProductOffers(@Path("id") productId: Int): Response<List<PublicacionDto>>

    @POST("api/whatsapp/consultations")
    suspend fun logWhatsapp(@Body request: WhatsappLogRequest): Response<Map<String, Boolean>>

    @GET("api/stores/seller/{usuarioId}")
    suspend fun getSellerStores(@Path("usuarioId") usuarioId: Int): Response<List<NegocioResponseDto>>

    @POST("api/stores")
    suspend fun registerStore(@Body request: NegocioRequestDto): Response<Map<String, kotlinx.serialization.json.JsonElement>>

    @GET("api/products")
    suspend fun getProducts(): Response<List<ProductDto>>

    @POST("api/publications")
    suspend fun publishProduct(@Body request: PublicacionRequestDto): Response<Map<String, kotlinx.serialization.json.JsonElement>>
}
