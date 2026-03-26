package com.example.reademv.ui.coreservices.enrolment.use_case

import com.example.reademv.ui.remoteconfiguration.use_case.ValidationResult

class ValidateLastname {
    fun execute(lastname: String): ValidationResult {
        if(lastname.length > 64){
            return ValidationResult(
                false,
                "Lastname too long"
            )
        }

        return ValidationResult(
            successful = true
        )
    }
}