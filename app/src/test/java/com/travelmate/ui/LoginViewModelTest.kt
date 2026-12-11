package com.travelmate.ui

import com.travelmate.R
import com.travelmate.core.UiText
import com.travelmate.fakes.FakeAuthRepository
import com.travelmate.ui.screens.auth.LoginEvent
import com.travelmate.ui.screens.auth.LoginField
import com.travelmate.ui.screens.auth.LoginViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Login form rules: field errors come from strings.xml and are cleared when the user leaves for Sign Up. */
@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun submit_withBadInput_showsFieldErrors() {
        val viewModel = LoginViewModel(FakeAuthRepository(initialUser = null))
        viewModel.onEvent(LoginEvent.EmailChanged("sample@"))
        viewModel.onEvent(LoginEvent.PasswordChanged("123"))
        viewModel.onEvent(LoginEvent.Submit)

        val errors = viewModel.state.value.errors
        assertEquals(UiText.Resource(R.string.error_email_invalid), errors[LoginField.EMAIL])
        assertEquals(UiText.Resource(R.string.error_password_short, listOf(6)), errors[LoginField.PASSWORD])
    }

    @Test
    fun clearErrors_removesOldErrors() {
        val viewModel = LoginViewModel(FakeAuthRepository(initialUser = null))
        viewModel.onEvent(LoginEvent.Submit)
        viewModel.onEvent(LoginEvent.ClearErrors)

        assertTrue(viewModel.state.value.errors.isEmpty())
    }

    @Test
    fun submit_withGoodInput_signsIn() = runTest {
        val auth = FakeAuthRepository(initialUser = null)
        val viewModel = LoginViewModel(auth)
        viewModel.onEvent(LoginEvent.EmailChanged("sample@example.com"))
        viewModel.onEvent(LoginEvent.PasswordChanged("secret1"))
        viewModel.onEvent(LoginEvent.Submit)

        assertTrue(viewModel.state.value.errors.isEmpty())
        assertEquals("sample@example.com", auth.currentUser.value?.email)
    }
}
