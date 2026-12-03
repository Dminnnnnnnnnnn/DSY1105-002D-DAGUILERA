package com.duoc.loginapp.repository

import android.app.Activity
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.tasks.await

class FirebaseAuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {

    suspend fun signInWithGoogle(
        activity: Activity,
        esRegistro: Boolean = false
    ): Result<Triple<FirebaseUser, Boolean, String>> {
        return try {
            val credentialManager = CredentialManager.create(activity)
            val serverClientId = "930751551943-p0f84au66a0s9uhssr8us1uhjl40ccoj.apps.googleusercontent.com"

            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(serverClientId)
                .setAutoSelectEnabled(false)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val result = try {
                credentialManager.getCredential(
                    request = request,
                    context = activity
                )
            } catch (e: NoCredentialException) {
                val signInWithGoogleOption = GetSignInWithGoogleOption.Builder(serverClientId)
                    .build()

                val fallbackRequest = GetCredentialRequest.Builder()
                    .addCredentialOption(signInWithGoogleOption)
                    .build()

                credentialManager.getCredential(
                    request = fallbackRequest,
                    context = activity
                )
            }

            val credential = result.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                val correoGoogle = googleIdTokenCredential.id
                val firebaseCredential = GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, null)

                val authResult = auth.signInWithCredential(firebaseCredential).await()
                val firebaseUser = authResult.user
                    ?: return Result.failure(Exception("No se pudo obtener el usuario de Google"))

                val isNewUser = authResult.additionalUserInfo?.isNewUser ?: false

                if (!esRegistro && isNewUser) {
                    firebaseUser.delete().await()
                    auth.signOut()
                    return Result.failure(Exception("Cuenta no registrada. Regístrate primero."))
                }

                Result.success(Triple(firebaseUser, isNewUser, correoGoogle))
            } else {
                Result.failure(Exception("Credencial de Google no válida"))
            }
        } catch (e: GetCredentialCancellationException) {
            Result.failure(Exception("Operación cancelada por el usuario"))
        } catch (e: NoCredentialException) {
            Result.failure(Exception("No se encontraron cuentas de Google en el dispositivo"))
        } catch (e: GetCredentialException) {
            Result.failure(Exception("Google Play Services no disponible o desactualizado en el emulador (${e.type})"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}