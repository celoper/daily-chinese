package com.dailychineseword.ui

import android.app.Activity
import android.content.Intent
import android.os.Bundle

/**
 * Starts [WordDialogActivity] and leaves, without drawing anything.
 *
 * A tap on the widget comes from the launcher, so the system plays the launcher's own app-launch
 * animation on the window being opened — a scale up that lasts about half a second and which no
 * manifest flag or transition override turns off. That is what made the scrim look like a box
 * growing from the card. Handing the tap to this windowless activity first means the launcher
 * animates nothing anyone can see; the panel is then opened from inside the app, where the
 * transition is ours to switch off, and the only motion left is its own fade.
 */
class WordPanelLauncher : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Warm the word while this window is still being created: the panel then draws it on
        // its first frame instead of appearing after the fade.
        PanelPrewarm.start(this)
        @Suppress("DEPRECATION")
        overridePendingTransition(0, 0)
        startActivity(
            Intent(this, WordDialogActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_ANIMATION),
        )
        finish()
    }
}
