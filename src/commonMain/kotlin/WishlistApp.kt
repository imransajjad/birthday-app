import data.*
import service.*
import repository.*

class WishlistApp {
    private val repository: AppRepository = InMemoryAppRepository()
    private val friendshipService = FriendshipService()
    private val wishlistService = WishlistService()
    
    // User Management
    suspend fun createUser(username: String, email: String, displayName: String): User {
        val user = User(
            id = generateId(),
            username = username,
            email = email,
            displayName = displayName
        )
        return repository.createUser(user)
    }
    
    suspend fun searchUsers(query: String): List<User> {
        return repository.searchUsers(query)
    }
    
    // Friend Management
    suspend fun sendFriendRequest(fromUserId: String, toUserId: String): FriendRequest {
        val request = friendshipService.sendFriendRequest(fromUserId, toUserId)
        return repository.sendFriendRequest(request)
    }
    
    suspend fun acceptFriendRequest(requestId: String): Boolean {
        val requests = repository.getFriendRequests("")
        val request = requests.find { it.id == requestId } ?: return false
        
        val (updatedRequest, friendship) = friendshipService.acceptFriendRequest(request)
        repository.updateFriendRequest(updatedRequest)
        repository.createFriendship(friendship)
        return true
    }
    
    suspend fun getFriendRequests(userId: String): List<FriendRequest> {
        return repository.getFriendRequests(userId)
    }
    
    suspend fun getFriends(userId: String): List<User> {
        val friendships = repository.getFriendships(userId)
        val friendIds = friendshipService.getFriendsForUser(userId, friendships)
        return friendIds.mapNotNull { repository.getUserById(it) }
    }
    
    // Wishlist Management
    suspend fun createWishlist(
        userId: String,
        title: String,
        type: WishlistType,
        eventDate: Long,
        description: String? = null
    ): Wishlist {
        val wishlist = wishlistService.createWishlist(userId, title, type, eventDate, description)
        return repository.createWishlist(wishlist)
    }
    
    suspend fun addItemToWishlist(
        wishlistId: String,
        title: String,
        description: String? = null,
        price: Double? = null,
        url: String? = null,
        priority: ItemPriority = ItemPriority.MEDIUM
    ): WishlistItem {
        val item = wishlistService.addItemToWishlist(wishlistId, title, description, price, url, priority)
        return repository.addWishlistItem(item)
    }
    
    suspend fun getWishlistsForUser(userId: String): List<Wishlist> {
        return repository.getWishlistsForUser(userId)
    }
    
    suspend fun getWishlistItems(wishlistId: String, currentUserId: String): List<WishlistItem> {
        val wishlist = repository.getWishlistById(wishlistId) ?: return emptyList()
        val items = repository.getWishlistItems(wishlistId)
        return wishlistService.getVisibleItemsForUser(items, wishlist, currentUserId)
    }
    
    suspend fun markItemAsPurchased(itemId: String, purchasedByUserId: String): Boolean {
        val items = repository.getWishlistItems("")
        val item = items.find { it.id == itemId } ?: return false
        val wishlist = repository.getWishlistById(item.wishlistId) ?: return false
        
        if (!wishlistService.canMarkItemAsPurchased(wishlist, purchasedByUserId)) {
            return false
        }
        
        val updatedItem = wishlistService.markItemAsPurchased(item, purchasedByUserId)
        repository.updateWishlistItem(updatedItem)
        return true
    }
    
    suspend fun getFriendsWishlists(userId: String): List<Pair<User, List<Wishlist>>> {
        val friends = getFriends(userId)
        return friends.map { friend ->
            val wishlists = repository.getWishlistsForUser(friend.id)
                .filter { it.isActive && System.currentTimeMillis() < it.eventDate }
            friend to wishlists
        }
    }
    
    private fun generateId(): String {
        return System.currentTimeMillis().toString() + (0..999).random()
    }
}