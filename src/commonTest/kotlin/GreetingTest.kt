import kotlin.test.Test
import kotlin.test.assertTrue
import kotlin.test.assertEquals
import kotlinx.coroutines.test.runTest
import data.*
import service.*

class WishlistAppTest {

    @Test
    fun testGreeting() {
        assertTrue(Greeting().greet().contains("WishList"), "Check 'WishList' is mentioned")
    }
    
    @Test
    fun testWishlistService() = runTest {
        val service = WishlistService()
        
        // Create a wishlist
        val wishlist = service.createWishlist(
            "user1",
            "Birthday List",
            WishlistType.BIRTHDAY,
            System.currentTimeMillis() + 1000000
        )
        
        assertEquals("Birthday List", wishlist.title)
        assertEquals(WishlistType.BIRTHDAY, wishlist.type)
        
        // Add an item
        val item = service.addItemToWishlist(
            wishlist.id,
            "Test Item",
            "Description",
            50.0
        )
        
        assertEquals("Test Item", item.title)
        assertEquals(50.0, item.price)
    }
    
    @Test
    fun testFriendshipService() {
        val service = FriendshipService()
        
        // Send friend request
        val request = service.sendFriendRequest("user1", "user2")
        assertEquals(FriendRequestStatus.PENDING, request.status)
        
        // Accept friend request
        val (updatedRequest, friendship) = service.acceptFriendRequest(request)
        assertEquals(FriendRequestStatus.ACCEPTED, updatedRequest.status)
        assertEquals("user1", friendship.user1Id)
        assertEquals("user2", friendship.user2Id)
    }
    
    @Test
    fun testPurchaseVisibility() {
        val service = WishlistService()
        val futureDate = System.currentTimeMillis() + 1000000
        
        val wishlist = service.createWishlist(
            "owner",
            "Test List",
            WishlistType.BIRTHDAY,
            futureDate
        )
        
        val item = service.addItemToWishlist(wishlist.id, "Item", null, 25.0)
        val purchasedItem = service.markItemAsPurchased(item, "friend")
        
        // Owner shouldn't see purchased status before event
        val ownerView = service.getVisibleItemsForUser(listOf(purchasedItem), wishlist, "owner")
        assertEquals(false, ownerView.first().isMarkedAsPurchased)
        
        // Friend should see purchased status
        val friendView = service.getVisibleItemsForUser(listOf(purchasedItem), wishlist, "friend")
        assertEquals(true, friendView.first().isMarkedAsPurchased)
    }
}