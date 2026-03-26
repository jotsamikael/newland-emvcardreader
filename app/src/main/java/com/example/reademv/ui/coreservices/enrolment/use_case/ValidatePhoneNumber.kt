package com.example.reademv.ui.coreservices.enrolment.use_case

import com.example.reademv.ui.remoteconfiguration.use_case.ValidationResult

class ValidatePhoneNumber {
    fun execute(phoneNumber: String): ValidationResult {
        if (phoneNumber.isBlank()) {
            return ValidationResult(
                successful = false,
                errorMessage = "Phone number cannot be blank"
            )
        }
        if (phoneNumber.length != 9) {
            return ValidationResult(
                successful = false,
                errorMessage = "Phone number must be 10 digits"
            )
        }
        if (!phoneNumber.startsWith("6")) {
            return ValidationResult(
                successful = false,
                errorMessage = "Phone number must start with 07"
            )
        }
        //only numbers
        if (!phoneNumber.all { it.isDigit() }) {
            return ValidationResult(
                successful = false,
                errorMessage = "Phone number must contain only numbers"
            )
        }
    
        return ValidationResult(
            successful = true
        )
    }

}