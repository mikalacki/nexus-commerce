// backend/src/main/kotlin/dev/nexuscommerce/backend/infrastructure/persistence/adapter/CatalogPersistenceAdapter.kt
package dev.nexuscommerce.backend.infrastructure.persistence.adapter

import dev.nexuscommerce.backend.application.port.incoming.PagedResult
import dev.nexuscommerce.backend.application.port.outgoing.CategoryRepositoryPort
import dev.nexuscommerce.backend.application.port.outgoing.ProductRepositoryPort
import dev.nexuscommerce.backend.domain.model.Category
import dev.nexuscommerce.backend.domain.model.Product
import dev.nexuscommerce.backend.infrastructure.persistence.entity.CategoryJpaEntity
import dev.nexuscommerce.backend.infrastructure.persistence.entity.ProductJpaEntity
import dev.nexuscommerce.backend.infrastructure.persistence.repository.SpringDataCategoryRepository
import dev.nexuscommerce.backend.infrastructure.persistence.repository.SpringDataProductRepository
import org.springframework.data.domain.PageRequest
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Component
import java.util.UUID

@Component
class CategoryPersistenceAdapter(
    private val categoryRepo: SpringDataCategoryRepository
) : CategoryRepositoryPort {

    override fun findAll(): List<Category> =
        categoryRepo.findAll().map { it.toDomain() }

    override fun findById(id: UUID): Category? =
        categoryRepo.findByIdOrNull(id)?.toDomain()

    override fun existsBySlug(slug: String): Boolean =
        categoryRepo.existsBySlug(slug)

    override fun save(category: Category): Category =
        categoryRepo.save(CategoryJpaEntity.fromDomain(category)).toDomain()
}

@Component
class ProductPersistenceAdapter(
    private val productRepo: SpringDataProductRepository
) : ProductRepositoryPort {

    override fun findActiveFiltered(categoryId: UUID?, search: String?, page: Int, size: Int): PagedResult<Product> {
        val pageable = PageRequest.of(page, size)
        val normalizedSearch = search?.takeIf { it.isNotBlank() }

        val springPage = when {
            normalizedSearch != null -> productRepo.searchActiveProducts(categoryId, normalizedSearch, pageable)
            categoryId != null -> productRepo.findByIsActiveTrueAndCategoryIdOrderByCreatedAtDesc(categoryId, pageable)
            else -> productRepo.findByIsActiveTrueOrderByCreatedAtDesc(pageable)
        }

        return PagedResult(
            items = springPage.content.map { it.toDomain() },
            page = springPage.number,
            size = springPage.size,
            totalElements = springPage.totalElements,
            totalPages = springPage.totalPages
        )
    }


    override fun findById(id: UUID): Product? =
        productRepo.findByIdOrNull(id)?.toDomain()

    override fun existsBySku(sku: String): Boolean =
        productRepo.existsBySku(sku)

    override fun save(product: Product): Product =
        productRepo.save(ProductJpaEntity.fromDomain(product)).toDomain()
}
