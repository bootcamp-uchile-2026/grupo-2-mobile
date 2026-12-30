package cl.uchile.dcc.mobile.ecotienda.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.uchile.dcc.mobile.ecotienda.R
import cl.uchile.dcc.mobile.ecotienda.ui.screen.ScreenRoutes

private data class BottomDestination(
    val label: String,
    val route: String,
    val icon: ImageVector? = null,
    val selectedIcon: ImageVector? = null,
    val iconRes: Int? = null,
    val selectedIconRes: Int? = null,
)

private val bottomDestinations = listOf(
    BottomDestination(
        "Home",
        ScreenRoutes.HOME.route,
        iconRes = R.drawable.home_3,
        selectedIconRes = R.drawable.home_3_filled,
    ),
    BottomDestination(
        "Puntos",
        ScreenRoutes.HUELLAVERDE.route,
        iconRes = R.drawable.leaf,
        selectedIconRes = R.drawable.leaf_filled,
    ),
    BottomDestination(
        "Carrito",
        ScreenRoutes.CART.route,
        iconRes = R.drawable.cart,
        selectedIconRes = R.drawable.cart_filled,
    ),
    BottomDestination(
        "Perfil",
        ScreenRoutes.ACCOUNT.route,
        iconRes = R.drawable.user,
        selectedIconRes = R.drawable.user_filled,
    ),
)
@Composable
fun BottomNavigationBar(
    currentRoute: String?,
    onNavigateTo: (String) -> Unit,
    cartCount: Int = 0,
    modifier: Modifier = Modifier,
) {
    val contentColor = MaterialTheme.colorScheme.onSurface
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 10.dp)
            .navigationBarsPadding(),
        shape = RoundedCornerShape(40.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
        shadowElevation = 1.dp,
        tonalElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            bottomDestinations.forEach { destination ->
                val selected = currentRoute == destination.route
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 2.dp, vertical = 3.dp)
                        .clip(RoundedCornerShape(30.dp))
                        .shadow(if (selected) 1.dp else 0.dp)
                        .background(
                            if (selected) {
                                MaterialTheme.colorScheme.surface
                            } else {
                                MaterialTheme.colorScheme.secondaryContainer
                            }
                        )
                        .clickable(role = Role.Tab) { onNavigateTo(destination.route) }
                        .semantics { this.selected = selected }
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,

                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        ) {
                        val iconRes = if (selected) destination.selectedIconRes else destination.iconRes
                        if (iconRes != null) {
                            Icon(
                                painter = painterResource(iconRes),
                                contentDescription = destination.label,
                                tint = contentColor,
                                modifier = Modifier.size(24.dp),
                            )
                        } else {
                            Icon(
                                imageVector = if (selected) {
                                    destination.selectedIcon!!
                                } else {
                                    destination.icon!!
                                },
                                contentDescription = destination.label,
                                tint = contentColor,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        // offset para mostrar numero de item o items en el carrito
                        if (destination.route == ScreenRoutes.CART.route && cartCount > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = 8.dp, y = (12).dp)
                                    .size(16.dp)
                                    .background(MaterialTheme.colorScheme.secondary, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = if (cartCount > 9) "9+" else cartCount.toString(),
                                    color = MaterialTheme.colorScheme.onSecondary,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    lineHeight = 9.sp,
                                )
                            }
                        }
                    }
//                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = destination.label,
                        color = contentColor,
                        fontSize = 12.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    )
                }
            }
        }
    }
}