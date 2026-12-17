import SwiftUI

public struct CatalogView: View {
    @EnvironmentObject private var viewModel: StoreViewModel
    @State private var showAuth = false
    @State private var showCart = false
    @State private var showOrders = false

    private let grid = [GridItem(.adaptive(minimum: 165), spacing: 16)]

    public init() {}

    public var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 12) {
                categoryChips
                LazyVGrid(columns: grid, spacing: 16) {
                    ForEach(viewModel.filteredProducts, id: \.id) { product in
                        productCard(product)
                    }
                }
                .padding(.horizontal)
            }
        }
        .navigationTitle("Nexus Commerce")
        .searchable(text: $viewModel.searchText)
        .toolbar {
            ToolbarItemGroup(placement: {
#if os(iOS)
                .topBarTrailing
#else
                .automatic
#endif
            }()) {
                Button {
                    if viewModel.isAuthenticated { showOrders = true } else { showAuth = true }
                } label: {
                    Label("Orders", systemImage: "shippingbox")
                }

                Button {
                    if viewModel.isAuthenticated { showCart = true } else { showAuth = true }
                } label: {
                    ZStack(alignment: .topTrailing) {
                        Image(systemName: "cart")
                        if let count = viewModel.cart?.totalItems, count > 0 {
                            Text("\(count)")
                                .font(.caption2).bold()
                                .padding(3)
                                .background(Color.red, in: Circle())
                                .foregroundStyle(.white)
                                .offset(x: 8, y: -8)
                        }
                    }
                }

                Button {
                    if viewModel.isAuthenticated { viewModel.logout() } else { showAuth = true }
                } label: {
                    Label(viewModel.isAuthenticated ? "Logout" : "Sign In", systemImage: viewModel.isAuthenticated ? "person.crop.circle.badge.xmark" : "person.crop.circle")
                }
            }
        }
        .task { await viewModel.loadProducts() }
        .sheet(isPresented: $showAuth) { AuthSheet().environmentObject(viewModel) }
        .sheet(isPresented: $showCart) { CartSheet().environmentObject(viewModel) }
        .sheet(isPresented: $showOrders) { OrdersSheet().environmentObject(viewModel) }
        .overlay(alignment: .bottom) {
            if let message = viewModel.errorMessage {
                Text(message)
                    .font(.footnote)
                    .foregroundStyle(.white)
                    .padding(.horizontal, 12)
                    .padding(.vertical, 8)
                    .background(.red.opacity(0.9), in: Capsule())
                    .padding()
            }
        }
    }

    private var categoryChips: some View {
        ScrollView(.horizontal, showsIndicators: false) {
            HStack(spacing: 8) {
                ForEach(viewModel.categories, id: \.self) { category in
                    let selected = viewModel.selectedCategory == category
                    Button {
                        withAnimation(.snappy) { viewModel.selectedCategory = category }
                    } label: {
                        Text(category)
                            .font(.caption)
                            .padding(.horizontal, 10)
                            .padding(.vertical, 6)
                            .background(selected ? Color.accentColor : Color.gray.opacity(0.15), in: Capsule())
                            .foregroundStyle(selected ? .white : .primary)
                    }
                }
            }
            .padding(.horizontal)
        }
    }

    private func productCard(_ product: Product) -> some View {
        VStack(alignment: .leading, spacing: 8) {
            HStack {
                if let category = product.categoryName, !category.isEmpty {
                    Text(category.uppercased())
                        .font(.caption2).bold()
                        .padding(4)
                        .background(Color.blue.opacity(0.1), in: Capsule())
                }
                Spacer()
                Text(product.inStock ? "IN STOCK" : "SOLD OUT")
                    .font(.caption2).bold()
                    .padding(4)
                    .background(product.inStock ? Color.green.opacity(0.15) : Color.red.opacity(0.15), in: Capsule())
                    .foregroundStyle(product.inStock ? .green : .red)
            }
            Text(product.name)
                .font(.headline)
                .lineLimit(2)
            Text(product.description)
                .font(.subheadline)
                .foregroundStyle(.secondary)
                .lineLimit(3)
            Spacer(minLength: 0)
            HStack {
                Text(product.price.eurFormatted)
                    .font(.title3).bold()
                Spacer()
                Button {
                    if viewModel.isAuthenticated {
                        Task { await viewModel.addToCart(productId: product.id) }
                    } else {
                        showAuth = true
                    }
                } label: {
                    Text("Add")
                        .padding(.horizontal, 12)
                        .padding(.vertical, 8)
                        .background(Color.accentColor, in: Capsule())
                        .foregroundStyle(.white)
                }
                .disabled(!product.inStock)
                .opacity(product.inStock ? 1 : 0.6)
            }
        }
        .padding()
        .frame(maxWidth: .infinity, minHeight: 180)
        .background(.background, in: RoundedRectangle(cornerRadius: 12, style: .continuous))
        .shadow(color: .black.opacity(0.05), radius: 8, x: 0, y: 4)
    }
}

#Preview {
    NavigationStack { CatalogView().environmentObject(StoreViewModel()) }
}
