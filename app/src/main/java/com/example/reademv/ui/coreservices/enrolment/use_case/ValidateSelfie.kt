package com.example.reademv.ui.coreservices.enrolment.use_case

import com.example.reademv.ui.remoteconfiguration.use_case.ValidationResult
import java.io.File

class ValidateSelfie {
    fun execute(selfiePath: String): ValidationResult {
        if (selfiePath.isBlank()) {
            return ValidationResult(
                successful = false,
                errorMessage = "Selfie is required"
            )
        }

        val selfieFile = File(selfiePath)
        if (!selfieFile.exists()) {
            return ValidationResult(
                successful = false,
                errorMessage = "Selfie file not found"
            )
        }

        if (selfieFile.length() == 0L) {
            return ValidationResult(
                successful = false,
                errorMessage = "Selfie file is empty"
            )
        }

        // Check file size (max 10MB)
        val maxSizeInBytes = 10 * 1024 * 1024 // 10MB
        if (selfieFile.length() > maxSizeInBytes) {
            return ValidationResult(
                successful = false,
                errorMessage = "Selfie file size exceeds 10MB limit"
            )
        }

        // Check if it's a valid image file
        val validExtensions = listOf(".jpg", ".jpeg", ".png", ".webp")
        val fileExtension = selfieFile.extension.lowercase()
        if (!validExtensions.contains(".$fileExtension")) {
            return ValidationResult(
                successful = false,
                errorMessage = "Selfie must be a valid image file (JPG, PNG, or WebP)"
            )
        }

        return ValidationResult(
            successful = true
        )
    }
}
