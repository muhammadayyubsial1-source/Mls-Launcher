package com.example.data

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
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

sealed interface AuthResult {
    data class Success(val user: FirebaseUser) : AuthResult
    data object Cancelled : AuthResult
    data class Error(val message: String) : AuthResult
}

fun Context?.findActivity(): Activity? {
    var ctx = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}

object GoogleAuthHelper {
    private const val TAG = "GoogleAuthHelper"

    private fun webClientId(context: Context): String {
        return context.getString(R.string.default_web_client_id)
    }

    suspend fun attemptAutoSignIn(context: Context): AuthResult {
        val activity = context.findActivity() ?: return AuthResult.Cancelled
        val credentialManager = CredentialManager.create(activity)
        return try {
            val googleIdOption = GetGoogleIdOption.Builder()
                .setServerClientId(webClientId(activity))
                .setFilterByAuthorizedAccounts(true)
                .setAutoSelectEnabled(true)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()
            val response = credentialManager.getCredential(activity, request)
            handleCredential(response.credential)
        } catch (e: CancellationException) {
            throw e
        } catch (_: NoCredentialException) {
            AuthResult.Cancelled
        } catch (_: GetCredentialCancellationException) {
            AuthResult.Cancelled
        } catch (e: Exception) {
            Log.w(TAG, "Silent sign-in unavailable: ${e.message}")
            AuthResult.Cancelled
        }
    }

    suspend fun signInWithGoogle(context: Context): AuthResult {
        val activity = context.findActivity()
            ?: return AuthResult.Error("Unable to open Google Sign-In from this screen.")
        val credentialManager = CredentialManager.create(activity)
        return try {
            val option = GetSignInWithGoogleOption.Builder(webClientId(activity)).build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(option)
                .build()
            val response = credentialManager.getCredential(activity, request)
            handleCredential(response.credential)
        } catch (e: CancellationException) {
            throw e
        } catch (_: GetCredentialCancellationException) {
            AuthResult.Cancelled
        } catch (e: GetCredentialException) {
            Log.e(TAG, "Credential Manager sign-in failed", e)
            AuthResult.Error(e.localizedMessage ?: "Google Sign-In could not complete.")
        } catch (e: Exception) {
            Log.e(TAG, "Unexpected sign-in error", e)
            AuthResult.Error(e.localizedMessage ?: "Google Sign-In failed.")
        }
    }

    private suspend fun handleCredential(credential: androidx.credentials.Credential): AuthResult {
        if (credential is CustomCredential &&
            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
            val firebaseCredential = GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, null)
            val authResult = FirebaseAuth.getInstance().signInWithCredential(firebaseCredential).await()
            val user = authResult.user
            return if (user != null) {
                AuthResult.Success(user)
            } else {
                AuthResult.Error("Firebase sign-in returned no user.")
            }
        }
        return AuthResult.Error("Unsupported credential returned by Google.")
    }

    suspend fun signOut(context: Context) {
        withContext(NonCancellable) {
            try {
                FirebaseAuth.getInstance().signOut()
                CredentialManager.create(context.applicationContext)
                    .clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w(TAG, "Error clearing credential state", e)
            }
        }
    }
}
