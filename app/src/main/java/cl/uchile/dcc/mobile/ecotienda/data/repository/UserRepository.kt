package cl.uchile.dcc.mobile.ecotienda.data.repository

import cl.uchile.dcc.mobile.ecotienda.data.database.User
import cl.uchile.dcc.mobile.ecotienda.data.database.UserDAO
import cl.uchile.dcc.mobile.ecotienda.data.network.ApiRepository
import cl.uchile.dcc.mobile.ecotienda.data.network.AuthApiService
import cl.uchile.dcc.mobile.ecotienda.data.network.dto.LoginDto
import android.util.Log
import kotlin.coroutines.cancellation.CancellationException

data class LoginResults(
    val user: User,
    val accessToken: String,
    val customerId: Long?,
    val role: String?,
)

class UserRepository(
    private val userDao: UserDAO,
    private val authApi: AuthApiService = ApiRepository.authApiService
) {
    suspend fun registerUser(user: User): Boolean {
        if (userDao.emailExists(user.email)) return false
        return userDao.addUser(user) != -1L
    }

    suspend fun loginUser(email: String, pass: String): LoginResults? {

        return try {
            val response = authApi.login(
                LoginDto(
                    email = email.trim(),
                    password = pass
                )
            )
            val account = response.user
            LoginResults(
                user = User(
                    id = account.customerId ?: account.id,
                    email = account.email,
                    password = "",
                    name = listOfNotNull(account.firstName, account.lastName)
                        .filter { it.isNotBlank() }
                        .joinToString(" ")
                ),
                accessToken = response.accessToken,
                customerId = account.customerId ?: account.id, // <-- Fallback clave para que no sea null
                role = account.role,
            )
        } catch (error: Exception) {
            if (error is CancellationException) throw error
            Log.e("EcoTiendaLogin", "Fallo el login", error)
            null
        }
    }
}
