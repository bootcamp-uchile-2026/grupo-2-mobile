package cl.uchile.dcc.mobile.ecotienda.ui.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.uchile.dcc.mobile.ecotienda.R
import cl.uchile.dcc.mobile.ecotienda.data.database.Producer
import cl.uchile.dcc.mobile.ecotienda.data.database.Product
import cl.uchile.dcc.mobile.ecotienda.ui.theme.forest500
import cl.uchile.dcc.mobile.ecotienda.ui.theme.sage100
import cl.uchile.dcc.mobile.ecotienda.ui.theme.sage600
import cl.uchile.dcc.mobile.ecotienda.ui.theme.sage800
import compose.icons.FeatherIcons
import compose.icons.feathericons.Map

data class ProducerCategoryMeta(
    val label: String,
    val badgeColor: Color,
    @DrawableRes val iconRes: Int,
)

val producerCategoryOptions: List<String> = listOf(
    "Todas",
    "Alimentos",
    "Cuidado Personal",
    "Huerto y Jardinería",
    "Limpieza del Hogar",
    "Aromas y Bienestar",
    "Ropas y Accesorios",
    "Mascotas",
    "Decoración y Artesanías",
)

fun producerCategoryMeta(
    producer: Producer,
    products: List<Product> = emptyList(),
): ProducerCategoryMeta {
    val productCategory = products
        .firstOrNull { it.producerID == producer.id && it.category.isNotBlank() }
        ?.category
        ?.lowercase()
        .orEmpty()
    val text = "$productCategory ${producer.name} ${producer.description}".lowercase()

    return when {
        text.contains("alimento") || text.contains("sabores") -> ProducerCategoryMeta(
            label = "Alimentos",
            badgeColor = Color(0xFFBE9041),
            iconRes = R.drawable.carrot_cat_alimentos,
        )
        text.contains("cuidado personal") || text.contains("naturaleza viva") -> ProducerCategoryMeta(
            label = "Cuidado Personal",
            badgeColor = Color(0xFF7A8054),
            iconRes = R.drawable.liquid_bottle_cat_cuidadopersonal,
        )
        text.contains("huerto") || text.contains("jardin") -> ProducerCategoryMeta(
            label = "Huerto y Jardinería",
            badgeColor = Color(0xFF8C4727),
            iconRes = R.drawable.plant_cat_huertoyjardin,
        )
        text.contains("limpieza") || text.contains("verde hogar") -> ProducerCategoryMeta(
            label = "Limpieza del Hogar",
            badgeColor = Color(0xFF23412F),
            iconRes = R.drawable.bottle_wine_cat_limpiezadelhogar,
        )
        text.contains("aroma") || text.contains("bienestar") -> ProducerCategoryMeta(
            label = "Aromas y Bienestar",
            badgeColor = Color(0xFFBE9041),
            iconRes = R.drawable.candle_aromasybienestar,
        )
        text.contains("ropa") || text.contains("textil") || text.contains("moda") -> ProducerCategoryMeta(
            label = "Ropas y Accesorios",
            badgeColor = Color(0xFF7A8054),
            iconRes = R.drawable.cloth_cat_ropayaccesorios,
        )
        text.contains("mascota") || text.contains("patitas") -> ProducerCategoryMeta(
            label = "Mascotas",
            badgeColor = Color(0xFF8C4727),
            iconRes = R.drawable.dog_cat_mascotas,
        )
        text.contains("decora") || text.contains("artesan") || text.contains("circular") || text.contains("manos de tierra") -> ProducerCategoryMeta(
            label = "Decoración y Artesanías",
            badgeColor = Color(0xFF23412F),
            iconRes = R.drawable.ear_ring_cat_decoracionyartesanias,
        )
        else -> ProducerCategoryMeta(
            label = producer.location.ifBlank { "Emprendimiento local" },
            badgeColor = Color(0xFF7A8054),
            iconRes = R.drawable.plant_cat_huertoyjardin,
        )
    }
}

@Composable
fun ProducerTopBar(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Image(
                painter = painterResource(id = R.drawable.logo_solo),
                contentDescription = "Logo Buen Origen",
                modifier = Modifier.size(34.dp),
            )
            Text(
                text = "Buen Origen",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                ),
                color = forest500,
            )
        }
        Surface(
            onClick = onBack,
            shape = CircleShape,
            color = sage100,
            border = BorderStroke(1.dp, sage800.copy(alpha = 0.7f)),
            modifier = Modifier
                .size(44.dp)
                .shadow(
                    elevation = 4.dp,
                    shape = CircleShape,
                    clip = false,
                    ambientColor = Color.Black.copy(alpha = 0.25f),
                    spotColor = Color.Black.copy(alpha = 0.25f),
                ),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(id = R.drawable.caret_left),
                    contentDescription = "Volver",
                    tint = sage800,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

@Composable
fun ProducerBannerImage(
    imageUrl: String,
    contentDescription: String?,
    categoryMeta: ProducerCategoryMeta,
    modifier: Modifier = Modifier,
) {
    if (imageUrl.isNotBlank()) {
        RemoteImage(
            imageUrl = imageUrl,
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = ContentScale.Crop,
        )
    } else {
        Box(
            modifier = modifier.background(categoryMeta.badgeColor.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(id = categoryMeta.iconRes),
                contentDescription = contentDescription,
                tint = categoryMeta.badgeColor,
                modifier = Modifier.size(56.dp),
            )
        }
    }
}

@Composable
fun ProducerCard(
    modifier: Modifier = Modifier,
    producer: Producer,
    containerColor: Color = MaterialTheme.colorScheme.tertiaryContainer,
    textColor: Color = MaterialTheme.colorScheme.primary,
    onBack: () -> Unit
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(8.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 6.dp
        ),
        colors = CardDefaults.cardColors(
            containerColor = containerColor
        )
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            Icon(
                imageVector = FeatherIcons.Map,
                contentDescription = null,
                tint = textColor,
                modifier = Modifier.padding(16.dp),
            )
            Column {
                Text(
                    text = producer.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = textColor,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = producer.location,
                    style = MaterialTheme.typography.bodyMedium,
                    color = textColor.copy(alpha = 0.9f)
                )
                Text(
                    text = "Productos: 9",
                    style = MaterialTheme.typography.bodySmall,
                    color = textColor.copy(alpha = 0.9f)
                )
            }
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.CenterEnd
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 8.dp)
                        .size(36.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.ChevronRight,
                        contentDescription = "Ficha del Productor",
                        tint = textColor,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ProducerEmprendedorCard(
    producer: Producer,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    categoryMeta: ProducerCategoryMeta = producerCategoryMeta(producer),
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 3.dp,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            ProducerBannerImage(
                imageUrl = producer.imageUrl,
                contentDescription = producer.name,
                categoryMeta = categoryMeta,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp)
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(categoryMeta.badgeColor),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(id = categoryMeta.iconRes),
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = producer.name,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = forest500,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = categoryMeta.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = sage600,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = producer.description.ifBlank {
                                "Emprendimiento local comprometido con el consumo consciente."
                            },
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 12.sp,
                                lineHeight = 17.sp,
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    Button(
                        onClick = onClick,
                        shape = RoundedCornerShape(24.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                        modifier = Modifier.height(36.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                        elevation = ButtonDefaults.buttonElevation(
                            defaultElevation = 2.dp,
                            pressedElevation = 1.dp,
                        ),
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.user),
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Ver perfil",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                            ),
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProducerFilterBottomSheet(
    selectedCategory: String,
    categories: List<String> = producerCategoryOptions,
    onSelectCategory: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp, bottom = 6.dp)
                    .size(width = 48.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.outlineVariant),
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Filtro",
                    style = MaterialTheme.typography.headlineMedium,
                    color = forest500,
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Cerrar filtro",
                        tint = forest500,
                    )
                }
            }

            categories.forEach { category ->
                val isSelected = category == selectedCategory
                Surface(
                    onClick = {
                        onSelectCategory(category)
                        onDismiss()
                    },
                    shape = CircleShape,
                    color = Color.White,
                    border = if (isSelected) BorderStroke(1.dp, forest500) else null,
                    shadowElevation = if (isSelected) 2.dp else 0.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = null,
                                tint = forest500,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        Text(
                            text = category,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            ),
                            color = forest500,
                        )
                    }
                }
            }
        }
    }
}
