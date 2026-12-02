package cl.uchile.dcc.mobile.ecotienda.data.network

import cl.uchile.dcc.mobile.ecotienda.data.network.dto.LoginDto
import cl.uchile.dcc.mobile.ecotienda.data.network.dto.LoginResponseDto
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApiService {

    // Obtener el carrito actual del usuario
    @POST("auth/login")
    suspend fun login(@Body body: LoginDto): LoginResponseDto
}