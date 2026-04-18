package com.mahant.videocall.ui.activity

import android.os.Bundle
import android.util.Log
import com.mahant.videocall.utils.Constants
import org.jitsi.meet.sdk.JitsiMeet
import org.jitsi.meet.sdk.JitsiMeetActivity
import org.jitsi.meet.sdk.JitsiMeetConferenceOptions
import java.net.URL

/**
 * JitsiCallActivity - Wraps JitsiMeetActivity for seamless meeting experience.
 *
 * Jitsi Meet SDK handles everything:
 * - Video/Audio
 * - Screen sharing
 * - Chat
 * - Participants list
 * - Meeting controls
 *
 * No API key needed! Uses meet.jit.si public server.
 */
class JitsiCallActivity : JitsiMeetActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        val roomName = intent.getStringExtra(Constants.KEY_ROOM_NAME) ?: "VideoConnectRoom"

        try {
            val serverUrl = URL(Constants.JITSI_SERVER_URL)

            // Configure default settings
            val defaultOptions = JitsiMeetConferenceOptions.Builder()
                .setServerURL(serverUrl)
                .setFeatureFlag("welcomepage.enabled", false)
                .setFeatureFlag("call-integration.enabled", false)
                .build()
            JitsiMeet.setDefaultConferenceOptions(defaultOptions)

            // Build conference options
            val options = JitsiMeetConferenceOptions.Builder()
                .setServerURL(serverUrl)
                .setRoom(roomName)
                .setAudioMuted(false)
                .setVideoMuted(false)
                .setAudioOnly(false)
                .setFeatureFlag("welcomepage.enabled", false)
                .setFeatureFlag("prejoinpage.enabled", true)
                .setFeatureFlag("chat.enabled", true)
                .setFeatureFlag("invite.enabled", true)
                .setFeatureFlag("recording.enabled", false)
                .setFeatureFlag("live-streaming.enabled", false)
                .setFeatureFlag("meeting-name.enabled", true)
                .setFeatureFlag("raise-hand.enabled", true)
                .setFeatureFlag("tile-view.enabled", true)
                .build()

            // Join the meeting
            join(options)

        } catch (e: Exception) {
            Log.e("JitsiCallActivity", "Error launching Jitsi: ${e.message}")
            finish()
        }

        super.onCreate(savedInstanceState)
    }
}
