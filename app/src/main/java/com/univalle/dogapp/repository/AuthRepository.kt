package com.univalle.dogapp.repository

import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

/**
 * HU 1.0: user authentication with Firebase Authentication (email and password).
 * The only class that talks to Firebase; the ViewModel just receives true or false.
 */
class AuthRepository @Inject constructor(
    private val firebaseAuth: FirebaseAuth
) {

    // Criteria 10 and 11: true if Firebase finds a user with that email and password
    suspend fun login(email: String, password: String): Boolean {
        return try {
            firebaseAuth.signInWithEmailAndPassword(email, password).await()
            true
        } catch (e: FirebaseException) {
            false
        }
    }

    // Criteria 14 and 15: true if the user was created; false if it already exists or Firebase rejects it
    suspend fun register(email: String, password: String): Boolean {
        return try {
            firebaseAuth.createUserWithEmailAndPassword(email, password).await()
            true
        } catch (e: FirebaseException) {
            false
        }
    }
}
