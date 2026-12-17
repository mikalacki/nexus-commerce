//
//  ContentView.swift
//  NexusCommerce
//
//  Created by Milos Mikalacki on 17. 12. 2026..
//

import SwiftUI

struct ContentView: View {
    @StateObject private var viewModel = StoreViewModel()

    var body: some View {
        NavigationStack {
            CatalogView()
                .environmentObject(viewModel)
        }
    }
}

#Preview {
    ContentView()
}
