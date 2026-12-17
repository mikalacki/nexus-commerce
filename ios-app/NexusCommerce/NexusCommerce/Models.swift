import Foundation

// MARK: - Core Models

public struct ProductPageResponse: Codable, Hashable {
    public let items: [Product]
    public let totalElements: Int
    public let totalPages: Int
    public let page: Int
}

public struct Product: Codable, Identifiable, Hashable {
    public let id: String
    public let name: String
    public let description: String
    public let price: Double
    public let stockQuantity: Int
    public let categoryName: String?

    public var inStock: Bool { stockQuantity > 0 }
}

public struct LoginRequest: Codable {
    public let email: String
    public let password: String
}

public struct RegisterRequest: Codable {
    public let email: String
    public let password: String
    public let fullName: String
}

public struct AuthResponse: Codable {
    public let accessToken: String
    public let email: String?
    public let fullName: String?
}

public struct CartResponse: Codable, Hashable {
    public let items: [CartItem]
    public let totalItems: Int
    public let totalAmount: Double
}

public struct CartItem: Codable, Identifiable, Hashable {
    public var id: String { productId }
    public let productId: String
    public let productName: String
    public let unitPrice: Double
    public let quantity: Int
    public let subtotal: Double
}

public struct AddToCartRequest: Codable {
    public let productId: String
    public let quantity: Int

    public init(productId: String, quantity: Int = 1) {
        self.productId = productId
        self.quantity = quantity
    }
}

public struct ShippingAddress: Codable, Hashable {
    public let fullName: String
    public let street: String
    public let city: String
    public let postalCode: String
    public let country: String
    public let phone: String

    public init(fullName: String = "", street: String = "", city: String = "", postalCode: String = "", country: String = "RS", phone: String = "") {
        self.fullName = fullName
        self.street = street
        self.city = city
        self.postalCode = postalCode
        self.country = country
        self.phone = phone
    }
}

public struct CheckoutRequest: Codable {
    public let shippingAddress: ShippingAddress
}

public struct OrderResponse: Codable, Identifiable, Hashable {
    public var id: String { orderNumber }
    public let orderNumber: String
    public let status: String
    public let totalAmount: Double?
    public let createdAt: Date?

    enum CodingKeys: String, CodingKey {
        case orderNumber, status, totalAmount, createdAt
    }

    public init(orderNumber: String, status: String, totalAmount: Double?, createdAt: Date?) {
        self.orderNumber = orderNumber
        self.status = status
        self.totalAmount = totalAmount
        self.createdAt = createdAt
    }

    public init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        orderNumber = try container.decode(String.self, forKey: .orderNumber)
        status = try container.decode(String.self, forKey: .status)
        totalAmount = try container.decodeIfPresent(Double.self, forKey: .totalAmount)
        if let dateString = try container.decodeIfPresent(String.self, forKey: .createdAt) {
            let formatter = ISO8601DateFormatter()
            createdAt = formatter.date(from: dateString)
        } else {
            createdAt = nil
        }
    }

    public func encode(to encoder: Encoder) throws {
        var container = encoder.container(keyedBy: CodingKeys.self)
        try container.encode(orderNumber, forKey: .orderNumber)
        try container.encode(status, forKey: .status)
        try container.encodeIfPresent(totalAmount, forKey: .totalAmount)
        if let date = createdAt {
            let formatter = ISO8601DateFormatter()
            let dateString = formatter.string(from: date)
            try container.encode(dateString, forKey: .createdAt)
        }
    }
}

// Some backends return {"items": [...]} for orders
public struct OrdersWrapper: Codable {
    public let items: [OrderResponse]
}

// MARK: - UI Helpers

public extension Double {
    var eurFormatted: String {
        let formatter = NumberFormatter()
        formatter.numberStyle = .currency
        formatter.currencyCode = "EUR"
        formatter.maximumFractionDigits = 2
        return formatter.string(from: NSNumber(value: self)) ?? "€\(self)"
    }
}
