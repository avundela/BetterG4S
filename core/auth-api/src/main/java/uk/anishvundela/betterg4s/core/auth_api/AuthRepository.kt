package uk.anishvundela.betterg4s.core.auth_api

import kotlinx.coroutines.flow.StateFlow

interface AuthRepository {
    val session: StateFlow<SessionState>

    suspend fun signIn(credentials: Credentials): Result<Unit>
    suspend fun signOut()
}