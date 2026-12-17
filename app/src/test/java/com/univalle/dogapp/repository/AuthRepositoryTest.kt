package com.univalle.dogapp.repository

import com.google.android.gms.tasks.Tasks
import com.google.firebase.FirebaseException
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when`
import org.mockito.MockitoAnnotations

class AuthRepositoryTest {

    @Mock
    lateinit var firebaseAuth: FirebaseAuth

    private lateinit var authRepository: AuthRepository

    private val email = "admin@dogapp.com"
    private val password = "123456"

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        authRepository = AuthRepository(firebaseAuth)
    }

    // Tasks.forResult / forException create Firebase tasks that are already finished,
    // so await() returns (or throws) right away without a real connection

    @Test
    fun `login returns true when Firebase accepts the credentials`() = runTest {
        `when`(firebaseAuth.signInWithEmailAndPassword(email, password))
            .thenReturn(Tasks.forResult(mock(AuthResult::class.java)))

        assertTrue(authRepository.login(email, password))
    }

    @Test
    fun `login returns false when Firebase rejects the credentials`() = runTest {
        `when`(firebaseAuth.signInWithEmailAndPassword(email, password))
            .thenReturn(Tasks.forException(FirebaseException("invalid credentials")))

        assertFalse(authRepository.login(email, password))
    }

    @Test
    fun `register returns true when Firebase creates the user`() = runTest {
        `when`(firebaseAuth.createUserWithEmailAndPassword(email, password))
            .thenReturn(Tasks.forResult(mock(AuthResult::class.java)))

        assertTrue(authRepository.register(email, password))
    }

    @Test
    fun `register returns false when the user already exists`() = runTest {
        `when`(firebaseAuth.createUserWithEmailAndPassword(email, password))
            .thenReturn(Tasks.forException(FirebaseException("email already in use")))

        assertFalse(authRepository.register(email, password))
    }
}
