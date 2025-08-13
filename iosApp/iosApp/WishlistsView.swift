import SwiftUI
import shared

struct WishlistsView: View {
    @EnvironmentObject var appState: AppState
    @State private var wishlists: [Wishlist] = []
    
    var body: some View {
        NavigationView {
            VStack {
                if wishlists.isEmpty {
                    VStack(spacing: 12) {
                        Image(systemName: "list.bullet")
                            .font(.system(size: 48))
                            .foregroundColor(.secondary)
                        
                        Text("No wishlists yet")
                            .font(.title3)
                            .fontWeight(.medium)
                        
                        Text("Create your first wishlist!")
                            .font(.body)
                            .foregroundColor(.secondary)
                            .multilineTextAlignment(.center)
                    }
                    .frame(maxWidth: .infinity, maxHeight: .infinity)
                    .padding()
                } else {
                    ScrollView {
                        LazyVStack(spacing: 12) {
                            ForEach(wishlists, id: \.id) { wishlist in
                                NavigationLink(destination: WishlistDetailView(wishlist: wishlist)) {
                                    WishlistCard(wishlist: wishlist)
                                }
                                .buttonStyle(PlainButtonStyle())
                            }
                        }
                        .padding(.horizontal)
                    }
                }
            }
            .navigationTitle("My Wishlists")
            .toolbar {
                ToolbarItem(placement: .navigationBarTrailing) {
                    NavigationLink(destination: CreateWishlistView()) {
                        Image(systemName: "plus")
                    }
                }
            }
            .onAppear {
                loadWishlists()
            }
        }
    }
    
    private func loadWishlists() {
        guard let currentUser = appState.currentUser else { return }
        
        Task {
            do {
                let result = try await appState.app.getWishlistsForUser(userId: currentUser.id)
                DispatchQueue.main.async {
                    self.wishlists = result
                }
            } catch {
                print("Error loading wishlists: \(error)")
            }
        }
    }
}

struct WishlistCard: View {
    let wishlist: Wishlist
    
    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            HStack {
                VStack(alignment: .leading, spacing: 4) {
                    Text(wishlist.title)
                        .font(.headline)
                    
                    HStack {
                        Text(wishlist.type.name.capitalized)
                        Text("•")
                        Text(DateUtils().formatEventDate(eventDate: wishlist.eventDate))
                    }
                    .font(.caption)
                    .foregroundColor(.secondary)
                }
                
                Spacer()
                
                Image(systemName: wishlist.type == .birthday ? "birthday.cake" : "star")
                    .foregroundColor(.accentColor)
                    .font(.title2)
            }
            
            if let description = wishlist.description {
                Text(description)
                    .font(.body)
                    .foregroundColor(.secondary)
                    .lineLimit(2)
            }
        }
        .padding()
        .background(Color(.systemGray6))
        .cornerRadius(12)
    }
}

struct WishlistDetailView: View {
    let wishlist: Wishlist
    @EnvironmentObject var appState: AppState
    @State private var items: [WishlistItem] = []
    @State private var showingAddItem = false
    
    private var isOwner: Bool {
        wishlist.userId == appState.currentUser?.id
    }
    
    private var canMarkPurchased: Bool {
        !isOwner && !DateUtils().isEventPassed(eventDate: wishlist.eventDate)
    }
    
    var body: some View {
        VStack(alignment: .leading, spacing: 16) {
            // Wishlist Info
            VStack(alignment: .leading, spacing: 8) {
                Text(DateUtils().formatEventDate(eventDate: wishlist.eventDate))
                    .font(.title2)
                    .fontWeight(.semibold)
                
                if let description = wishlist.description {
                    Text(description)
                        .font(.body)
                        .foregroundColor(.secondary)
                }
            }
            .padding()
            .background(Color(.systemGray6))
            .cornerRadius(12)
            
            // Items Section
            Text("Items")
                .font(.headline)
                .padding(.horizontal)
            
            if items.isEmpty {
                VStack(spacing: 12) {
                    Image(systemName: "gift")
                        .font(.system(size: 32))
                        .foregroundColor(.secondary)
                    
                    Text("No items in this wishlist yet")
                        .font(.body)
                        .foregroundColor(.secondary)
                }
                .frame(maxWidth: .infinity, maxHeight: .infinity)
                .padding()
            } else {
                ScrollView {
                    LazyVStack(spacing: 8) {
                        ForEach(items, id: \.id) { item in
                            WishlistItemCard(
                                item: item,
                                canMarkPurchased: canMarkPurchased
                            ) {
                                markItemAsPurchased(item)
                            }
                        }
                    }
                    .padding(.horizontal)
                }
            }
            
            Spacer()
        }
        .navigationTitle(wishlist.title)
        .navigationBarTitleDisplayMode(.large)
        .toolbar {
            if isOwner {
                ToolbarItem(placement: .navigationBarTrailing) {
                    Button("Add Item") {
                        showingAddItem = true
                    }
                }
            }
        }
        .sheet(isPresented: $showingAddItem) {
            AddItemView(wishlistId: wishlist.id) {
                loadItems()
            }
        }
        .onAppear {
            loadItems()
        }
    }
    
    private func loadItems() {
        guard let currentUser = appState.currentUser else { return }
        
        Task {
            do {
                let result = try await appState.app.getWishlistItems(
                    wishlistId: wishlist.id,
                    currentUserId: currentUser.id
                )
                DispatchQueue.main.async {
                    self.items = result
                }
            } catch {
                print("Error loading items: \(error)")
            }
        }
    }
    
    private func markItemAsPurchased(_ item: WishlistItem) {
        guard let currentUser = appState.currentUser else { return }
        
        Task {
            do {
                _ = try await appState.app.markItemAsPurchased(
                    itemId: item.id,
                    purchasedByUserId: currentUser.id
                )
                loadItems()
            } catch {
                print("Error marking item as purchased: \(error)")
            }
        }
    }
}

struct WishlistItemCard: View {
    let item: WishlistItem
    let canMarkPurchased: Bool
    let onMarkPurchased: () -> Void
    
    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            HStack(alignment: .top) {
                VStack(alignment: .leading, spacing: 4) {
                    Text(item.title)
                        .font(.headline)
                    
                    if let description = item.description {
                        Text(description)
                            .font(.body)
                            .foregroundColor(.secondary)
                    }
                    
                    if let price = item.price {
                        Text("$\(String(format: "%.2f", price.doubleValue))")
                            .font(.caption)
                            .fontWeight(.semibold)
                            .foregroundColor(.accentColor)
                    }
                }
                
                Spacer()
                
                VStack(alignment: .trailing, spacing: 4) {
                    if item.isMarkedAsPurchased {
                        VStack(spacing: 2) {
                            Image(systemName: "checkmark.circle.fill")
                                .foregroundColor(.green)
                                .font(.title2)
                            Text("Purchased")
                                .font(.caption)
                                .foregroundColor(.green)
                        }
                    } else if canMarkPurchased {
                        Button("Mark Purchased") {
                            onMarkPurchased()
                        }
                        .buttonStyle(.borderedProminent)
                        .controlSize(.small)
                    }
                }
            }
        }
        .padding()
        .background(Color(.systemGray6))
        .cornerRadius(12)
    }
}

struct AddItemView: View {
    let wishlistId: String
    let onItemAdded: () -> Void
    
    @EnvironmentObject var appState: AppState
    @Environment(\.dismiss) private var dismiss
    @State private var title = ""
    @State private var description = ""
    @State private var priceText = ""
    @State private var url = ""
    @State private var priority = ItemPriority.medium
    
    var body: some View {
        NavigationView {
            Form {
                Section("Item Details") {
                    TextField("Item Title", text: $title)
                    TextField("Description (Optional)", text: $description, axis: .vertical)
                        .lineLimit(3)
                }
                
                Section("Additional Info") {
                    TextField("Price (Optional)", text: $priceText)
                        .keyboardType(.decimalPad)
                    TextField("URL (Optional)", text: $url)
                        .keyboardType(.URL)
                        .autocapitalization(.none)
                }
                
                Section("Priority") {
                    Picker("Priority", selection: $priority) {
                        Text("Low").tag(ItemPriority.low)
                        Text("Medium").tag(ItemPriority.medium)
                        Text("High").tag(ItemPriority.high)
                    }
                    .pickerStyle(.segmented)
                }
            }
            .navigationTitle("Add Item")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .navigationBarLeading) {
                    Button("Cancel") {
                        dismiss()
                    }
                }
                
                ToolbarItem(placement: .navigationBarTrailing) {
                    Button("Add") {
                        addItem()
                    }
                    .disabled(title.isEmpty)
                }
            }
        }
    }
    
    private func addItem() {
        let price = Double(priceText)
        
        Task {
            do {
                _ = try await appState.app.addItemToWishlist(
                    wishlistId: wishlistId,
                    title: title,
                    description: description.isEmpty ? nil : description,
                    price: price?.kotlinDouble,
                    url: url.isEmpty ? nil : url,
                    priority: priority
                )
                
                DispatchQueue.main.async {
                    self.onItemAdded()
                    self.dismiss()
                }
            } catch {
                print("Error adding item: \(error)")
            }
        }
    }
}

extension Double {
    var kotlinDouble: KotlinDouble {
        return KotlinDouble(double: self)
    }
}