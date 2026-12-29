package cl.uchile.dcc.mobile.ecotienda.data.network

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiRepository {
    // La base termina en '/'. /api/ solo sirve Swagger; los datos están en la raíz.
    private const val BASE_URL = "https://159.112.150.143.sslip.io/"

    fun fileContentUrl(fileId: String?): String {
        if (fileId.isNullOrBlank()) return ""
        return "${BASE_URL}files/$fileId/content"
    }

    // Señal de Login
    private val client: OkHttpClient by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        OkHttpClient.Builder()
            .addInterceptor(logging)
            .build()
    }

    // Instancia compartida de Retrofit
    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create()) // Para convertir los JSON a DTOs
            .build()
    }

    // Instancia para Productos
    val productApiService: ProductApiService by lazy {
        retrofit.create(ProductApiService::class.java)
    }

    // Instancia foto para Productos
    fun publicFileUrl(path: String): String {
        if (path.isNullOrBlank()) return ""
        return BASE_URL + path.removePrefix("/")
    }

    val fileApiService: FileApiService by lazy {
        retrofit.create(FileApiService::class.java)
    }

    // Instancia para Productores
    val producerApiService: ProducerApiService by lazy {
        retrofit.create(ProducerApiService::class.java)
    }

    // Instancia para Usuarios
    val userApiService: UserApiService by lazy {
        retrofit.create(UserApiService::class.java)
    }

    // Instancia para el Carrito
    val cartApiService: CartApiService by lazy {
        retrofit.create(CartApiService::class.java)
    }

    val articleApiService: ArticleApiService by lazy {
        retrofit.create(ArticleApiService::class.java)
    }

    // Instancia para Login
    val authApiService: AuthApiService by lazy {
        retrofit.create(AuthApiService::class.java)
    }

    // Instancia para ordenes de compra y asociados
    val customerApiService: CustomerApiService by lazy {
        retrofit.create(CustomerApiService::class.java)
    }
}