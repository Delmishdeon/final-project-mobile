package com.example.firebase_map_assignment.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.firebase_map_assignment.data.FeedbackData
import com.example.firebase_map_assignment.repository.FirebaseRepository
import com.example.firebase_map_assignment.utils.SentimentAnalyzer
import com.example.firebase_map_assignment.utils.EmailSender
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedbackExitScreen(navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repository = remember { FirebaseRepository() }
    
    var feedback by remember { mutableStateOf("") }
    var isSubmitting by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var successMessage by remember { mutableStateOf("") }
    var showExitDialog by remember { mutableStateOf(false) }
    
    // Get current user data
    var userData by remember { mutableStateOf<com.example.firebase_map_assignment.data.UserData?>(null) }
    
    LaunchedEffect(Unit) {
        val result = repository.getUserData()
        if (result.isSuccess) {
            userData = result.getOrNull()
        }
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Exit Feedback",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 24.dp)
        )
        
        Text(
            text = "Before you exit, please share your feedback about the app:",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        OutlinedTextField(
            value = feedback,
            onValueChange = { feedback = it },
            label = { Text("Your Feedback") },
            placeholder = { Text("Tell us about your experience with the app...") },
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp),
            maxLines = 5,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        if (errorMessage.isNotEmpty()) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }
        
        if (successMessage.isNotEmpty()) {
            Text(
                text = successMessage,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            OutlinedButton(
                onClick = { navController.popBackStack() },
                enabled = !isSubmitting
            ) {
                Text("Cancel")
            }
            
            Button(
                onClick = {
                    if (feedback.isBlank()) {
                        errorMessage = "Please enter your feedback before exiting"
                        return@Button
                    }
                    
                    isSubmitting = true
                    errorMessage = ""
                    
                    scope.launch {
                        try {
                            // Analyze sentiment
                            val sentiment = SentimentAnalyzer.analyzeSentiment(feedback)
                            
                            // Create feedback data
                            val feedbackData = FeedbackData(
                                userId = repository.getCurrentUser()?.uid ?: "",
                                userName = userData?.getFullName() ?: "Unknown User",
                                feedback = feedback,
                                sentiment = sentiment
                            )
                            
                            // Save to Firestore
                            val saveResult = repository.saveFeedback(feedbackData)
                            
                            if (saveResult.isSuccess) {
                                // Send email
                                val emailResult = EmailSender.sendFeedbackReport(feedbackData)
                                
                                if (emailResult.isSuccess) {
                                    successMessage = "Feedback submitted successfully! Thank you for using our app."
                                    // Show exit confirmation after 2 seconds
                                    kotlinx.coroutines.delay(2000)
                                    showExitDialog = true
                                } else {
                                    successMessage = "Feedback saved successfully! (Email sending failed, but your feedback is recorded)"
                                    kotlinx.coroutines.delay(2000)
                                    showExitDialog = true
                                }
                            } else {
                                errorMessage = "Failed to save feedback: ${saveResult.exceptionOrNull()?.message}"
                            }
                        } catch (e: Exception) {
                            errorMessage = "Error submitting feedback: ${e.message}"
                        } finally {
                            isSubmitting = false
                        }
                    }
                },
                enabled = !isSubmitting && feedback.isNotBlank()
            ) {
                if (isSubmitting) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Submitting...")
                    }
                } else {
                    Text("Submit & Exit")
                }
            }
        }
    }
    
    // Exit confirmation dialog
    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = { Text("Exit Application") },
            text = { Text("Thank you for your feedback! The app will now close.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        // Exit the app
                        (context as? androidx.activity.ComponentActivity)?.finish()
                    }
                ) {
                    Text("Exit")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { 
                        showExitDialog = false
                        navController.popBackStack()
                    }
                ) {
                    Text("Stay")
                }
            }
        )
    }
}
