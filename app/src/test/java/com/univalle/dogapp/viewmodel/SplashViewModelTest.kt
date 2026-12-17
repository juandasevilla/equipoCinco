package com.univalle.dogapp.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.univalle.dogapp.utils.Constants.SPLASH_DURATION_MS
import com.univalle.dogapp.utils.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SplashViewModelTest {

    // LiveData updates run instantly on the test thread
    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    // StandardTestDispatcher: delay() only advances with advanceTimeBy (virtual time, no real wait)
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(StandardTestDispatcher())

    @Test
    fun `does not navigate to login before the splash time is over`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // given
            val splashViewModel = SplashViewModel()

            // when
            advanceTimeBy(SPLASH_DURATION_MS - 1)
            runCurrent()

            // then
            assertNull(splashViewModel.navigateToLogin.value)
        }

    @Test
    fun `navigates to login once after the splash time`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // given
            val splashViewModel = SplashViewModel()

            // when
            advanceTimeBy(SPLASH_DURATION_MS)
            runCurrent()

            // then: the event fires once and is not delivered again (Event)
            val event = splashViewModel.navigateToLogin.value
            assertEquals(Unit, event?.getContentIfNotHandled())
            assertNull(event?.getContentIfNotHandled())
        }
}
