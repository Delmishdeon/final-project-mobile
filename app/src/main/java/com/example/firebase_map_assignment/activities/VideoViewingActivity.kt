package com.example.firebase_map_assignment.activities

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.firebase_map_assignment.R
import com.example.firebase_map_assignment.adapters.VideoAdapter
import com.example.firebase_map_assignment.data.VideoData
import com.example.firebase_map_assignment.repository.FirebaseRepository
import kotlinx.coroutines.*

class VideoViewingActivity : Activity() {

    private lateinit var progressBar: ProgressBar
    private lateinit var errorContainer: LinearLayout
    private lateinit var errorText: TextView
    private lateinit var btnRetry: Button
    private lateinit var noVideosContainer: LinearLayout
    private lateinit var btnGoBackToRecord: Button
    private lateinit var recyclerViewVideos: RecyclerView
    private lateinit var btnBack: Button
    private lateinit var btnExitApp: Button

    private lateinit var repository: FirebaseRepository
    private lateinit var videoAdapter: VideoAdapter
    private var videos = mutableListOf<VideoData>()
    
    // Use a coroutine scope for this activity
    private val activityScope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        try {
            setContentView(R.layout.activity_video_viewing)
            Log.d("VideoViewingActivity", "Layout set successfully")
            
            initializeViews()
            initializeRepository()
            initializeRecyclerView()
            setupClickListeners()
            loadVideos()
        } catch (e: Exception) {
            Log.e("VideoViewingActivity", "Error in onCreate", e)
            Toast.makeText(this, "Error loading video viewer: ${e.message}", Toast.LENGTH_LONG).show()
            finish()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        // Cancel all coroutines when activity is destroyed
        activityScope.cancel()
    }

    private fun initializeViews() {
        try {
            progressBar = findViewById(R.id.progressBar)
            errorContainer = findViewById(R.id.errorContainer)
            errorText = findViewById(R.id.errorText)
            btnRetry = findViewById(R.id.btnRetry)
            noVideosContainer = findViewById(R.id.noVideosContainer)
            btnGoBackToRecord = findViewById(R.id.btnGoBackToRecord)
            recyclerViewVideos = findViewById(R.id.recyclerViewVideos)
            btnBack = findViewById(R.id.btnBack)
            btnExitApp = findViewById(R.id.btnExitApp)
            Log.d("VideoViewingActivity", "Views initialized successfully")
        } catch (e: Exception) {
            Log.e("VideoViewingActivity", "Error initializing views", e)
            throw e
        }
    }

    private fun initializeRepository() {
        repository = FirebaseRepository()
    }

    private fun initializeRecyclerView() {
        videoAdapter = VideoAdapter(videos) { video ->
            playVideo(video)
        }
        recyclerViewVideos.layoutManager = LinearLayoutManager(this)
        recyclerViewVideos.adapter = videoAdapter
    }

    private fun setupClickListeners() {
        btnRetry.setOnClickListener {
            loadVideos()
        }

        btnGoBackToRecord.setOnClickListener {
            finish()
        }

        btnBack.setOnClickListener {
            finish()
        }

        btnExitApp.setOnClickListener {
            finishAffinity() // Close the entire app
        }
    }

    private fun loadVideos() {
        showLoading()
        activityScope.launch {
            try {
                val result = repository.getUserVideos()
                hideLoading()
                
                if (result.isSuccess) {
                    val videoList = result.getOrNull() ?: emptyList()
                    videos.clear()
                    videos.addAll(videoList)
                    videoAdapter.notifyDataSetChanged()
                    
                    if (videos.isEmpty()) {
                        showNoVideos()
                    } else {
                        showVideoList()
                    }
                } else {
                    val errorMessage = result.exceptionOrNull()?.message ?: "Failed to load videos"
                    showError(errorMessage)
                }
            } catch (e: Exception) {
                hideLoading()
                Log.e("VideoViewingActivity", "Error loading videos", e)
                showError("Error loading videos: ${e.message}")
            }
        }
    }

    private fun playVideo(video: VideoData) {
        try {
            // Open video in external video player
            val intent = Intent(Intent.ACTION_VIEW)
            intent.setDataAndType(Uri.parse(video.downloadUrl), "video/*")
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            
            if (intent.resolveActivity(packageManager) != null) {
                startActivity(intent)
            } else {
                Toast.makeText(this, "No video player app found", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            Log.e("VideoViewingActivity", "Error playing video", e)
            Toast.makeText(this, "Error playing video: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showLoading() {
        progressBar.visibility = View.VISIBLE
        errorContainer.visibility = View.GONE
        noVideosContainer.visibility = View.GONE
        recyclerViewVideos.visibility = View.GONE
    }

    private fun hideLoading() {
        progressBar.visibility = View.GONE
    }

    private fun showError(message: String) {
        errorText.text = message
        errorContainer.visibility = View.VISIBLE
        noVideosContainer.visibility = View.GONE
        recyclerViewVideos.visibility = View.GONE
    }

    private fun showNoVideos() {
        errorContainer.visibility = View.GONE
        noVideosContainer.visibility = View.VISIBLE
        recyclerViewVideos.visibility = View.GONE
    }

    private fun showVideoList() {
        errorContainer.visibility = View.GONE
        noVideosContainer.visibility = View.GONE
        recyclerViewVideos.visibility = View.VISIBLE
    }
}
