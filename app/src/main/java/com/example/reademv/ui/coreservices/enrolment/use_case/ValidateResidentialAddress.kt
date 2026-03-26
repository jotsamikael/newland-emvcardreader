package com.example.reademv.ui.coreservices.enrolment.use_case

import com.example.reademv.ui.remoteconfiguration.use_case.ValidationResult

class ValidateResidentialAddress {
    fun execute(residentialAddress: String): ValidationResult {
        if (residentialAddress.isBlank()) {
            return ValidationResult(
                successful = false,
                errorMessage = "Residential address cannot be blank"
            )
        }


        return ValidationResult(
            successful = true
        )
    }
}