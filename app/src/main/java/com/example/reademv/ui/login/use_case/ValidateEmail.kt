package com.example.reademv.ui.login.use_case

import com.example.reademv.ui.remoteconfiguration.use_case.ValidationResult

class ValidateEmail {
    fun execute(email: String): ValidationResult {
        if (email.isBlank()) {
            return ValidationResult(
                successful = false,
                errorMessage = "Email cannot be blank"
            )
        }
        
        // Trim whitespace
        val trimmedEmail = email.trim()
        
        // Check if email is empty after trimming
        if (trimmedEmail.isEmpty()) {
            return ValidationResult(
                successful = false,
                errorMessage = "Email cannot be empty"
            )
        }
        
        // Email regex pattern for validation
        val emailPattern = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$"
        val emailRegex = emailPattern.toRegex()
        
        if (!emailRegex.matches(trimmedEmail)) {
            return ValidationResult(
                successful = false,
                errorMessage = "Please enter a valid email address"
            )
        }
        
        // Additional checks for common email issues
        if (trimmedEmail.length > 254) { // RFC 5321 limit
            return ValidationResult(
                successful = false,
                errorMessage = "Email address is too long"
            )
        }
        
        if (trimmedEmail.startsWith(".") || trimmedEmail.endsWith(".")) {
            return ValidationResult(
                successful = false,
                errorMessage = "Email address cannot start or end with a dot"
            )
        }
        
        if (trimmedEmail.contains("..")) {
            return ValidationResult(
                successful = false,
                errorMessage = "Email address cannot contain consecutive dots"
            )
        }
        
        return ValidationResult(
            successful = true
        )
    }
}