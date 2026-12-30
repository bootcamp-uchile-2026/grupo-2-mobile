package cl.uchile.dcc.mobile.ecotienda.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

enum class CartFeedbackType {
    SUCCESS,
    ERROR,
}

@Composable
fun CartFeedbackNotification(
    type: CartFeedbackType,
    modifier: Modifier = Modifier,
) {
    val borderColor = when (type) {
        CartFeedbackType.SUCCESS -> Color(0xFF5BA875)
        CartFeedbackType.ERROR -> Color(0xFFE1524A)
    }
    val backgroundColor = when (type) {
        CartFeedbackType.SUCCESS -> Color(0xFFF0F7F2)
        CartFeedbackType.ERROR -> Color(0xFFFFEEEE)
    }
    val textColor = when (type) {
        CartFeedbackType.SUCCESS -> Color(0xFF31965A)
        CartFeedbackType.ERROR -> Color(0xFFD63830)
    }
    val message = when (type) {
        CartFeedbackType.SUCCESS -> "¡Añadido a tu carrito!"
        CartFeedbackType.ERROR -> "Error al añadir a tu carrito"
    }
    val shape = RoundedCornerShape(18.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(borderColor),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp)
                .clip(shape)
                .background(backgroundColor)
                .border(1.dp, borderColor, shape)
                .padding(horizontal = 16.dp, vertical = 18.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = message,
                color = textColor,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}
