package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

object JccConstants {
    const val ADMIN_EMAIL = "jabezpeter23@gmail.com"
    const val COLLECTION_YOUTH = "youth_members"
    const val COLLECTION_VISITORS = "visitors"

    val AGE_GROUPS = listOf("18-22", "23-29", "30+", "Leader")
    val MINISTRIES = listOf("Worship", "Media", "Hospitality", "Outreach", "Fellowship")
}

enum class YouthStatus(val value: String, val label: String) {
    ACTIVE("active", "Active"),
    INACTIVE("inactive", "Inactive");

    companion object {
        fun fromRaw(raw: String?): YouthStatus =
            entries.firstOrNull { it.value.equals(raw, ignoreCase = true) } ?: ACTIVE
    }
}

enum class VisitorStatus(val value: String, val label: String) {
    NEW("new", "New"),
    CONTACTED("contacted", "Contacted"),
    CONNECTED("connected", "Connected");

    companion object {
        fun fromRaw(raw: String?): VisitorStatus =
            entries.firstOrNull { it.value.equals(raw, ignoreCase = true) } ?: NEW
    }
}

@Keep
@IgnoreExtraProperties
data class YouthMember(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val ageGroup: String = "",
    val ministry: String = "",
    val status: String = YouthStatus.ACTIVE.value,
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val parsedStatus: YouthStatus get() = YouthStatus.fromRaw(status)
}

@Keep
@IgnoreExtraProperties
data class Visitor(
    @DocumentId val id: String = "",
    val registeredByUid: String = "",
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val invitedBy: String = "",
    val visitNote: String = "",
    val firstTime: Boolean = true,
    val followUpStatus: String = VisitorStatus.NEW.value,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val parsedStatus: VisitorStatus get() = VisitorStatus.fromRaw(followUpStatus)
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

object FormValidator {
    private val EMAIL_REGEX = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")
    private val PHONE_REGEX = Regex("^[0-9+()\\-\\s]+$")

    fun isValidFullName(value: String): Boolean {
        val trimmed = value.trim()
        return trimmed.length in 2..100
    }

    fun isValidEmail(value: String): Boolean {
        val trimmed = value.trim()
        return trimmed.length in 5..150 && EMAIL_REGEX.matches(trimmed)
    }

    fun isValidPhone(value: String): Boolean {
        val trimmed = value.trim()
        return trimmed.length in 7..25 && PHONE_REGEX.matches(trimmed)
    }
}
