package com.example.reademv.ui.coreservices.enrolment


sealed class EnrolmentEvent {
    data class FirstNameChanged(val firstName: String) : EnrolmentEvent()
    data class LastNameChanged(val lastName: String) : EnrolmentEvent()
    data class GenderChanged(val gender: String) : EnrolmentEvent()
    data class EmailChanged(val email: String) : EnrolmentEvent()
    data class PhoneChanged(val phone: String) : EnrolmentEvent()
    data class UniqueIdentifierNumberChanged(val uin: String) : EnrolmentEvent()
    data class DateOfBirthChanged(val dateOfBirth: String) : EnrolmentEvent()
    data class ResidentialAddressChanged(val address: String) : EnrolmentEvent()
    data class GovernmentIdTypeChanged(val idType: String) : EnrolmentEvent()
    data class SelfieCaptured(val imagePath: String) : EnrolmentEvent()
    data class IdFrontCaptured(val imagePath: String) : EnrolmentEvent()
    data class IdBackCaptured(val imagePath: String) : EnrolmentEvent()
    data class SignedContractCaptured(val imagePath: String) : EnrolmentEvent()
    object Submit : EnrolmentEvent()
    
    // Add new events for confirmation modal
    object ConfirmEnrolment : EnrolmentEvent()
    object CancelEnrolment : EnrolmentEvent()
    object DismissSuccessMessage : EnrolmentEvent()
}