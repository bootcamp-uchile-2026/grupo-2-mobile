package cl.uchile.dcc.mobile.ecotienda.data.repository

import android.util.Log
import cl.uchile.dcc.mobile.ecotienda.data.database.User
import cl.uchile.dcc.mobile.ecotienda.data.database.UserDAO
import cl.uchile.dcc.mobile.ecotienda.data.network.ApiRepository
import cl.uchile.dcc.mobile.ecotienda.data.network.AuthApiService
import cl.uchile.dcc.mobile.ecotienda.data.network.dto.LoginDto
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException
import retrofit2.HttpException

data class LoginResults(
    val user: User,
    val accessToken: String,
    val customerId: Long?,
    val role: String?,
)

sealed interface LoginOutcome {
    data class Success(val result: LoginResults) : LoginOutcome
    data object InvalidCredentials : LoginOutcome
    data object NetworkError : LoginOutcome
    data class UnexpectedError(val message: String) : LoginOutcome
}

class UserRepository(
    private val userDao: UserDAO,
    private val authApi: AuthApiService = ApiRepository.authApiService
) {
    suspend fun registerUser(user: User): Boolean {
        if (userDao.emailExists(user.email)) return false
        return userDao.addUser(user) != -1L
    }

    suspend fun loginUser(email: String, pass: String): LoginOutcome {
        return try {
            val response = authApi.login(
                LoginDto(
                    email = email.trim(),
                    password = pass
                )
            )
            val account = response.user
            LoginOutcome.Success(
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
            )
        } catch (error: CancellationException) {
            throw error
        } catch (error: HttpException) {
            Log.e("EcoTiendaLogin", "Error HTTP en login: ${error.code()}", error)
            when (error.code()) {
                400, 401, 403 -> LoginOutcome.InvalidCredentials
                else -> LoginOutcome.UnexpectedError("Error del servidor (${error.code()}). Intenta nuevamente.")
            }
        } catch (error: IOException) {
            Log.e("EcoTiendaLogin", "Error de red en login", error)
            LoginOutcome.NetworkError
        } catch (error: Exception) {
            Log.e("EcoTiendaLogin", "Fallo inesperado en login", error)
            LoginOutcome.UnexpectedError("No se pudo iniciar sesión. Intenta nuevamente.")
        }
    }
}
