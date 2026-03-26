package com.example.reademv.ui.coreservices.enrolment

data class EnrolmentState(
    val firstName: String = "",
    val firstNameError:String? = null,

    val lastName: String = "",
    val lastNameError:String? = null,

    val gender: String = "",
    val genderError:String? = null,

    val email: String = "",
    val emailError:String? = null,

    val phone: String = "",
    val phoneError:String? = null,

    val uniqueIdentifierNumber: String = "",
    val uniqueIdentifierNumberError:String? = null,

    val dateOfBirth: String = "",
    val dateOfBirthError:String? = null,

    val residentialAddress: String = "",
    val residentialAddressError:String? = null,

    val governmentIdType: String = "",
    val governmentIdTypeError:String? = null,

    val selfiePath: String = "",
    val selfiePathError:String? = null,

    val idFrontPath: String = "",
    val idFrontPathError:String? = null,

    val idBackPath: String = "",
    val idBackPathError:String? = null,

    val signedContractPath: String = "",
    val signedContractPathError:String? = null,

    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val isError: Boolean = false,
    val errorMessage: String? = null,
    
    // Add confirmation modal state
    val showConfirmationModal: Boolean = false,
    val showSuccessMessage: Boolean = false
)