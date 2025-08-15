package com.example.firebase_map_assignment.repository

import com.example.firebase_map_assignment.data.UserData
import com.example.firebase_map_assignment.data.VideoData
import com.example.firebase_map_assignment.data.FeedbackData
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await
import java.io.File

class FirebaseRepository {
    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()
    
    fun getCurrentUser() = auth.currentUser
    
    suspend fun saveUserData(userData: UserData): Result<Unit> {
        return try {
            val userId = auth.currentUser?.uid ?: return Result.failure(Exception("User not logged in"))
            val userDataWithId = userData.copy(userId = userId)
            
            firestore.collection("users")
                .document(userId)
                .set(userDataWithId)
                .await()
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getUserData(): Result<UserData> {
        return try {
            val userId = auth.currentUser?.uid ?: return Result.failure(Exception("User not logged in"))
            
            val document = firestore.collection("users")
                .document(userId)
                .get()
                .await()
            
            val userData = document.toObject(UserData::class.java)
                ?: return Result.failure(Exception("User data not found"))
            
            Result.success(userData)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun uploadVideo(videoFile: File, title: String): Result<String> {
        return try {
            val userId = auth.currentUser?.uid ?: return Result.failure(Exception("User not logged in"))
            
            if (!videoFile.exists()) {
                return Result.failure(Exception("Video file does not exist"))
            }
            
            if (videoFile.length() == 0L) {
                return Result.failure(Exception("Video file is empty"))
            }
            
            val fileName = "${userId}_${title}_${System.currentTimeMillis()}.mp4"
            val storageRef = storage.reference.child("videos/$fileName")
            
           
            storageRef.putFile(android.net.Uri.fromFile(videoFile)).await()
            val downloadUrl = storageRef.downloadUrl.await()
            
          
            
            // Save video metadata to Firestore
            val videoData = VideoData(
                id = fileName,
                title = title,
                downloadUrl = downloadUrl.toString(),
                uploadDate = System.currentTimeMillis(),
                userId = userId
            )
            
           
            firestore.collection("videos")
                .document(fileName)
                .set(videoData)
                .await()
            
           
            Result.success(downloadUrl.toString())
        } catch (e: Exception) {
           
            Result.failure(e)
        }
    }
    
    suspend fun getUserVideos(): Result<List<VideoData>> {
        return try {
            val userId = auth.currentUser?.uid ?: return Result.failure(Exception("User not logged in"))
            
           
            val snapshot = firestore.collection("videos")
                .whereEqualTo("userId", userId)
                .get()
                .await()
            
            val videos = snapshot.documents.mapNotNull { doc ->
                doc.toObject(VideoData::class.java)
            }
            
        
            
            
            Result.success(videos)
        } catch (e: Exception) {
           
            Result.failure(e)
        }
    }
    
    suspend fun saveFeedback(feedbackData: FeedbackData): Result<Unit> {
        return try {
            val feedbackId = firestore.collection("feedback").document().id
            val feedbackWithId = feedbackData.copy(id = feedbackId)
            
            firestore.collection("feedback")
                .document(feedbackId)
                .set(feedbackWithId)
                .await()
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    fun signOut() {
        auth.signOut()
    }
}