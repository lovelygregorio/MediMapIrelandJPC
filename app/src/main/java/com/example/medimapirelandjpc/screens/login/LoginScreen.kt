package com.example.medimapirelandjpc.screens.login

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.medimapirelandjpc.viewmodels.AuthViewModel
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.CustomCredential
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.example.medimapirelandjpc.R
import kotlinx.coroutines.launch

// User login screen
@Composable
fun LoginScreen(
    authViewModel: AuthViewModel, onRegisterClick: () -> Unit
) {

    var email by rememberSaveable {
        mutableStateOf("")
    }

    var password by remember {
        mutableStateOf("")
    }

    var passwordVisible by remember {
        mutableStateOf(false)
    }

    val isLoading by authViewModel.isLoading.collectAsStateWithLifecycle()

    val message by authViewModel.message.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),

        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center
    ) {

        // Google Sign-In configuration
        val context = LocalContext.current

        val credentialManager = remember(context) {
            CredentialManager.create(context)
        }

        val coroutineScope = rememberCoroutineScope()

        var googleSignInError by remember {
            mutableStateOf<String?>(null)
        }

        var googleLoading by remember {
            mutableStateOf(false)
        }

        // MediMap Ireland icon
        Icon(
            imageVector = Icons.Default.LocalHospital,
            contentDescription = "MediMap Ireland",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(80.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "MediMap Ireland",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Healthcare facilities at your fingertips",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "Welcome back!", style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Email input
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email Address") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Password input
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            singleLine = true,

            visualTransformation = if (passwordVisible) VisualTransformation.None
            else PasswordVisualTransformation(),

            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password
            ),

            trailingIcon = {
                IconButton(
                    onClick = {
                        passwordVisible = !passwordVisible
                    }) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Default.VisibilityOff
                        else Icons.Default.Visibility,

                        contentDescription = if (passwordVisible) "Hide password"
                        else "Show password"
                    )
                }
            },

            modifier = Modifier.fillMaxWidth()
        )

        // Password reset
        TextButton(
            onClick = {
                authViewModel.resetPassword(email)
            }, enabled = !isLoading, modifier = Modifier.align(Alignment.End)
        ) {
            Text("Forgot password?")
        }

        // Display authentication messages
        message?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Spacer(modifier = Modifier.height(16.dp))


        // Login button
        Button(
            onClick = {
                googleSignInError = null
                authViewModel.loginUser(email, password)
            },
            enabled = !isLoading && !googleLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {

            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text("Login")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        // Divider between authentication methods
        Row(
            modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically
        ) {
            HorizontalDivider(
                modifier = Modifier.weight(1f)
            )

            Text(
                text = "OR", modifier = Modifier.padding(horizontal = 16.dp)
            )

            HorizontalDivider(
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

// Google Sign-In button
        OutlinedButton(
            onClick = {

                googleSignInError = null
                authViewModel.clearMessage()
                googleLoading = true

                coroutineScope.launch {

                    try {

                        // Configure Google Sign-In
                        val googleOption = GetSignInWithGoogleOption.Builder(
                            context.getString(
                                R.string.default_web_client_id
                            )
                        ).build()

                        // Build credential request
                        val request =
                            GetCredentialRequest.Builder().addCredentialOption(googleOption).build()

                        // Display Google account selection
                        val result = credentialManager.getCredential(
                            context = context, request = request
                        )

                        val credential = result.credential

                        // Retrieve Google ID token
                        if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {

                            val googleCredential = GoogleIdTokenCredential.createFrom(
                                credential.data
                            )

                            // Authenticate using Firebase
                            authViewModel.signInWithGoogle(
                                googleCredential.idToken
                            )

                        } else {
                            googleSignInError = "Unsupported Google credential."
                        }

                    } catch (e: GetCredentialCancellationException) {

                        googleSignInError = null

                    } catch (e: GetCredentialException) {

                        android.util.Log.e(
                            "GoogleSignIn",
                            "Credential error: ${e.type}",
                            e
                        )

                        googleSignInError =
                            "Google Sign-In failed: ${e.javaClass.simpleName}"

                    } catch (e: GoogleIdTokenParsingException) {

                        googleSignInError = "Unable to retrieve Google account information."

                    } finally {

                        googleLoading = false
                    }
                }
            },

            enabled = !isLoading && !googleLoading,

            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {

            if (googleLoading) {

                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp)
                )

            } else {

                Text("Sign in with Google")
            }
        }

// Display Google authentication errors
        googleSignInError?.let {

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = it, color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        // Navigate to registration
        TextButton(
            enabled = !isLoading, onClick = {
                authViewModel.clearMessage()
                onRegisterClick()
            }) {
            Text("Don't have an account? Register")
        }
    }
}