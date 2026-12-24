package com.islami.data.remote.firebase

import com.islami.common.core.error.Result
import com.islami.domain.entities.User
import kotlinx.coroutines.flow.Flow

/**
 * Platform-specific Firebase initialization
 */
expect fun initializeFirebase()

interface FirebaseAuthClient {
    /** Emits the signed-in user, or null; Firebase restores a persisted session on launch. */
    fun currentUser(): Flow<User?>

    suspend fun signIn(email: String, password: String): Result<User>

    suspend fun signOut(): Result<Unit>
}
