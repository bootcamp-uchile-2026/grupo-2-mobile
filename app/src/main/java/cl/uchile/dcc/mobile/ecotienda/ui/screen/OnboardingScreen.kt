package cl.uchile.dcc.mobile.ecotienda.ui.screen

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EnergySavingsLeaf
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.uchile.dcc.mobile.ecotienda.R
import cl.uchile.dcc.mobile.ecotienda.ui.theme.RecoletaFontFamily
import cl.uchile.dcc.mobile.ecotienda.ui.theme.forest500
import cl.uchile.dcc.mobile.ecotienda.ui.theme.honey50
import cl.uchile.dcc.mobile.ecotienda.ui.theme.neutral600
import cl.uchile.dcc.mobile.ecotienda.ui.theme.sage100
import cl.uchile.dcc.mobile.ecotienda.ui.theme.sage600
import cl.uchile.dcc.mobile.ecotienda.ui.theme.terracotta500
import cl.uchile.dcc.mobile.ecotienda.ui.theme.terracotta700
import kotlinx.coroutines.launch

private data class OnboardingBullet(
    val icon: ImageVector,
    val label: String,
)

private data class OnboardingStep(
    val illustration: Int,
    val background: Color,
    val eyebrow: String,
    val title: String,
    val body: String? = null,
    val bullets: List<OnboardingBullet>? = null,
)

private val onboardingSteps = listOf(
    OnboardingStep(
        illustration = R.drawable.ilustracion_paso1,
        background = forest500,
        eyebrow = "TE DAMOS LA BIENVENIDA",
        title = "Consumo consciente,\nseguro y local",
        body = "Descubre productos de emprendimientos locales y elige con información clara.",
    ),
    OnboardingStep(
        illustration = R.drawable.ilustracion_paso2,
        background = Color(0xFF987334),
        eyebrow = "COMERCIO LOCAL",
        title = "Ocho emprendimientos,\nuna sola tienda",
        body = "Apoya el comercio local y conoce a quienes elaboran cada producto y su proceso.",
    ),
    OnboardingStep(
        illustration = R.drawable.ilustracion_paso3,
        background = sage600,
        eyebrow = "HUELLA VERDE",
        title = "Cada compra deja\nuna Huella Verde",
        body = "Elige productos más conscientes, reduce tu huella de carbono y mira el impacto positivo de tus compras.",
    ),
    OnboardingStep(
        illustration = R.drawable.ilustracion_paso4,
        background = terracotta700,
        eyebrow = "PUNTOS VERDES",
        title = "Suma puntos con cada\ncompra",
        bullets = listOf(
            OnboardingBullet(Icons.Outlined.EnergySavingsLeaf, "Puntos Verdes en cada compra"),
            OnboardingBullet(Icons.Outlined.ShoppingBag, "Canjeables en futuras compras"),
            OnboardingBullet(Icons.Outlined.Groups, "Comunidad de consumo consciente"),
        ),
    ),
)

@Composable
fun OnboardingScreen(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val pagerState = rememberPagerState(pageCount = { onboardingSteps.size })
    val scope = rememberCoroutineScope()
    val step = onboardingSteps[pagerState.currentPage]

    BackHandler(enabled = pagerState.currentPage > 0) {
        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(step.background),
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
        ) { index ->
            OnboardingPage(
                step = onboardingSteps[index],
                onNext = {
                    if (index == onboardingSteps.lastIndex) {
                        onFinished()
                    } else {
                        scope.launch { pagerState.animateScrollToPage(index + 1) }
                    }
                },
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(R.drawable.logo_solo),
                    contentDescription = "Buen Origen",
                    modifier = Modifier.size(28.dp),
                )
                Text(
                    text = "Buen Origen",
                    modifier = Modifier.padding(start = 8.dp),
                    color = Color.White,
                    fontFamily = RecoletaFontFamily,
                    fontSize = 18.sp,
                )
            }
            TextButton(
                onClick = onFinished,
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.textButtonColors(
                    containerColor = Color.White,
                    contentColor = forest500,
                ),
            ) {
                Text(
                    text = "Saltar",
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                )
            }
        }
    }
}

@Composable
private fun OnboardingPage(
    step: OnboardingStep,
    onNext: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(step.background),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(step.illustration),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit,
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    honey50,
                    RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp),
                )
                .navigationBarsPadding()
                .padding(horizontal = 28.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = step.eyebrow,
                color = terracotta700,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.1.sp,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = step.title,
                color = forest500,
                fontFamily = RecoletaFontFamily,
                fontSize = 28.sp,
                lineHeight = 34.sp,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(12.dp))
            if (step.body != null) {
                Text(
                    text = step.body,
                    color = neutral600,
                    fontSize = 15.sp,
                    lineHeight = 22.sp,
                    textAlign = TextAlign.Center,
                )
            }
            if (step.bullets != null) {
                OnboardingBulletCard(step.bullets)
            }
            Spacer(modifier = Modifier.height(22.dp))
            Button(
                onClick = onNext,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(26.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = terracotta500,
                    contentColor = Color.White,
                ),
            ) {
                Text(
                    text = "Siguiente",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                )
            }
        }
    }
}

@Composable
private fun OnboardingBulletCard(bullets: List<OnboardingBullet>) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            bullets.forEach { bullet ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(sage100, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = bullet.icon,
                            contentDescription = null,
                            tint = forest500,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Text(
                        text = bullet.label,
                        modifier = Modifier.padding(start = 12.dp),
                        color = forest500,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }
        }
    }
}
