package com.example.firebase_map_assignment.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import com.example.firebase_map_assignment.navigation.Screen
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.MapView
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.gms.maps.model.PolylineOptions
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb

@Composable
fun MapScreen(navController: NavController) {
    val context = LocalContext.current
    var hasLocationPermission by remember { mutableStateOf(false) }
    var userLocation by remember { mutableStateOf<LatLng?>(null) }
    var googleMap by remember { mutableStateOf<GoogleMap?>(null) }
    
    // Scarborough Town Centre coordinates
    val scarboroughTownCentre = LatLng(43.7764, -79.2580)
    
    // Location permission launcher
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        hasLocationPermission = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        
        if (hasLocationPermission) {
            getCurrentLocation { location ->
                userLocation = location
                googleMap?.let { map ->
                    setupMap(map, location, scarboroughTownCentre)
                }
            }
        }
    }
    
    // Check permissions on launch
    LaunchedEffect(Unit) {
        hasLocationPermission = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        
        if (!hasLocationPermission) {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        } else {
            getCurrentLocation { location ->
                userLocation = location
                googleMap?.let { map ->
                    setupMap(map, location, scarboroughTownCentre)
                }
            }
        }
    }
    
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Map View",
                style = MaterialTheme.typography.headlineMedium
            )
        }
        
        // Map
        if (hasLocationPermission) {
            AndroidView(
                factory = { context ->
                    MapView(context).apply {
                        onCreate(null)
                        getMapAsync { map ->
                            googleMap = map
                            userLocation?.let { location ->
                                setupMap(map, location, scarboroughTownCentre)
                            }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) { mapView ->
                mapView.onResume()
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
                    Text("Location permission required to show map")
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            locationPermissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        }
                    ) {
                        Text("Grant Permission")
                    }
                }
            }
        }
        
        // Navigation buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Button(
                onClick = { navController.popBackStack() }
            ) {
                Text("Back")
            }
            
            Button(
                onClick = { navController.navigate(Screen.VideoRecording.route) }
            ) {
                Text("Next")
            }
        }
    }
}

private fun getCurrentLocation(onLocationReceived: (LatLng) -> Unit) {
    // For demo purposes, using a default location (Toronto)
    // In a real app, you would use LocationServices to get actual location
    val defaultLocation = LatLng(43.6532, -79.3832) // Toronto coordinates
    onLocationReceived(defaultLocation)
}

private fun setupMap(
    map: GoogleMap,
    userLocation: LatLng,
    scarboroughTownCentre: LatLng
) {
    // Add marker for user location
    map.addMarker(
        MarkerOptions()
            .position(userLocation)
            .title("Your Location")
    )
    
    // Add marker for Scarborough Town Centre
    map.addMarker(
        MarkerOptions()
            .position(scarboroughTownCentre)
            .title("Scarborough Town Centre")
    )
    
    // Draw line between locations
    map.addPolyline(
        PolylineOptions()
            .add(userLocation, scarboroughTownCentre)
            .color(Color.Blue.toArgb())
            .width(5f)
    )
    
    // Move camera to show both points
    val bounds = com.google.android.gms.maps.model.LatLngBounds.Builder()
        .include(userLocation)
        .include(scarboroughTownCentre)
        .build()
    
    map.moveCamera(CameraUpdateFactory.newLatLngBounds(bounds, 100))
}