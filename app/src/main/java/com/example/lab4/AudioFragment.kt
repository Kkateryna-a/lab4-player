package com.example.lab4

import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.SeekBar
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment

class AudioFragment : Fragment(R.layout.fragment_audio) {

    private var mediaPlayer: MediaPlayer? = null
    private var seekBar: SeekBar? = null

    private var selectedAudioUri: Uri? = null

    private val handler = Handler(Looper.getMainLooper())
    private lateinit var runnable: Runnable

    private val pickAudioLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            selectedAudioUri = uri
            stopAudio()
            Toast.makeText(requireContext(), "Файл обрано! Натисніть Play", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val btnPickAudio = view.findViewById<Button>(R.id.btnPickAudio)
        val btnPlay = view.findViewById<ImageButton>(R.id.btnPlay)
        val btnPause = view.findViewById<Button>(R.id.btnPause)
        val btnStop = view.findViewById<Button>(R.id.btnStop)
        seekBar = view.findViewById(R.id.seekBar)

        btnPickAudio.setOnClickListener {
            pickAudioLauncher.launch("audio/*")
        }

        btnPlay.setOnClickListener {
            if (mediaPlayer == null) {
                mediaPlayer = if (selectedAudioUri != null) {
                    MediaPlayer.create(requireContext(), selectedAudioUri)
                } else {
                    MediaPlayer.create(requireContext(), R.raw.music)
                }

                if (mediaPlayer != null) {
                    seekBar?.max = mediaPlayer!!.duration
                } else {
                    Toast.makeText(requireContext(), "Помилка відтворення файлу", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
            }
            mediaPlayer?.start()
            updateSeekBar()
        }

        btnPause.setOnClickListener {
            if (mediaPlayer?.isPlaying == true) {
                mediaPlayer?.pause()
                handler.removeCallbacks(runnable)
            }
        }

        btnStop.setOnClickListener { stopAudio() }

        seekBar?.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    mediaPlayer?.seekTo(progress)
                }
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
    }

    private fun updateSeekBar() {
        runnable = Runnable {
            if (mediaPlayer != null) {
                seekBar?.progress = mediaPlayer!!.currentPosition
                handler.postDelayed(runnable, 1000)
            }
        }
        handler.postDelayed(runnable, 1000)
    }

    override fun onPause() {
        super.onPause()
        stopAudio()
    }

    private fun stopAudio() {
        if (mediaPlayer != null) {
            mediaPlayer?.stop()
            mediaPlayer?.release()
            mediaPlayer = null
            seekBar?.progress = 0
            if (::runnable.isInitialized) {
                handler.removeCallbacks(runnable)
            }
        }
    }
}