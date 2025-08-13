data class Wishlist(
    val id: String,
    val userId: String,
    val title: String,
    val type: WishlistType,
    val eventDate: Long, // Birthday or Christmas date
    val description: String? = null,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

enum class WishlistType {
    BIRTHDAY,
    CHRISTMAS
}