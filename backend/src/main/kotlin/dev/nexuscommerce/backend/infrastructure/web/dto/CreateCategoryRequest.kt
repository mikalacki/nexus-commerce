// backend/src/main/kotlin/dev/nexuscommerce/backend/infrastructure/web/dto/CatalogDtos.kt
package dev.nexuscommerce.backend.infrastructure.web.dto

import dev.nexuscommerce.backend.application.port.incoming.CreateProductCommand
import dev.nexuscommerce.backend.application.port.incoming.UpdateProductCommand
import dev.nexuscommerce.backend.domain.model.Category
import dev.nexuscommerce.backend.domain.model.Product
import jakarta.validation.constraints.*
import java.math.BigDecimal
import java.util.UUID

data class CreateCategoryRequest(
    @field:NotBlank @field:Size(max = 100) val name: String,
    @field:NotBlank @field:Size(max = 120) val slug: String,
    val description: String?
)

data class CategoryResponse(
    val id: UUID,
    val name: String,
    val slug: String,
    val description: String?
) {
    companion object {
        fun from(c: Category) = CategoryResponse(c.id, c.name, c.slug, c.description)
    }
}

data class CreateProductRequest(
    @field:NotNull val categoryId: UUID,
    @field:NotBlank @field:Size(max = 64) val sku: String,
    @field:NotBlank @field:Size(max = 200) val name: String,
    @field:NotBlank val description: String,
    @field:NotNull @field:DecimalMin("0.00") val price: BigDecimal,
    @field:Size(min = 3, max = 3) val currency: String = "EUR",
    @field:Min(0) val stockQuantity: Int,
    val imageUrl: String?
) {
    fun toCommand() = CreateProductCommand(
        categoryId, sku, name, description, price, currency, stockQuantity, imageUrl
    )
}

data class UpdateProductRequest(
    @field:NotNull val categoryId: UUID,
    @field:NotBlank @field:Size(max = 200) val name: String,
    @field:NotBlank val description: String,
    @field:NotNull @field:DecimalMin("0.00") val price: BigDecimal,
    @field:Min(0) val stockQuantity: Int,
    val imageUrl: String?,
    val isActive: Boolean = true
) {
    fun toCommand() = UpdateProductCommand(
        categoryId, name, description, price, stockQuantity, imageUrl, isActive
    )
}

data class ProductResponse(
    val id: UUID,
    val categoryId: UUID,
    val sku: String,
    val name: String,
    val description: String,
    val price: BigDecimal,
    val currency: String,
    val stockQuantity: Int,
    val imageUrl: String?,
    val isActive: Boolean
) {
    companion object {
        fun from(p: Product) = ProductResponse(
            p.id, p.categoryId, p.sku, p.name, p.description,
            p.price, p.currency, p.stockQuantity, p.imageUrl, p.isActive
        )
    }
}
