import Foundation

public enum APIError: LocalizedError {
    case invalidURL
    case encodingFailed
    case decodingFailed
    case unauthorized
    case forbidden
    case notFound
    case conflict(String)
    case server(Int)
    case transport(Error)
    case unknown

    public var errorDescription: String? {
        switch self {
        case .invalidURL: return "Invalid URL"
        case .encodingFailed: return "Failed to encode request"
        case .decodingFailed: return "Failed to decode server response"
        case .unauthorized: return "Please sign in to continue."
        case .forbidden: return "You don't have permission to perform this action."
        case .notFound: return "Resource not found."
        case .conflict(let msg): return msg
        case .server(let code): return "Server error (\(code))."
        case .transport(let error): return error.localizedDescription
        case .unknown: return "An unknown error occurred."
        }
    }
}

public final class APIClient {
    public static let shared = APIClient(auth: DefaultAuthStore())

    private let baseURL = URL(string: "http://localhost:8080/api/v1/")!
    private let session: URLSession
    private let jsonDecoder: JSONDecoder
    private let jsonEncoder: JSONEncoder
    private let auth: AuthStore

    public init(session: URLSession = .shared, auth: AuthStore = DefaultAuthStore()) {
        self.session = session
        self.auth = auth
        self.jsonDecoder = JSONDecoder()
        self.jsonDecoder.dateDecodingStrategy = .iso8601
        self.jsonEncoder = JSONEncoder()
        self.jsonEncoder.dateEncodingStrategy = .iso8601
    }

    private func makeRequest(path: String, method: String = "GET", query: [URLQueryItem] = [], headers: [String: String] = [:], body: Encodable? = nil) throws -> URLRequest {
        guard var components = URLComponents(url: baseURL.appendingPathComponent(path), resolvingAgainstBaseURL: false) else {
            throw APIError.invalidURL
        }
        if !query.isEmpty { components.queryItems = query }
        guard let url = components.url else { throw APIError.invalidURL }
        var request = URLRequest(url: url)
        request.httpMethod = method
        request.setValue("application/json", forHTTPHeaderField: "Accept")
        request.setValue("application/json", forHTTPHeaderField: "Content-Type")
        if let token = auth.accessToken, !token.isEmpty {
            request.setValue("Bearer \(token)", forHTTPHeaderField: "Authorization")
        }
        headers.forEach { request.setValue($0.value, forHTTPHeaderField: $0.key) }
        if let body = body {
            do {
                request.httpBody = try jsonEncoder.encode(AnyEncodable(body))
            } catch {
                throw APIError.encodingFailed
            }
        }
        return request
    }

    private func send<T: Decodable>(_ request: URLRequest, as type: T.Type) async throws -> T {
        do {
            let (data, response) = try await session.data(for: request)
            guard let http = response as? HTTPURLResponse else { throw APIError.unknown }
            switch http.statusCode {
            case 200...299:
                do {
                    return try jsonDecoder.decode(T.self, from: data)
                } catch {
                    throw APIError.decodingFailed
                }
            case 401: throw APIError.unauthorized
            case 403: throw APIError.forbidden
            case 404: throw APIError.notFound
            case 409:
                // Interpret conflict as stock updated message
                let message = (try? JSONSerialization.jsonObject(with: data) as? [String: Any])?["message"] as? String ?? "Stock changed due to another transaction. Please refresh and try again."
                throw APIError.conflict(message)
            case 500...599:
                throw APIError.server(http.statusCode)
            default:
                throw APIError.unknown
            }
        } catch let error as APIError {
            throw error
        } catch {
            throw APIError.transport(error)
        }
    }

    // MARK: - Endpoints

    public func getProducts(page: Int = 0, size: Int = 50) async throws -> ProductPageResponse {
        let req = try makeRequest(path: "products", query: [
            URLQueryItem(name: "page", value: String(page)),
            URLQueryItem(name: "size", value: String(size))
        ])
        return try await send(req, as: ProductPageResponse.self)
    }

    public func login(email: String, password: String) async throws -> AuthResponse {
        let body = LoginRequest(email: email, password: password)
        let req = try makeRequest(path: "auth/login", method: "POST", body: body)
        return try await send(req, as: AuthResponse.self)
    }

    public func register(email: String, password: String, fullName: String) async throws -> AuthResponse {
        let body = RegisterRequest(email: email, password: password, fullName: fullName)
        let req = try makeRequest(path: "auth/register", method: "POST", body: body)
        return try await send(req, as: AuthResponse.self)
    }

    public func getCart() async throws -> CartResponse {
        let req = try makeRequest(path: "cart")
        return try await send(req, as: CartResponse.self)
    }

    public func addToCart(productId: String, quantity: Int = 1) async throws -> CartResponse {
        let body = AddToCartRequest(productId: productId, quantity: quantity)
        let req = try makeRequest(path: "cart/items", method: "POST", body: body)
        return try await send(req, as: CartResponse.self)
    }

    public func removeFromCart(productId: String) async throws -> CartResponse {
        let req = try makeRequest(path: "cart/items/\(productId)", method: "DELETE")
        return try await send(req, as: CartResponse.self)
    }

    public func checkout(address: ShippingAddress) async throws -> OrderResponse {
        let idempotency = "ios-\(UUID().uuidString)"
        let body = CheckoutRequest(shippingAddress: address)
        let req = try makeRequest(path: "orders/checkout", method: "POST", headers: ["Idempotency-Key": idempotency], body: body)
        return try await send(req, as: OrderResponse.self)
    }

    public func getOrders() async throws -> [OrderResponse] {
        let req = try makeRequest(path: "orders")
        // Try decoding either array or wrapper
        do {
            return try await send(req, as: [OrderResponse].self)
        } catch APIError.decodingFailed {
            let (data, response) = try await session.data(for: req)
            guard let http = response as? HTTPURLResponse, 200...299 ~= http.statusCode else { throw APIError.unknown }
            do {
                let wrapper = try jsonDecoder.decode(OrdersWrapper.self, from: data)
                return wrapper.items
            } catch {
                throw APIError.decodingFailed
            }
        }
    }
}

// Helper to encode generic Encodable without concrete type
private struct AnyEncodable: Encodable {
    private let _encode: (Encoder) throws -> Void
    init(_ wrapped: Encodable) { self._encode = wrapped.encode }
    func encode(to encoder: Encoder) throws { try _encode(encoder) }
}
