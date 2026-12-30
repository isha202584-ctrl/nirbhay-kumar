package com.example.voiceai

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent

class VoiceAccessibilityService : AccessibilityService() {

    companion object {
        var instance: VoiceAccessibilityService? = null
        // Apna secret voice password yahan set karein (lowercase mein)
        const val VOICE_PASSWORD = "mera phone kholo"
    }

    private var isUnlocked = false
    private var unlockTimestamp: Long = 0
    private val autoLockTimeoutMs = 30_000L // 30 second baad auto-lock

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}

    override fun onDestroy() {
        super.onDestroy()
        instance = null
    }

    fun processSecureCommand(command: String, isOwnerVoice: Boolean): String {
        if (!isOwnerVoice) {
            return "Access Denied: Ye aapki aawaz nahi hai."
        }

        val text = command.lowercase().trim()

        // Auto-lock check
        if (isUnlocked && (System.currentTimeMillis() - unlockTimestamp > autoLockTimeoutMs)) {
            isUnlocked = false
        }

        // Step 1: Lock/Unlock Password check
        if (text.contains(VOICE_PASSWORD)) {
            isUnlocked = true
            unlockTimestamp = System.currentTimeMillis()
            return "Voice Unlocked! Ab command dijiye."
        }

        if (text.contains("lock karo") || text.contains("band karo")) {
            isUnlocked = false
            return "Voice Assistant Locked."
        }

        // Step 2: Agar locked hai to command reject karo
        if (!isUnlocked) {
            return "Locked hai. Pehle apna voice password bolein."
        }

        // Step 3: Unlock hone par timestamp refresh karo aur command chalao
        unlockTimestamp = System.currentTimeMillis()

        return when {
            text.contains("home") -> {
                performGlobalAction(GLOBAL_ACTION_HOME)
                "Home screen par aa gaye."
            }
            text.contains("back") || text.contains("peeche") -> {
                performGlobalAction(GLOBAL_ACTION_BACK)
                "Back kar diya."
            }
            text.contains("recent") -> {
                performGlobalAction(GLOBAL_ACTION_RECENTS)
                "Recent apps khol diye."
            }
            text.contains("notification") -> {
                performGlobalAction(GLOBAL_ACTION_NOTIFICATIONS)
                "Notifications khol diye."
            }
            text.contains("youtube") -> {
                openApp("com.google.android.youtube")
                "YouTube khol raha hoon."
            }
            text.contains("whatsapp") -> {
                openApp("com.whatsapp")
                "WhatsApp khol raha hoon."
            }
            else -> "Command samajh nahi aaya: $command"
        }
    }

    private fun openApp(packageName: String) {
        val launchIntent = packageManager.getLaunchIntentForPackage(packageName)
        launchIntent?.let {
            it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(it)
        }
    }
}
