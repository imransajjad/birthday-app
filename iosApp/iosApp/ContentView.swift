import SwiftUI
import shared

struct ContentView: View {
    @StateObject private var appState = AppState()
    
    var body: some View {
        TabView {
            HomeView()
                .tabItem {
                    Image(systemName: "house")
                    Text("Home")
                }
                .environmentObject(appState)
            
            FriendsView()
                .tabItem {
                    Image(systemName: "person.2")
                    Text("Friends")
                }
                .environmentObject(appState)
            
            WishlistsView()
                .tabItem {
                    Image(systemName: "list.bullet")
                    Text("My Lists")
                }
                .environmentObject(appState)
        }
    }
}

class AppState: ObservableObject {
    let app = WishlistApp()
    @Published var currentUser: User?
    
    init() {
        // Create demo user
        Task {
            do {
                let user = try await app.createUser(
                    username: "demo_user",
                    email: "demo@example.com",
                    displayName: "Demo User"
                )
                DispatchQueue.main.async {
                    self.currentUser = user
                }
            } catch {
                print("Error creating user: \(error)")
            }
        }
    }
}

struct ContentView_Previews: PreviewProvider {
    static var previews: some View {
        ContentView()
    }
}