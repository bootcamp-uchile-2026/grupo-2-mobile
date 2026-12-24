package cl.uchile.dcc.mobile.ecotienda.ui.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SheetState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.uchile.dcc.mobile.ecotienda.R
import cl.uchile.dcc.mobile.ecotienda.utils.formatAsCurrency
import java.text.NumberFormat
import java.util.Locale

private val SheetSageContainer = Color(0xFFDDE3D5)
private val SheetGreenText = Color(0xFF1C3A24)
private val SheetOliveButton = Color(0xFFDCE0D0)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GreenPointsBottomSheet(
    sheetState: SheetState,
    availablePoints: Int,
    maxRedeemablePoints: Int,
    currentAppliedPoints: Int,
    orderTotalBeforePoints: Int,
    onDismiss: () -> Unit,
    onApplyPoints: (Int) -> Unit,
    onOpenPolicy: () -> Unit,
) {
    val safeMax = maxRedeemablePoints.coerceAtLeast(0)
    val initialPoints = if (currentAppliedPoints > 0) {
        currentAppliedPoints.coerceAtMost(safeMax)
    } else {
        safeMax
    }
    var rawInput by remember(initialPoints) {
        mutableStateOf(if (initialPoints > 0) formatGreenPoints(initialPoints) else "")
    }

    val numericValue = rawInput.filter { it.isDigit() }.toIntOrNull() ?: 0
    val effectivePoints = numericValue.coerceIn(0, safeMax)
    val newTotal = (orderTotalBeforePoints - effectivePoints).coerceAtLeast(0)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp),
        ) {
            // Encabezado
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Image(
                    painter = painterResource(id = R.drawable.logo_solo),
                    contentDescription = "Puntos Verdes",
                    modifier = Modifier.size(40.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Canjea tus puntos Verdes",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 20.sp,
                    color = SheetGreenText,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Cerrar",
                        tint = SheetGreenText,
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Tarjeta de saldo disponible
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = SheetSageContainer,
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = "Tu saldo disponible",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = SheetGreenText,
                    )
                    Text(
                        text = "${formatGreenPoints(availablePoints)} puntos",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = SheetGreenText,
                    )
                    Text(
                        text = "Equivalentes a ${availablePoints.formatAsCurrency()}",
                        fontSize = 14.sp,
                        color = SheetGreenText,
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "¿Cuántos puntos quieres utilizar?",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = rawInput,
                    onValueChange = { text ->
                        val digits = text.filter { it.isDigit() }
                        val parsed = digits.toIntOrNull()
                        rawInput = when {
                            digits.isEmpty() -> ""
                            parsed == null -> rawInput
                            parsed > safeMax -> formatGreenPoints(safeMax)
                            else -> formatGreenPoints(parsed)
                        }
                    },
                    placeholder = { Text("0") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SheetGreenText,
                        unfocusedBorderColor = Color(0xFF2C3229),
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedTextColor = SheetGreenText,
                        unfocusedTextColor = SheetGreenText,
                        cursorColor = SheetGreenText,
                    ),
                    modifier = Modifier.weight(1f),
                )

                Surface(
                    onClick = {
                        rawInput = if (safeMax > 0) formatGreenPoints(safeMax) else "0"
                    },
                    shape = RoundedCornerShape(28.dp),
                    color = SheetOliveButton,
                    border = BorderStroke(1.dp, Color(0xFF3E4A36)),
                    modifier = Modifier
                        .height(54.dp)
                        .dropShadow(
                            shape = RoundedCornerShape(28.dp),
                            shadow = Shadow(
                                radius = 6.dp,
                                spread = 0.dp,
                                color = Color.Black.copy(alpha = 0.12f),
                                offset = DpOffset(x = 0.dp, y = 2.dp),
                            ),
                        ),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = "Usar máximo",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = SheetGreenText,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Máximo permitido en esta compra: ${formatGreenPoints(safeMax)} puntos",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = SheetGreenText,
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Resumen de descuento y nuevo total
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .dropShadow(
                        shape = RoundedCornerShape(16.dp),
                        shadow = Shadow(
                            radius = 8.dp,
                            spread = 0.dp,
                            color = Color.Black.copy(alpha = 0.06f),
                            offset = DpOffset(x = 0.dp, y = 2.dp),
                        ),
                    ),
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                border = BorderStroke(1.dp, Color(0xFFBBB8AE)),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Obtendrás de descuento",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = SheetGreenText,
                        )
                        Text(
                            text = if (effectivePoints > 0) {
                                "-${effectivePoints.formatAsCurrency()}"
                            } else {
                                "$0"
                            },
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = SheetGreenText,
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Nuevo Total",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF1C2818),
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (effectivePoints > 0) {
                                Text(
                                    text = orderTotalBeforePoints.formatAsCurrency(),
                                    fontSize = 13.sp,
                                    color = Color(0xFF7C776A),
                                    textDecoration = TextDecoration.LineThrough,
                                )
                            }
                            Text(
                                text = newTotal.formatAsCurrency(),
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1C2818),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Button(
                onClick = { onApplyPoints(effectivePoints) },
                enabled = effectivePoints in 1..safeMax,
                shape = RoundedCornerShape(30.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFB35733),
                    contentColor = Color.White,
                    disabledContainerColor = Color(0xFFB35733).copy(alpha = 0.45f),
                    disabledContentColor = Color.White.copy(alpha = 0.8f),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .dropShadow(
                        shape = RoundedCornerShape(30.dp),
                        shadow = Shadow(
                            radius = 8.dp,
                            spread = 0.dp,
                            color = Color.Black.copy(alpha = 0.14f),
                            offset = DpOffset(x = 0.dp, y = 3.dp),
                        ),
                    ),
            ) {
                Text(
                    text = "Canjear puntos",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .clickable(onClick = onOpenPolicy)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = null,
                    tint = SheetGreenText,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = "Conoce nuestra política de puntos verdes",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = SheetGreenText,
                )
            }
        }
    }
}

fun formatGreenPoints(value: Int): String {
    return NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CL")).format(value)
}
