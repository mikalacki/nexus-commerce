import SwiftUI

public struct CartSheet: View {
    @EnvironmentObject private var viewModel: StoreViewModel
    @State private var address: ShippingAddress = .init()

    public init() {}

    public var body: some View {
        NavigationStack {
            VStack(spacing: 0) {
                List {
                    Section("Items") {
                        if let items = viewModel.cart?.items, !items.isEmpty {
                            ForEach(items, id: \.id) { item in
                                HStack {
                                    VStack(alignment: .leading) {
                                        Text(item.productName).font(.headline)
                                        Text("\(item.quantity) × \(item.unitPrice.eurFormatted)")
                                            .font(.subheadline).foregroundStyle(.secondary)
                                    }
                                    Spacer()
                                    Text(item.subtotal.eurFormatted).bold()
                                }
                                .swipeActions {
                                    Button(role: .destructive) { Task { await viewModel.removeFromCart(productId: item.productId) } } label: { Label("Remove", systemImage: "trash") }
                                }
                            }
                        } else {
                            Text("Your cart is empty.").foregroundStyle(.secondary)
                        }
                    }

                    Section("Shipping Address") {
                        TextField("Full name", text: Binding(get: { address.fullName }, set: { address = .init(fullName: $0, street: address.street, city: address.city, postalCode: address.postalCode, country: address.country, phone: address.phone) }))
                        TextField("Street", text: Binding(get: { address.street }, set: { address = .init(fullName: address.fullName, street: $0, city: address.city, postalCode: address.postalCode, country: address.country, phone: address.phone) }))
                        TextField("City", text: Binding(get: { address.city }, set: { address = .init(fullName: address.fullName, street: address.street, city: $0, postalCode: address.postalCode, country: address.country, phone: address.phone) }))
                        TextField("Postal Code", text: Binding(get: { address.postalCode }, set: { address = .init(fullName: address.fullName, street: address.street, city: address.city, postalCode: $0, country: address.country, phone: address.phone) }))
                        TextField("Country", text: Binding(get: { address.country }, set: { address = .init(fullName: address.fullName, street: address.street, city: address.city, postalCode: address.postalCode, country: $0, phone: address.phone) }))
                        TextField("Phone", text: Binding(get: { address.phone }, set: { address = .init(fullName: address.fullName, street: address.street, city: address.city, postalCode: address.postalCode, country: address.country, phone: $0) }))
                    }

                    if let total = viewModel.cart?.totalAmount {
                        Section {
                            HStack {
                                Text("Total").bold()
                                Spacer()
                                Text(total.eurFormatted).bold()
                            }
                        }
                    }
                }

                VStack(spacing: 8) {
                    if let order = viewModel.confirmedOrder {
                        VStack(spacing: 6) {
                            Text("Order Confirmed")
                                .font(.headline)
                            Text("#\(order.orderNumber) — \(order.status)")
                                .font(.subheadline)
                                .foregroundStyle(.secondary)
                        }
                        .frame(maxWidth: .infinity)
                        .padding()
                        .background(Color.green.opacity(0.15), in: RoundedRectangle(cornerRadius: 12))
                        .padding(.horizontal)
                    }

                    Button {
                        Task { await viewModel.checkout(address: address) }
                    } label: {
                        if viewModel.isLoading {
                            ProgressView().frame(maxWidth: .infinity)
                        } else {
                            Text("Place Order").frame(maxWidth: .infinity)
                        }
                    }
                    .buttonStyle(.borderedProminent)
                    .disabled(viewModel.cart?.totalItems == 0 || viewModel.isLoading)
                }
                .padding()
            }
            .navigationTitle("Cart")
        }
    }
}

#Preview { CartSheet().environmentObject(StoreViewModel()) }
