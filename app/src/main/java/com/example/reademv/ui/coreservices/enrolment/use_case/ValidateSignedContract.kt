package com.example.reademv.ui.coreservices.enrolment.use_case

import com.example.reademv.ui.remoteconfiguration.use_case.ValidationResult
import java.io.File

class ValidateSignedContract {
    fun execute(signedContractPath: String): ValidationResult {
        if (signedContractPath.isBlank()) {
            return ValidationResult(
                successful = false,
                errorMessage = "Signed contract is required"
            )
        }
        //check if signed contract is a valid image
        val signedContractFile = File(signedContractPath)
        if (!signedContractFile.exists()) {
            return ValidationResult(
                successful = false,
                errorMessage = "Signed contract file not found"
            )
        }
        //check the file size
        val maxSizeInBytes = 10 * 1024 * 1024 // 10MB
        if (signedContractFile.length() > maxSizeInBytes) {
            return ValidationResult(
                successful = false,
                errorMessage = "Signed contract file size exceeds 10MB limit"
            )
        }
        //check if signed contract is a valid image
        val validExtensions = listOf(".jpg", ".jpeg", ".png", ".webp")
        val fileExtension = signedContractFile.extension.lowercase()
        if (!validExtensions.contains(".$fileExtension")) {
            return ValidationResult(
                successful = false,
                errorMessage = "Signed contract must be a valid image file (JPG, PNG, or WebP)"
            )
        }
        return ValidationResult(
            successful = true
        )
    }

}