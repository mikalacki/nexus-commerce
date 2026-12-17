import Foundation
import SwiftUI
import Combine

@MainActor
public final class StoreViewModel: ObservableObject {
    // Dependencies
    private let api: APIClient
    private let auth: AuthStore

    // Published state
    @Published public private(set) var products: [Product] = []
    @Published public var searchText: String = ""
    @Published public var selectedCategory: String = "All"
    @Published public private(set) var cart: CartResponse? = nil
    @Published public private(set) var orders: [OrderResponse] = []
    @Published public private(set) var isAuthenticated: Bool = false
    @Published public private(set) var userName: String? = nil
    @Published public private(set) var isLoading: Bool = false
    @Published public var errorMessage: String? = nil
    @Published public private(set) var confirmedOrder: OrderResponse? = nil

    public init(api: APIClient = APIClient.shared, auth: AuthStore = DefaultAuthStore()) {
        self.api = api
        self.auth = auth
        self.isAuthenticated = auth.isAuthenticated
        self.userName = auth.userName
    }

    // Derived data
    public var categories: [String] {
        let names = Set(products.compactMap { $0.categoryName }).sorted()
        return ["All"] + names
    }

    public var filteredProducts: [Product] {
        products.filter { product in
            let matchesCategory = selectedCategory == "All" || product.categoryName == selectedCategory
            if searchText.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty {
                return matchesCategory
            }
            let term = searchText.lowercased()
            return matchesCategory && (
                product.name.lowercased().contains(term) ||
                product.description.lowercased().contains(term)
            )
        }
    }

    // MARK: - Actions
    public func loadProducts() async {
        await runLoading {
            self.products = try await self.api.getProducts(page: 0, size: 50).items
        }
    }

    public func loadCart() async {
        guard isAuthenticated else { return }
        await runLoading {
            self.cart = try await self.api.getCart()
        }
    }

    public func login(email: String, password: String) async {
        await runLoading {
            let authResp = try await self.api.login(email: email, password: password)
            self.auth.accessToken = authResp.accessToken
            self.auth.userEmail = authResp.email
            self.auth.userName = authResp.fullName
            self.userName = authResp.fullName
            self.isAuthenticated = true
            self.errorMessage = nil
            self.cart = try? await self.api.getCart()
        }
    }

    public func register(email: String, password: String, fullName: String) async {
        await runLoading {
            let authResp = try await self.api.register(email: email, password: password, fullName: fullName)
            self.auth.accessToken = authResp.accessToken
            self.auth.userEmail = authResp.email
            self.auth.userName = authResp.fullName
            self.userName = authResp.fullName
            self.isAuthenticated = true
            self.errorMessage = nil
            self.cart = try? await self.api.getCart()
        }
    }

    public func logout() {
        self.auth.clear()
        isAuthenticated = false
        userName = nil
        cart = nil
        confirmedOrder = nil
    }

    public func addToCart(productId: String) async {
        guard isAuthenticated else { return }
        await runLoading {
            self.cart = try await self.api.addToCart(productId: productId, quantity: 1)
        }
    }

    public func removeFromCart(productId: String) async {
        guard isAuthenticated else { return }
        await runLoading {
            self.cart = try await self.api.removeFromCart(productId: productId)
        }
    }

    public func checkout(address: ShippingAddress) async {
        guard isAuthenticated else { return }
        await runLoading {
            let order = try await self.api.checkout(address: address)
            self.confirmedOrder = order
            // Refresh cart and products after checkout
            self.cart = try? await self.api.getCart()
            self.products = try await self.api.getProducts(page: 0, size: 50).items
        }
    }

    public func loadOrders() async {
        guard isAuthenticated else { return }
        await runLoading {
            self.orders = try await self.api.getOrders()
        }
    }

    // MARK: - Helpers
    private func runLoading(_ work: @escaping () async throws -> Void) async {
        isLoading = true
        defer { isLoading = false }
        do {
            try await work()
        } catch let apiError as APIError {
            self.errorMessage = apiError.errorDescription
        } catch {
            self.errorMessage = error.localizedDescription
        }
    }
}
