package cl.uchile.dcc.mobile.ecotienda.data.network.dto

import cl.uchile.dcc.mobile.ecotienda.data.catalog.ProductCategories
import cl.uchile.dcc.mobile.ecotienda.data.database.CartItem
import cl.uchile.dcc.mobile.ecotienda.data.database.Producer
import cl.uchile.dcc.mobile.ecotienda.data.database.Product
import cl.uchile.dcc.mobile.ecotienda.data.database.User
import cl.uchile.dcc.mobile.ecotienda.data.network.ApiRepository
import cl.uchile.dcc.mobile.ecotienda.ui.screenstates.ConfirmedOrder

fun ProductListDto.toEntity(): Product = Product(
    id = id.toString(),
    productName = name,
    price = finalPrice,
    listPrice = price,
    discountPercentage = discountPercentage,
    description = name,
    productProducer = producerName.orEmpty(),
    imageUrl = ApiRepository.fileContentUrl(primaryImageFileId),
    stock = stock,
    category = ProductCategories.nameOf(categoryId),
    producerID = producerId.toString(),
    co2Avoided = co2Avoided,
    greenPoints = greenPoints,
    available = available && stock > 0,
)

fun ProductDetailDto.toEntity(): Product = Product(
    id = id.toString(),
    productName = name,
    price = finalPrice,
    listPrice = price,
    discountPercentage = discountPercentage,
    description = description.orEmpty(),
    productProducer = producerName.orEmpty(),
    imageUrl = ApiRepository.fileContentUrl(primaryImageFileId ?: imageFileIds?.firstOrNull()),
    stock = stock,
    category = categoryName?.takeIf { it.isNotBlank() } ?: ProductCategories.nameOf(categoryId),
    producerID = producerId.toString(),
    co2Avoided = co2Avoided,
    greenPoints = greenPoints,
    available = available && stock > 0,
)

fun ProducerDto.toEntity(): Producer = Producer(
    id = id.toString(),
    name = businessName,
    description = description.orEmpty(),
    imageUrl = ApiRepository.fileContentUrl(bannerFileId ?: logoFileId),
    location = location.orEmpty(),
    history = "",
)

fun UserDto.toEntity(): User = User(
    id = id.toLongOrNull() ?: 0L,
    email = email,
    password = password,
    name = if (firstName.isNotBlank()) "$firstName $lastName".trim() else username
)

fun CartItemDto.toEntity(): CartItem = CartItem(
    productId = productId,
    productName = productName,
    price = price,
    imageUrl = imageUrl ?: "",
    producerID = producerId ?: "",
    productProducer = productProducer ?: "",
    quantity = quantity
)

fun OrderDto.toConfirmedOrder(): ConfirmedOrder {
    val addressStr = shippingAddress?.let {
        listOfNotNull(it.streetNumber.ifBlank { null }, it.street, it.apartment, it.commune)
            .joinToString(", ")
    } ?: "Dirección predeterminada"

    val lineTotal = items.sumOf { item ->
        when {
            item.subtotal > 0 -> item.subtotal
            item.total > 0 -> item.total
            item.unitPrice > 0 && item.quantity > 0 -> item.unitPrice * item.quantity
            else -> 0
        }
    }
    val articlesTotal = when {
        lineTotal > 0 -> lineTotal
        subtotal > 0 -> subtotal
        else -> total
    }
    val storeDiscount = if (total > 0 && articlesTotal + shippingCost > total) {
        articlesTotal + shippingCost - total
    } else {
        0
    }

    return ConfirmedOrder(
        orderNumber = "BO-${id.toString().padStart(6, '0')}",
        items = items.map { item ->
            val unitPrice = when {
                item.unitPrice > 0 -> item.unitPrice
                item.quantity > 0 && item.subtotal > 0 -> item.subtotal / item.quantity
                item.quantity > 0 && item.total > 0 -> item.total / item.quantity
                else -> 0
            }
            CartItem(
                productId = item.productId.toString(),
                productName = item.productName,
                price = unitPrice,
                imageUrl = "",
                producerID = "",
                productProducer = "",
                quantity = item.quantity
            )
        },
        productTotal = articlesTotal,
        storeDiscount = storeDiscount,
        couponDiscount = 0,
        greenPointsUsed = 0,
        greenPointsEarned = 0,
        shippingCost = shippingCost,
        total = total,
        paymentMethod = paymentMethod.ifBlank { "webpay" },
        paymentDetail = friendlyPayment(paymentMethod),
        deliveryAddress = addressStr,
        shippingLabel = "Despacho a domicilio",
        createdAt = createdAt ?: "Recién",
        status = status.ifBlank { "PENDING" }
    )
}

private fun friendlyPayment(method: String): String {
    return when (method.trim().lowercase()) {
        "", "webpay" -> "Webpay"
        "paypal" -> "PayPal"
        else -> method.replaceFirstChar { char ->
            if (char.isLowerCase()) char.titlecase(java.util.Locale.forLanguageTag("es-CL")) else char.toString()
        }
    }
}
