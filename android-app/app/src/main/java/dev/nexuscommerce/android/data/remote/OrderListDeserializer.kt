package dev.nexuscommerce.android.data.remote

import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import dev.nexuscommerce.android.data.model.OrderResponse
import java.lang.reflect.Type

class OrderListDeserializer : JsonDeserializer<List<OrderResponse>> {
    override fun deserialize(
        json: JsonElement?,
        typeOfT: Type?,
        context: JsonDeserializationContext?
    ): List<OrderResponse> {
        if (json == null || json.isJsonNull) return emptyList()
        val list = mutableListOf<OrderResponse>()

        if (json.isJsonArray) {
            json.asJsonArray.forEach { element ->
                context?.deserialize<OrderResponse>(element, OrderResponse::class.java)?.let {
                    list.add(it)
                }
            }
        } else if (json.isJsonObject) {
            val obj = json.asJsonObject
            val arrayElement = obj.get("items") ?: obj.get("content") ?: obj.get("orders") ?: obj.get("data")
            if (arrayElement != null && arrayElement.isJsonArray) {
                arrayElement.asJsonArray.forEach { element ->
                    context?.deserialize<OrderResponse>(element, OrderResponse::class.java)?.let {
                        list.add(it)
                    }
                }
            }
        }
        return list
    }
}
