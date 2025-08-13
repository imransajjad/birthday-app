import data.*

class WishlistService {
    
    fun createWishlist(
        userId: String,
        title: String,
        type: WishlistType,
        eventDate: Long,
        description: String? = null
    ): Wishlist {
        return Wishlist(
            id = generateId(),
            userId = userId,
            title = title,
            type = type,
            eventDate = eventDate,
            description = description
        )
    }
    
    fun addItemToWishlist(
        wishlistId: String,
        title: String,
        description: String? = null,
        price: Double? = null,
        url: String? = null,
        priority: ItemPriority = ItemPriority.MEDIUM
    ): WishlistItem {
        return WishlistItem(
            id = generateId(),
            wishlistId = wishlistId,
            title = title,
            description = description,
            price = price,
            url = url,
            priority = priority
        )
    }
    
    fun markItemAsPurchased(
        item: WishlistItem,
        purchasedByUserId: String
    ): WishlistItem {
        return item.copy(
            isMarkedAsPurchased = true,
            purchasedByUserId = purchasedByUserId,
            purchasedAt = System.currentTimeMillis()
        )
    }
    
    fun getVisibleItemsForUser(
        items: List<WishlistItem>,
        wishlist: Wishlist,
        currentUserId: String
    ): List<WishlistItem> {
        val isEventPassed = System.currentTimeMillis() > wishlist.eventDate
        val isWishlistOwner = wishlist.userId == currentUserId
        
        return if (isWishlistOwner && !isEventPassed) {
            // Owner can't see purchased status until event passes
            items.map { it.copy(isMarkedAsPurchased = false, purchasedByUserId = null) }
        } else {
            // Friends can see purchased status, or owner after event
            items
        }
    }
    
    fun canMarkItemAsPurchased(
        wishlist: Wishlist,
        currentUserId: String
    ): Boolean {
        val isEventPassed = System.currentTimeMillis() > wishlist.eventDate
        val isWishlistOwner = wishlist.userId == currentUserId
        
        return !isEventPassed && !isWishlistOwner
    }
    
    private fun generateId(): String {
        return System.currentTimeMillis().toString() + (0..999).random()
    }
}