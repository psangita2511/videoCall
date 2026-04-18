package com.mahant.videocall.ui.activity

import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.mahant.videocall.agora.AgoraManager
import com.mahant.videocall.databinding.ActivityAgoraCallBinding
import com.mahant.videocall.utils.Constants
import com.mahant.videocall.utils.gone
import com.mahant.videocall.utils.toast
import com.mahant.videocall.utils.toCallDuration
import com.mahant.videocall.utils.visible

class AgoraCallActivity : AppCompatActivity(), AgoraManager.AgoraEventListener {

    private lateinit var binding: ActivityAgoraCallBinding
    private lateinit var agoraManager: AgoraManager

    private var channelName = ""
    private var userName    = ""
    private var participantCount = 1
    private var isMuted     = false
    private var isVideoOff  = false
    private var isSpeaker   = true

    // Timer
    private val handler = Handler(Looper.getMainLooper())
    private var startTime = 0L
    private val timerRunnable = object : Runnable {
        override fun run() {
            val elapsed = System.currentTimeMillis() - startTime
            binding.tvTimer.text = elapsed.toCallDuration()
            handler.postDelayed(this, 1000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAgoraCallBinding.inflate(layoutInflater)
        setContentView(binding.root)

        channelName = intent.getStringExtra(Constants.KEY_CHANNEL) ?: "default-room"
        userName    = intent.getStringExtra(Constants.KEY_USER_NAME) ?: "User"

        binding.tvRoomName.text = channelName

        setupControls()
        initAgora()
    }

    private fun initAgora() {
        agoraManager = AgoraManager(this, this)
        val success = agoraManager.init()
        if (!success) {
            toast("Failed to initialize Agora. Check your App ID in Constants.kt")
            finish()
            return
        }
        agoraManager.setupLocalVideo(binding.localVideoContainer)
        agoraManager.joinChannel(channelName)
        binding.tvStatus.text = "Connecting…"
    }

    private fun setupControls() {
        binding.btnBack.setOnClickListener { endCall() }

        binding.btnEndCall.setOnClickListener { endCall() }

        binding.btnMute.setOnClickListener {
            isMuted = agoraManager.toggleMute()
            if (isMuted) {
                binding.btnMute.setBackgroundResource(com.mahant.videocall.R.drawable.bg_control_active)
                binding.btnMute.setImageResource(com.mahant.videocall.R.drawable.ic_mic_off)
            } else {
                binding.btnMute.setBackgroundResource(com.mahant.videocall.R.drawable.bg_control_btn)
                binding.btnMute.setImageResource(com.mahant.videocall.R.drawable.ic_mic)
            }
        }

        binding.btnVideo.setOnClickListener {
            isVideoOff = agoraManager.toggleVideo()
            if (isVideoOff) {
                binding.btnVideo.setBackgroundResource(com.mahant.videocall.R.drawable.bg_control_active)
                binding.btnVideo.setImageResource(com.mahant.videocall.R.drawable.ic_videocam_off)
            } else {
                binding.btnVideo.setBackgroundResource(com.mahant.videocall.R.drawable.bg_control_btn)
                binding.btnVideo.setImageResource(com.mahant.videocall.R.drawable.ic_video)
            }
        }

        binding.btnSpeaker.setOnClickListener {
            isSpeaker = agoraManager.toggleSpeaker()
            binding.btnSpeaker.setBackgroundResource(
                if (isSpeaker) com.mahant.videocall.R.drawable.bg_control_btn
                else com.mahant.videocall.R.drawable.bg_control_active
            )
        }

        binding.btnFlipCamera.setOnClickListener {
            agoraManager.flipCamera()
        }

        // Drag local video (simple click swap)
        binding.localVideoContainer.setOnClickListener {
            // Swap local and remote containers
        }
    }

    // ── Agora Callbacks ──────────────────────────────────────────────────────

    override fun onJoinChannelSuccess(channel: String, uid: Int) {
        runOnUiThread {
            binding.tvStatus.text = "Live"
            binding.statusDot.setBackgroundColor(Color.parseColor("#43D4B7"))
            startTime = System.currentTimeMillis()
            handler.post(timerRunnable)
        }
    }

    override fun onUserJoined(uid: Int) {
        runOnUiThread {
            participantCount++
            binding.tvParticipants.text = "👤 $participantCount participants"
            binding.remoteAvatarLayout.gone()
            agoraManager.setupRemoteVideo(binding.remoteVideoContainer, uid)
        }
    }

    override fun onUserOffline(uid: Int) {
        runOnUiThread {
            participantCount = maxOf(1, participantCount - 1)
            binding.tvParticipants.text = "👤 $participantCount participant"
            binding.remoteVideoContainer.removeAllViews()
            binding.remoteAvatarLayout.visible()
        }
    }

    override fun onError(errorCode: Int, message: String) {
        runOnUiThread { toast(message) }
    }

    private fun endCall() {
        handler.removeCallbacks(timerRunnable)
        agoraManager.destroy()
        finish()
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(timerRunnable)
        agoraManager.destroy()
    }

    override fun onBackPressed() {
        endCall()
    }
}
