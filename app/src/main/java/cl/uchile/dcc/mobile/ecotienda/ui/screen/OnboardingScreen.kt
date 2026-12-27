package cl.uchile.dcc.mobile.ecotienda.ui.screen

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.offset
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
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
import kotlin.math.atan2
import kotlin.math.sqrt
import kotlinx.coroutines.launch

private data class OnboardingBullet(
    val icon: ImageVector,
    val label: String,
)

private enum class OnboardingCurve(val depth: Dp) {
    Semicircle(36.dp),
    Wave(18.dp),
    SemicircleRight(60.dp),
}

private data class OnboardingStep(
    val illustration: Int,
    val background: Color,
    val curve: OnboardingCurve,
    val contentTopPadding: Dp,
    val artCenterY: Float,
    val eyebrow: String,
    val title: String,
    val body: String? = null,
    val bullets: List<OnboardingBullet>? = null,
)

private const val IllustrationViewportWidth = 360f
private const val IllustrationViewportHeight = 500f
private const val IllustrationAlignY = 230f

private val onboardingSteps = listOf(
    OnboardingStep(
        illustration = R.drawable.ilustracion_paso1,
        background = forest500,
        curve = OnboardingCurve.Semicircle,
        contentTopPadding = 72.dp,
        artCenterY = 250f,
        eyebrow = "TE DAMOS LA BIENVENIDA",
        title = "Consumo consciente,\nseguro y local",
        body = "Descubre productos de emprendimientos locales y elige con información clara.",
    ),
    OnboardingStep(
        illustration = R.drawable.ilustracion_paso2,
        background = Color(0xFF987334),
        curve = OnboardingCurve.Wave,
        contentTopPadding = 68.dp,
        artCenterY = 268f,
        eyebrow = "COMERCIO LOCAL",
        title = "Ocho emprendimientos,\nuna sola tienda",
        body = "Apoya el comercio local y conoce a quienes elaboran cada producto y su proceso.",
    ),
    OnboardingStep(
        illustration = R.drawable.ilustracion_paso3,
        background = sage600,
        curve = OnboardingCurve.SemicircleRight,
        contentTopPadding = 82.dp,
        artCenterY = 280f,
        eyebrow = "HUELLA VERDE",
        title = "Cada compra deja\nuna Huella Verde",
        body = "Elige productos más conscientes, reduce tu huella de carbono y mira el impacto positivo de tus compras.",
    ),
    OnboardingStep(
        illustration = R.drawable.ilustracion_paso4,
        background = terracotta700,
        curve = OnboardingCurve.Semicircle,
        contentTopPadding = 48.dp,
        artCenterY = 260f,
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
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 20.dp, vertical = 8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                repeat(onboardingSteps.size) { index ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(3.dp)
                            .background(
                                color = Color.White.copy(
                                    alpha = if (index <= pagerState.currentPage) 1f else 0.35f
                                ),
                                shape = CircleShape,
                            ),
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                if (pagerState.currentPage == 0) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(R.drawable.logo_blanco),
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
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }
                // Elevacion boton
                val pillShape = RoundedCornerShape(20.dp)

                TextButton(
                    onClick = onFinished,
                    modifier = Modifier
                        .height(32.dp)
                        .shadow(
                            elevation = 8.dp,
                            shape = pillShape,
                            clip = false,
                            ambientColor = Color.Black.copy(alpha = 0.45f),
                            spotColor = Color.Black.copy(alpha = 0.45f),
                        ),
                    shape = RoundedCornerShape(20.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                    colors = ButtonDefaults.textButtonColors(
                        containerColor = Color.White,
                        contentColor = forest500,
                    ),
                ) {
                    Text(
                        text = "Saltar",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                    )
                }
            }
        }
    }
}

@Composable
private fun OnboardingPage(
    step: OnboardingStep,
    onNext: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(step.background),
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val illustrationOffset = maxWidth *
                ((IllustrationAlignY - step.artCenterY) / IllustrationViewportWidth)
            Image(
                painter = painterResource(step.illustration),
                contentDescription = null,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .aspectRatio(IllustrationViewportWidth / IllustrationViewportHeight)
                    .offset(y = illustrationOffset),
                contentScale = ContentScale.FillWidth,
            )
        }
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(honey50, OnboardingSheetShape(step.curve))
                .navigationBarsPadding()
                .padding(top = step.contentTopPadding)
                .padding(start = 16.dp, end = 16.dp, bottom = 120.dp),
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
            Spacer(modifier = Modifier.height(30.dp))
            Button(
                onClick = onNext,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 4.dp,
                    pressedElevation = 2.dp,
                ),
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

private class OnboardingSheetShape(
    private val curve: OnboardingCurve,
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val width = size.width
        val height = size.height
        val depth = with(density) { curve.depth.toPx() }.coerceIn(1f, height)
        val path = Path().apply {
            when (curve) {
                OnboardingCurve.Semicircle -> addCircularCrest(width, depth, width / 2f)
                OnboardingCurve.SemicircleRight -> addCircularCrest(width, depth, width * 0.72f)
                OnboardingCurve.Wave -> addWave(width, depth)
            }
            lineTo(width, height)
            lineTo(0f, height)
            close()
        }
        return Outline.Generic(path)
    }
}

private fun Path.addCircularCrest(width: Float, depth: Float, peakX: Float) {
    val radius = (peakX * peakX + depth * depth) / (2f * depth)
    val centerY = radius
    moveTo(0f, depth)
    val start = crestAngle(peakX, centerY, 0f, depth)
    val endY = crestY(peakX, centerY, radius, width)
    val end = crestAngle(peakX, centerY, width, endY)
    var sweep = end - start
    if (sweep <= 0f) sweep += 360f
    arcTo(
        rect = Rect(
            left = peakX - radius,
            top = centerY - radius,
            right = peakX + radius,
            bottom = centerY + radius,
        ),
        startAngleDegrees = start,
        sweepAngleDegrees = sweep,
        forceMoveTo = false,
    )
}

private fun crestY(centerX: Float, centerY: Float, radius: Float, x: Float): Float {
    val dx = x - centerX
    val inside = radius * radius - dx * dx
    if (inside <= 0f) return 0f
    return centerY - sqrt(inside)
}

private fun crestAngle(centerX: Float, centerY: Float, x: Float, y: Float): Float {
    val degrees = Math.toDegrees(atan2((y - centerY).toDouble(), (x - centerX).toDouble())).toFloat()
    return if (degrees < 0f) degrees + 360f else degrees
}

private fun Path.addWave(width: Float, depth: Float) {
    moveTo(0f, depth * 0.18f)
    cubicTo(
        width * 0.14f,
        depth * 0.18f,
        width * 0.22f,
        depth,
        width * 0.38f,
        depth,
    )
    cubicTo(
        width * 0.54f,
        depth,
        width * 0.56f,
        0f,
        width * 0.72f,
        0f,
    )
    cubicTo(
        width * 0.86f,
        0f,
        width * 0.92f,
        depth * 0.34f,
        width,
        depth * 0.28f,
    )
}

@Composable
private fun OnboardingBulletCard(bullets: List<OnboardingBullet>) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            bullets.forEach { bullet ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .background(sage100, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = bullet.icon,
                            contentDescription = null,
                            tint = forest500,
                            modifier = Modifier.size(16.dp),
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
