package com.example.reademv.ui.coreservices.enrolment


import android.annotation.SuppressLint
import android.os.Environment
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.ExposedDropdownMenuDefaults
import androidx.compose.material.LocalTextStyle
import androidx.compose.material.icons.Icons
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.material.TextFieldDefaults
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.reademv.ui.components.VspacerComponent
import com.example.reademv.ui.theme.outlineVariantDarkHighContrast
import com.example.reademv.ui.theme.primaryContainerLightMediumContrast
import com.example.reademv.ui.theme.primaryLight
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.IconButton
import androidx.compose.material.icons.filled.Close
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import java.io.File
import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.CircularProgressIndicator
import coil.compose.AsyncImage
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import com.example.reademv.utils.Destinations


@RequiresApi(Build.VERSION_CODES.O)
@SuppressLint("DefaultLocale")
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterialApi::class)
@Composable
fun EnrolmentScreen(
    enrolmentViewModel: EnrolmentViewModel = hiltViewModel(),
    navController: NavController
) {
    val state = enrolmentViewModel.state
    var showCameraModal by remember { mutableStateOf(false) }
    var currentImageType by remember { mutableStateOf("") }
    var hasCameraPermission by remember { mutableStateOf(false) }
    
    // Add focus requesters for each field
    val firstNameFocusRequester = remember { FocusRequester() }
    val lastNameFocusRequester = remember { FocusRequester() }
    val phoneFocusRequester = remember { FocusRequester() }
    val uniqueIdFocusRequester = remember { FocusRequester() }
    val addressFocusRequester = remember { FocusRequester() }
    
    val context = LocalContext.current
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasCameraPermission = isGranted
        if (isGranted) {
            showCameraModal = true
        }
    }

    LaunchedEffect(Unit) {
        enrolmentViewModel.setNavigationCallback {
            navController.navigate(Destinations.EnrolmentPageSelectionScreen.toString()) {
                popUpTo(Destinations.EnrolmentPageSelectionScreen.toString()) { inclusive = true }
            }
        }
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFFF8F9FA))
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp)
                        .padding(bottom = 80.dp), // Add extra bottom padding for better UX
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Header
                    Text(
                        text = "Enrolment Form",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF333333),
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    // Section 1: Selfie Box (Top Left)
                    Row(
                        modifier = Modifier.fillMaxWidth(0.5f),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        ImageCaptureBox(
                            title = "Selfie",
                            imagePath = state.selfiePath,
                    onCaptureClick = {
                                currentImageType = "selfie"
                                if (hasCameraPermission) {
                                    showCameraModal = true
                                } else {
                                    permissionLauncher.launch(Manifest.permission.CAMERA)
                                }
                    },
                    modifier = Modifier
                        .size(120.dp)
                        .weight(1f),
                    hasError = state.selfiePathError != null
                        )
                    }

                    VspacerComponent(24)

                    // Section 2: Form Fields
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ){
                    // First Name field with focus management
                            OutlinedTextField(
                                value = state.firstName,
                        onValueChange = { newValue ->
                            // Convert to uppercase before passing to ViewModel
                            enrolmentViewModel.onEvent(EnrolmentEvent.FirstNameChanged(newValue.uppercase()))
                        },
                                label = { Text("First Name", fontSize = 16.sp, fontWeight = FontWeight.Medium) },
                        placeholder = { Text("First name") },
                                modifier = Modifier
                                    .weight(1f)
                                    .focusRequester(firstNameFocusRequester),
                        keyboardOptions = KeyboardOptions(
                            imeAction = ImeAction.Next,
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = {
                                lastNameFocusRequester.requestFocus()
                            }
                        ),
                                colors = TextFieldDefaults.outlinedTextFieldColors(
                                    unfocusedLabelColor = outlineVariantDarkHighContrast,
                            unfocusedBorderColor = if (state.firstNameError != null) Color.Red else outlineVariantDarkHighContrast,
                            focusedBorderColor = if (state.firstNameError != null) Color.Red else primaryContainerLightMediumContrast,
                            focusedLabelColor = if (state.firstNameError != null) Color.Red else primaryContainerLightMediumContrast,
                                    cursorColor = primaryContainerLightMediumContrast,
                                ),
                                textStyle = LocalTextStyle.current.copy(
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.Black
                                ),
                        isError = state.firstNameError != null
                            )

                    // Last Name field with focus management
                            OutlinedTextField(
                                value = state.lastName,
                        onValueChange = { newValue ->
                            // Convert to uppercase before passing to ViewModel
                            enrolmentViewModel.onEvent(EnrolmentEvent.LastNameChanged(newValue.uppercase()))
                        },
                                label = { Text("Last Name", fontSize = 16.sp, fontWeight = FontWeight.Medium) },
                        placeholder = { Text("Last name") },
                                modifier = Modifier
                                    .weight(1f)
                                    .focusRequester(lastNameFocusRequester),
                                colors = TextFieldDefaults.outlinedTextFieldColors(
                                    unfocusedLabelColor = outlineVariantDarkHighContrast,
                            unfocusedBorderColor = if (state.lastNameError != null) Color.Red else outlineVariantDarkHighContrast,
                            focusedBorderColor = if (state.lastNameError != null) Color.Red else primaryContainerLightMediumContrast,
                            focusedLabelColor = if (state.lastNameError != null) Color.Red else primaryContainerLightMediumContrast,
                                    cursorColor = primaryContainerLightMediumContrast,
                                ),
                                textStyle = LocalTextStyle.current.copy(
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.Black
                                ),
                                keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Characters, // This makes keyboard show all caps
                                    imeAction = ImeAction.Next
                                ),
                        keyboardActions = KeyboardActions(
                            onNext = {
                                phoneFocusRequester.requestFocus()
                            }
                        ),
                        isError = state.lastNameError != null
                    )
                }

                // Display error message below the first name field
                if (state.firstNameError != null) {
                    Text(
                        text = state.firstNameError!!,
                        color = Color.Red,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(start = 16.dp, top = 4.dp)
                    )
                }

                // Display error message below the last name field
                if (state.lastNameError != null) {
                    Text(
                        text = state.lastNameError!!,
                        color = Color.Red,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(start = 16.dp, top = 4.dp)
                    )
                }

                // Gender Dropdown with error handling
                        var genderExpanded by remember { mutableStateOf(false) }
                        val genderOptions = listOf("Male", "Female", "Other")

                        ExposedDropdownMenuBox(
                            expanded = genderExpanded,
                            onExpandedChange = { genderExpanded = it },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = state.gender,
                                onValueChange = { },
                                readOnly = true,
                                label = { Text("Gender", fontSize = 16.sp, fontWeight = FontWeight.Medium) },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = genderExpanded) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(),
                                colors = TextFieldDefaults.outlinedTextFieldColors(
                                    unfocusedLabelColor = outlineVariantDarkHighContrast,
                            unfocusedBorderColor = if (state.genderError != null) Color.Red else outlineVariantDarkHighContrast,
                            focusedBorderColor = if (state.genderError != null) Color.Red else primaryContainerLightMediumContrast,
                            focusedLabelColor = if (state.genderError != null) Color.Red else primaryContainerLightMediumContrast,
                                    cursorColor = primaryContainerLightMediumContrast,
                                ),
                                textStyle = LocalTextStyle.current.copy(
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.Black
                        ),
                        isError = state.genderError != null
                            )
                            ExposedDropdownMenu(
                                expanded = genderExpanded,
                                onDismissRequest = { genderExpanded = false }
                            ) {
                                genderOptions.forEach { option ->
                                    DropdownMenuItem(
                                        text = { Text(option) },
                                        onClick = {
                                            enrolmentViewModel.onEvent(EnrolmentEvent.GenderChanged(option))
                                            genderExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                // Display error message below the gender field
                if (state.genderError != null) {
                    Text(
                        text = state.genderError!!,
                        color = Color.Red,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(start = 16.dp, top = 4.dp)
                    )
                }

                // Phone Number with focus management
                        OutlinedTextField(
                            value = state.phone,
                            onValueChange = { enrolmentViewModel.onEvent(EnrolmentEvent.PhoneChanged(it)) },
                            label = { Text("Phone Number", fontSize = 16.sp, fontWeight = FontWeight.Medium) },
                            placeholder = { Text("Phone number") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(phoneFocusRequester),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Phone,
                                imeAction = ImeAction.Next
                            ),
                            keyboardActions = KeyboardActions(
                                onNext = {
                                    uniqueIdFocusRequester.requestFocus()
                                }
                            ),
                            colors = TextFieldDefaults.outlinedTextFieldColors(
                                unfocusedLabelColor = outlineVariantDarkHighContrast,
                        unfocusedBorderColor = if (state.phoneError != null) Color.Red else outlineVariantDarkHighContrast,
                        focusedBorderColor = if (state.phoneError != null) Color.Red else primaryContainerLightMediumContrast,
                        focusedLabelColor = if (state.phoneError != null) Color.Red else primaryContainerLightMediumContrast,
                                cursorColor = primaryContainerLightMediumContrast,
                            ),
                            textStyle = LocalTextStyle.current.copy(
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.Black
                    ),
                    isError = state.phoneError != null
                )

                // Display error message below the phone field
                if (state.phoneError != null) {
                    Text(
                        text = state.phoneError!!,
                        color = Color.Red,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(start = 16.dp, top = 4.dp)
                    )
                }

                // Unique Identifier Number with focus management
                        OutlinedTextField(
                            value = state.uniqueIdentifierNumber,
                            onValueChange = { enrolmentViewModel.onEvent(EnrolmentEvent.UniqueIdentifierNumberChanged(it)) },
                            label = { Text("Unique Identifier Number", fontSize = 16.sp, fontWeight = FontWeight.Medium) },
                            placeholder = { Text("Enter UIN") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(uniqueIdFocusRequester),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Text,
                                imeAction = ImeAction.Next
                            ),
                            keyboardActions = KeyboardActions(
                                onNext = {
                                    addressFocusRequester.requestFocus()
                                }
                            ),
                            colors = TextFieldDefaults.outlinedTextFieldColors(
                                unfocusedLabelColor = outlineVariantDarkHighContrast,
                        unfocusedBorderColor = if (state.uniqueIdentifierNumberError != null) Color.Red else outlineVariantDarkHighContrast,
                        focusedBorderColor = if (state.uniqueIdentifierNumberError != null) Color.Red else primaryContainerLightMediumContrast,
                        focusedLabelColor = if (state.uniqueIdentifierNumberError != null) Color.Red else primaryContainerLightMediumContrast,
                                cursorColor = primaryContainerLightMediumContrast,
                            ),
                            textStyle = LocalTextStyle.current.copy(
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.Black
                    ),
                    isError = state.uniqueIdentifierNumberError != null
                )

                // Display error message below the unique ID field
                if (state.uniqueIdentifierNumberError != null) {
                    Text(
                        text = state.uniqueIdentifierNumberError!!,
                        color = Color.Red,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(start = 16.dp, top = 4.dp)
                    )
                }

                // Date of Birth with error handling
                        var showDatePicker by remember { mutableStateOf(false) }
                        val datePickerState = rememberDatePickerState(
                            initialSelectedDateMillis = System.currentTimeMillis()
                        )

                        OutlinedTextField(
                            value = state.dateOfBirth,
                            onValueChange = { },
                            readOnly = true,
                            label = { Text("Date of Birth", fontSize = 16.sp, fontWeight = FontWeight.Medium) },
                            placeholder = { Text("DD/MM/YYYY") },
                            trailingIcon = {
                                Icon(
                                    imageVector = Icons.Default.DateRange,
                                    contentDescription = "Select Date",
                                    tint = outlineVariantDarkHighContrast
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .pointerInput(Unit) {
                                    awaitEachGesture {
                                        awaitFirstDown(pass = PointerEventPass.Initial)
                                        val upEvent = waitForUpOrCancellation(pass = PointerEventPass.Initial)
                                        if (upEvent != null) {
                                            showDatePicker = true
                                        }
                                    }
                                },
                            colors = TextFieldDefaults.outlinedTextFieldColors(
                                unfocusedLabelColor = outlineVariantDarkHighContrast,
                        unfocusedBorderColor = if (state.dateOfBirthError != null) Color.Red else outlineVariantDarkHighContrast,
                        focusedBorderColor = if (state.dateOfBirthError != null) Color.Red else primaryContainerLightMediumContrast,
                        focusedLabelColor = if (state.dateOfBirthError != null) Color.Red else primaryContainerLightMediumContrast,
                                cursorColor = primaryContainerLightMediumContrast,
                            ),
                            textStyle = LocalTextStyle.current.copy(
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.Black
                    ),
                    isError = state.dateOfBirthError != null
                        )

                        // Date Picker Dialog
                        if (showDatePicker) {
                            DatePickerDialog(
                                onDismissRequest = { showDatePicker = false },
                                confirmButton = {
                                    TextButton(
                                        onClick = {
                                            datePickerState.selectedDateMillis?.let { millis ->
                                                val date = Date(millis)
                                                val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                                                val formattedDate = formatter.format(date)
                                                enrolmentViewModel.onEvent(EnrolmentEvent.DateOfBirthChanged(formattedDate))
                                            }
                                            showDatePicker = false
                                        }
                                    ) {
                                        Text("OK")
                                    }
                                },
                                dismissButton = {
                                    TextButton(onClick = { showDatePicker = false }) {
                                        Text("Cancel")
                                    }
                                }
                            ) {
                                DatePicker(state = datePickerState)
                            }
                        }

                // Display error message below the date of birth field
                if (state.dateOfBirthError != null) {
                    Text(
                        text = state.dateOfBirthError!!,
                        color = Color.Red,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(start = 16.dp, top = 4.dp)
                    )
                }

                // Residential Address with focus management
                        OutlinedTextField(
                            value = state.residentialAddress,
                            onValueChange = { enrolmentViewModel.onEvent(EnrolmentEvent.ResidentialAddressChanged(it)) },
                            label = { Text("Residential Address", fontSize = 16.sp, fontWeight = FontWeight.Medium) },
                            placeholder = { Text("Enter your address") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(addressFocusRequester),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Text,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    // Hide keyboard when done
                                    // You can add additional logic here if needed
                                }
                            ),
                            colors = TextFieldDefaults.outlinedTextFieldColors(
                                unfocusedLabelColor = outlineVariantDarkHighContrast,
                        unfocusedBorderColor = if (state.residentialAddressError != null) Color.Red else outlineVariantDarkHighContrast,
                        focusedBorderColor = if (state.residentialAddressError != null) Color.Red else primaryContainerLightMediumContrast,
                        focusedLabelColor = if (state.residentialAddressError != null) Color.Red else primaryContainerLightMediumContrast,
                                cursorColor = primaryContainerLightMediumContrast,
                            ),
                            textStyle = LocalTextStyle.current.copy(
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.Black
                    ),
                    isError = state.residentialAddressError != null
                )

                // Display error message below the residential address field
                if (state.residentialAddressError != null) {
                    Text(
                        text = state.residentialAddressError!!,
                        color = Color.Red,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(start = 16.dp, top = 4.dp)
                    )
                }

                // Government ID Type with error handling
                        var govIdTypeExpanded by remember { mutableStateOf(false) }
                        val goveIdTypeOptions = listOf("NATIONAL ID", "RECEIPT", "PASSPORT")

                        ExposedDropdownMenuBox(
                            expanded = govIdTypeExpanded,
                            onExpandedChange = { govIdTypeExpanded = it },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = state.governmentIdType,
                                onValueChange = { },
                                readOnly = true,
                                label = { Text("Government ID type", fontSize = 16.sp, fontWeight = FontWeight.Medium) },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = govIdTypeExpanded) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(),
                                colors = TextFieldDefaults.outlinedTextFieldColors(
                                    unfocusedLabelColor = outlineVariantDarkHighContrast,
                            unfocusedBorderColor = if (state.governmentIdTypeError != null) Color.Red else outlineVariantDarkHighContrast,
                            focusedBorderColor = if (state.governmentIdTypeError != null) Color.Red else primaryContainerLightMediumContrast,
                            focusedLabelColor = if (state.governmentIdTypeError != null) Color.Red else primaryContainerLightMediumContrast,
                                    cursorColor = primaryContainerLightMediumContrast,
                                ),
                                textStyle = LocalTextStyle.current.copy(
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.Black
                        ),
                        isError = state.governmentIdTypeError != null
                            )
                            ExposedDropdownMenu(
                                expanded = govIdTypeExpanded,
                                onDismissRequest = { govIdTypeExpanded = false }
                            ) {
                                goveIdTypeOptions.forEach { option ->
                                    DropdownMenuItem(
                                        text = { Text(option) },
                                        onClick = {
                                            enrolmentViewModel.onEvent(EnrolmentEvent.GovernmentIdTypeChanged(option))
                                            govIdTypeExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                // Display error message below the government ID type field
                if (state.governmentIdTypeError != null) {
                    Text(
                        text = state.governmentIdTypeError!!,
                        color = Color.Red,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(start = 16.dp, top = 4.dp)
                    )
                }
                    }

                    VspacerComponent(24)

                    // Section 3: ID Document Photos (Two boxes side by side)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        ImageCaptureBox(
                            title = "ID Front",
                            imagePath = state.idFrontPath,
                    onCaptureClick = {
                                currentImageType = "idFront"
                                if (hasCameraPermission) {
                                    showCameraModal = true
                                } else {
                                    permissionLauncher.launch(Manifest.permission.CAMERA)
                                }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(120.dp),
                    hasError = state.idFrontPathError != null
                        )
                        ImageCaptureBox(
                            title = "ID Back",
                            imagePath = state.idBackPath,
                    onCaptureClick = {
                                currentImageType = "idBack"
                                if (hasCameraPermission) {
                                    showCameraModal = true
                                } else {
                                    permissionLauncher.launch(Manifest.permission.CAMERA)
                                }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(120.dp),
                    hasError = state.idBackPathError != null
                        )
                    }

                    VspacerComponent(24)

                    // Section 4: Signed Contract Box
                    ImageCaptureBox(
                        title = "Signed Contract",
                        imagePath = state.signedContractPath,
                onCaptureClick = {
                            currentImageType = "signedContract"
                            if (hasCameraPermission) {
                                showCameraModal = true
                            } else {
                                permissionLauncher.launch(Manifest.permission.CAMERA)
                            }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(360.dp),
                hasError = state.signedContractPathError != null
                    )

                    VspacerComponent(32)

                    // Submit Button
                    Button(
                        onClick = { enrolmentViewModel.onEvent(EnrolmentEvent.Submit) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = primaryLight),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "Submit Enrolment",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    // Add extra space after the button
                    VspacerComponent(24)
                }

    // Camera Modal
    if (showCameraModal && hasCameraPermission) {
        CameraModal(
                imageType = currentImageType,
            onImageCaptured = { imagePath ->
                when (currentImageType) {
                    "selfie" -> enrolmentViewModel.onEvent(EnrolmentEvent.SelfieCaptured(imagePath))
                    "idFront" -> enrolmentViewModel.onEvent(EnrolmentEvent.IdFrontCaptured(imagePath))
                    "idBack" -> enrolmentViewModel.onEvent(EnrolmentEvent.IdBackCaptured(imagePath))
                    "signedContract" -> enrolmentViewModel.onEvent(EnrolmentEvent.SignedContractCaptured(imagePath))
                }
                showCameraModal = false
            },
            onDismiss = { showCameraModal = false }
        )
    }

        // Confirmation Modal
        if (state.showConfirmationModal) {
            AlertDialog(
                onDismissRequest = { enrolmentViewModel.onEvent(EnrolmentEvent.CancelEnrolment) },
                title = {
                    Text(
                        text = "Confirm Enrollment",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                },
                text = {
                    Column(
                        modifier = Modifier.verticalScroll(rememberScrollState())
                    ) {
                        Text(
                            text = "Please review the enrollment details:",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.Black,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )

                        // Enrollment summary
                        EnrollmentSummaryItem("First Name", state.firstName)
                        EnrollmentSummaryItem("Last Name", state.lastName)
                        EnrollmentSummaryItem("Gender", state.gender)
                        EnrollmentSummaryItem("Phone", state.phone)
                        EnrollmentSummaryItem("Unique ID", state.uniqueIdentifierNumber)
                        EnrollmentSummaryItem("Date of Birth", state.dateOfBirth)
                        EnrollmentSummaryItem("Address", state.residentialAddress)
                        EnrollmentSummaryItem("ID Type", state.governmentIdType)
                        EnrollmentSummaryItem("Selfie", if (state.selfiePath.isNotEmpty()) "✓ Captured" else "✗ Missing")
                        EnrollmentSummaryItem("ID Front", if (state.idFrontPath.isNotEmpty()) "✓ Captured" else "✗ Missing")
                        EnrollmentSummaryItem("ID Back", if (state.idBackPath.isNotEmpty()) "✓ Captured" else "✗ Missing")
                        EnrollmentSummaryItem("Signed Contract", if (state.signedContractPath.isNotEmpty()) "✓ Captured" else "✗ Missing")
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { enrolmentViewModel.onEvent(EnrolmentEvent.ConfirmEnrolment) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = primaryContainerLightMediumContrast
                        ),
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Text("Confirm", color = Color.White)
                    }
                },
                dismissButton = {
                    OutlinedButton(
                        onClick = { enrolmentViewModel.onEvent(EnrolmentEvent.CancelEnrolment) }
                    ) {
                        Text("Cancel")
                    }
                }
            )
        }

        // Success Message
        if (state.showSuccessMessage) {
            AlertDialog(
                onDismissRequest = { enrolmentViewModel.onEvent(EnrolmentEvent.DismissSuccessMessage) },
                title = {
                    Text(
                        text = "Enrollment Successful!",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = primaryLight
                    )
                },
                text = {
                    Text(
                        text = "The enrollment has been saved successfully and will be synced to the server when connected.",
                        fontSize = 16.sp,
                        color = Color.Black
                    )
                },
                confirmButton = {
                    Button(
                        onClick = { enrolmentViewModel.onEvent(EnrolmentEvent.DismissSuccessMessage) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = primaryLight
                        )
                    ) {
                        Text("OK", color = Color.White)
                    }
                }
            )
        }

        // Loading indicator
        if (state.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = primaryContainerLightMediumContrast
                )
            }
        }

        // Error message
        if (state.errorMessage != null) {
            AlertDialog(
                onDismissRequest = {
                    // This should be handled by the ViewModel
                },
                title = {
                    Text(
                        text = "Error",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Red
                    )
                },
                text = {
                    Text(
                        text = state.errorMessage!!,
                        fontSize = 16.sp,
                        color = Color.Black
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            // This should be handled by the ViewModel
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Red
                        )
                    ) {
                        Text("OK", color = Color.White)
                    }
                }
            )
        }
    }
}

    @Composable
    fun ImageCaptureBox(
        title: String,
    imagePath: String,
    onCaptureClick: () -> Unit,
        modifier: Modifier = Modifier,
    hasError: Boolean = false
    ) {
    Card(
            modifier = modifier
            .fillMaxWidth()
            .height(200.dp)
            .clickable { onCaptureClick() },
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        border = BorderStroke(
            width = if (hasError) 2.dp else 1.dp,
            color = if (hasError) Color.Red else outlineVariantDarkHighContrast
        )
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            if (imagePath.isNotEmpty()) {
                // Show captured image
                AsyncImage(
                    model = imagePath,
                    contentDescription = title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                // Show capture placeholder
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CameraAlt,
                        contentDescription = "Camera",
                        modifier = Modifier.size(48.dp),
                        tint = outlineVariantDarkHighContrast
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = title,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = outlineVariantDarkHighContrast
                    )
                }
                }
            }
        }
    }

    @Composable
    fun CameraModal(
    imageType: String,
        onImageCaptured: (String) -> Unit,
        onDismiss: () -> Unit
    ) {
    var imageCapture: ImageCapture? by remember { mutableStateOf(null) }
    var cameraProvider by remember { mutableStateOf<ProcessCameraProvider?>(null) }
        val context = LocalContext.current
        val lifecycleOwner = LocalLifecycleOwner.current

        Dialog(
            onDismissRequest = onDismiss,
            properties = DialogProperties(
                dismissOnBackPress = true,
            dismissOnClickOutside = false,
                usePlatformDefaultWidth = false
            )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                .fillMaxHeight(.5f)
                .background(Color.Black)
            ) {
            // Camera preview
                AndroidView(
                    factory = { ctx ->
                        PreviewView(ctx).apply {
                            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                    }
                },
                modifier = Modifier.fillMaxSize()
            ) { previewView ->
                val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
                cameraProviderFuture.addListener({
                    cameraProvider = cameraProviderFuture.get()
                    
                    val preview = Preview.Builder().build()
                    imageCapture = ImageCapture.Builder()
                        .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                        .build()

                    val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

                    try {
                        cameraProvider?.unbindAll()
                        cameraProvider?.bindToLifecycle(
                            lifecycleOwner,
                            cameraSelector,
                            preview,
                            imageCapture
                        )
                        preview.setSurfaceProvider(previewView.surfaceProvider)
                    } catch (e: Exception) {
                        Log.e("CameraModal", "Camera binding failed", e)
                    }
                }, ContextCompat.getMainExecutor(context))
            }

            // Camera controls
                Column(
                    modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.5f))
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                    // Close button
                        IconButton(
                            onClick = onDismiss,
                        modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                        // Capture button
                    IconButton(
                            onClick = {
                            imageCapture?.let { capture ->
                                val photoFile = File(
                                    context.getExternalFilesDir(Environment.DIRECTORY_PICTURES),
                                    "${imageType}_${System.currentTimeMillis()}.jpg"
                                )

                                val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()

                                capture.takePicture(
                                    outputOptions,
                                    ContextCompat.getMainExecutor(context),
                                    object : ImageCapture.OnImageSavedCallback {
                                        override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                                            onImageCaptured(photoFile.absolutePath)
                                            onDismiss()
                                        }

                                        override fun onError(exception: ImageCaptureException) {
                                            Log.e("CameraModal", "Image capture failed", exception)
                                        }
                                    }
                                )
                            }
                        },
                        modifier = Modifier.size(80.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                .size(64.dp)
                                    .background(Color.White, CircleShape)
                                .border(4.dp, Color.Gray, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = "Capture",
                                tint = Color.Black,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }

                    // Placeholder for symmetry
                    Spacer(modifier = Modifier.size(48.dp))
                    }
                }
            }
        }
    }

@Composable
fun EnrollmentSummaryItem(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "$label:",
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = Color.Gray,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.Normal,
            color = Color.Black,
            modifier = Modifier.weight(2f),
            textAlign = TextAlign.End
        )
        }
    }
