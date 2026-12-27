package cl.uchile.dcc.mobile.ecotienda.data.repository

import cl.uchile.dcc.mobile.ecotienda.data.database.Product
import cl.uchile.dcc.mobile.ecotienda.data.database.ProductDAO
import cl.uchile.dcc.mobile.ecotienda.data.network.ApiRepository
import cl.uchile.dcc.mobile.ecotienda.data.network.ProductApiService
import cl.uchile.dcc.mobile.ecotienda.data.network.dto.toEntity
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withLock

class ProductRepository(
    private val productDao: ProductDAO,
    private val apiService: ProductApiService = ApiRepository.productApiService
) {
    private val footprintGate = Semaphore(4)
    private val imageGate = Semaphore(4)

    suspend fun addProduct(product: Product) {
        productDao.addProduct(product)
    }

    suspend fun getAllProduct(
        onUpdate: (List<Product>) -> Unit = {},
    ): List<Product> {
        val cached = productDao.getAllProducts()
        if (cached.isNotEmpty()) onUpdate(cached)
        return try {
            val dtos = apiService.getProducts().content
            val cachedById = cached.associateBy { it.id }
            val products = dtos.map { dto ->
                val fresh = dto.toEntity()
                val previous = cachedById[fresh.id]
                val cachedImage = previous?.imageUrl?.takeIf { it.isNotBlank() && it != "loading" }
                fresh.copy(
                    imageUrl = cachedImage ?: "loading",
                    sustainabilityLabels = previous?.sustainabilityLabels.orEmpty(),
                )
            }.toMutableList()
            onUpdate(products.toList())

            val listMutex = Mutex()
            coroutineScope {
                products.indices.map { index ->
                    async {
                        val resolved = imageUrlOf(dtos[index].primaryImageFileId)
                        val snapshot = listMutex.withLock {
                            val current = products[index].imageUrl
                            val next = when {
                                resolved.isNotBlank() -> resolved
                                current.isNotBlank() && current != "loading" -> current
                                else -> resolved
                            }
                            if (next == current) return@withLock null
                            products[index] = products[index].copy(imageUrl = next)
                            products.toList()
                        }
                        if (snapshot != null) onUpdate(snapshot)
                    }
                }.awaitAll()
            }
            for (product in products) {
                productDao.addProduct(product)
            }
            onUpdate(products.toList())

            coroutineScope {
                products.indices.map { index ->
                    async {
                        val labels = readFootprintLabels(products[index].id) ?: return@async
                        val snapshot = listMutex.withLock {
                            if (products[index].sustainabilityLabels == labels) return@withLock null
                            products[index] = products[index].copy(sustainabilityLabels = labels)
                            products.toList()
                        } ?: return@async
                        productDao.addProduct(snapshot[index])
                        onUpdate(snapshot)
                    }
                }.awaitAll()
            }
            products.toList().ifEmpty { productDao.getAllProducts() }
        } catch (_: Exception) {
            val fallback = productDao.getAllProducts()
            if (fallback.isNotEmpty()) onUpdate(fallback)
            fallback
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
            val cached = productDao.getAllProducts().associateBy { it.id }
            val entities = apiService.searchProducts(query).content.map { dto ->
                val fresh = dto.toEntity().copy(imageUrl = imageUrlOf(dto.primaryImageFileId))
                fresh.copy(
                    sustainabilityLabels = cached[fresh.id]?.sustainabilityLabels.orEmpty(),
                )
            }
            for (p in entities) {
                productDao.addProduct(p)
            }
            entities.ifEmpty { productDao.searchProducts(query) }
        } catch (_: Exception) {
            productDao.searchProducts(query)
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
        imageGate.acquire()
        try {
            val file = ApiRepository.fileApiService.getFile(fileId)
            return ApiRepository.publicFileUrl(file.url)
        } catch (_: Exception) {
            return ""
        } finally {
            imageGate.release()
        }
    }

}
