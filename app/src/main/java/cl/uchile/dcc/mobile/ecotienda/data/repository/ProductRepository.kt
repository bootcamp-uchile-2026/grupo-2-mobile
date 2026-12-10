package cl.uchile.dcc.mobile.ecotienda.data.repository

import cl.uchile.dcc.mobile.ecotienda.data.database.Product
import cl.uchile.dcc.mobile.ecotienda.data.database.ProductDAO
import cl.uchile.dcc.mobile.ecotienda.data.network.ApiRepository
import cl.uchile.dcc.mobile.ecotienda.data.network.ProductApiService
import cl.uchile.dcc.mobile.ecotienda.data.network.dto.toEntity

class ProductRepository(
    private val productDao: ProductDAO,
    private val apiService: ProductApiService = ApiRepository.productApiService
) {
    suspend fun addProduct(product: Product) {
        productDao.addProduct(product)
    }

    suspend fun getAllProduct(
        onUpdate: (List<Product>) -> Unit = {},
    ): List<Product> {
        return try {
            val dtos = apiService.getProducts().content
            val products = dtos.map { dto ->
                dto.toEntity().copy(imageUrl = "loading")
            }.toMutableList()
            onUpdate(products.toList())
            for (i in products.indices) {
                products[i] = products[i].copy(
                    imageUrl = imageUrlOf(dtos[i].primaryImageFileId)
                )
                onUpdate(products.toList())
            }
            for (p in products) {
                productDao.addProduct(p)
            }
            products.toList().ifEmpty { productDao.getAllProducts() }
        } catch (_: Exception) {
            productDao.getAllProducts()
        }
    }

    suspend fun updateProduct(product: Product) {
        productDao.updateProducts(product)
    }

    suspend fun deleteProduct(product: Product) {
        productDao.deleteProduct(product)
    }

    suspend fun getProductById(productId: String): Product? {
        return try {
            val existing = productDao.getProductById(productId)
            val dto = apiService.getProductById(productId)
            val fresh = dto.toEntity().copy(
                imageUrl = imageUrlOf(dto.primaryImageFileId ?: dto.imageFileIds?.firstOrNull())
            )
            val entity = fresh.copy(
                productProducer = fresh.productProducer.ifBlank { existing?.productProducer.orEmpty() },
                category = fresh.category.ifBlank { existing?.category.orEmpty() },
                producerID = fresh.producerID.ifBlank { existing?.producerID.orEmpty() },
                imageUrl = fresh.imageUrl.ifBlank { existing?.imageUrl.orEmpty() },
            )
            productDao.addProduct(entity)
            entity
        } catch (_: Exception) {
            productDao.getProductById(productId)
        }
    }

    suspend fun searchProducts(query: String): List<Product> {
        if (query.isBlank()) return emptyList()
        return try {
            val entities = apiService.searchProducts(query).content.map { dto ->
                dto.toEntity().copy(imageUrl = imageUrlOf(dto.primaryImageFileId))
            }
            for (p in entities) {
                productDao.addProduct(p)
            }
            entities.ifEmpty { productDao.searchProducts(query) }
        } catch (_: Exception) {
            productDao.searchProducts(query)
        }
    }
    // Pide a la API (url) para guardarla
    private suspend fun imageUrlOf(fileId: String?): String {
        if (fileId.isNullOrBlank()) return ""
        return try {
            val file = ApiRepository.fileApiService.getFile(fileId)
            ApiRepository.publicFileUrl(file.url)
        } catch (_: Exception) {
            ""
        }
    }

}
