data class WishlistItem(
    val id: String,
    val wishlistId: String,
    val title: String,
    val description: String? = null,
    val price: Double? = null,
    val url: String? = null,
    val imageUrl: String? = null,
    val priority: ItemPriority = ItemPriority.MEDIUM,
    val isMarkedAsPurchased: Boolean = false,
    val purchasedByUserId: String? = null,
    val purchasedAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)

enum class ItemPriority {
    LOW,
    MEDIUM,
    HIGH
}