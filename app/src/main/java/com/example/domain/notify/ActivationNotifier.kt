package com.example.domain.notify

/**
 * The one place an activation notice leaves the app.
 *
 * The approval itself always writes the new role onto the person's profile, and the app shows the
 * new state when they open it. Whether an extra notice also goes out by email or WhatsApp is
 * decided here, so swapping the channel never touches the approval flow.
 */
interface ActivationNotifier {
    suspend fun notifyActivated(userId: String, email: String, phone: String, role: String)
}
