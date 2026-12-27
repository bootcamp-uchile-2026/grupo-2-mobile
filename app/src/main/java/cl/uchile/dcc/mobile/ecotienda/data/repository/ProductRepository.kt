package cl.uchile.dcc.mobile.ecotienda.data.repository

import cl.uchile.dcc.mobile.ecotienda.data.database.Product
import cl.uchile.dcc.mobile.ecotienda.data.database.ProductDAO
import cl.uchile.dcc.mobile.ecotienda.data.network.ApiRepository
import cl.uchile.dcc.mobile.ecotienda.data.network.ProductApiService
import cl.uchile.dcc.mobile.ecotienda.data.network.dto.toEntity
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore

class ProductRepository(
    private val productDao: ProductDAO,
    private val apiService: ProductApiService = ApiRepository.productApiService
) {
    private val footprintGate = Semaphore(8)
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
            coroutineScope {
                val labelsDeferred = async { footprintLabels(products.map { it.id }) }
                for (i in products.indices) {
                    products[i] = products[i].copy(
                        imageUrl = imageUrlOf(dtos[i].primaryImageFileId)
                    )
                    onUpdate(products.toList())
                }
                applyFootprints(products, labelsDeferred.await())
            }
            onUpdate(products.toList())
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
            val tagged = fresh.copy(
                productProducer = fresh.productProducer.ifBlank { existing?.productProducer.orEmpty() },
                category = fresh.category.ifBlank { existing?.category.orEmpty() },
                producerID = fresh.producerID.ifBlank { existing?.producerID.orEmpty() },
                imageUrl = fresh.imageUrl.ifBlank { existing?.imageUrl.orEmpty() },
                sustainabilityLabels = readFootprintLabels(productId)
                    ?: existing?.sustainabilityLabels.orEmpty(),
            )
            productDao.addProduct(tagged)
            tagged
        } catch (_: Exception) {
            productDao.getProductById(productId)
        }
    }

    suspend fun searchProducts(query: String): List<Product> {
        if (query.isBlank()) return emptyList()
        return try {
            val entities = withFootprints(
                apiService.searchProducts(query).content.map { dto ->
                    dto.toEntity().copy(imageUrl = imageUrlOf(dto.primaryImageFileId))
                }
            )
            for (p in entities) {
                productDao.addProduct(p)
            }
            entities.ifEmpty { productDao.searchProducts(query) }
        } catch (_: Exception) {
            productDao.searchProducts(query)
        }
    }
    private suspend fun withFootprints(products: List<Product>): List<Product> {
        val labels = footprintLabels(products.map { it.id })
        return products.map { product ->
            val saved = labels[product.id] ?: return@map product
            product.copy(sustainabilityLabels = saved)
        }
    }

    private suspend fun footprintLabels(ids: List<String>): Map<String, String?> = coroutineScope {
        ids.distinct().map { id ->
            async { id to readFootprintLabels(id) }
        }.awaitAll().toMap()
    }

    private fun applyFootprints(products: MutableList<Product>, labels: Map<String, String?>) {
        for (index in products.indices) {
            val saved = labels[products[index].id] ?: continue
            products[index] = products[index].copy(sustainabilityLabels = saved)
        }
    }

    private suspend fun readFootprintLabels(id: String): String? {
        footprintGate.acquire()
        try {
            return apiService.getGreenFootprint(id).sustainabilityAttributes
                .map { it.name.trim() }
                .filter { it.isNotEmpty() }
                .distinct()
                .joinToString("|")
        } catch (_: Exception) {
            return null
        } finally {
            footprintGate.release()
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
