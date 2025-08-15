package com.example.firebase_map_assignment.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.firebase_map_assignment.data.SpinnerData
import com.example.firebase_map_assignment.data.UserData
import com.example.firebase_map_assignment.navigation.Screen
import com.example.firebase_map_assignment.repository.FirebaseRepository
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuestionsScreen(navController: NavController) {
    val scope = rememberCoroutineScope()
    val repository = remember { FirebaseRepository() }
    
    var selectedQuestion by remember { mutableStateOf("") }
    var answer by remember { mutableStateOf("") }
    var userData by remember { mutableStateOf<UserData?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    
    // Load user data
    LaunchedEffect(Unit) {
        val result = repository.getUserData()
        if (result.isSuccess) {
            userData = result.getOrNull()
        }
        isLoading = false
    }
    
    // Update answer when question changes
    LaunchedEffect(selectedQuestion) {
        userData?.let { user ->
            answer = when (selectedQuestion) {
                "What is my name?" -> user.firstName
                "What is my family name?" -> user.familyName
                "What is my full name?" -> user.getFullName()
                "What year was I born?" -> user.getBirthYear()
                "What city am I living in?" -> user.city
                "What country am I living in?" -> user.country
                else -> ""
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
            text = "Questions & Media Options",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 32.dp)
        )
        
        if (isLoading) {
            CircularProgressIndicator()
        } else {
            // Question Spinner
            var expanded by remember { mutableStateOf(false) }
            
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                OutlinedTextField(
                    value = selectedQuestion,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Select a Question") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                )
                
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    SpinnerData.questions.forEach { question ->
                        DropdownMenuItem(
                            text = { Text(question) },
                            onClick = {
                                selectedQuestion = question
                                expanded = false
                            }
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Answer field
            OutlinedTextField(
                value = answer,
                onValueChange = {},
                label = { Text("Answer") },
                readOnly = true,
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Media Options
            Text(
                text = "Media Options",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            
            Button(
                onClick = { navController.navigate(Screen.VideoRecording.route) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Record Video")
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Button(
                onClick = { navController.navigate(Screen.Map.route) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("View Map")
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Navigation buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Button(
                    onClick = { navController.popBackStack() }
                ) {
                    Text("Back")
                }
                
                Button(
                    onClick = { navController.navigate(Screen.Map.route) }
                ) {
                    Text("Next")
                }
            }
        }
    }
}