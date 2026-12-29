package com.example.medimapirelandjpc.repositories

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest

// Repository responsible for Firebase authentication
class AuthRepository {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    // Retrieve the currently authenticated user
    fun getCurrentUser(): FirebaseUser? {
        return auth.currentUser
    }

    // Register a new user with email and password
    fun registerUser(
        name: String,
        email: String,
        password: String,
        onResult: (Boolean, String?) -> Unit
    ) {

        auth.createUserWithEmailAndPassword(
            email.trim(),
            password
        ).addOnCompleteListener { task ->

            if (task.isSuccessful) {

                val user = auth.currentUser

                val profileUpdates =
                    UserProfileChangeRequest.Builder()
                        .setDisplayName(name.trim())
                        .build()

                if (user != null) {

                    user.updateProfile(profileUpdates)
                        .addOnCompleteListener { updateTask ->

                            if (updateTask.isSuccessful) {
                                onResult(true, null)
                            } else {
                                onResult(
                                    true,
                                    "Account created, but the name could not be saved."
                                )
                            }
                        }

                } else {
                    onResult(false, "Unable to retrieve user.")
                }

            } else {
                onResult(
                    false,
                    task.exception?.localizedMessage
                        ?: "Registration failed."
                )
            }
        }
    }

    // Sign in using email and password
    fun loginUser(
        email: String,
        password: String,
        onResult: (Boolean, String?) -> Unit
    ) {

        auth.signInWithEmailAndPassword(
            email.trim(),
            password
        ).addOnCompleteListener { task ->

            if (task.isSuccessful) {
                onResult(true, null)
            } else {
                onResult(
                    false,
                    "Unable to sign in. Check your email and password."
                )
            }
        }
    }

    // Authenticate using a Google ID token
    fun signInWithGoogle(
        idToken: String,
        onResult: (Boolean, String?) -> Unit
    ) {

        val credential =
            GoogleAuthProvider.getCredential(idToken, null)

        auth.signInWithCredential(credential)
            .addOnCompleteListener { task ->

                if (task.isSuccessful) {
                    onResult(true, null)
                } else {
                    onResult(
                        false,
                        "Google authentication failed."
                    )
                }
            }
    }

    // Send password reset email
    fun resetPassword(
        email: String,
        onResult: (Boolean, String?) -> Unit
    ) {

        auth.sendPasswordResetEmail(email.trim())
            .addOnCompleteListener { task ->

                onResult(
                    task.isSuccessful,
                    if (task.isSuccessful) null
                    else "Unable to send password reset email."
                )
            }
    }

    // Sign out the current user
    fun logout() {
        auth.signOut()
    }
}