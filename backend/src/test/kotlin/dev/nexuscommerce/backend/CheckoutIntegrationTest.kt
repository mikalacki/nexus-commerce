package dev.nexuscommerce.backend

import com.fasterxml.jackson.databind.ObjectMapper
import dev.nexuscommerce.backend.infrastructure.persistence.repository.SpringDataProductRepository
import dev.nexuscommerce.backend.infrastructure.web.dto.AddCartItemRequest
import dev.nexuscommerce.backend.infrastructure.web.dto.CheckoutRequest
import dev.nexuscommerce.backend.infrastructure.web.dto.RegisterRequest
import dev.nexuscommerce.backend.infrastructure.web.dto.ShippingAddressDto
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.repository.findByIdOrNull
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import java.util.UUID
import java.util.concurrent.Callable
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

class CheckoutIntegrationTest : AbstractIntegrationTest() {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    @Autowired
    private lateinit var productRepository: SpringDataProductRepository

    @Test
    fun `should complete full checkout flow and enforce idempotency`() {
        val accessToken = registerUserAndGetToken()
        val productId = fetchFirstProductId()

        // Add product to shopping cart
        mockMvc.post("/api/v1/cart/items") {
            header("Authorization", "Bearer $accessToken")
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(AddCartItemRequest(productId = productId, quantity = 1))
        }.andExpect {
            status { isOk() }
            jsonPath("$.totalItems") { value(1) }
        }

        val idempotencyKey = "idem-${UUID.randomUUID()}"
        val checkoutJson = objectMapper.writeValueAsString(defaultCheckoutRequest())

        // Execute checkout with a unique Idempotency-Key
        val firstOrderJson = mockMvc.post("/api/v1/orders/checkout") {
            header("Authorization", "Bearer $accessToken")
            header("Idempotency-Key", idempotencyKey)
            contentType = MediaType.APPLICATION_JSON
            content = checkoutJson
        }.andExpect {
            status { isCreated() }
            jsonPath("$.orderNumber") { exists() }
            jsonPath("$.status") { value("CONFIRMED") }
        }.andReturn().response.contentAsString

        val firstOrderNumber = objectMapper.readTree(firstOrderJson).get("orderNumber").asText()

        // Repeat checkout with the same Idempotency-Key -> must return the exact same order
        mockMvc.post("/api/v1/orders/checkout") {
            header("Authorization", "Bearer $accessToken")
            header("Idempotency-Key", idempotencyKey)
            contentType = MediaType.APPLICATION_JSON
            content = checkoutJson
        }.andExpect {
            status { isCreated() }
            jsonPath("$.orderNumber") { value(firstOrderNumber) }
        }

        // Verify cart is empty after successful checkout
        mockMvc.get("/api/v1/cart") {
            header("Authorization", "Bearer $accessToken")
        }.andExpect {
            status { isOk() }
            jsonPath("$.totalItems") { value(0) }
        }
    }

    @Test
    fun `should prevent overselling under concurrent checkout using optimistic locking`() {
        val productId = fetchFirstProductId()

        // Set stockQuantity to 1 so two concurrent buyers compete for the last item
        val productEntity = productRepository.findByIdOrNull(productId)
            ?: error("Seeded product not found")
        productEntity.stockQuantity = 1
        productRepository.saveAndFlush(productEntity)

        val buyerOneToken = registerUserAndGetToken()
        val buyerTwoToken = registerUserAndGetToken()

        // Both buyers add the last available unit to their respective carts
        listOf(buyerOneToken, buyerTwoToken).forEach { token ->
            mockMvc.post("/api/v1/cart/items") {
                header("Authorization", "Bearer $token")
                contentType = MediaType.APPLICATION_JSON
                content = objectMapper.writeValueAsString(AddCartItemRequest(productId = productId, quantity = 1))
            }.andExpect {
                status { isOk() }
            }
        }

        val readyLatch = CountDownLatch(2)
        val startGate = CountDownLatch(1)
        val executor = Executors.newFixedThreadPool(2)

        try {
            val tasks = listOf(buyerOneToken, buyerTwoToken).map { token ->
                Callable {
                    readyLatch.countDown()
                    startGate.await(5, TimeUnit.SECONDS)

                    mockMvc.post("/api/v1/orders/checkout") {
                        header("Authorization", "Bearer $token")
                        header("Idempotency-Key", "concurrent-${UUID.randomUUID()}")
                        contentType = MediaType.APPLICATION_JSON
                        content = objectMapper.writeValueAsString(defaultCheckoutRequest())
                    }.andReturn().response.status
                }
            }

            val futures = tasks.map { executor.submit(it) }
            readyLatch.await(5, TimeUnit.SECONDS)
            // Release both checkout requests simultaneously
            startGate.countDown()

            val statuses = futures.map { it.get(10, TimeUnit.SECONDS) }

            // Exactly one checkout must succeed (201) and one must fail with conflict (409)
            assertEquals(1, statuses.count { it == 201 }, "Expected exactly one 201 Created, got: $statuses")
            assertEquals(1, statuses.count { it == 409 }, "Expected exactly one 409 Conflict, got: $statuses")

            // Verify final stock is 0 and never went negative
            val updatedProduct = productRepository.findByIdOrNull(productId)!!
            assertEquals(0, updatedProduct.stockQuantity)
        } finally {
            executor.shutdownNow()
        }
    }

    private fun registerUserAndGetToken(): String {
        val registerBody = RegisterRequest(
            email = "buyer-${UUID.randomUUID()}@nexuscommerce.dev",
            password = "Password123!",
            fullName = "Test Buyer"
        )
        val responseJson = mockMvc.post("/api/v1/auth/register") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(registerBody)
        }.andExpect {
            status { isCreated() }
        }.andReturn().response.contentAsString

        return objectMapper.readTree(responseJson).get("accessToken").asText()
    }

    private fun fetchFirstProductId(): UUID {
        val productsJson = mockMvc.get("/api/v1/products")
            .andExpect {
                status { isOk() }
                jsonPath("$.items[0].id") { exists() }
            }.andReturn().response.contentAsString

        return UUID.fromString(
            objectMapper.readTree(productsJson).get("items").get(0).get("id").asText()
        )
    }

    private fun defaultCheckoutRequest() = CheckoutRequest(
        shippingAddress = ShippingAddressDto(
            fullName = "Test Buyer",
            street = "Bulevar Oslobodjenja 42",
            city = "Novi Sad",
            postalCode = "21000",
            country = "RS",
            phone = "+381641234567"
        )
    )
}
