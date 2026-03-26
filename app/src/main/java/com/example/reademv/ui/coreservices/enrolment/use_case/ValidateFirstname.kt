package com.example.reademv.ui.coreservices.enrolment.use_case

import com.example.reademv.ui.remoteconfiguration.use_case.ValidationResult


class ValidateFirstname {
    fun execute(firstname: String): ValidationResult {
        if (firstname.isBlank()) {
            return ValidationResult(
                successful = false,
                errorMessage = "Firstname cannot be blank"
            )
        }


        return ValidationResult(
            successful = true
        )
    }
}