data class FriendRequest(
    val id: String,
    val fromUserId: String,
    val toUserId: String,
    val status: FriendRequestStatus,
    val createdAt: Long = System.currentTimeMillis(),
    val respondedAt: Long? = null
)

enum class FriendRequestStatus {
    PENDING,
    ACCEPTED,
    DECLINED
}