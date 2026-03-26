package com.example.reademv.ui.coreservices.enrolment

import android.database.sqlite.SQLiteException
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.reademv.data.local.remoteConfig.enrolment.EnrolmentEntity
import com.example.reademv.data.repository.EnrolmentRepository
import com.example.reademv.ui.coreservices.enrolment.use_case.ValidateDateOfBirth
import com.example.reademv.ui.coreservices.enrolment.use_case.ValidateFirstname
import com.example.reademv.ui.coreservices.enrolment.use_case.ValidateGovernmentIdType
import com.example.reademv.ui.coreservices.enrolment.use_case.ValidateIdBack
import com.example.reademv.ui.coreservices.enrolment.use_case.ValidateIdFront
import com.example.reademv.ui.coreservices.enrolment.use_case.ValidatePhoneNumber
import com.example.reademv.ui.coreservices.enrolment.use_case.ValidateResidentialAddress
import com.example.reademv.ui.coreservices.enrolment.use_case.ValidateSelfie
import com.example.reademv.ui.coreservices.enrolment.use_case.ValidateSignedContract
import com.example.reademv.ui.coreservices.enrolment.use_case.ValidateUIN
import com.example.reademv.ui.coreservices.enrolment.use_case.ValidateGender
import com.example.reademv.ui.coreservices.enrolment.use_case.ValidateLastname
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.io.IOException
import javax.inject.Inject

@HiltViewModel
class EnrolmentViewModel @Inject constructor(
    private val enrolmentRepository: EnrolmentRepository
) : ViewModel() {
    
    companion object {
        private const val TAG = "EnrolmentViewModel"
    }
    
    var state by mutableStateOf(EnrolmentState())
        private set

    // Add navigation callback
    private var onNavigateToSelection: (() -> Unit)? = null
    
    fun setNavigationCallback(callback: () -> Unit) {
        onNavigateToSelection = callback
    }
    
    @RequiresApi(Build.VERSION_CODES.O)
    fun onEvent(event: EnrolmentEvent) {
        Log.d(TAG, "onEvent: ${event.javaClass.simpleName}")
        when (event) {
            is EnrolmentEvent.FirstNameChanged -> {
                state = state.copy(
                    firstName = event.firstName.uppercase(),
                    firstNameError = null // Clear error when user types
                )
            }
            is EnrolmentEvent.LastNameChanged -> {
                state = state.copy(
                    lastName = event.lastName.uppercase(),
                    lastNameError = null // Clear error when user types
                )
            }
            is EnrolmentEvent.GenderChanged -> {
                state = state.copy(gender = event.gender)
            }
            is EnrolmentEvent.EmailChanged -> {
                state = state.copy(email = event.email)
            }
            is EnrolmentEvent.PhoneChanged -> {
                state = state.copy(phone = event.phone)
            }
            is EnrolmentEvent.UniqueIdentifierNumberChanged -> {
                state = state.copy(uniqueIdentifierNumber = event.uin)
            }
            is EnrolmentEvent.DateOfBirthChanged -> {
                state = state.copy(dateOfBirth = event.dateOfBirth)
            }
            is EnrolmentEvent.ResidentialAddressChanged -> {
                state = state.copy(residentialAddress = event.address)
            }
            is EnrolmentEvent.GovernmentIdTypeChanged -> {
                state = state.copy(governmentIdType = event.idType)
            }
            is EnrolmentEvent.SelfieCaptured -> {
                state = state.copy(selfiePath = event.imagePath)
            }
            is EnrolmentEvent.IdFrontCaptured -> {
                state = state.copy(idFrontPath = event.imagePath)
            }
            is EnrolmentEvent.IdBackCaptured -> {
                state = state.copy(idBackPath = event.imagePath)
            }
            is EnrolmentEvent.SignedContractCaptured -> {
                state = state.copy(signedContractPath = event.imagePath)
            }
            is EnrolmentEvent.Submit -> {
                Log.d(TAG, "Submit button clicked")
                validateAndShowConfirmation()
            }
            is EnrolmentEvent.ConfirmEnrolment -> {
                Log.d(TAG, "Confirm enrollment clicked")
                submitEnrolment()
            }
            is EnrolmentEvent.CancelEnrolment -> {
                Log.d(TAG, "Cancel enrollment clicked")
                state = state.copy(showConfirmationModal = false)
            }
            is EnrolmentEvent.DismissSuccessMessage -> {
                Log.d(TAG, "Dismiss success message clicked")
                resetForm()
                // Navigate to selection screen
                onNavigateToSelection?.invoke()
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun validateAndShowConfirmation() {
        viewModelScope.launch {
            try {
                state = state.copy(isLoading = true)
                
                // Create validation instances directly (like LoginFormViewModel does)
                val firstnameResult = ValidateFirstname().execute(state.firstName)
                val lastnameResult = ValidateLastname().execute(state.lastName) // You might want a separate ValidateLastname
                val genderResult = ValidateGender().execute(state.gender)
                val phoneResult = ValidatePhoneNumber().execute(state.phone)
                val uinResult = ValidateUIN().execute(state.uniqueIdentifierNumber)
                val dateOfBirthResult = ValidateDateOfBirth().execute(state.dateOfBirth)
                val residentialAddressResult = ValidateResidentialAddress().execute(state.residentialAddress)
                val governmentIdTypeResult = ValidateGovernmentIdType().execute(state.governmentIdType)
                val selfieResult = ValidateSelfie().execute(state.selfiePath)
                val idFrontResult = ValidateIdFront().execute(state.idFrontPath)
                val idBackResult = ValidateIdBack().execute(state.idBackPath)
                val signedContractResult = ValidateSignedContract().execute(state.signedContractPath)

                val hasError = listOf(
                    firstnameResult,
                    lastnameResult,
                    genderResult,
                    phoneResult,
                    uinResult,
                    dateOfBirthResult,
                    residentialAddressResult,
                    governmentIdTypeResult,
                    selfieResult,
                    idFrontResult,
                    idBackResult,
                    signedContractResult
                ).any { !it.successful }

                if (hasError) {
                    state = state.copy(
                        firstNameError = firstnameResult.errorMessage,
                        lastNameError = lastnameResult.errorMessage,
                        genderError = genderResult.errorMessage,
                        phoneError = phoneResult.errorMessage,
                        uniqueIdentifierNumberError = uinResult.errorMessage,
                        dateOfBirthError = dateOfBirthResult.errorMessage,
                        residentialAddressError = residentialAddressResult.errorMessage,
                        governmentIdTypeError = governmentIdTypeResult.errorMessage,
                        selfiePathError = selfieResult.errorMessage,
                        idFrontPathError = idFrontResult.errorMessage,
                        idBackPathError = idBackResult.errorMessage,
                        signedContractPathError = signedContractResult.errorMessage,
                        isLoading = false
                    )
                } else {
                    // Show confirmation modal
                    state = state.copy(
                        showConfirmationModal = true,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error during validation", e)
                state = state.copy(isLoading = false)
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun submitEnrolment() {
        Log.d(TAG, "submitEnrolment: Starting submission process")
        viewModelScope.launch {
            try {
                state = state.copy(isLoading = true, showConfirmationModal = false)
                
                // Convert date string to timestamp
                val dateOfBirthTimestamp = parseDateToTimestamp(state.dateOfBirth)
                Log.d(TAG, "Date of birth timestamp: $dateOfBirthTimestamp")
                
                //create enrolment object
                val enrolment = EnrolmentEntity(
                    id = null,//auto generated by ROOM
                    firstName = state.firstName,
                    lastName = state.lastName,
                    gender = state.gender,
                    phone = state.phone,
                    uniqueIdentifierNumber = state.uniqueIdentifierNumber,
                    dateOfBirth = dateOfBirthTimestamp, // Use converted timestamp
                    residentialAddress = state.residentialAddress,
                    governmentIdType = state.governmentIdType,
                    selfiePath = state.selfiePath,
                    idFrontPath = state.idFrontPath,
                    idBackPath = state.idBackPath,
                    signedContractPath = state.signedContractPath,
                )
                
                Log.d(TAG, "Created enrollment entity: $enrolment")
                
                //save to local database
                Log.d(TAG, "Saving enrollment to database...")
                enrolmentRepository.saveEnrolment(enrolment)
                Log.d(TAG, "Enrollment saved successfully!")
                
                //trigger background sync
                Log.d(TAG, "Triggering background sync...")
                //enrolmentRepository.triggerBackgroundSync()
                Log.d(TAG, "Background sync triggered!")
                
                // Show success message
                state = state.copy(
                    isLoading = false,
                    showSuccessMessage = true
                )
                Log.d(TAG, "Enrollment process completed successfully")
            }
            catch(e: Exception){
                Log.e(TAG, "Error during enrollment save: ${e.message}", e)
                val errorMessage = when(e) {
                    is IOException -> "Network error. Will retry when connected."
                    is SQLiteException -> "Database error. Please try again."
                    else -> "An error occurred. Please try again."
                }
                state = state.copy(
                    isLoading = false,
                    errorMessage = errorMessage
                )
            }
        }
    }

    private fun resetForm() {
        state = EnrolmentState()
    }

    // Add this helper function to parse date string to timestamp
    @RequiresApi(Build.VERSION_CODES.O)
    private fun parseDateToTimestamp(dateString: String): Long {
        return try {
            val formatter = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")
            val localDate = java.time.LocalDate.parse(dateString, formatter)
            localDate.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing date '$dateString': ${e.message}", e)
            // Fallback to current date if parsing fails
            System.currentTimeMillis()
        }
    }
}