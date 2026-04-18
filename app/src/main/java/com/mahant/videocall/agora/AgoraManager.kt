package com.mahant.videocall.agora

import android.content.Context
import android.view.SurfaceView
import android.view.View
import com.mahant.videocall.utils.Constants
import io.agora.rtc2.ChannelMediaOptions
import io.agora.rtc2.Constants as AgoraConstants
import io.agora.rtc2.IRtcEngineEventHandler
import io.agora.rtc2.RtcEngine
import io.agora.rtc2.RtcEngineConfig
import io.agora.rtc2.video.VideoCanvas
import io.agora.rtc2.video.VideoEncoderConfiguration

class AgoraManager(
    private val context: Context,
    private val listener: AgoraEventListener
) {

    private var rtcEngine: RtcEngine? = null
    private var isMuted      = false
    private var isVideoOff   = false
    private var isSpeakerOn  = true
    private var isUsingFrontCamera = true

    interface AgoraEventListener {
        fun onUserJoined(uid: Int)
        fun onUserOffline(uid: Int)
        fun onJoinChannelSuccess(channel: String, uid: Int)
        fun onError(errorCode: Int, message: String)
    }

    private val eventHandler = object : IRtcEngineEventHandler() {
        override fun onJoinChannelSuccess(channel: String, uid: Int, elapsed: Int) {
            listener.onJoinChannelSuccess(channel, uid)
        }

        override fun onUserJoined(uid: Int, elapsed: Int) {
            listener.onUserJoined(uid)
        }

        override fun onUserOffline(uid: Int, reason: Int) {
            listener.onUserOffline(uid)
        }

        override fun onError(err: Int) {
            listener.onError(err, "Agora Error: $err")
        }
    }

    fun init(): Boolean {
        return try {
            val config = RtcEngineConfig().apply {
                mContext   = context
                mAppId     = Constants.AGORA_APP_ID
                mEventHandler = eventHandler
            }
            rtcEngine = RtcEngine.create(config)
            rtcEngine?.apply {
                enableVideo()
                setVideoEncoderConfiguration(
                    VideoEncoderConfiguration(
                        VideoEncoderConfiguration.VD_640x480,
                        VideoEncoderConfiguration.FRAME_RATE.FRAME_RATE_FPS_30,
                        VideoEncoderConfiguration.STANDARD_BITRATE,
                        VideoEncoderConfiguration.ORIENTATION_MODE.ORIENTATION_MODE_ADAPTIVE
                    )
                )
                setAudioProfile(
                    AgoraConstants.AUDIO_PROFILE_DEFAULT,
                    AgoraConstants.AUDIO_SCENARIO_DEFAULT
                )
                setEnableSpeakerphone(true)
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun setupLocalVideo(container: android.widget.FrameLayout): SurfaceView? {
        return rtcEngine?.let { engine ->
            val surfaceView = SurfaceView(context)
            surfaceView.setZOrderMediaOverlay(true)
            container.addView(surfaceView)
            engine.setupLocalVideo(VideoCanvas(surfaceView, VideoCanvas.RENDER_MODE_HIDDEN, 0))
            engine.startPreview()
            surfaceView
        }
    }

    fun setupRemoteVideo(container: android.widget.FrameLayout, uid: Int): SurfaceView? {
        return rtcEngine?.let { engine ->
            container.removeAllViews()
            val surfaceView = SurfaceView(context)
            container.addView(surfaceView)
            engine.setupRemoteVideo(VideoCanvas(surfaceView, VideoCanvas.RENDER_MODE_HIDDEN, uid))
            surfaceView
        }
    }

    fun joinChannel(channelName: String, uid: Int = 0) {
        val options = ChannelMediaOptions().apply {
            clientRoleType = AgoraConstants.CLIENT_ROLE_BROADCASTER
            channelProfile  = AgoraConstants.CHANNEL_PROFILE_COMMUNICATION
            publishCameraTrack      = true
            publishMicrophoneTrack  = true
        }
        rtcEngine?.joinChannel(Constants.AGORA_TOKEN, channelName, uid, options)
    }

    fun toggleMute(): Boolean {
        isMuted = !isMuted
        rtcEngine?.muteLocalAudioStream(isMuted)
        return isMuted
    }

    fun toggleVideo(): Boolean {
        isVideoOff = !isVideoOff
        rtcEngine?.muteLocalVideoStream(isVideoOff)
        return isVideoOff
    }

    fun toggleSpeaker(): Boolean {
        isSpeakerOn = !isSpeakerOn
        rtcEngine?.setEnableSpeakerphone(isSpeakerOn)
        return isSpeakerOn
    }

    fun flipCamera() {
        isUsingFrontCamera = !isUsingFrontCamera
        rtcEngine?.switchCamera()
    }

    fun leaveChannel() {
        rtcEngine?.leaveChannel()
        rtcEngine?.stopPreview()
    }

    fun destroy() {
        leaveChannel()
        RtcEngine.destroy()
        rtcEngine = null
    }
}
