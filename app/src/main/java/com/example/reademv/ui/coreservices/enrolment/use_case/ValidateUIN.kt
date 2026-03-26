package com.example.reademv.ui.coreservices.enrolment.use_case

import com.example.reademv.ui.remoteconfiguration.use_case.ValidationResult

class ValidateUIN {

    fun execute(uin: String): ValidationResult {
        if (uin.isBlank()) {
            return ValidationResult(
                successful = false,
                errorMessage = "Unique Identifier Number cannot be blank"
            )
        }
        if(uin.length != 14){
            return ValidationResult(
                false,
                "wrong Unique Identifier Number"
            )
        }

        return ValidationResult(
            successful = true
        )
    }
}