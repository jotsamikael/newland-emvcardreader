package com.example.reademv.ui.coreservices.enrolment.use_case

import android.os.Build
import androidx.annotation.RequiresApi
import com.example.reademv.ui.remoteconfiguration.use_case.ValidationResult
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class ValidateDateOfBirth {
    @RequiresApi(Build.VERSION_CODES.O)
    fun execute(dateOfBirth: String): ValidationResult {
        if (dateOfBirth.isBlank()) {
            return ValidationResult(
                successful = false,
                errorMessage = "Date of birth cannot be blank"
            )
        }

        return try {
            // Parse date with the correct format (dd/MM/yyyy)
            val formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
            val birthDate = LocalDate.parse(dateOfBirth, formatter)
            
            // Check if date of birth is at least 18 years old
            val today = LocalDate.now()
            val age = today.year - birthDate.year
            
            // Adjust age calculation for exact birth date
            val isBirthdayPassed = today.monthValue > birthDate.monthValue || 
                (today.monthValue == birthDate.monthValue && today.dayOfMonth >= birthDate.dayOfMonth)
            
            val actualAge = if (isBirthdayPassed) age else age - 1
            
            if (actualAge < 18) {
                return ValidationResult(
                    successful = false,
                    errorMessage = "Date of birth must be at least 18 years old"
                )
            }
            
            return ValidationResult(
                successful = true
            )
        } catch (e: Exception) {
            return ValidationResult(
                successful = false,
                errorMessage = "Invalid date format. Please use DD/MM/YYYY"
            )
        }
    }
}