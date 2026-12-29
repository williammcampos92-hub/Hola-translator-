package com.example.ui.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.google.firebase.Firebase
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

private const val TAG = "Auth"

tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/**
 * Silent auto sign-in on startup for returning authorized users.
 */
suspend fun attemptAutoSignIn(context: Context): Boolean {
    if (Firebase.auth.currentUser != null) return true
    val activity = context.findActivity() ?: return false
    val serverClientId = runCatching {
        context.getString(R.string.default_web_client_id)
    }.getOrNull().orEmpty()
    if (serverClientId.isBlank()) {
        Log.e(TAG, "default_web_client_id missing or blank; cannot auto sign in.")
        return false
    }

    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(serverClientId)
        .setAutoSelectEnabled(true)
        .build()

    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()

    return try {
        val credentialManager = CredentialManager.create(activity)
        val result = credentialManager.getCredential(activity, request)
        val credential = result.credential
        if (credential is CustomCredential &&
            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            val googleToken = GoogleIdTokenCredential.createFrom(credential.data)
            val firebaseCred = GoogleAuthProvider.getCredential(googleToken.idToken, null)
            Firebase.auth.signInWithCredential(firebaseCred).await()
            true
        } else {
            false
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: NoCredentialException) {
        Log.d(TAG, "No authorized Google credential cached for auto sign-in.")
        false
    } catch (e: GetCredentialCancellationException) {
        Log.w(TAG, "Auto sign-in cancelled by user.")
        false
    } catch (e: GetCredentialException) {
        Log.w(TAG, "Auto sign-in skipped: ${e.message}")
        false
    } catch (e: GoogleIdTokenParsingException) {
        Log.e(TAG, "Invalid Google ID token during auto sign-in.", e)
        false
    } catch (e: Exception) {
        Log.e(TAG, "Unexpected error during auto sign-in.", e)
        false
    }
}

/**
 * Interactive Google Sign-In triggered explicitly by the user.
 */
suspend fun signInWithGoogle(context: Context): Result<Unit> {
    val activity = context.findActivity()
        ?: return Result.failure(IllegalStateException("Activity context unavailable."))

    val serverClientId = runCatching {
        context.getString(R.string.default_web_client_id)
    }.getOrNull().orEmpty()
    if (serverClientId.isBlank()) {
        return Result.failure(IllegalStateException("Google Sign-In client ID is not configured."))
    }

    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId)
        .build()

    val request = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()

    return try {
        val credentialManager = CredentialManager.create(activity)
        val result = credentialManager.getCredential(activity, request)
        val credential = result.credential
        if (credential is CustomCredential &&
            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            val googleToken = GoogleIdTokenCredential.createFrom(credential.data)
            val firebaseCred = GoogleAuthProvider.getCredential(googleToken.idToken, null)
            Firebase.auth.signInWithCredential(firebaseCred).await()
            Result.success(Unit)
        } else {
            Result.failure(IllegalStateException("Unexpected credential type received."))
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: GetCredentialCancellationException) {
        Log.w(TAG, "User cancelled Google Sign-In.")
        Result.failure(e)
    } catch (e: GetCredentialException) {
        Log.e(TAG, "Credential Manager error during sign-in.", e)
        Result.failure(e)
    } catch (e: GoogleIdTokenParsingException) {
        Log.e(TAG, "Google ID token parsing error.", e)
        Result.failure(e)
    } catch (e: Exception) {
        Log.e(TAG, "Firebase Google Sign-In failed.", e)
        Result.failure(e)
    }
}

/**
 * Safely clears Credential Manager state and signs out of Firebase Auth inside NonCancellable.
 */
suspend fun signOutUser(context: Context) {
    withContext(NonCancellable) {
        try {
            val credentialManager = CredentialManager.create(context)
            credentialManager.clearCredentialState(ClearCredentialStateRequest())
        } catch (e: Exception) {
            Log.w(TAG, "Could not clear credential state cleanly: ${e.message}")
        }
        Firebase.auth.signOut()
    }
}
