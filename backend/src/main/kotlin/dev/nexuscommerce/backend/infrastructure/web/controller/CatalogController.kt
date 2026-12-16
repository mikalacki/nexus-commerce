// backend/src/main/kotlin/dev/nexuscommerce/backend/infrastructure/web/controller/CatalogController.kt
package dev.nexuscommerce.backend.infrastructure.web.controller

import dev.nexuscommerce.backend.application.port.incoming.CatalogUseCase
import dev.nexuscommerce.backend.application.port.incoming.PagedResult
import dev.nexuscommerce.backend.infrastructure.web.dto.*
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.*
import java.util.UUID

@RestController
@RequestMapping("/api/v1")
class CatalogController(
    private val catalogUseCase: CatalogUseCase
) {

    @GetMapping("/categories")
    fun getCategories(): List<CategoryResponse> =
        catalogUseCase.getAllCategories().map { CategoryResponse.from(it) }

    @PostMapping("/categories")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    fun createCategory(@Valid @RequestBody request: CreateCategoryRequest): CategoryResponse =
        CategoryResponse.from(catalogUseCase.createCategory(request.name, request.slug, request.description))

    @GetMapping("/products")
    fun getProducts(
        @RequestParam(required = false) categoryId: UUID?,
        @RequestParam(required = false) search: String?,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int
    ): PagedResult<ProductResponse> {
        val result = catalogUseCase.getProducts(categoryId, search, page, size)
        return PagedResult(
            items = result.items.map { ProductResponse.from(it) },
            page = result.page,
            size = result.size,
            totalElements = result.totalElements,
            totalPages = result.totalPages
        )
    }

    @GetMapping("/products/{id}")
    fun getProductById(@PathVariable id: UUID): ProductResponse =
        ProductResponse.from(catalogUseCase.getProductById(id))

    @PostMapping("/products")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    fun createProduct(@Valid @RequestBody request: CreateProductRequest): ProductResponse =
        ProductResponse.from(catalogUseCase.createProduct(request.toCommand()))

    @PutMapping("/products/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    fun updateProduct(
        @PathVariable id: UUID,
        @Valid @RequestBody request: UpdateProductRequest
    ): ProductResponse =
        ProductResponse.from(catalogUseCase.updateProduct(id, request.toCommand()))

    @DeleteMapping("/products/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deleteProduct(@PathVariable id: UUID) =
        catalogUseCase.deleteProduct(id)
}
