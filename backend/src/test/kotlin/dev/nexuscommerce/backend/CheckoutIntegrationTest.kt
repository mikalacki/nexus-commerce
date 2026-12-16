package dev.nexuscommerce.backend

import com.fasterxml.jackson.databind.ObjectMapper
import dev.nexuscommerce.backend.infrastructure.web.dto.AddCartItemRequest
import dev.nexuscommerce.backend.infrastructure.web.dto.CheckoutRequest
import dev.nexuscommerce.backend.infrastructure.web.dto.RegisterRequest
import dev.nexuscommerce.backend.infrastructure.web.dto.ShippingAddressDto
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.delete
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import java.util.UUID

class CheckoutIntegrationTest : AbstractIntegrationTest() {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    @Test
    fun `should complete full checkout flow and enforce idempotency`() {
        val uniqueEmail = "buyer-${UUID.randomUUID()}@nexuscommerce.dev"

        // 1. Register a new customer and obtain JWT access token
        val registerBody = RegisterRequest(
            email = uniqueEmail,
            password = "Password123!",
            fullName = "Test Buyer"
        )
        val registerResponse = mockMvc.post("/api/v1/auth/register") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(registerBody)
        }.andExpect {
            status { isCreated() }
            jsonPath("$.accessToken") { exists() }
        }.andReturn().response.contentAsString

        val accessToken = objectMapper.readTree(registerResponse).get("accessToken").asText()

        // 2. Fetch products from seeded catalog and pick the first product ID
        val productsResponse = mockMvc.get("/api/v1/products")
            .andExpect {
                status { isOk() }
                jsonPath("$.items[0].id") { exists() }
            }.andReturn().response.contentAsString

        val productId = UUID.fromString(
            objectMapper.readTree(productsResponse).get("items").get(0).get("id").asText()
        )

        // 3. Add product to shopping cart
        val addItemBody = AddCartItemRequest(productId = productId, quantity = 1)
        mockMvc.post("/api/v1/cart/items") {
            header("Authorization", "Bearer $accessToken")
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(addItemBody)
        }.andExpect {
            status { isOk() }
            jsonPath("$.totalItems") { value(1) }
        }

        // 4. Execute checkout with a unique Idempotency-Key
        val idempotencyKey = "idem-${UUID.randomUUID()}"
        val checkoutBody = CheckoutRequest(
            shippingAddress = ShippingAddressDto(
                fullName = "Test Buyer",
                street = "Bulevar Oslobodjenja 42",
                city = "Novi Sad",
                postalCode = "21000",
                country = "RS",
                phone = "+381641234567"
            )
        )

        val firstOrderJson = mockMvc.post("/api/v1/orders/checkout") {
            header("Authorization", "Bearer $accessToken")
            header("Idempotency-Key", idempotencyKey)
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(checkoutBody)
        }.andExpect {
            status { isCreated() }
            jsonPath("$.orderNumber") { exists() }
            jsonPath("$.status") { value("CONFIRMED") }
        }.andReturn().response.contentAsString

        val firstOrderNumber = objectMapper.readTree(firstOrderJson).get("orderNumber").asText()

        // 5. Repeat checkout with the same Idempotency-Key -> must return the exact same order
        mockMvc.post("/api/v1/orders/checkout") {
            header("Authorization", "Bearer $accessToken")
            header("Idempotency-Key", idempotencyKey)
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(checkoutBody)
        }.andExpect {
            status { isCreated() }
            jsonPath("$.orderNumber") { value(firstOrderNumber) }
        }

        // 6. Verify cart is empty after successful checkout
        mockMvc.get("/api/v1/cart") {
            header("Authorization", "Bearer $accessToken")
        }.andExpect {
            status { isOk() }
            jsonPath("$.totalItems") { value(0) }
        }
    }
}
