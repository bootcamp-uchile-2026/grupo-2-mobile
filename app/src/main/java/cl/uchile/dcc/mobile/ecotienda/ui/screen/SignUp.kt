package cl.uchile.dcc.mobile.ecotienda.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.uchile.dcc.mobile.ecotienda.ui.theme.CustomBrandTitleStyle
import cl.uchile.dcc.mobile.ecotienda.ui.theme.forest500
import cl.uchile.dcc.mobile.ecotienda.ui.theme.neutral400
import cl.uchile.dcc.mobile.ecotienda.ui.theme.neutral600
import cl.uchile.dcc.mobile.ecotienda.ui.theme.success500
import cl.uchile.dcc.mobile.ecotienda.ui.theme.terracotta700
import cl.uchile.dcc.mobile.ecotienda.ui.theme.terracotta500
import cl.uchile.dcc.mobile.ecotienda.viewmodel.AuthViewModel
import kotlinx.coroutines.delay

internal const val MockVerificationCode = "12345"

private enum class SignupStep {
    PersonalDetails,
    VerifyEmail,
    CreatePassword,
    Success,
}

@Composable
fun Signup(
    authViewModel: AuthViewModel,
    onBack: () -> Unit,
    onSuccess: () -> Unit
) {
    var step by remember { mutableStateOf(SignupStep.PersonalDetails) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    var resendSeconds by remember { mutableIntStateOf(55) }

    LaunchedEffect(step, resendSeconds) {
        if (step == SignupStep.VerifyEmail && resendSeconds > 0) {
            delay(1_000)
            resendSeconds--
        }
    }

    val hasMinLength = password.length >= 8
    val hasUppercase = password.any(Char::isUpperCase)
    val hasSpecialCharacter = password.any { it in "!$@.-/" }
    val passwordIsValid = hasMinLength && hasUppercase && hasSpecialCharacter

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
            .padding(horizontal = 24.dp)
            .padding(top = 24.dp, bottom = 16.dp),
    ) {
        if (step == SignupStep.Success) {
            SignupSuccessContent(onSuccess = onSuccess)
            return@Column
        }

        IconButton(
            onClick = {
                error = null
                when (step) {
                    SignupStep.PersonalDetails -> onBack()
                    SignupStep.VerifyEmail -> step = SignupStep.PersonalDetails
                    SignupStep.CreatePassword -> step = SignupStep.VerifyEmail
                    SignupStep.Success -> Unit
                }
            },
            modifier = Modifier.size(40.dp),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Volver",
                tint = forest500,
            )
        }

        Spacer(modifier = Modifier.height(28.dp))
        SignupProgress(currentStep = when (step) {
            SignupStep.PersonalDetails -> 0
            SignupStep.VerifyEmail -> 1
            SignupStep.CreatePassword -> 2
            SignupStep.Success -> 3
        })
        Spacer(modifier = Modifier.height(24.dp))

        when (step) {
            SignupStep.PersonalDetails -> {
                Text(
                    text = "¡Sé parte del cambio!",
                    style = CustomBrandTitleStyle.copy(fontSize = 32.sp),
                    color = forest500,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Crea tu cuenta aquí. Toma solo un minuto.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = forest500,
                )
                Spacer(modifier = Modifier.height(32.dp))

                SignupField(
                    label = "Nombre",
                    value = name,
                    onValueChange = { name = it },
                    placeholder = "Ingresa tu nombre",
                    keyboardType = KeyboardType.Text,
                )
                Spacer(modifier = Modifier.height(18.dp))
                SignupField(
                    label = "Email",
                    value = email,
                    onValueChange = { email = it },
                    placeholder = "Ingresa tu email",
                    keyboardType = KeyboardType.Email,
                )

                error?.let { SignupError(it) }
                Spacer(modifier = Modifier.height(28.dp))
                SignupButton(
                    text = "Continuar",
                    enabled = !loading,
                    loading = loading,
                    onClick = {
                        val cleanName = name.trim()
                        val cleanEmail = email.trim()
                        error = when {
                            cleanName.isBlank() -> "Ingresa tu nombre"
                            !EMAIL_PATTERN.matches(cleanEmail) -> "Ingresa un email válido"
                            else -> null
                        }
                        if (error == null) {
                            name = cleanName
                            email = cleanEmail
                            code = ""
                            resendSeconds = 55
                            step = SignupStep.VerifyEmail
                        }
                    },
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Al continuar, aceptas nuestros Términos de Uso y Políticas de Privacidad.",
                    style = MaterialTheme.typography.bodySmall,
                    color = forest500,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(modifier = Modifier.weight(1f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("¿Ya eres parte? ", style = MaterialTheme.typography.bodyMedium, color = forest500)
                    Text(
                        text = "Ingresa",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = terracotta700,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        modifier = Modifier.clickable(onClick = onBack),
                    )
                }
            }

            SignupStep.VerifyEmail -> {
                Text(
                    text = "Confirma tu email",
                    style = CustomBrandTitleStyle.copy(fontSize = 32.sp),
                    color = forest500,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Te enviamos un código de 5 dígitos a $email. Ingrésalo aquí.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = forest500,
                )
                Spacer(modifier = Modifier.height(28.dp))

                SignupCodeInput(
                    code = code,
                    onCodeChange = { code = it },
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Código de prueba local: $MockVerificationCode",
                    style = MaterialTheme.typography.bodySmall,
                    color = neutral600,
                )

                error?.let { SignupError(it) }
                Spacer(modifier = Modifier.height(24.dp))
                SignupButton(
                    text = "Verificar",
                    enabled = code.length == 5 && !loading,
                    loading = loading,
                    onClick = {
                        if (code == MockVerificationCode) {
                            error = null
                            step = SignupStep.CreatePassword
                        } else {
                            error = "El código ingresado no es válido"
                        }
                    },
                )
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = if (resendSeconds > 0) {
                        "Espera $resendSeconds segundos..."
                    } else {
                        "¿No te llegó? Reenviar código"
                    },
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .then(
                            if (resendSeconds == 0) {
                                Modifier.clickable {
                                    code = ""
                                    error = null
                                    resendSeconds = 55
                                }
                            } else {
                                Modifier
                            }
                        ),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (resendSeconds == 0) terracotta700 else neutral600,
                    textAlign = TextAlign.Center,
                )
            }

            SignupStep.CreatePassword -> {
                Text(
                    text = "Crea tu contraseña",
                    style = CustomBrandTitleStyle.copy(fontSize = 32.sp),
                    color = forest500,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "¡Ya casi! Esta será tu llave para ingresar a tu cuenta.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = forest500,
                )
                Spacer(modifier = Modifier.height(32.dp))
                Text(
                    text = "Contraseña",
                    modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = forest500,
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        error = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Crea una contraseña") },
                    singleLine = true,
                    visualTransformation = if (passwordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) {
                                    Icons.Filled.Visibility
                                } else {
                                    Icons.Filled.VisibilityOff
                                },
                                contentDescription = if (passwordVisible) {
                                    "Ocultar contraseña"
                                } else {
                                    "Mostrar contraseña"
                                },
                            )
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = signupFieldColors(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                )
                Spacer(modifier = Modifier.height(12.dp))
                PasswordRequirement("Mínimo 8 caracteres", hasMinLength)
                PasswordRequirement("Al menos 1 mayúscula", hasUppercase)
                PasswordRequirement("Al menos 1 carácter especial (!\$@.-/)", hasSpecialCharacter)
                error?.let { SignupError(it) }

                Spacer(modifier = Modifier.height(28.dp))
                SignupButton(
                    text = "Crear cuenta",
                    enabled = passwordIsValid && !loading,
                    loading = loading,
                    onClick = {
                        loading = true
                        error = null
                        authViewModel.signUp(name, email, password) { result ->
                            loading = false
                            if (result == null) {
                                step = SignupStep.Success
                            } else {
                                error = result
                            }
                        }
                    },
                )
            }

            SignupStep.Success -> Unit
        }
    }
}

internal val EMAIL_PATTERN = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

@Composable
private fun SignupProgress(currentStep: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        repeat(3) { index ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(
                        if (index <= currentStep) forest500 else neutral400.copy(alpha = 0.5f),
                    ),
            )
        }
    }
}

@Composable
private fun SignupField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            modifier = Modifier.padding(bottom = 6.dp),
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = forest500,
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(placeholder) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = signupFieldColors(),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        )
    }
}

@Composable
private fun signupFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color.White,
    focusedBorderColor = terracotta500,
    unfocusedBorderColor = neutral400,
    focusedTextColor = forest500,
    unfocusedTextColor = forest500,
    cursorColor = terracotta500,
)

@Composable
internal fun SignupCodeInput(
    code: String,
    onCodeChange: (String) -> Unit,
) {
    val focusRequester = remember { FocusRequester() }
    BasicTextField(
        value = code,
        onValueChange = { value ->
            if (value.length <= 5 && value.all(Char::isDigit)) onCodeChange(value)
        },
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .focusRequester(focusRequester),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
        textStyle = TextStyle(color = Color.Transparent),
        cursorBrush = SolidColor(Color.Transparent),
        decorationBox = { innerTextField ->
            Box(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    repeat(5) { index ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.surface)
                                .border(
                                    width = if (index == code.length && code.length < 5) 2.dp else 1.dp,
                                    color = if (index == code.length && code.length < 5) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.outline
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (index < code.length) {
                                Text(
                                    text = code[index].toString(),
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable { focusRequester.requestFocus() },
                    contentAlignment = Alignment.Center,
                ) {
                    innerTextField()
                }
            }
        },
    )
}

@Composable
private fun PasswordRequirement(text: String, isMet: Boolean) {
    Row(
        modifier = Modifier.padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (isMet) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = null,
                tint = success500,
                modifier = Modifier
                    .size(22.dp)
                    .background(success500.copy(alpha = 0.12f), CircleShape)
                    .padding(3.dp),
            )
        } else {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .border(1.dp, neutral400, CircleShape),
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = if (isMet) success500 else neutral600,
        )
    }
}

@Composable
private fun SignupError(message: String) {
    Text(
        text = message,
        modifier = Modifier.padding(top = 8.dp),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.error,
    )
}

@Composable
private fun SignupButton(
    text: String,
    enabled: Boolean,
    loading: Boolean,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().height(56.dp),
        shape = RoundedCornerShape(28.dp),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 4.dp,
            pressedElevation = 2.dp,
        ),
        colors = ButtonDefaults.buttonColors(
            containerColor = terracotta500,
            contentColor = Color.White,
            disabledContainerColor = neutral400.copy(alpha = 0.35f),
            disabledContentColor = neutral600,
        ),
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                color = Color.White,
                strokeWidth = 2.dp,
            )
        } else {
            Text(text, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun SignupSuccessContent(onSuccess: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.weight(1f))
        Box(
            modifier = Modifier
                .size(144.dp)
                .background(forest500, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(82.dp),
            )
        }
        Spacer(modifier = Modifier.height(42.dp))
        Text(
            text = "¡Ya eres parte!",
            style = CustomBrandTitleStyle.copy(fontSize = 32.sp),
            color = forest500,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Gracias por sumarte. Ya puedes explorar distintos productos locales y sumar Puntos Verdes.",
            style = MaterialTheme.typography.bodyLarge,
            color = forest500,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.weight(1f))
        SignupButton(
            text = "Empezar a explorar",
            enabled = true,
            loading = false,
            onClick = onSuccess,
        )
    }
}
