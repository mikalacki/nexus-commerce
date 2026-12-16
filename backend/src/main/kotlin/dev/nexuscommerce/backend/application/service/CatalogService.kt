// backend/src/main/kotlin/dev/nexuscommerce/backend/application/service/CatalogService.kt
package dev.nexuscommerce.backend.application.service

import dev.nexuscommerce.backend.application.port.incoming.*
import dev.nexuscommerce.backend.application.port.outgoing.CategoryRepositoryPort
import dev.nexuscommerce.backend.application.port.outgoing.ProductRepositoryPort
import dev.nexuscommerce.backend.domain.exception.DuplicateResourceException
import dev.nexuscommerce.backend.domain.exception.ResourceNotFoundException
import dev.nexuscommerce.backend.domain.model.Category
import dev.nexuscommerce.backend.domain.model.Product
import org.springframework.cache.annotation.CacheEvict
import org.springframework.cache.annotation.Cacheable
import org.springframework.cache.annotation.Caching
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.util.UUID

@Service
class CatalogService(
    private val categoryRepository: CategoryRepositoryPort,
    private val productRepository: ProductRepositoryPort
) : CatalogUseCase {

    @Cacheable(value = ["categories"])
    @Transactional(readOnly = true)
    override fun getAllCategories(): List<Category> = categoryRepository.findAll()

    @CacheEvict(value = ["categories"], allEntries = true)
    @Transactional
    override fun createCategory(name: String, slug: String, description: String?): Category {
        val normalizedSlug = slug.trim().lowercase()
        if (categoryRepository.existsBySlug(normalizedSlug)) {
            throw DuplicateResourceException("Category", normalizedSlug)
        }
        return categoryRepository.save(
            Category(name = name.trim(), slug = normalizedSlug, description = description?.trim())
        )
    }

    @Cacheable(
        value = ["products_page"],
        key = "{#categoryId, #search?.trim()?.lowercase() ?: '', #page, #size}"
    )
    @Transactional(readOnly = true)
    override fun getProducts(categoryId: UUID?, search: String?, page: Int, size: Int): PagedResult<Product> {
        val safePage = page.coerceAtLeast(0)
        val safeSize = size.coerceIn(1, 50)
        return productRepository.findActiveFiltered(categoryId, search?.trim(), safePage, safeSize)
    }

    @Cacheable(value = ["product_details"], key = "#id")
    @Transactional(readOnly = true)
    override fun getProductById(id: UUID): Product =
        productRepository.findById(id) ?: throw ResourceNotFoundException("Product", id)

    @CacheEvict(value = ["products_page"], allEntries = true)
    @Transactional
    override fun createProduct(command: CreateProductCommand): Product {
        if (categoryRepository.findById(command.categoryId) == null) {
            throw ResourceNotFoundException("Category", command.categoryId)
        }
        val normalizedSku = command.sku.trim().uppercase()
        if (productRepository.existsBySku(normalizedSku)) {
            throw DuplicateResourceException("Product SKU", normalizedSku)
        }

        val product = Product(
            categoryId = command.categoryId,
            sku = normalizedSku,
            name = command.name.trim(),
            description = command.description.trim(),
            price = command.price,
            currency = command.currency.uppercase(),
            stockQuantity = command.stockQuantity,
            imageUrl = command.imageUrl?.trim()
        )
        return productRepository.save(product)
    }

    @Caching(
        evict = [
            CacheEvict(value = ["product_details"], key = "#id"),
            CacheEvict(value = ["products_page"], allEntries = true)
        ]
    )
    @Transactional
    override fun updateProduct(id: UUID, command: UpdateProductCommand): Product {
        val existing = productRepository.findById(id) ?: throw ResourceNotFoundException("Product", id)
        if (categoryRepository.findById(command.categoryId) == null) {
            throw ResourceNotFoundException("Category", command.categoryId)
        }

        val updated = existing.copy(
            categoryId = command.categoryId,
            name = command.name.trim(),
            description = command.description.trim(),
            price = command.price,
            stockQuantity = command.stockQuantity,
            imageUrl = command.imageUrl?.trim(),
            isActive = command.isActive,
            updatedAt = Instant.now()
        )
        return productRepository.save(updated)
    }

    @Caching(
        evict = [
            CacheEvict(value = ["product_details"], key = "#id"),
            CacheEvict(value = ["products_page"], allEntries = true)
        ]
    )
    @Transactional
    override fun deleteProduct(id: UUID) {
        val existing = productRepository.findById(id) ?: throw ResourceNotFoundException("Product", id)
        // Soft-delete da bi istorijske porudžbine ostale validne
        productRepository.save(existing.copy(isActive = false, updatedAt = Instant.now()))
    }
}
