package com.example.firebase_map_assignment.screens

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.firebase_map_assignment.auth.AuthHelper
import com.example.firebase_map_assignment.navigation.Screen
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.common.api.ApiException
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val authHelper = remember { AuthHelper(context) }
    
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isSignUp by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    
    // Google Sign-In launcher
    val googleSignInLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            try {
                val account = task.getResult(ApiException::class.java)
                account.idToken?.let { idToken ->
                    scope.launch {
                        val result = authHelper.signInWithGoogle(idToken)
                        if (result.isSuccess) {
                            navController.navigate(Screen.PersonalInfo.route) {
                                popUpTo(Screen.Login.route) { inclusive = true }
                            }
                        } else {
                            errorMessage = result.exceptionOrNull()?.message ?: "Google sign-in failed"
                        }
                    }
                }
            } catch (e: ApiException) {
                errorMessage = "Google sign-in failed: ${e.message}"
            }
        }
    }
    
    // Check if user is already logged in
    LaunchedEffect(Unit) {
        if (authHelper.getCurrentUser() != null) {
            navController.navigate(Screen.PersonalInfo.route) {
                popUpTo(Screen.Login.route) { inclusive = true }
            }
        }
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = if (isSignUp) "Sign Up" else "Login",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 32.dp)
        )
        
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth()
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth()
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        if (errorMessage.isNotEmpty()) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }
        
        Button(
            onClick = {
                if (email.isBlank() || password.isBlank()) {
                    errorMessage = "Please fill in all fields"
                    return@Button
                }
                
                isLoading = true
                scope.launch {
                    val result = if (isSignUp) {
                        authHelper.signUpWithEmail(email, password)
                    } else {
                        authHelper.signInWithEmail(email, password)
                    }
                    
                    isLoading = false
                    if (result.isSuccess) {
                        navController.navigate(Screen.PersonalInfo.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    } else {
                        val exception = result.exceptionOrNull()
                        errorMessage = when {
                            exception?.message?.contains("user-not-found") == true -> 
                                "No account found. Please sign up first."
                            exception?.message?.contains("wrong-password") == true -> 
                                "Invalid email or password. Please try again."
                            exception?.message?.contains("invalid-email") == true -> 
                                "Invalid email format."
                            exception?.message?.contains("weak-password") == true -> 
                                "Password should be at least 6 characters."
                            exception?.message?.contains("email-already-in-use") == true -> 
                                "Email already in use. Please try logging in."
                            else -> exception?.message ?: "Authentication failed"
                        }
                    }
                }
            },
            enabled = !isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp))
            } else {
                Text(if (isSignUp) "Sign Up" else "Login")
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        TextButton(
            onClick = { isSignUp = !isSignUp }
        ) {
            Text(if (isSignUp) "Already have an account? Login" else "Don't have an account? Sign Up")
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Text("Or sign in with:", style = MaterialTheme.typography.bodyMedium)
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Google Sign-In Button
        Button(
            onClick = {
                googleSignInLauncher.launch(authHelper.getGoogleSignInIntent())
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Sign in with Google")
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // Facebook Sign-In Button
        Button(
            onClick = {
                authHelper.setupFacebookLogin(
                    onSuccess = {
                        navController.navigate(Screen.PersonalInfo.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    },
                    onError = { error ->
                        errorMessage = error
                    }
                )
                authHelper.signInWithFacebook()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Sign in with Facebook")
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // Anonymous Sign-In Button
        Button(
            onClick = {
                scope.launch {
                    val result = authHelper.signInAnonymously()
                    if (result.isSuccess) {
                        navController.navigate(Screen.PersonalInfo.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    } else {
                        errorMessage = result.exceptionOrNull()?.message ?: "Anonymous sign-in failed"
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Continue as Guest")
        }
    }
}