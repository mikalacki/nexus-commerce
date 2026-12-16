// backend/src/main/kotlin/dev/nexuscommerce/backend/application/port/outgoing/CatalogPorts.kt
package dev.nexuscommerce.backend.application.port.outgoing

import dev.nexuscommerce.backend.application.port.incoming.PagedResult
import dev.nexuscommerce.backend.domain.model.Category
import dev.nexuscommerce.backend.domain.model.Product
import java.util.UUID

interface CategoryRepositoryPort {
    fun findAll(): List<Category>
    fun findById(id: UUID): Category?
    fun existsBySlug(slug: String): Boolean
    fun save(category: Category): Category
}

interface ProductRepositoryPort {
    fun findActiveFiltered(categoryId: UUID?, search: String?, page: Int, size: Int): PagedResult<Product>
    fun findById(id: UUID): Product?
    fun existsBySku(sku: String): Boolean
    fun save(product: Product): Product
}
