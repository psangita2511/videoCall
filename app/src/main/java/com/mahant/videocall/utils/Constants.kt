package com.mahant.videocall.utils

object Constants {
    /**
     * ⚠️ REPLACE with your Agora App ID from https://console.agora.io
     * 1. Sign up at console.agora.io (free)
     * 2. Create a project → get App ID
     * 3. Paste it below
     */
    const val AGORA_APP_ID = "YOUR_AGORA_APP_ID_HERE"

    /**
     * For testing without token authentication, leave as empty string.
     * For production, generate tokens from your server.
     */
    const val AGORA_TOKEN = ""

    /**
     * Jitsi Meet server - using the public meet.jit.si server
     * You can host your own Jitsi server and update this URL.
     */
    const val JITSI_SERVER_URL = "https://meet.jit.si"

    // Intent Keys
    const val KEY_ROOM_NAME   = "key_room_name"
    const val KEY_USER_NAME   = "key_user_name"
    const val KEY_CHANNEL     = "key_channel"
    const val KEY_UID         = "key_uid"

    // Call type
    const val CALL_AGORA = "agora"
    const val CALL_JITSI = "jitsi"
}
