data class User(
    val id: String,
    val username: String,
    val email: String,
    val displayName: String,
    val profileImageUrl: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)