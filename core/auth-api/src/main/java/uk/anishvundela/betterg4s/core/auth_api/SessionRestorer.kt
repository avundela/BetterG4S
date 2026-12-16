package uk.anishvundela.betterg4s.core.auth_api

interface SessionRestorer {
    suspend fun restoreSession()
}