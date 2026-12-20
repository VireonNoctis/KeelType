package dev.keeltype.app

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Intent
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.view.inputmethod.InputMethodInfo
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import dev.keeltype.app.ime.KeelTypeImeService

class MainActivity : Activity() {
    private val horizontalInset = 24
    private lateinit var keyboardStatus: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = getColor(R.color.kt_canvas)
        window.navigationBarColor = getColor(R.color.kt_canvas)
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or
            View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(horizontalInset.dp(), 28.dp(), horizontalInset.dp(), 28.dp())
            setBackgroundColor(getColor(R.color.kt_canvas))
        }

        content.addView(label("KEELTYPE / KEYBOARD", 11, R.color.kt_ink_muted, true))
        content.addView(label("Your keyboard.\nYour control.", 30, R.color.kt_ink, true).apply {
            setPadding(0, 18.dp(), 0, 12.dp())
        })
        content.addView(label(
            "A native, offline-first keyboard. This early build supports direct typing; language tools and encrypted personal storage are still in development.",
            14, R.color.kt_ink_muted
        ).apply { setPadding(0, 0, 0, 22.dp()) })

        section(content, "SETUP / 01", "Enable KeelType", "Android controls which keyboards are enabled. Open system settings and enable KeelType.")
        content.addView(actionButton("Open keyboard settings", ::openKeyboardSettings))

        section(content, "SETUP / 02", "Choose KeelType", "After enabling it, select KeelType in Android's keyboard picker.")
        content.addView(actionButton("Choose active keyboard", ::showKeyboardPicker))

        section(content, "STATUS", "Android keyboard state", "Status is read from Android each time this screen resumes.")
        keyboardStatus = label("Checking keyboard status…", 14, R.color.kt_ink, true).apply {
            setPadding(0, 0, 0, 18.dp())
            setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE)
        }
        content.addView(keyboardStatus)

        section(
            content,
            "IN THIS BUILD",
            "Direct native input",
            "QWERTY, symbols, shift, space, backspace, editor actions and numeric, phone, email and URL layouts."
        )
        section(
            content,
            "PRIVACY",
            "No typing history",
            "This build does not save, transmit or learn from typed content. Password and unknown fields do not expose surrounding editor text."
        )
        section(
            content,
            "IN DEVELOPMENT",
            "Local language tools",
            "Prediction, dictionaries, autocorrect, encrypted personal storage and device sync are not active yet."
        )
        section(content, "ABOUT", "Always free", "No advertisements, subscriptions or paid features.")

        val scroll = ScrollView(this).apply { isFillViewport = true }
        scroll.addView(content)
        setContentView(scroll)
        updateKeyboardStatus()
    }

    override fun onResume() {
        super.onResume()
        if (::keyboardStatus.isInitialized) updateKeyboardStatus()
    }

    private fun openKeyboardSettings() {
        try {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        } catch (_: ActivityNotFoundException) {
            keyboardStatus.text = "Android did not expose keyboard settings. Open device Settings and search for “On-screen keyboard” or “Manage keyboards”."
        } catch (_: SecurityException) {
            keyboardStatus.text = "Android blocked the keyboard settings handoff. Open device Settings and search for “Manage keyboards”."
        }
    }

    private fun showKeyboardPicker() {
        if (!isKeyboardEnabled()) {
            keyboardStatus.text = "Enable KeelType in Android keyboard settings before selecting it."
            return
        }
        getSystemService(InputMethodManager::class.java).showInputMethodPicker()
    }

    private fun updateKeyboardStatus() {
        keyboardStatus.text = when {
            isKeyboardSelected() -> "KeelType is active. Open a text field in another app to start typing."
            isKeyboardEnabled() -> "KeelType is enabled. Choose it in Android's keyboard picker to make it active."
            else -> "KeelType is not enabled yet. Use Open keyboard settings, then return here."
        }
    }

    private fun isKeyboardEnabled(): Boolean {
        val serviceName = ComponentName(this, KeelTypeImeService::class.java).className
        return getSystemService(InputMethodManager::class.java)
            .enabledInputMethodList
            .any { info: InputMethodInfo ->
                info.packageName == packageName && info.serviceName == serviceName
            }
    }

    private fun isKeyboardSelected(): Boolean {
        val selected = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.DEFAULT_INPUT_METHOD,
        ) ?: return false
        return ComponentName.unflattenFromString(selected) ==
            ComponentName(this, KeelTypeImeService::class.java)
    }

    private fun section(parent: LinearLayout, eyebrow: String, title: String, description: String) {
        parent.addView(label(eyebrow, 10, R.color.kt_ink_muted, true).apply {
            setPadding(0, 18.dp(), 0, 8.dp())
        })
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16.dp(), 15.dp(), 16.dp(), 15.dp())
            background = getDrawable(R.drawable.kt_settings_card)
        }
        card.addView(label(title, 16, R.color.kt_ink, true))
        card.addView(label(description, 13, R.color.kt_ink_muted).apply {
            setPadding(0, 6.dp(), 0, 0)
        })
        parent.addView(card, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT,
        ).apply { bottomMargin = 4.dp() })
    }

    private fun actionButton(title: String, action: () -> Unit) = Button(this).apply {
        text = title
        textSize = 14f
        isAllCaps = false
        typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        setTextColor(getColor(R.color.kt_inverse_ink))
        background = GradientDrawable().apply {
            setColor(getColor(R.color.kt_inverse))
            cornerRadius = 12.dp().toFloat()
        }
        minHeight = 48.dp()
        setPadding(16.dp(), 0, 16.dp(), 0)
        gravity = Gravity.CENTER
        setOnClickListener { action() }
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            52.dp(),
        ).apply {
            topMargin = 4.dp()
            bottomMargin = 6.dp()
        }
    }

    private fun label(text: String, size: Int, color: Int, medium: Boolean = false) =
        TextView(this).apply {
            this.text = text
            textSize = size.toFloat()
            setTextColor(getColor(color))
            typeface = if (medium) Typeface.create("sans-serif-medium", Typeface.NORMAL)
                else Typeface.create("sans-serif", Typeface.NORMAL)
            gravity = Gravity.START
            includeFontPadding = false
        }

    private fun Int.dp(): Int = (this * resources.displayMetrics.density).toInt()
}
