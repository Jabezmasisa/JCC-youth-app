package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.JccRepository
import com.example.data.UiState
import com.example.data.Visitor
import com.example.data.VisitorStatus
import com.example.data.YouthMember
import com.example.data.YouthStatus
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppDestination {
    HOME,
    YOUTH_REG,
    VISITOR_REG,
    BACKEND,
}

enum class BackendTab {
    YOUTH,
    VISITORS,
}

sealed interface AppEvent {
    data class ShowMessage(val message: String, val isError: Boolean = false) : AppEvent
    data class YouthRegistered(val fullName: String) : AppEvent
    data class VisitorRegistered(val fullName: String) : AppEvent
}

class JccViewModel(
    private val repository: JccRepository,
    val currentUserId: String,
    val isAdmin: Boolean,
    val userDisplayName: String,
    val userEmail: String,
) : ViewModel() {

    val youthMembersState: StateFlow<UiState<List<YouthMember>>> =
        repository.observeYouthMembers(currentUserId, isAdmin)
            .map<List<YouthMember>, UiState<List<YouthMember>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, "Error observing youth_members", root)
                emit(UiState.Error(root.message ?: "Unable to load youth members."))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading,
            )

    val visitorsState: StateFlow<UiState<List<Visitor>>> =
        repository.observeVisitors(currentUserId, isAdmin)
            .map<List<Visitor>, UiState<List<Visitor>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, "Error observing visitors", root)
                emit(UiState.Error(root.message ?: "Unable to load visitors."))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading,
            )

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    private val _backendTab = MutableStateFlow(BackendTab.YOUTH)
    val backendTab: StateFlow<BackendTab> = _backendTab.asStateFlow()

    private val _events = MutableSharedFlow<AppEvent>(extraBufferCapacity = 4)
    val events: SharedFlow<AppEvent> = _events.asSharedFlow()

    fun setBackendTab(tab: BackendTab) {
        _backendTab.value = tab
    }

    fun registerYouth(
        fullName: String,
        email: String,
        phone: String,
        ageGroup: String,
        ministry: String,
        notes: String,
    ) {
        if (_isSubmitting.value) return
        viewModelScope.launch {
            _isSubmitting.value = true
            val result = repository.registerYouth(
                fullName = fullName,
                email = email,
                phone = phone,
                ageGroup = ageGroup,
                ministry = ministry,
                notes = notes,
            )
            _isSubmitting.value = false
            result.fold(
                onSuccess = {
                    _events.emit(AppEvent.YouthRegistered(fullName.trim()))
                    _events.emit(AppEvent.ShowMessage("Youth member registered successfully!"))
                },
                onFailure = { err ->
                    _events.emit(AppEvent.ShowMessage(err.localizedMessage ?: "Registration failed.", isError = true))
                },
            )
        }
    }

    fun updateYouthMember(
        memberId: String,
        fullName: String,
        email: String,
        phone: String,
        ageGroup: String,
        ministry: String,
        notes: String,
        status: YouthStatus,
        onDone: () -> Unit = {},
    ) {
        if (_isSubmitting.value) return
        viewModelScope.launch {
            _isSubmitting.value = true
            val result = repository.updateYouthMember(
                memberId = memberId,
                fullName = fullName,
                email = email,
                phone = phone,
                ageGroup = ageGroup,
                ministry = ministry,
                notes = notes,
                status = status,
                isAdmin = isAdmin,
            )
            _isSubmitting.value = false
            result.fold(
                onSuccess = {
                    _events.emit(AppEvent.ShowMessage("Member updated."))
                    onDone()
                },
                onFailure = { err ->
                    _events.emit(AppEvent.ShowMessage(err.localizedMessage ?: "Update failed.", isError = true))
                },
            )
        }
    }

    fun deleteYouthMember(memberId: String, onDone: () -> Unit = {}) {
        if (_isSubmitting.value) return
        viewModelScope.launch {
            _isSubmitting.value = true
            val result = repository.deleteYouthMember(memberId)
            _isSubmitting.value = false
            result.fold(
                onSuccess = {
                    _events.emit(AppEvent.ShowMessage("Youth record removed."))
                    onDone()
                },
                onFailure = { err ->
                    _events.emit(AppEvent.ShowMessage(err.localizedMessage ?: "Delete failed.", isError = true))
                },
            )
        }
    }

    fun registerVisitor(
        fullName: String,
        email: String,
        phone: String,
        invitedBy: String,
        visitNote: String,
        firstTime: Boolean,
    ) {
        if (_isSubmitting.value) return
        viewModelScope.launch {
            _isSubmitting.value = true
            val result = repository.registerVisitor(
                fullName = fullName,
                email = email,
                phone = phone,
                invitedBy = invitedBy,
                visitNote = visitNote,
                firstTime = firstTime,
            )
            _isSubmitting.value = false
            result.fold(
                onSuccess = {
                    _events.emit(AppEvent.VisitorRegistered(fullName.trim()))
                    _events.emit(AppEvent.ShowMessage("Visitor checked in successfully!"))
                },
                onFailure = { err ->
                    _events.emit(AppEvent.ShowMessage(err.localizedMessage ?: "Visitor registration failed.", isError = true))
                },
            )
        }
    }

    fun updateVisitor(
        visitorId: String,
        fullName: String,
        email: String,
        phone: String,
        invitedBy: String,
        visitNote: String,
        firstTime: Boolean,
        followUpStatus: VisitorStatus,
        onDone: () -> Unit = {},
    ) {
        if (_isSubmitting.value) return
        viewModelScope.launch {
            _isSubmitting.value = true
            val result = repository.updateVisitor(
                visitorId = visitorId,
                fullName = fullName,
                email = email,
                phone = phone,
                invitedBy = invitedBy,
                visitNote = visitNote,
                firstTime = firstTime,
                followUpStatus = followUpStatus,
                isAdmin = isAdmin,
            )
            _isSubmitting.value = false
            result.fold(
                onSuccess = {
                    _events.emit(AppEvent.ShowMessage("Visitor updated."))
                    onDone()
                },
                onFailure = { err ->
                    _events.emit(AppEvent.ShowMessage(err.localizedMessage ?: "Update failed.", isError = true))
                },
            )
        }
    }

    fun deleteVisitor(visitorId: String, onDone: () -> Unit = {}) {
        if (_isSubmitting.value) return
        viewModelScope.launch {
            _isSubmitting.value = true
            val result = repository.deleteVisitor(visitorId)
            _isSubmitting.value = false
            result.fold(
                onSuccess = {
                    _events.emit(AppEvent.ShowMessage("Visitor record removed."))
                    onDone()
                },
                onFailure = { err ->
                    _events.emit(AppEvent.ShowMessage(err.localizedMessage ?: "Delete failed.", isError = true))
                },
            )
        }
    }

    private companion object {
        const val TAG = "JccViewModel"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
