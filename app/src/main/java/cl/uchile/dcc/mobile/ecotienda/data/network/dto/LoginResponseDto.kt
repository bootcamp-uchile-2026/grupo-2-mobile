package cl.uchile.dcc.mobile.ecotienda.data.network.dto

import com.google.gson.annotations.SerializedName

data class LoginResponseDto(
    @SerializedName("access_token") val accessToken: String,
    val user: AuthenticatedUserDto,
)

data class AuthenticatedUserDto(
    val id: Long,
    val email: String,
    val firstName: String,
    val lastName: String?,
    val role: String,
    val customerId: Long?,
    val producerId: Long?,
)