package dev.keeltype.app

import android.app.Activity
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private val horizontalInset = 24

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
        content.addView(label("KEELTYPE / SETTINGS", 11, R.color.kt_ink_muted, true))
        content.addView(label("Your keyboard.\nYour control.", 30, R.color.kt_ink, true).apply {
            setPadding(0, 18.dp(), 0, 12.dp())
        })
        content.addView(label(
            "A native settings foundation. Keyboard activation and typing arrive in Phase 2.",
            14, R.color.kt_ink_muted
        ).apply { setPadding(0, 0, 0, 26.dp()) })

        section(content, "PERSONALISE", "Languages and layouts", "Choose installed language packs and keyboard arrangements.")
        section(content, "APPEARANCE", "Keyboard appearance", "Key shape, contrast, typography and motion preferences.")
        section(content, "PRIVACY", "Privacy and learning", "Local processing, sensitive fields and encrypted personal data.")
        section(content, "INPUT", "Typing preferences", "Suggestions, correction, gestures and accessibility.")
        section(content, "ABOUT", "About KeelType", "Version 0.1.0 · Always free · No advertisements")

        val scroll = ScrollView(this).apply { isFillViewport = true }
        scroll.addView(content)
        setContentView(scroll)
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
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { bottomMargin = 4.dp() })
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
