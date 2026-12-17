import Foundation

public protocol AuthStore: AnyObject {
    var accessToken: String? { get set }
    var userEmail: String? { get set }
    var userName: String? { get set }
    func clear()
    var isAuthenticated: Bool { get }
}

public final class DefaultAuthStore: AuthStore {
    private let defaults: UserDefaults
    private enum Keys {
        static let accessToken = "auth.accessToken"
        static let userEmail = "auth.userEmail"
        static let userName = "auth.userName"
    }

    public init(defaults: UserDefaults = .standard) {
        self.defaults = defaults
    }

    public var accessToken: String? {
        get { defaults.string(forKey: Keys.accessToken) }
        set { defaults.set(newValue, forKey: Keys.accessToken) }
    }

    public var userEmail: String? {
        get { defaults.string(forKey: Keys.userEmail) }
        set { defaults.set(newValue, forKey: Keys.userEmail) }
    }

    public var userName: String? {
        get { defaults.string(forKey: Keys.userName) }
        set { defaults.set(newValue, forKey: Keys.userName) }
    }

    public var isAuthenticated: Bool { accessToken?.isEmpty == false }

    public func clear() {
        defaults.removeObject(forKey: Keys.accessToken)
        defaults.removeObject(forKey: Keys.userEmail)
        defaults.removeObject(forKey: Keys.userName)
    }
}
