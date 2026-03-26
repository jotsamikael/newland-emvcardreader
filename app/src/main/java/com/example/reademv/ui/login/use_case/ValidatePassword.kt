package com.example.reademv.ui.login.use_case

import com.example.reademv.ui.remoteconfiguration.use_case.ValidationResult

class ValidatePassword {
    fun execute(password: String): ValidationResult {
        if (password.isBlank()) {
            return ValidationResult(
                successful = false,
                errorMessage = "Password cannot be blank"
            )
        }
        
        if (password.length < 6) {
            return ValidationResult(
                successful = false,
                errorMessage = "Password must be at least 6 characters"
            )
        }
        
        if (password.length > 50) {
            return ValidationResult(
                successful = false,
                errorMessage = "Password is too long"
            )
        }
        
        return ValidationResult(
            successful = true
        )
    }
}