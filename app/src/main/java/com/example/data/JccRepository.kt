package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class JccRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    fun observeYouthMembers(userId: String, isAdmin: Boolean): Flow<List<YouthMember>> = flow {
        val path = JccConstants.COLLECTION_YOUTH
        val query = if (isAdmin) {
            db.collection(path)
        } else {
            db.collection(path).whereEqualTo("userId", userId)
        }
        emitAll(
            query.snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        YouthMember::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeVisitors(userId: String, isAdmin: Boolean): Flow<List<Visitor>> = flow {
        val path = JccConstants.COLLECTION_VISITORS
        val query = if (isAdmin) {
            db.collection(path)
        } else {
            db.collection(path).whereEqualTo("registeredByUid", userId)
        }
        emitAll(
            query.snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        Visitor::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun registerYouth(
        fullName: String,
        email: String,
        phone: String,
        ageGroup: String,
        ministry: String,
        notes: String,
    ): Result<String> {
        var docPath = JccConstants.COLLECTION_YOUTH
        return try {
            val uid = requireUserId()
            val cleanName = fullName.trim()
            val cleanEmail = email.trim()
            val cleanPhone = phone.trim()
            val cleanAge = ageGroup.trim()
            val cleanMinistry = ministry.trim().take(60)
            val cleanNotes = notes.trim().take(500)

            require(FormValidator.isValidFullName(cleanName)) { "Full name must be 2–100 characters." }
            require(FormValidator.isValidEmail(cleanEmail)) { "Please provide a valid email address." }
            require(FormValidator.isValidPhone(cleanPhone)) { "Please provide a valid phone number." }
            require(cleanAge.isEmpty() || cleanAge in JccConstants.AGE_GROUPS) { "Invalid age group selection." }

            val docRef = db.collection(JccConstants.COLLECTION_YOUTH).document()
            docPath = docRef.path
            val payload = hashMapOf<String, Any>(
                "userId" to uid,
                "fullName" to cleanName,
                "email" to cleanEmail,
                "phone" to cleanPhone,
                "ageGroup" to cleanAge,
                "ministry" to cleanMinistry,
                "status" to YouthStatus.ACTIVE.value,
                "notes" to cleanNotes,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateYouthMember(
        memberId: String,
        fullName: String,
        email: String,
        phone: String,
        ageGroup: String,
        ministry: String,
        notes: String,
        status: YouthStatus,
        isAdmin: Boolean,
    ): Result<Unit> {
        val docPath = "${JccConstants.COLLECTION_YOUTH}/$memberId"
        return try {
            requireUserId()
            require(memberId.isNotBlank()) { "Member ID cannot be blank." }
            val cleanName = fullName.trim()
            val cleanEmail = email.trim()
            val cleanPhone = phone.trim()
            val cleanAge = ageGroup.trim()
            val cleanMinistry = ministry.trim().take(60)
            val cleanNotes = notes.trim().take(500)

            require(FormValidator.isValidFullName(cleanName)) { "Full name must be 2–100 characters." }
            require(FormValidator.isValidEmail(cleanEmail)) { "Please provide a valid email address." }
            require(FormValidator.isValidPhone(cleanPhone)) { "Please provide a valid phone number." }
            require(cleanAge.isEmpty() || cleanAge in JccConstants.AGE_GROUPS) { "Invalid age group selection." }

            val updates = mutableMapOf<String, Any>(
                "fullName" to cleanName,
                "email" to cleanEmail,
                "phone" to cleanPhone,
                "ageGroup" to cleanAge,
                "ministry" to cleanMinistry,
                "notes" to cleanNotes,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (isAdmin) {
                updates["status"] = status.value
            }
            db.collection(JccConstants.COLLECTION_YOUTH).document(memberId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteYouthMember(memberId: String): Result<Unit> {
        val docPath = "${JccConstants.COLLECTION_YOUTH}/$memberId"
        return try {
            requireUserId()
            require(memberId.isNotBlank()) { "Member ID cannot be blank." }
            db.collection(JccConstants.COLLECTION_YOUTH).document(memberId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun registerVisitor(
        fullName: String,
        email: String,
        phone: String,
        invitedBy: String,
        visitNote: String,
        firstTime: Boolean,
    ): Result<String> {
        var docPath = JccConstants.COLLECTION_VISITORS
        return try {
            val uid = requireUserId()
            val cleanName = fullName.trim()
            val cleanEmail = email.trim()
            val cleanPhone = phone.trim()
            val cleanInvitedBy = invitedBy.trim().take(100)
            val cleanNote = visitNote.trim().take(500)

            require(FormValidator.isValidFullName(cleanName)) { "Full name must be 2–100 characters." }
            require(FormValidator.isValidEmail(cleanEmail)) { "Please provide a valid email address." }
            require(FormValidator.isValidPhone(cleanPhone)) { "Please provide a valid phone number." }

            val docRef = db.collection(JccConstants.COLLECTION_VISITORS).document()
            docPath = docRef.path
            val payload = hashMapOf<String, Any>(
                "registeredByUid" to uid,
                "fullName" to cleanName,
                "email" to cleanEmail,
                "phone" to cleanPhone,
                "invitedBy" to cleanInvitedBy,
                "visitNote" to cleanNote,
                "firstTime" to firstTime,
                "followUpStatus" to VisitorStatus.NEW.value,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateVisitor(
        visitorId: String,
        fullName: String,
        email: String,
        phone: String,
        invitedBy: String,
        visitNote: String,
        firstTime: Boolean,
        followUpStatus: VisitorStatus,
        isAdmin: Boolean,
    ): Result<Unit> {
        val docPath = "${JccConstants.COLLECTION_VISITORS}/$visitorId"
        return try {
            requireUserId()
            require(visitorId.isNotBlank()) { "Visitor ID cannot be blank." }
            val cleanName = fullName.trim()
            val cleanEmail = email.trim()
            val cleanPhone = phone.trim()
            val cleanInvitedBy = invitedBy.trim().take(100)
            val cleanNote = visitNote.trim().take(500)

            require(FormValidator.isValidFullName(cleanName)) { "Full name must be 2–100 characters." }
            require(FormValidator.isValidEmail(cleanEmail)) { "Please provide a valid email address." }
            require(FormValidator.isValidPhone(cleanPhone)) { "Please provide a valid phone number." }

            val updates = mutableMapOf<String, Any>(
                "fullName" to cleanName,
                "email" to cleanEmail,
                "phone" to cleanPhone,
                "invitedBy" to cleanInvitedBy,
                "visitNote" to cleanNote,
                "firstTime" to firstTime,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (isAdmin) {
                updates["followUpStatus"] = followUpStatus.value
            }
            db.collection(JccConstants.COLLECTION_VISITORS).document(visitorId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteVisitor(visitorId: String): Result<Unit> {
        val docPath = "${JccConstants.COLLECTION_VISITORS}/$visitorId"
        return try {
            requireUserId()
            require(visitorId.isNotBlank()) { "Visitor ID cannot be blank." }
            db.collection(JccConstants.COLLECTION_VISITORS).document(visitorId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
