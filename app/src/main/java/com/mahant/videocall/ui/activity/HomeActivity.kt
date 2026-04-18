package com.mahant.videocall.ui.activity

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.mahant.videocall.databinding.ActivityHomeBinding
import com.mahant.videocall.utils.Constants
import com.mahant.videocall.utils.PermissionHelper
import com.mahant.videocall.utils.toast

class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupClickListeners()
    }

    private fun setupClickListeners() {

        // Agora Create Room
        binding.btnAgoraCreate.setOnClickListener {
            val name    = binding.etAgoraName.text.toString().trim()
            val channel = binding.etAgoraRoom.text.toString().trim()
            when {
                name.isEmpty()    -> toast("Please enter your name")
                channel.isEmpty() -> toast("Please enter a room name")
                else -> launchAgoraCall(name, channel)
            }
        }

        // Agora Join Room
        binding.btnAgoraJoin.setOnClickListener {
            val name    = binding.etAgoraName.text.toString().trim()
            val channel = binding.etAgoraRoom.text.toString().trim()
            when {
                name.isEmpty()    -> toast("Please enter your name")
                channel.isEmpty() -> toast("Please enter the room name to join")
                else -> launchAgoraCall(name, channel)
            }
        }

        // Jitsi Join / Create
        binding.btnJitsiJoin.setOnClickListener {
            val room = binding.etJitsiRoom.text.toString().trim()
            if (room.isEmpty()) {
                toast("Please enter a meeting room name")
            } else {
                launchJitsiCall(room)
            }
        }
    }

    private fun launchAgoraCall(userName: String, channelName: String) {
        if (!PermissionHelper.hasPermissions(this)) {
            PermissionHelper.requestPermissions(this)
            return
        }
        Intent(this, AgoraCallActivity::class.java).apply {
            putExtra(Constants.KEY_CHANNEL, channelName)
            putExtra(Constants.KEY_USER_NAME, userName)
            startActivity(this)
        }
    }

    private fun launchJitsiCall(roomName: String) {
        Intent(this, JitsiCallActivity::class.java).apply {
            putExtra(Constants.KEY_ROOM_NAME, roomName)
            startActivity(this)
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PermissionHelper.PERMISSION_REQUEST_CODE) {
            if (PermissionHelper.arePermissionsGranted(grantResults)) {
                toast("Permissions granted! Please try again.")
            } else {
                toast("Camera and Microphone permissions are required")
            }
        }
    }
}
