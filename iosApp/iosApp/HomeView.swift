import SwiftUI
import shared

struct HomeView: View {
    @EnvironmentObject var appState: AppState
    @State private var friendsWishlists: [(User, [Wishlist])] = []
    
    var body: some View {
        NavigationView {
            VStack(alignment: .leading, spacing: 16) {
                if let user = appState.currentUser {
                    Text("Welcome, \(user.displayName)!")
                        .font(.title2)
                        .fontWeight(.semibold)
                        .padding(.horizontal)
                }
                
                Text("Friends' Wishlists")
                    .font(.headline)
                    .padding(.horizontal)
                
                if friendsWishlists.isEmpty {
                    VStack(spacing: 12) {
                        Image(systemName: "person.2")
                            .font(.system(size: 48))
                            .foregroundColor(.secondary)
                        
                        Text("No friends' wishlists yet")
                            .font(.title3)
                            .fontWeight(.medium)
                        
                        Text("Add friends to see their wishlists!")
                            .font(.body)
                            .foregroundColor(.secondary)
                            .multilineTextAlignment(.center)
                    }
                    .frame(maxWidth: .infinity, maxHeight: .infinity)
                    .padding()
                } else {
                    ScrollView {
                        LazyVStack(spacing: 12) {
                            ForEach(friendsWishlists, id: \.0.id) { friend, wishlists in
                                FriendWishlistCard(friend: friend, wishlists: wishlists)
                            }
                        }
                        .padding(.horizontal)
                    }
                }
                
                Spacer()
            }
            .navigationTitle("WishList")
            .toolbar {
                ToolbarItem(placement: .navigationBarTrailing) {
                    NavigationLink(destination: CreateWishlistView()) {
                        Image(systemName: "plus")
                    }
                }
            }
            .onAppear {
                loadFriendsWishlists()
            }
        }
    }
    
    private func loadFriendsWishlists() {
        guard let currentUser = appState.currentUser else { return }
        
        Task {
            do {
                let result = try await appState.app.getFriendsWishlists(userId: currentUser.id)
                DispatchQueue.main.async {
                    self.friendsWishlists = result.map { ($0.first!, $0.second!) }
                }
            } catch {
                print("Error loading friends wishlists: \(error)")
            }
        }
    }
}

struct FriendWishlistCard: View {
    let friend: User
    let wishlists: [Wishlist]
    
    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            Text(friend.displayName)
                .font(.headline)
            
            ForEach(wishlists, id: \.id) { wishlist in
                NavigationLink(destination: WishlistDetailView(wishlist: wishlist)) {
                    HStack {
                        VStack(alignment: .leading, spacing: 4) {
                            Text(wishlist.title)
                                .font(.body)
                                .fontWeight(.medium)
                            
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
                        
                        Image(systemName: "chevron.right")
                            .font(.caption)
                            .foregroundColor(.secondary)
                    }
                    .padding(.vertical, 4)
                }
                .buttonStyle(PlainButtonStyle())
            }
        }
        .padding()
        .background(Color(.systemGray6))
        .cornerRadius(12)
    }
}