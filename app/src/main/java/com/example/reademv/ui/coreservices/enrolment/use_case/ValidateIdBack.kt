package com.example.reademv.ui.coreservices.enrolment.use_case

import com.example.reademv.ui.remoteconfiguration.use_case.ValidationResult
import java.io.File

class ValidateIdBack {
    fun execute(idBackPath: String): ValidationResult {
        if (idBackPath.isBlank()) {
            return ValidationResult(
                successful = false,
                errorMessage = "ID back is required"
            )
        }

        //check if id back is a valid image
        val idBackFile = File(idBackPath)
        if (!idBackFile.exists()) {
            return ValidationResult(
                successful = false,
                errorMessage = "ID back file not found"
            )
        }
        if (idBackFile.length() == 0L) {
            return ValidationResult(
                successful = false,
                errorMessage = "idBackFile file is empty"
            )
        }

        // Check file size (max 10MB)
        val maxSizeInBytes = 10 * 1024 * 1024 // 10MB
        if (idBackFile.length() > maxSizeInBytes) {
            return ValidationResult(
                successful = false,
                errorMessage = "ID back file size exceeds 10MB limit"
            )
        }
        //check if id back is a valid image
        val validExtensions = listOf(".jpg", ".jpeg", ".png", ".webp")
        val fileExtension = idBackFile.extension.lowercase()
        if (!validExtensions.contains(".$fileExtension")) {
            return ValidationResult(
                successful = false,
                errorMessage = "ID back must be a valid image file (JPG, PNG, or WebP)"
            )
        }

        return ValidationResult(
            successful = true
        )
    }
}