package com.example.firebase_map_assignment.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.firebase_map_assignment.R
import com.example.firebase_map_assignment.data.VideoData
import java.text.SimpleDateFormat
import java.util.*

class VideoAdapter(
    private val videos: List<VideoData>,
    private val onPlayClick: (VideoData) -> Unit
) : RecyclerView.Adapter<VideoAdapter.VideoViewHolder>() {

    class VideoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val videoTitle: TextView = itemView.findViewById(R.id.videoTitle)
        val videoUploadDate: TextView = itemView.findViewById(R.id.videoUploadDate)
        val btnPlayVideo: Button = itemView.findViewById(R.id.btnPlayVideo)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VideoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_video, parent, false)
        return VideoViewHolder(view)
    }

    override fun onBindViewHolder(holder: VideoViewHolder, position: Int) {
        val video = videos[position]
        
        holder.videoTitle.text = video.title
        
        val dateFormat = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
        holder.videoUploadDate.text = "Uploaded: ${dateFormat.format(Date(video.uploadDate))}"
        
        holder.btnPlayVideo.setOnClickListener {
            onPlayClick(video)
        }
    }

    override fun getItemCount(): Int = videos.size
}
