package com.example.lab4

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.MediaController
import android.widget.Toast
import android.widget.VideoView
import androidx.fragment.app.Fragment

class VideoFragment : Fragment(R.layout.fragment_video) {
    private var videoView: VideoView? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        videoView = view.findViewById(R.id.videoView)
        val btnPlayVideo = view.findViewById<Button>(R.id.btnPlayVideo)

        val mediaController = MediaController(requireContext())
        mediaController.setAnchorView(videoView)
        videoView?.setMediaController(mediaController)

        btnPlayVideo.setOnClickListener {
            val videoUrl = "https://test-videos.co.uk/vids/sintel/mp4/h264/360/Sintel_360_10s_1MB.mp4"

            Toast.makeText(requireContext(), "Завантаження відео...", Toast.LENGTH_SHORT).show()

            videoView?.setVideoURI(Uri.parse(videoUrl))
            videoView?.requestFocus()
            videoView?.start()
        }
    }

    override fun onPause() {
        super.onPause()
        videoView?.stopPlayback()
    }
}