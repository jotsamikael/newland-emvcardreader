package com.example.reademv.ui.login

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.LocalTextStyle
import androidx.compose.material.icons.Icons
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.Text
import androidx.compose.material.TextFieldDefaults
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.reademv.R
import com.example.reademv.ui.components.VspacerComponent
import com.example.reademv.ui.components.generalComponents.GradientButton
import com.example.reademv.ui.components.generalComponents.GradientHeader
import com.example.reademv.ui.theme.primaryContainerLight
import com.example.reademv.ui.theme.primaryLight
import com.example.reademv.ui.theme.outlineVariantDarkHighContrast
import com.example.reademv.ui.theme.primaryContainerLightMediumContrast
import android.widget.Toast
import com.example.reademv.utils.Destinations
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextDecoration
import com.example.reademv.ui.components.HspacerComponent
import com.example.reademv.ui.components.generalComponents.FooterComposable

@Composable
fun LoginFormScreen(
    loginFormViewModel: LoginFormViewModel = hiltViewModel(),
    navController: NavController
) {
    val state = loginFormViewModel.state
    val context = LocalContext.current

    // Purple to pink gradient
    val gradient = Brush.verticalGradient(
        colors = listOf(
            primaryLight,
            primaryContainerLight
        )
    )
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F9FA))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Gradient Header
            GradientHeader(
                appName = stringResource(R.string.app_name),
                gradient = gradient
            )
            
            // Login Form Content
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Login Title
                Text(
                    text = "Login",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF333333),
                    textAlign = TextAlign.Center
                )
                
                VspacerComponent(32)
                
                // Email Input Field
                OutlinedTextField(
                    value = state.email,
                    onValueChange = {
                        loginFormViewModel.onEvent(
                            LoginFormEvent.emailChanged(it)
                        )
                    },
                    colors = TextFieldDefaults.outlinedTextFieldColors(
                        unfocusedLabelColor = outlineVariantDarkHighContrast,
                        unfocusedBorderColor = outlineVariantDarkHighContrast,
                        focusedBorderColor = primaryContainerLightMediumContrast,
                        focusedLabelColor = primaryContainerLightMediumContrast,
                        cursorColor = primaryContainerLightMediumContrast,
                    ),
                    leadingIcon = {
                        Icon(
                            Icons.Rounded.Email,
                            tint = outlineVariantDarkHighContrast,
                            contentDescription = "email"
                        )
                    },
                    label = {
                        Text(
                            text = "Email",
                            color = outlineVariantDarkHighContrast,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Medium
                        )
                    },
                    placeholder = {
                        Text(
                            text = "Enter your email",
                            color = outlineVariantDarkHighContrast,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Medium
                        )
                    },
                    isError = state.emailError != null,
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    ),
                    textStyle = LocalTextStyle.current.copy(
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = primaryLight
                    )
                )
                
                if (state.emailError != null) {
                    Text(
                        text = state.emailError,
                        color = Color.Red,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                
                VspacerComponent(16)
                
                // Password Input Field
                OutlinedTextField(
                    value = state.password,
                    onValueChange = {
                        loginFormViewModel.onEvent(
                            LoginFormEvent.passwordChanged(it)
                        )
                    },
                    colors = TextFieldDefaults.outlinedTextFieldColors(
                        unfocusedLabelColor = outlineVariantDarkHighContrast,
                        unfocusedBorderColor = outlineVariantDarkHighContrast,
                        focusedBorderColor = primaryContainerLightMediumContrast,
                        focusedLabelColor = primaryContainerLightMediumContrast,
                        cursorColor = primaryContainerLightMediumContrast,
                    ),
                    leadingIcon = {
                        Icon(
                            Icons.Rounded.Lock,
                            tint = outlineVariantDarkHighContrast,
                            contentDescription = "password"
                        )
                    },
                    label = {
                        Text(
                            text = "Password",
                            color = outlineVariantDarkHighContrast,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Medium
                        )
                    },
                    placeholder = {
                        Text(
                            text = "Enter your password",
                            color = outlineVariantDarkHighContrast,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Medium
                        )
                    },
                    visualTransformation = PasswordVisualTransformation(),
                    isError = state.passwordError != null,
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    textStyle = LocalTextStyle.current.copy(
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = primaryLight
                    )
                )
                
                if (state.passwordError != null) {
                    Text(
                        text = state.passwordError,
                        color = Color.Red,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                


                VspacerComponent(32)
                
                // Login Button
                GradientButton(
                    text = "Login",
                    gradient = gradient,
                    onClick = {
                        loginFormViewModel.onEvent(LoginFormEvent.Submit)
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                VspacerComponent(32)
                Row(horizontalArrangement = Arrangement.Center) {
                    Text("Server Settings",
                        color = Color.Gray,
                        fontSize = 18.sp,
                        textDecoration= TextDecoration.Underline,
                        modifier = Modifier
                        .clickable {
                        navController.navigate(Destinations.RemoteConfigurationScreen.toString())
                    })
                     HspacerComponent(16)
                    Text("Contact Support",
                        color = Color.Gray,
                        fontSize = 18.sp,
                        textDecoration= TextDecoration.Underline,
                        modifier = Modifier
                            .clickable {
                                //TODO: Open Email App, with pre-filled subject and To
                                val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
                                    data = Uri.parse("mailto:support@bribank.com")
                                    putExtra(Intent.EXTRA_SUBJECT, "Support Request")
                                    putExtra(Intent.EXTRA_TEXT, "Login problem.")

                                }
                                context.startActivity(emailIntent)
                            })
                }
            }
        }
    }
    
    // Handle UI events
    LaunchedEffect(key1 = Unit) {
        loginFormViewModel.eventFlow.collect { event ->
            when (event) {
                is LoginFormViewModel.UiEvent.ShowToast -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }
                is LoginFormViewModel.UiEvent.NavigateToHome -> {
                    navController.navigate(Destinations.HomeScreen.toString()) {
                        popUpTo(Destinations.LoginScreen.toString()) { inclusive = true }
                    }
                }
            }
        }
    }
    FooterComposable()

}