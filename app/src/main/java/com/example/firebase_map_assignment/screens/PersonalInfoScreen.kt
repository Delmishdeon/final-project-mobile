package com.example.firebase_map_assignment.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.firebase_map_assignment.auth.AuthHelper
import com.example.firebase_map_assignment.data.SpinnerData
import com.example.firebase_map_assignment.data.UserData
import com.example.firebase_map_assignment.navigation.Screen
import com.example.firebase_map_assignment.repository.FirebaseRepository
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonalInfoScreen(navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repository = remember { FirebaseRepository() }
    val authHelper = remember { AuthHelper(context) }
    
    var firstName by remember { mutableStateOf("") }
    var familyName by remember { mutableStateOf("") }
    var selectedAge by remember { mutableStateOf("") }
    var selectedCity by remember { mutableStateOf("") }
    var selectedCountry by remember { mutableStateOf("") }
    var showConfirmDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    
    // Load existing user data if available
    LaunchedEffect(Unit) {
        val result = repository.getUserData()
        if (result.isSuccess) {
            val userData = result.getOrNull()
            userData?.let {
                firstName = it.firstName
                familyName = it.familyName
                selectedAge = it.age
                selectedCity = it.city
                selectedCountry = it.country
            }
        }
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Personal Information",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 32.dp)
        )
        
        OutlinedTextField(
            value = firstName,
            onValueChange = { firstName = it },
            label = { Text("First Name") },
            modifier = Modifier.fillMaxWidth()
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        OutlinedTextField(
            value = familyName,
            onValueChange = { familyName = it },
            label = { Text("Family Name") },
            modifier = Modifier.fillMaxWidth()
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Age Spinner
        SpinnerField(
            label = "Age",
            selectedValue = selectedAge,
            options = SpinnerData.ages,
            onValueSelected = { selectedAge = it }
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // City Spinner
        SpinnerField(
            label = "City",
            selectedValue = selectedCity,
            options = SpinnerData.cities,
            onValueSelected = { selectedCity = it }
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Country Spinner
        SpinnerField(
            label = "Country",
            selectedValue = selectedCountry,
            options = SpinnerData.countries,
            onValueSelected = { selectedCountry = it }
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        if (errorMessage.isNotEmpty()) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Button(
                onClick = { showLogoutDialog = true }
            ) {
                Text("Back")
            }
            
            Button(
                onClick = {
                    if (firstName.isBlank() || familyName.isBlank() || 
                        selectedAge.isBlank() || selectedCity.isBlank() || selectedCountry.isBlank()) {
                        errorMessage = "Please fill in all fields"
                        return@Button
                    }
                    showConfirmDialog = true
                },
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp))
                } else {
                    Text("Submit")
                }
            }
            
            Button(
                onClick = { navController.navigate(Screen.Questions.route) }
            ) {
                Text("Next")
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Profile Dashboard button
        OutlinedButton(
            onClick = { navController.navigate(Screen.Profile.route) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("View Profile Dashboard")
        }
    }
    
    // Confirmation Dialog
    if (showConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            title = { Text("Confirm Information") },
            text = { Text("Are you sure you want to save this information?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showConfirmDialog = false
                        isLoading = true
                        scope.launch {
                            val userData = UserData(
                                firstName = firstName,
                                familyName = familyName,
                                age = selectedAge,
                                city = selectedCity,
                                country = selectedCountry
                            )
                            
                            val result = repository.saveUserData(userData)
                            isLoading = false
                            
                            if (result.isSuccess) {
                                errorMessage = ""
                            } else {
                                errorMessage = result.exceptionOrNull()?.message ?: "Failed to save data"
                            }
                        }
                    }
                ) {
                    Text("Yes")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showConfirmDialog = false }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
    
    // Logout Confirmation Dialog
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Logout") },
            text = { Text("Are you sure you want to logout? This will clear all your session data and take you back to the login screen.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        // Perform logout
                        authHelper.signOut()
                        // Navigate to login screen and clear back stack
                        navController.navigate(Screen.Login.route) {
                            popUpTo(navController.graph.startDestinationId) {
                                inclusive = true
                            }
                        }
                    }
                ) {
                    Text("Logout")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showLogoutDialog = false }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpinnerField(
    label: String,
    selectedValue: String,
    options: List<String>,
    onValueSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = selectedValue,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor()
        )
        
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onValueSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}