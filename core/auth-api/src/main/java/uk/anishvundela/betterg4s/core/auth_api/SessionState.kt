package uk.anishvundela.betterg4s.core.auth_api

sealed interface SessionState {
    data object Unknown: SessionState
    data object SignedIn: SessionState
    data object SignedOut: SessionState
}