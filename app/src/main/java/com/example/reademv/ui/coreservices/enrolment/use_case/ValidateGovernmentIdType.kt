package com.example.reademv.ui.coreservices.enrolment.use_case

import com.example.reademv.ui.remoteconfiguration.use_case.ValidationResult

class ValidateGovernmentIdType {
    fun execute(governmentIdType: String): ValidationResult {
        if (governmentIdType.isBlank()) {
            return ValidationResult(
                successful = false,
                errorMessage = "Government Id type address cannot be blank"
            )
        }


        return ValidationResult(
            successful = true
        )
    }
}