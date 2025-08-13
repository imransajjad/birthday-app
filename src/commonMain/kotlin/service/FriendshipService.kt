import data.*

class FriendshipService {
    
    fun sendFriendRequest(fromUserId: String, toUserId: String): FriendRequest {
        return FriendRequest(
            id = generateId(),
            fromUserId = fromUserId,
            toUserId = toUserId,
            status = FriendRequestStatus.PENDING
        )
    }
    
    fun acceptFriendRequest(request: FriendRequest): Pair<FriendRequest, Friendship> {
        val updatedRequest = request.copy(
            status = FriendRequestStatus.ACCEPTED,
            respondedAt = System.currentTimeMillis()
        )
        
        val friendship = Friendship(
            id = generateId(),
            user1Id = request.fromUserId,
            user2Id = request.toUserId
        )
        
        return Pair(updatedRequest, friendship)
    }
    
    fun declineFriendRequest(request: FriendRequest): FriendRequest {
        return request.copy(
            status = FriendRequestStatus.DECLINED,
            respondedAt = System.currentTimeMillis()
        )
    }
    
    fun areFriends(userId1: String, userId2: String, friendships: List<Friendship>): Boolean {
        return friendships.any { friendship ->
            (friendship.user1Id == userId1 && friendship.user2Id == userId2) ||
            (friendship.user1Id == userId2 && friendship.user2Id == userId1)
        }
    }
    
    fun getFriendsForUser(userId: String, friendships: List<Friendship>): List<String> {
        return friendships.mapNotNull { friendship ->
            when {
                friendship.user1Id == userId -> friendship.user2Id
                friendship.user2Id == userId -> friendship.user1Id
                else -> null
            }
        }
    }
    
    private fun generateId(): String {
        return System.currentTimeMillis().toString() + (0..999).random()
    }
}