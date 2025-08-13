class Greeting {
    private val platform: Platform = getPlatform()
    private val app = WishlistApp()

    fun greet(): String {
        return "Welcome to WishList!\nRunning on ${platform.name}"
    }
    
    suspend fun createDemoData(): String {
        // Create demo users
        val alice = app.createUser("alice", "alice@example.com", "Alice Smith")
        val bob = app.createUser("bob", "bob@example.com", "Bob Johnson")
        
        // Send friend request
        app.sendFriendRequest(alice.id, bob.id)
        
        // Create a birthday wishlist for Alice
        val wishlist = app.createWishlist(
            alice.id,
            "Alice's Birthday Wishlist",
            WishlistType.BIRTHDAY,
            System.currentTimeMillis() + (30 * 24 * 60 * 60 * 1000L) // 30 days from now
        )
        
        // Add items to wishlist
        app.addItemToWishlist(wishlist.id, "Wireless Headphones", "Noise-canceling preferred", 150.0)
        app.addItemToWishlist(wishlist.id, "Coffee Table Book", "Photography or art", 35.0)
        
        return "Demo data created! Alice and Bob are set up with a wishlist."
    }
}