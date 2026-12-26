package cl.uchile.dcc.mobile.ecotienda.ui.screenstates

import cl.uchile.dcc.mobile.ecotienda.data.database.Producer
import cl.uchile.dcc.mobile.ecotienda.data.database.Product
import cl.uchile.dcc.mobile.ecotienda.data.network.dto.ProductReviewDto

// Detalles de productos
data class ProductDetailUiState(
    val product: Product? = null,
    val producer: Producer? = null,
    val selectedQuantity: Int = 1,
    val isLoading: Boolean = false,
    val isAddingToCart: Boolean = false,
    val error: String? = null,
    val reviews: List<ProductReviewDto> = emptyList(),
    val reviewsLoading: Boolean = false,
)