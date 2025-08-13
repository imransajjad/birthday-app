import data.*

interface AppRepository {
    // User operations
    suspend fun createUser(user: User): User
    suspend fun getUserById(id: String): User?
    suspend fun getUserByUsername(username: String): User?
    suspend fun searchUsers(query: String): List<User>
    
    // Friend operations
    suspend fun sendFriendRequest(request: FriendRequest): FriendRequest
    suspend fun getFriendRequests(userId: String): List<FriendRequest>
    suspend fun updateFriendRequest(request: FriendRequest): FriendRequest
    suspend fun createFriendship(friendship: Friendship): Friendship
    suspend fun getFriendships(userId: String): List<Friendship>
    
    // Wishlist operations
    suspend fun createWishlist(wishlist: Wishlist): Wishlist
    suspend fun getWishlistsForUser(userId: String): List<Wishlist>
    suspend fun getWishlistById(id: String): Wishlist?
    suspend fun updateWishlist(wishlist: Wishlist): Wishlist
    
    // Wishlist item operations
    suspend fun addWishlistItem(item: WishlistItem): WishlistItem
    suspend fun getWishlistItems(wishlistId: String): List<WishlistItem>
    suspend fun updateWishlistItem(item: WishlistItem): WishlistItem
    suspend fun deleteWishlistItem(itemId: String): Boolean
}

// In-memory implementation for demo purposes
class InMemoryAppRepository : AppRepository {
    private val users = mutableMapOf<String, User>()
    private val friendRequests = mutableListOf<FriendRequest>()
    private val friendships = mutableListOf<Friendship>()
    private val wishlists = mutableMapOf<String, Wishlist>()
    private val wishlistItems = mutableListOf<WishlistItem>()
    
    override suspend fun createUser(user: User): User {
        users[user.id] = user
        return user
    }
    
    override suspend fun getUserById(id: String): User? = users[id]
    
    override suspend fun getUserByUsername(username: String): User? {
        return users.values.find { it.username == username }
    }
    
    override suspend fun searchUsers(query: String): List<User> {
        return users.values.filter { 
            it.username.contains(query, ignoreCase = true) || 
            it.displayName.contains(query, ignoreCase = true) 
        }
    }
    
    override suspend fun sendFriendRequest(request: FriendRequest): FriendRequest {
        friendRequests.add(request)
        return request
    }
    
    override suspend fun getFriendRequests(userId: String): List<FriendRequest> {
        return friendRequests.filter { it.toUserId == userId && it.status == FriendRequestStatus.PENDING }
    }
    
    override suspend fun updateFriendRequest(request: FriendRequest): FriendRequest {
        val index = friendRequests.indexOfFirst { it.id == request.id }
        if (index != -1) {
            friendRequests[index] = request
        }
        return request
    }
    
    override suspend fun createFriendship(friendship: Friendship): Friendship {
        friendships.add(friendship)
        return friendship
    }
    
    override suspend fun getFriendships(userId: String): List<Friendship> {
        return friendships.filter { it.user1Id == userId || it.user2Id == userId }
    }
    
    override suspend fun createWishlist(wishlist: Wishlist): Wishlist {
        wishlists[wishlist.id] = wishlist
        return wishlist
    }
    
    override suspend fun getWishlistsForUser(userId: String): List<Wishlist> {
        return wishlists.values.filter { it.userId == userId }
    }
    
    override suspend fun getWishlistById(id: String): Wishlist? = wishlists[id]
    
    override suspend fun updateWishlist(wishlist: Wishlist): Wishlist {
        wishlists[wishlist.id] = wishlist
        return wishlist
    }
    
    override suspend fun addWishlistItem(item: WishlistItem): WishlistItem {
        wishlistItems.add(item)
        return item
    }
    
    override suspend fun getWishlistItems(wishlistId: String): List<WishlistItem> {
        return wishlistItems.filter { it.wishlistId == wishlistId }
    }
    
    override suspend fun updateWishlistItem(item: WishlistItem): WishlistItem {
        val index = wishlistItems.indexOfFirst { it.id == item.id }
        if (index != -1) {
            wishlistItems[index] = item
        }
        return item
    }
    
    override suspend fun deleteWishlistItem(itemId: String): Boolean {
        return wishlistItems.removeIf { it.id == itemId }
    }
}