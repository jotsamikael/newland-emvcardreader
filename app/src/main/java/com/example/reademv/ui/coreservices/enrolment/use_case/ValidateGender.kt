package com.example.reademv.ui.coreservices.enrolment.use_case

import com.example.reademv.ui.remoteconfiguration.use_case.ValidationResult

class ValidateGender {
    fun execute(gender: String): ValidationResult {
        if (gender.isBlank()) {
            return ValidationResult(
                successful = false,
                errorMessage = "Gender cannot be blank"
            )
        }
        
        if (!listOf("Male", "Female", "Other").contains(gender)) {
            return ValidationResult(
                successful = false,
                errorMessage = "Please select a valid gender"
            )
        }
        
        return ValidationResult(
            successful = true
        )
    }
}
