package uk.ac.tees.mad.s3517430.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import uk.ac.tees.mad.s3517430.data.model.User
import uk.ac.tees.mad.s3517430.data.repository.ExpenseRepository
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val auth: FirebaseAuth,
    private val repository: ExpenseRepository
) : ViewModel() {

    private val _currentUser = MutableStateFlow<FirebaseUser?>(null)
    val currentUser: StateFlow<FirebaseUser?> = _currentUser.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        _currentUser.value = auth.currentUser
    }

    suspend fun signIn(
        email: String,
        password: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        _isLoading.value = true
        try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            result.user?.let { firebaseUser ->
                _currentUser.value = firebaseUser

                // Sync data from Firestore
                repository.syncFromFirestore()

                onSuccess()
            } ?: onError("Sign in failed")
        } catch (e: Exception) {
            val errorMessage = when {
                e.message?.contains("no user record") == true ||
                        e.message?.contains("wrong password") == true ||
                        e.message?.contains("invalid-credential") == true ->
                    "Invalid email or password"
                e.message?.contains("network error") == true ->
                    "Network error. Please check your connection"
                e.message?.contains("too many requests") == true ->
                    "Too many failed attempts. Please try again later"
                else -> e.message ?: "Login failed"
            }
            onError(errorMessage)
        } finally {
            _isLoading.value = false
        }
    }

    suspend fun signUp(
        name: String,
        email: String,
        password: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        _isLoading.value = true
        try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            result.user?.let { firebaseUser ->
                // Update display name
                val profileUpdates = com.google.firebase.auth.UserProfileChangeRequest.Builder()
                    .setDisplayName(name)
                    .build()
                firebaseUser.updateProfile(profileUpdates).await()

                // Create user in database
                val user = User(
                    uid = firebaseUser.uid,
                    email = email,
                    displayName = name
                )
                repository.saveUser(user)

                _currentUser.value = firebaseUser
                onSuccess()
            } ?: onError("Sign up failed")
        } catch (e: Exception) {
            val errorMessage = when {
                e.message?.contains("email address is already in use") == true ->
                    "This email is already registered"
                e.message?.contains("network error") == true ->
                    "Network error. Please check your connection"
                e.message?.contains("badly formatted") == true ->
                    "Invalid email format"
                else -> e.message ?: "Registration failed"
            }
            onError(errorMessage)
        } finally {
            _isLoading.value = false
        }
    }

    suspend fun signInWithBiometric(
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        // This would typically involve retrieving stored credentials
        // For demo purposes, we'll use the last signed-in user
        auth.currentUser?.let {
            _currentUser.value = it

            // Sync data from Firestore
            repository.syncFromFirestore()

            onSuccess()
        } ?: onError("No stored credentials found. Please login with email and password first.")
    }

    suspend fun resetPassword(
        email: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        _isLoading.value = true
        try {
            auth.sendPasswordResetEmail(email).await()
            onSuccess()
        } catch (e: Exception) {
            val errorMessage = when {
                e.message?.contains("no user record") == true ->
                    "No account found with this email"
                e.message?.contains("network error") == true ->
                    "Network error. Please check your connection"
                else -> e.message ?: "Failed to send reset email"
            }
            onError(errorMessage)
        } finally {
            _isLoading.value = false
        }
    }

    fun signOut() {
        auth.signOut()
        _currentUser.value = null
    }
}