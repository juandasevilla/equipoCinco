package com.univalle.dogapp.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.univalle.dogapp.R
import com.univalle.dogapp.repository.AuthRepository
import com.univalle.dogapp.utils.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito.`when`
import org.mockito.Mockito.verify
import org.mockito.MockitoAnnotations

class LoginViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Mock
    lateinit var authRepository: AuthRepository

    private lateinit var loginViewModel: LoginViewModel

    private val email = "admin@dogapp.com"
    private val password = "123456"

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        loginViewModel = LoginViewModel(authRepository)
    }

    // ---------- onCredentialsChanged (criteria 8, 9, 12 and 13) ----------

    @Test
    fun `form is valid when email and password are filled`() {
        loginViewModel.onCredentialsChanged(email, password)

        assertEquals(true, loginViewModel.isFormValid.value)
    }

    @Test
    fun `form is not valid when the email is blank`() {
        loginViewModel.onCredentialsChanged("   ", password)

        assertEquals(false, loginViewModel.isFormValid.value)
    }

    @Test
    fun `form is not valid when the password is empty`() {
        loginViewModel.onCredentialsChanged(email, "")

        assertEquals(false, loginViewModel.isFormValid.value)
    }

    // ---------- login (criteria 10 and 11) ----------

    @Test
    fun `successful login navigates to home`() = runTest {
        // given
        `when`(authRepository.login(email, password)).thenReturn(true)

        // when: the email comes with spaces, the ViewModel trims it
        loginViewModel.login("  $email ", password)

        // then
        verify(authRepository).login(email, password)
        assertEquals(Unit, loginViewModel.navigateToHome.value?.getContentIfNotHandled())
        assertNull(loginViewModel.errorMessage.value)
        assertEquals(false, loginViewModel.isLoading.value)
    }

    @Test
    fun `failed login shows Login incorrecto`() = runTest {
        `when`(authRepository.login(email, password)).thenReturn(false)

        loginViewModel.login(email, password)

        assertEquals(R.string.login_error, loginViewModel.errorMessage.value?.getContentIfNotHandled())
        assertNull(loginViewModel.navigateToHome.value)
        assertEquals(false, loginViewModel.isLoading.value)
    }

    // ---------- register (criteria 14 and 15) ----------

    @Test
    fun `successful register navigates to home`() = runTest {
        `when`(authRepository.register(email, password)).thenReturn(true)

        loginViewModel.register(email, password)

        verify(authRepository).register(email, password)
        assertEquals(Unit, loginViewModel.navigateToHome.value?.getContentIfNotHandled())
        assertNull(loginViewModel.errorMessage.value)
    }

    @Test
    fun `failed register shows Error en el registro`() = runTest {
        `when`(authRepository.register(email, password)).thenReturn(false)

        loginViewModel.register(email, password)

        assertEquals(R.string.register_error, loginViewModel.errorMessage.value?.getContentIfNotHandled())
        assertNull(loginViewModel.navigateToHome.value)
    }

    @Test
    fun `the error event is delivered only once`() = runTest {
        `when`(authRepository.login(email, password)).thenReturn(false)

        loginViewModel.login(email, password)
        val event = loginViewModel.errorMessage.value

        assertTrue(event?.getContentIfNotHandled() != null)
        assertFalse(event?.getContentIfNotHandled() != null)
    }
}
