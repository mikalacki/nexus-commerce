import SwiftUI

public struct OrdersSheet: View {
    @EnvironmentObject private var viewModel: StoreViewModel

    public init() {}

    public var body: some View {
        NavigationStack {
            List {
                if viewModel.orders.isEmpty {
                    ContentUnavailableView("No Orders", systemImage: "shippingbox", description: Text("Your past orders will appear here."))
                } else {
                    ForEach(viewModel.orders, id: \.id) { order in
                        VStack(alignment: .leading, spacing: 4) {
                            HStack {
                                Text("#\(order.orderNumber)").font(.headline)
                                Spacer()
                                Text(order.status.uppercased())
                                    .font(.caption).bold()
                                    .padding(4)
                                    .background(Color.blue.opacity(0.12), in: Capsule())
                            }
                            HStack {
                                if let date = order.createdAt {
                                    Text(date.formatted(date: .abbreviated, time: .shortened))
                                        .foregroundStyle(.secondary)
                                }
                                Spacer()
                                if let total = order.totalAmount { Text(total.eurFormatted).bold() }
                            }
                        }
                        .padding(.vertical, 6)
                    }
                }
            }
            .navigationTitle("Orders")
            .task { await viewModel.loadOrders() }
        }
    }
}

#Preview { OrdersSheet().environmentObject(StoreViewModel()) }
