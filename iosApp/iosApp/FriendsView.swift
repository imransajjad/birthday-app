import SwiftUI
import shared

struct FriendsView: View {
    @EnvironmentObject var appState: AppState
    @State private var friends: [User] = []
    @State private var friendRequests: [FriendRequest] = []
    @State private var showingAddFriend = false
    
    var body: some View {
        NavigationView {
            VStack(alignment: .leading, spacing: 16) {
                // Friend Requests Section
                if !friendRequests.isEmpty {
                    Text("Friend Requests")
                        .font(.headline)
                        .padding(.horizontal)
                    
                    ScrollView {
                        LazyVStack(spacing: 8) {
                            ForEach(friendRequests, id: \.id) { request in
                                FriendRequestCard(request: request) {
                                    acceptFriendRequest(request)
                                } onDecline: {
                                    // Handle decline
                                }
                            }
                        }
                        .padding(.horizontal)
                    }
                    .frame(maxHeight: 200)
                }
                
                // Friends List Section
                Text("My Friends")
                    .font(.headline)
                    .padding(.horizontal)
                
                if friends.isEmpty {
                    VStack(spacing: 12) {
                        Image(systemName: "person.2")
                            .font(.system(size: 48))
                            .foregroundColor(.secondary)
                        
                        Text("No friends yet")
                            .font(.title3)
                            .fontWeight(.medium)
                        
                        Text("Add friends to share wishlists!")
                            .font(.body)
                            .foregroundColor(.secondary)
                            .multilineTextAlignment(.center)
                    }
                    .frame(maxWidth: .infinity, maxHeight: .infinity)
                    .padding()
                } else {
                    ScrollView {
                        LazyVStack(spacing: 8) {
                            ForEach(friends, id: \.id) { friend in
                                FriendCard(friend: friend)
                            }
                        }
                        .padding(.horizontal)
                    }
                }
                
                Spacer()
            }
            .navigationTitle("Friends")
            .toolbar {
                ToolbarItem(placement: .navigationBarTrailing) {
                    Button("Add Friend") {
                        showingAddFriend = true
                    }
                }
            }
            .sheet(isPresented: $showingAddFriend) {
                AddFriendView { username in
                    addFriend(username: username)
                }
            }
            .onAppear {
                loadFriendsData()
            }
        }
    }
    
    private func loadFriendsData() {
        guard let currentUser = appState.currentUser else { return }
        
        Task {
            do {
                let friendsResult = try await appState.app.getFriends(userId: currentUser.id)
                let requestsResult = try await appState.app.getFriendRequests(userId: currentUser.id)
                
                DispatchQueue.main.async {
                    self.friends = friendsResult
                    self.friendRequests = requestsResult
                }
            } catch {
                print("Error loading friends data: \(error)")
            }
        }
    }
    
    private func acceptFriendRequest(_ request: FriendRequest) {
        Task {
            do {
                _ = try await appState.app.acceptFriendRequest(requestId: request.id)
                loadFriendsData()
            } catch {
                print("Error accepting friend request: \(error)")
            }
        }
    }
    
    private func addFriend(username: String) {
        guard let currentUser = appState.currentUser else { return }
        
        Task {
            do {
                let searchResults = try await appState.app.searchUsers(query: username)
                if let foundUser = searchResults.first {
                    _ = try await appState.app.sendFriendRequest(
                        fromUserId: currentUser.id,
                        toUserId: foundUser.id
                    )
                }
            } catch {
                print("Error adding friend: \(error)")
            }
        }
    }
}

struct FriendRequestCard: View {
    let request: FriendRequest
    let onAccept: () -> Void
    let onDecline: () -> Void
    
    var body: some View {
        HStack {
            VStack(alignment: .leading, spacing: 4) {
                Text("Friend Request")
                    .font(.headline)
                Text("From: \(request.fromUserId)")
                    .font(.caption)
                    .foregroundColor(.secondary)
            }
            
            Spacer()
            
            HStack(spacing: 8) {
                Button("Decline", action: onDecline)
                    .buttonStyle(.bordered)
                
                Button("Accept", action: onAccept)
                    .buttonStyle(.borderedProminent)
            }
        }
        .padding()
        .background(Color(.systemGray6))
        .cornerRadius(12)
    }
}

struct FriendCard: View {
    let friend: User
    
    var body: some View {
        HStack(spacing: 12) {
            Image(systemName: "person.circle")
                .font(.system(size: 40))
                .foregroundColor(.accentColor)
            
            VStack(alignment: .leading, spacing: 2) {
                Text(friend.displayName)
                    .font(.headline)
                Text("@\(friend.username)")
                    .font(.caption)
                    .foregroundColor(.secondary)
            }
            
            Spacer()
        }
        .padding()
        .background(Color(.systemGray6))
        .cornerRadius(12)
    }
}

struct AddFriendView: View {
    @Environment(\.dismiss) private var dismiss
    @State private var username = ""
    let onAddFriend: (String) -> Void
    
    var body: some View {
        NavigationView {
            VStack(spacing: 20) {
                Text("Add Friend")
                    .font(.title2)
                    .fontWeight(.semibold)
                
                Text("Enter username to send friend request:")
                    .font(.body)
                    .foregroundColor(.secondary)
                
                TextField("Username", text: $username)
                    .textFieldStyle(.roundedBorder)
                    .autocapitalization(.none)
                
                Button("Send Request") {
                    onAddFriend(username)
                    dismiss()
                }
                .buttonStyle(.borderedProminent)
                .disabled(username.isEmpty)
                
                Spacer()
            }
            .padding()
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .navigationBarLeading) {
                    Button("Cancel") {
                        dismiss()
                    }
                }
            }
        }
    }
}