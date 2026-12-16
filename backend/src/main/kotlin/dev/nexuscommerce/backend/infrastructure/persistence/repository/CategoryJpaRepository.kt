package dev.nexuscommerce.backend.infrastructure.persistence.repository

import dev.nexuscommerce.backend.infrastructure.persistence.entity.CategoryJpaEntity
import dev.nexuscommerce.backend.infrastructure.persistence.entity.ProductJpaEntity
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.util.UUID

interface SpringDataCategoryRepository : JpaRepository<CategoryJpaEntity, UUID> {
    fun existsBySlug(slug: String): Boolean
}

interface SpringDataProductRepository : JpaRepository<ProductJpaEntity, UUID> {
    fun existsBySku(sku: String): Boolean

    fun findByIsActiveTrueOrderByCreatedAtDesc(pageable: Pageable): Page<ProductJpaEntity>

    fun findByIsActiveTrueAndCategoryIdOrderByCreatedAtDesc(
        categoryId: UUID,
        pageable: Pageable
    ): Page<ProductJpaEntity>

    @Query(
        """
        SELECT p FROM ProductJpaEntity p
        WHERE p.isActive = true
          AND (:categoryId IS NULL OR p.categoryId = :categoryId)
          AND (LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(p.description) LIKE LOWER(CONCAT('%', :search, '%')))
        ORDER BY p.createdAt DESC
        """
    )
    fun searchActiveProducts(
        @Param("categoryId") categoryId: UUID?,
        @Param("search") search: String,
        pageable: Pageable
    ): Page<ProductJpaEntity>
}
