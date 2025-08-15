package com.example.firebase_map_assignment.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.video.*
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import com.example.firebase_map_assignment.repository.FirebaseRepository
import com.example.firebase_map_assignment.navigation.Screen
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoRecordingScreen(navController: NavController) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    val repository = remember { FirebaseRepository() }
    
    var hasCameraPermission by remember { mutableStateOf(false) }
    var isRecording by remember { mutableStateOf(false) }
    var videoTitle by remember { mutableStateOf("") }
    var showSaveDialog by remember { mutableStateOf(false) }
    var currentVideoFile by remember { mutableStateOf<File?>(null) }
    var errorMessage by remember { mutableStateOf("") }
    var isUploading by remember { mutableStateOf(false) }
    
    var videoCapture by remember { mutableStateOf<VideoCapture<Recorder>?>(null) }
    var recording by remember { mutableStateOf<Recording?>(null) }
    var cameraExecutor by remember { mutableStateOf<ExecutorService?>(null) }
    
    // Camera permission launcher
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        hasCameraPermission = permissions[Manifest.permission.CAMERA] == true &&
                permissions[Manifest.permission.RECORD_AUDIO] == true
    }
    
    // Check permissions on launch
    LaunchedEffect(Unit) {
        hasCameraPermission = ContextCompat.checkSelfPermission(
            context, Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(
                    context, Manifest.permission.RECORD_AUDIO
                ) == PackageManager.PERMISSION_GRANTED
        
        if (!hasCameraPermission) {
            cameraPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.CAMERA,
                    Manifest.permission.RECORD_AUDIO
                )
            )
        } else {
            cameraExecutor = Executors.newSingleThreadExecutor()
        }
    }
    
    // Cleanup
    DisposableEffect(Unit) {
        onDispose {
            cameraExecutor?.shutdown()
        }
    }
    
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // Header
        Text(
            text = "Video Recording",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(16.dp)
        )
        
        // Camera Preview
        if (hasCameraPermission) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                AndroidView(
                    factory = { context ->
                        PreviewView(context).apply {
                            setupCamera(
                                context = context,
                                lifecycleOwner = lifecycleOwner,
                                previewView = this,
                                onVideoCaptureReady = { capture ->
                                    videoCapture = capture
                                }
                            )
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Camera and microphone permissions required")
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            cameraPermissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.CAMERA,
                                    Manifest.permission.RECORD_AUDIO
                                )
                            )
                        }
                    ) {
                        Text("Grant Permissions")
                    }
                }
            }
        }
        
        // Controls
        if (hasCameraPermission) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (errorMessage.isNotEmpty()) {
                    Text(
                        text = errorMessage,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                }
                
                // Recording button
                Button(
                    onClick = {
                        if (isRecording) {
                            // Stop recording
                            recording?.stop()
                            recording = null
                            isRecording = false
                            showSaveDialog = true
                        } else {
                            // Start recording
                            videoCapture?.let { capture ->
                                val videoFile = createVideoFile(context)
                                currentVideoFile = videoFile
                              
                                
                                val outputOptions = FileOutputOptions.Builder(videoFile).build()
                                
                                recording = capture.output
                                    .prepareRecording(context, outputOptions)
                                    .apply {
                                        if (ContextCompat.checkSelfPermission(
                                                context, Manifest.permission.RECORD_AUDIO
                                            ) == PackageManager.PERMISSION_GRANTED
                                        ) {
                                            withAudioEnabled()
                                        }
                                    }
                                    .start(ContextCompat.getMainExecutor(context)) { recordEvent ->
                                        when (recordEvent) {
                                            is VideoRecordEvent.Start -> {
                                                isRecording = true
                                                errorMessage = ""
                                               
                                            }
                                            is VideoRecordEvent.Finalize -> {
                                                if (!recordEvent.hasError()) {
                                                    Log.d("VideoRecording", "Recording finished successfully")
                                                    
                                                } else {
                                                    errorMessage = "Recording failed: ${recordEvent.error}"
                                                    Log.e("VideoRecording", "Recording error", recordEvent.cause)
                                                }
                                            }
                                        }
                                    }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (isRecording) "Stop Recording" else "Start Recording")
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Navigation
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
                        onClick = { navController.navigate(Screen.VideoViewing.route) }
                    ) {
                        Text("View Recordings")
                    }
                }
            }
        }
    }
    
    // Save Dialog
    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text("Save Video") },
            text = {
                Column {
                    Text("Enter a title for your video:")
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = videoTitle,
                        onValueChange = { videoTitle = it },
                        label = { Text("Video Title") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (videoTitle.isNotBlank() && currentVideoFile != null) {
                            
                            
                            showSaveDialog = false
                            isUploading = true
                            scope.launch {
                                val result = repository.uploadVideo(currentVideoFile!!, videoTitle)
                                isUploading = false
                                if (result.isSuccess) {
                                    errorMessage = "Video uploaded successfully!"
                                    videoTitle = ""
                                  
                                } else {
                                    errorMessage = result.exceptionOrNull()?.message ?: "Upload failed"
                                   
                                }
                            }
                        } else {
                            errorMessage = "Please enter a video title"
                        }
                    },
                    enabled = !isUploading
                ) {
                    if (isUploading) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp))
                    } else {
                        Text("Save")
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { 
                        showSaveDialog = false
                        videoTitle = ""
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

private fun setupCamera(
    context: Context,
    lifecycleOwner: androidx.lifecycle.LifecycleOwner,
    previewView: PreviewView,
    onVideoCaptureReady: (VideoCapture<Recorder>) -> Unit
) {
    val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
    
    cameraProviderFuture.addListener({
        try {
            val cameraProvider = cameraProviderFuture.get()
            
            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(previewView.surfaceProvider)
            }
            
            val recorder = Recorder.Builder()
                .setQualitySelector(QualitySelector.from(Quality.HIGHEST))
                .build()
            val videoCapture = VideoCapture.withOutput(recorder)
            
            val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
            
            cameraProvider.unbindAll()
            cameraProvider.bindToLifecycle(
                lifecycleOwner,
                cameraSelector,
                preview,
                videoCapture
            )
            
            onVideoCaptureReady(videoCapture)
        } catch (exc: Exception) {
            // Handle camera binding error
        }
    }, ContextCompat.getMainExecutor(context))
}

private fun createVideoFile(context: Context): File {
    val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
    val fileName = "VIDEO_${timeStamp}.mp4"
    val file = File(context.getExternalFilesDir(null), fileName)
   
    
    // Ensure parent directory exists
    file.parentFile?.mkdirs()
    
    return file
}