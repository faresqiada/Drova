package com.example.data.notify

import com.example.domain.notify.ActivationNotifier

/**
 * Default channel: nothing is sent out. The approval writes the role onto the profile and the app
 * shows the new state on the next sign-in or refresh.
 *
 * To switch to email or WhatsApp, implement [ActivationNotifier] and hand it to the repository;
 * no other file changes.
 */
class InAppActivationNotifier : ActivationNotifier {
    override suspend fun notifyActivated(userId: String, email: String, phone: String, role: String) {
        // Deliberately empty: the notice is the profile state the app already reads.
    }
}
