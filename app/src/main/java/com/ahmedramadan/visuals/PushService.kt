package com.ahmedramadan.visuals

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

/**
 * Receives the data-only pushes sent by the push-fanout function and shows them
 * on the same notification channel the lead check already uses.
 */
class PushService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        // Kept locally so it can be sent as soon as an admin session exists.
        DeviceTokens.savePending(this, token)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        val data = message.data
        val title = data["title"]?.takeIf { it.isNotBlank() } ?: "Artelligence"
        val body = data["body"]?.takeIf { it.isNotBlank() } ?: return
        LeadAlerts.notify(this, title, body)
    }
}
