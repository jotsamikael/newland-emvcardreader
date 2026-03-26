package com.example.reademv.ui.coreservices.enrolment.use_case

import com.example.reademv.ui.remoteconfiguration.use_case.ValidationResult
import java.io.File

class ValidateIdFront {
    fun execute(idFrontPath: String): ValidationResult {
        if (idFrontPath.isBlank()) {
            return ValidationResult(
                successful = false,
                errorMessage = "ID front is required"
            )
        }

    //check if id front is a valid image
    val idFrontFile = File(idFrontPath)
    if (!idFrontFile.exists()) {
        return ValidationResult(
            successful = false,
            errorMessage = "ID front file not found"
        )
    }

        if (idFrontFile.length() == 0L) {
            return ValidationResult(
                successful = false,
                errorMessage = "idFrontFile file is empty"
            )
        }

    //check the file size
    val maxSizeInBytes = 10 * 1024 * 1024 // 10MB
    if (idFrontFile.length() > maxSizeInBytes) {
        return ValidationResult(
            successful = false,
            errorMessage = "ID front file size exceeds 10MB limit"
        )
    }
    //check if id front is a valid image
    val validExtensions = listOf(".jpg", ".jpeg", ".png", ".webp")
    val fileExtension = idFrontFile.extension.lowercase()
    if (!validExtensions.contains(".$fileExtension")) {
        return ValidationResult(
            successful = false,
            errorMessage = "ID front must be a valid image file (JPG, PNG, or WebP)"
        )
    }
   
    return ValidationResult(
        successful = true
    )
}
}