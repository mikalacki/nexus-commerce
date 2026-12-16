// backend/src/main/kotlin/dev/nexuscommerce/backend/application/port/incoming/CatalogUseCase.kt
package dev.nexuscommerce.backend.application.port.incoming

import dev.nexuscommerce.backend.domain.model.Category
import dev.nexuscommerce.backend.domain.model.Product
import java.io.Serializable
import java.math.BigDecimal
import java.util.UUID

data class PagedResult<T>(
    val items: List<T>,
    val page: Int,
    val size: Int,
    val totalElements: Long,
    val totalPages: Int
) : Serializable

data class CreateProductCommand(
    val categoryId: UUID,
    val sku: String,
    val name: String,
    val description: String,
    val price: BigDecimal,
    val currency: String = "EUR",
    val stockQuantity: Int,
    val imageUrl: String?
)

data class UpdateProductCommand(
    val categoryId: UUID,
    val name: String,
    val description: String,
    val price: BigDecimal,
    val stockQuantity: Int,
    val imageUrl: String?,
    val isActive: Boolean
)

interface CatalogUseCase {
    fun getAllCategories(): List<Category>
    fun createCategory(name: String, slug: String, description: String?): Category
    fun getProducts(categoryId: UUID?, search: String?, page: Int, size: Int): PagedResult<Product>
    fun getProductById(id: UUID): Product
    fun createProduct(command: CreateProductCommand): Product
    fun updateProduct(id: UUID, command: UpdateProductCommand): Product
    fun deleteProduct(id: UUID)
}
