package cl.uchile.dcc.mobile.ecotienda.ui.component

import androidx.compose.ui.graphics.Color
import cl.uchile.dcc.mobile.ecotienda.ui.theme.forest200
import cl.uchile.dcc.mobile.ecotienda.ui.theme.forest500
import cl.uchile.dcc.mobile.ecotienda.ui.theme.honey50
import cl.uchile.dcc.mobile.ecotienda.ui.theme.neutral400

data class SustainabilityTagColors(
    val background: Color,
    val content: Color,
    val border: Color,
)

fun sustainabilityTagColors(label: String): SustainabilityTagColors {
    val normalizedLabel = label.trim()
    val isFilledTag = normalizedLabel.contains("natural", ignoreCase = true) ||
        normalizedLabel.contains("envase", ignoreCase = true)

    return if (isFilledTag) {
        SustainabilityTagColors(
            background = forest200,
            content = forest500,
            border = neutral400,
        )
    } else {
        SustainabilityTagColors(
            background = honey50,
            content = forest500,
            border = neutral400,
        )
    }
}
