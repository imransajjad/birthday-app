object DateUtils {
    fun isEventPassed(eventDate: Long): Boolean {
        return System.currentTimeMillis() > eventDate
    }
    
    fun daysUntilEvent(eventDate: Long): Long {
        val diff = eventDate - System.currentTimeMillis()
        return diff / (24 * 60 * 60 * 1000L)
    }
    
    fun formatEventDate(eventDate: Long): String {
        // Simple formatting - in real app you'd use platform-specific date formatting
        val days = daysUntilEvent(eventDate)
        return when {
            days < 0 -> "Event passed"
            days == 0L -> "Today!"
            days == 1L -> "Tomorrow"
            days < 7 -> "In $days days"
            days < 30 -> "In ${days / 7} weeks"
            else -> "In ${days / 30} months"
        }
    }
}