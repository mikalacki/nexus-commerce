// backend/src/main/kotlin/dev/nexuscommerce/backend/infrastructure/persistence/entity/CatalogJpaEntities.kt
package dev.nexuscommerce.backend.infrastructure.persistence.entity

import dev.nexuscommerce.backend.domain.model.Category
import dev.nexuscommerce.backend.domain.model.Product
import jakarta.persistence.*
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "categories")
class CategoryJpaEntity(
    @Id
    val id: UUID,

    @Column(nullable = false, unique = true)
    val name: String,

    @Column(nullable = false, unique = true)
    val slug: String,

    @Column(columnDefinition = "TEXT")
    val description: String?,

    @Column(name = "created_at", nullable = false)
    val createdAt: Instant
) {
    fun toDomain() = Category(id, name, slug, description, createdAt)

    companion object {
        fun fromDomain(c: Category) = CategoryJpaEntity(c.id, c.name, c.slug, c.description, c.createdAt)
    }
}

@Entity
@Table(name = "products")
class ProductJpaEntity(
    @Id
    val id: UUID,

    @Column(name = "category_id", nullable = false)
    var categoryId: UUID,

    @Column(nullable = false, unique = true)
    val sku: String,

    @Column(nullable = false)
    var name: String,

    @Column(nullable = false, columnDefinition = "TEXT")
    var description: String,

    @Column(nullable = false, precision = 12, scale = 2)
    var price: BigDecimal,

    @Column(nullable = false, length = 3)
    val currency: String,

    @Column(name = "stock_quantity", nullable = false)
    var stockQuantity: Int,

    @Column(name = "image_url")
    var imageUrl: String?,

    @Column(name = "is_active", nullable = false)
    var isActive: Boolean,

    @Version
    @Column(nullable = false)
    var version: Long = 0,

    @Column(name = "created_at", nullable = false)
    val createdAt: Instant,

    @Column(name = "updated_at", nullable = false)
    var updatedAt: Instant
) {
    fun toDomain() = Product(
        id, categoryId, sku, name, description, price, currency,
        stockQuantity, imageUrl, isActive, version, createdAt, updatedAt
    )

    companion object {
        fun fromDomain(p: Product) = ProductJpaEntity(
            p.id, p.categoryId, p.sku, p.name, p.description, p.price, p.currency,
            p.stockQuantity, p.imageUrl, p.isActive, p.version, p.createdAt, p.updatedAt
        )
    }
}
