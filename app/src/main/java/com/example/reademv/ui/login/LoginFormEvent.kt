package com.example.reademv.ui.login



sealed class LoginFormEvent {
    data class emailChanged(val email: String): LoginFormEvent()
    data class passwordChanged(val password: String): LoginFormEvent()

    object Submit: LoginFormEvent()
}