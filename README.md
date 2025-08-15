# College Assignment App

A multi-page Android app built with Kotlin, Firebase Authentication, Firebase Firestore, Firebase Storage, and Google Maps.

## Features

### Core Pages

1. **Login/Sign-Up Page** - Multiple authentication methods
2. **Personal Information Page** - User data collection with spinners
3. **Questions & Media Options Page** - Interactive Q&A with user data
4. **Map Page** - Google Maps integration with location tracking
5. **Video Recording Page** - Camera integration with Firebase Storage upload

### Authentication Methods

- Email and Password
- Google Sign-In
- Facebook Login
- Anonymous Login (Guest mode)

### Extra Feature: Profile Management

**User Profile Dashboard** - A comprehensive profile management system that includes:

- View and edit personal information
- Upload profile picture to Firebase Storage
- View uploaded videos history
- Account settings and logout functionality
- Data export feature for user privacy compliance

This feature enhances the app by providing users with complete control over their data and a centralized location to manage their account.

## Setup Instructions

### 1. Firebase Configuration

1. Create a new Firebase project at [Firebase Console](https://console.firebase.google.com/)
2. Add an Android app to your project
3. Download `google-services.json` and place it in the `app/` directory
4. Enable the following Firebase services:
   - Authentication (Email/Password, Google, Anonymous)
   - Firestore Database
   - Storage

### 2. Google Maps API

1. Go to [Google Cloud Console](https://console.cloud.google.com/)
2. Enable the Maps SDK for Android
3. Create an API key
4. Replace `YOUR_GOOGLE_MAPS_API_KEY` in `local.properties` with your actual API key

### 3. Facebook Login Setup

1. Create a Facebook App at [Facebook Developers](https://developers.facebook.com/)
2. Get your App ID
3. Replace `YOUR_FACEBOOK_APP_ID` in `app/src/main/res/values/strings.xml`

### 4. Google Sign-In Setup

1. In Firebase Console, go to Authentication > Sign-in method
2. Enable Google sign-in
3. Download the Web client ID
4. Replace `YOUR_WEB_CLIENT_ID` in `AuthHelper.kt`

## Project Structure

```
app/src/main/java/com/example/firebase_map_assignment/
├── auth/
│   └── AuthHelper.kt                 # Authentication helper class
├── data/
│   ├── UserData.kt                   # User data model
│   └── SpinnerData.kt               # Static data for spinners
├── navigation/
│   ├── Screen.kt                     # Screen routes
│   └── AppNavigation.kt             # Navigation setup
├── repository/
│   └── FirebaseRepository.kt        # Firebase operations
├── screens/
│   ├── LoginScreen.kt               # Page 1: Authentication
│   ├── PersonalInfoScreen.kt        # Page 2: User information
│   ├── QuestionsScreen.kt           # Page 3: Q&A and media options
│   ├── MapScreen.kt                 # Page 4: Google Maps
│   └── VideoRecordingScreen.kt      # Page 5: Video recording
├── CollegeAssignmentApplication.kt  # Application class
└── MainActivity.kt                  # Main activity
```

## Key Features Implementation

### Page 1: Login/Sign-Up

- Multiple authentication methods with Firebase Auth
- Error handling for invalid credentials and missing accounts
- Automatic navigation to personal info page on success

### Page 2: Personal Information

- Text fields for first and family name
- Spinners for age, city, and country selection
- Confirmation dialog before saving to Firestore
- Navigation controls (Back/Submit/Next)

### Page 3: Questions & Media Options

- Question spinner with predefined questions
- Dynamic answer display based on stored user data
- Media option buttons (Record Video/View Map)
- Navigation controls

### Page 4: Map

- Google Maps integration with user location
- Marker for Scarborough Town Centre
- Line connecting user location to destination
- Location permission handling

### Page 5: Video Recording

- Camera preview with CameraX
- Start/stop recording functionality
- Video title input dialog
- Upload to Firebase Storage
- Permission handling for camera and microphone

## Dependencies

The app uses the following major dependencies:

- Firebase BOM 33.7.0
- Google Play Services (Auth, Maps, Location)
- Facebook Login SDK
- CameraX for video recording
- Jetpack Compose for UI
- Navigation Compose

## Permissions

The app requires the following permissions:

- Internet access for Firebase
- Location access for Google Maps
- Camera and microphone for video recording
- Network state for connectivity checks

## Error Handling

The app includes comprehensive error handling for:

- Authentication failures
- Network connectivity issues
- Permission denials
- Firebase operation failures
- Camera and location service errors

## Testing

To test the app:

1. Ensure all API keys are properly configured
2. Test each authentication method
3. Verify data persistence in Firestore
4. Test location services and map functionality
5. Record and upload videos to verify storage integration

## Notes

- Replace placeholder API keys and IDs with actual values
- Ensure Firebase project is properly configured
- Test on physical device for camera and location features
- Consider implementing additional security measures for production use
