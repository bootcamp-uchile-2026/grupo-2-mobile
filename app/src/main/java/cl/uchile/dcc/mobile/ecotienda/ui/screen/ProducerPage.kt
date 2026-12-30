package cl.uchile.dcc.mobile.ecotienda.ui.screen

import android.content.Intent
import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.uchile.dcc.mobile.ecotienda.R
import cl.uchile.dcc.mobile.ecotienda.data.database.Producer
import cl.uchile.dcc.mobile.ecotienda.data.database.Product
import cl.uchile.dcc.mobile.ecotienda.ui.component.ProducerBannerImage
import cl.uchile.dcc.mobile.ecotienda.ui.component.ProducerTopBar
import cl.uchile.dcc.mobile.ecotienda.ui.component.producerCategoryMeta
import cl.uchile.dcc.mobile.ecotienda.ui.theme.forest500
import cl.uchile.dcc.mobile.ecotienda.ui.theme.sage100
import cl.uchile.dcc.mobile.ecotienda.ui.theme.sage600
import cl.uchile.dcc.mobile.ecotienda.ui.theme.sage800

@Composable
fun ProducerPage(
    producer: Producer,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    products: List<Product> = emptyList(),
    onProductClick: (Product) -> Unit = {},
    onAddToCart: (Product) -> Unit = {},
    onSeeCatalog: () -> Unit = {},
    cartProductIds: Set<String> = emptySet(),
    favoriteIds: Set<String> = emptySet(),
    onToggleFavorite: (Product) -> Unit = {},
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val categoryMeta = remember(producer, products) { producerCategoryMeta(producer, products) }
    val producerProducts = remember(producer.id, products) {
        products.filter { it.producerID == producer.id }
    }
    val storyText = producer.history.ifBlank {
        producer.description.ifBlank {
            "${producer.name} es un emprendimiento local comprometido con prácticas responsables y productos sustentables."
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        ProducerTopBar(onBack = onBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = producer.name,
                style = MaterialTheme.typography.headlineLarge,
                color = forest500,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = categoryMeta.label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                ),
                color = sage600,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(16.dp))

            ProducerBannerImage(
                imageUrl = producer.imageUrl,
                contentDescription = producer.name,
                categoryMeta = categoryMeta,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(230.dp)
                    .clip(RoundedCornerShape(16.dp)),
            )

            if (producer.location.isNotBlank()) {
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = producer.location,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = forest500,
                    textAlign = TextAlign.Center,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = storyText,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                ),
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(22.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Top,
            ) {
                ProducerValueItem(
                    iconRes = R.drawable.leaf_filled,
                    label = "Producción\nsustentable",
                    modifier = Modifier.weight(1f),
                )
                ProducerValueItem(
                    iconRes = R.drawable.plant_cat_huertoyjardin,
                    label = "Cuidado del\nmedioambiente",
                    modifier = Modifier.weight(1f),
                )
                ProducerValueItem(
                    iconRes = R.drawable.heart_filled,
                    label = "Producción\nResponsable",
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(modifier = Modifier.height(26.dp))

            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Productos destacados",
                        style = MaterialTheme.typography.titleLarge,
                        color = forest500,
                    )
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onSeeCatalog)
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.MenuBook,
                            contentDescription = null,
                            tint = forest500,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "Ver catálogo",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = forest500,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (producerProducts.isEmpty()) {
                Text(
                    text = "Pronto agregaremos productos destacados de este productor.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                )
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    producerProducts.take(4).chunked(2).forEach { rowProducts ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Max),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            rowProducts.forEach { product ->
                                ProductCompactCard(
                                    product = product,
                                    onProductClick = { onProductClick(product) },
                                    onAgregarClick = { onAddToCart(product) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                    inCart = cartProductIds.contains(product.id),
                                    isFavorite = favoriteIds.contains(product.id),
                                    onFavoriteClick = { onToggleFavorite(product) },
                                )
                            }
                            if (rowProducts.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "Conoce más sobre este productor",
                style = MaterialTheme.typography.headlineMedium,
                color = forest500,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(14.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(185.dp)
                    .clip(RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center,
            ) {
                ProducerBannerImage(
                    imageUrl = producer.imageUrl,
                    contentDescription = "Video de ${producer.name}",
                    categoryMeta = categoryMeta,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.22f)),
                )
                Surface(
                    onClick = { },
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    shadowElevation = 4.dp,
                    modifier = Modifier.size(52.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = "Reproducir video",
                            tint = Color.White,
                            modifier = Modifier.size(30.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "“En este video les cuento cómo llevo a cabo mi producción en ${producer.name}, compartiendo parte de mi proceso de trabajo y cómo busco desarrollar una producción responsable y en armonía con la naturaleza.”",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                ),
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(22.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Redes Sociales",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = forest500,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ProducerSocialCircle(
                        onClick = {
                            val url = producer.location
                            if (url.startsWith("http")) {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                            }
                        },
                        content = {
                            Icon(
                                imageVector = Icons.Outlined.Language,
                                contentDescription = "Sitio web",
                                tint = sage800,
                                modifier = Modifier.size(20.dp),
                            )
                        },
                    )
                    ProducerSocialCircle(
                        onClick = {
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    "Conoce a ${producer.name} en Buen Origen: ${producer.description}",
                                )
                            }
                            context.startActivity(Intent.createChooser(sendIntent, producer.name))
                        },
                        content = {
                            Icon(
                                imageVector = Icons.Outlined.Share,
                                contentDescription = "Compartir productor",
                                tint = sage800,
                                modifier = Modifier.size(20.dp),
                            )
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun ProducerValueItem(
    @DrawableRes iconRes: Int,
    label: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = null,
            tint = forest500,
            modifier = Modifier.size(26.dp),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.sp,
                lineHeight = 14.sp,
                fontWeight = FontWeight.Medium,
            ),
            color = forest500,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun ProducerSocialCircle(
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = sage100,
        border = BorderStroke(1.dp, sage800.copy(alpha = 0.7f)),
        modifier = Modifier
            .size(42.dp)
            .shadow(
                elevation = 3.dp,
                shape = CircleShape,
                clip = false,
                ambientColor = Color.Black.copy(alpha = 0.2f),
                spotColor = Color.Black.copy(alpha = 0.2f),
            ),
    ) {
        Box(contentAlignment = Alignment.Center) {
            content()
        }
    }
}
