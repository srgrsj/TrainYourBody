package com.srgrsj.tyb.presentation.screens.signInScreen

data class SignInState(
    val isLoading: Boolean = false,
    val successMessage: String? = "",
    val errorMessage: String? = ""
)
