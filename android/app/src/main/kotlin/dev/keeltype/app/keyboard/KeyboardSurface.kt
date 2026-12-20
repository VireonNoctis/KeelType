package dev.keeltype.app.keyboard

import android.content.Context
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.accessibility.AccessibilityEvent
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import dev.keeltype.app.R
import dev.keeltype.app.input.FieldKind
import dev.keeltype.app.input.FieldPolicy
import java.util.Locale

internal class KeyboardSurface(
    context: Context,
    private val onText: (String) -> Unit,
    private val onBackspace: () -> Unit,
    private val onEnter: () -> Unit,
) : LinearLayout(context) {
    private enum class Action {
        CHARACTER,
        SHIFT,
        SYMBOLS,
        BACKSPACE,
        SPACE,
        ENTER,
    }

    private data class KeySpec(
        val label: String,
        val description: String,
        val action: Action = Action.CHARACTER,
        val value: String = label,
        val weight: Float = 1f,
        val muted: Boolean = false,
    )

    private var kind = FieldKind.UNKNOWN
    private var inputType = InputType.TYPE_NULL
    private var enterLabel = "Enter"
    private var shifted = false
    private var symbols = false

    init {
        orientation = VERTICAL
        gravity = Gravity.CENTER
        setPadding(6.dp(), 8.dp(), 6.dp(), 8.dp())
        setBackgroundColor(context.getColor(R.color.kt_canvas))
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_YES
    }

    fun configure(policy: FieldPolicy, editorInfo: EditorInfo?) {
        kind = policy.kind
        inputType = editorInfo?.inputType ?: InputType.TYPE_NULL
        shifted = false
        symbols = false
        enterLabel = actionLabel(editorInfo?.imeOptions ?: EditorInfo.IME_ACTION_NONE)
        render()
    }

    private fun render() {
        removeAllViews()

        if (kind == FieldKind.PASSWORD) {
            addView(TextView(context).apply {
                text = "SECURE INPUT"
                textSize = 10f
                letterSpacing = 0.12f
                setTextColor(context.getColor(R.color.kt_ink_muted))
                gravity = Gravity.CENTER
                setPadding(0, 0, 0, 8.dp())
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT))
        }

        when (kind) {
            FieldKind.NUMBER, FieldKind.DATE_TIME -> renderNumeric()
            FieldKind.PHONE -> renderPhone()
            else -> if (symbols) renderSymbols() else renderLetters()
        }
    }

    private fun renderLetters() {
        addRow("qwertyuiop".map { character(it.toString()) })
        addRow("asdfghjkl".map { character(it.toString()) }, inset = 10)
        addRow(
            listOf(KeySpec("⇧", "Shift", Action.SHIFT, weight = 1.4f, muted = true)) +
                "zxcvbnm".map { character(it.toString()) } +
                KeySpec("⌫", "Backspace", Action.BACKSPACE, weight = 1.4f, muted = true),
        )

        val bottom = mutableListOf(
            KeySpec("?123", "Switch to symbols", Action.SYMBOLS, weight = 1.35f, muted = true),
        )
        when (kind) {
            FieldKind.EMAIL -> bottom += character("@")
            FieldKind.URI -> bottom += character("/")
            else -> bottom += character(",")
        }
        bottom += KeySpec("Space", "Space", Action.SPACE, weight = 4f)
        when (kind) {
            FieldKind.EMAIL -> bottom += character(".")
            FieldKind.URI -> bottom += character(".")
            else -> bottom += character(".")
        }
        bottom += KeySpec(enterLabel, enterLabel, Action.ENTER, weight = 1.55f, muted = true)
        addRow(bottom)
    }

    private fun renderSymbols() {
        addRow("1234567890".map { character(it.toString()) })
        addRow("@#$%&-+()".map { character(it.toString()) }, inset = 8)
        addRow(
            listOf(KeySpec("ABC", "Switch to letters", Action.SYMBOLS, weight = 1.4f, muted = true)) +
                "*/:;!?".map { character(it.toString()) } +
                KeySpec("⌫", "Backspace", Action.BACKSPACE, weight = 1.4f, muted = true),
        )
        addRow(listOf(
            character(","),
            KeySpec("Space", "Space", Action.SPACE, weight = 4f),
            character("."),
            KeySpec(enterLabel, enterLabel, Action.ENTER, weight = 1.55f, muted = true),
        ))
    }

    private fun renderNumeric() {
        addRow(listOf("1", "2", "3").map(::character))
        addRow(listOf("4", "5", "6").map(::character))
        addRow(listOf("7", "8", "9").map(::character))

        val bottom = mutableListOf<KeySpec>()
        if (inputType and InputType.TYPE_NUMBER_FLAG_SIGNED != 0) {
            bottom += character("-")
        }
        bottom += character("0")
        if (inputType and InputType.TYPE_NUMBER_FLAG_DECIMAL != 0 ||
            kind == FieldKind.DATE_TIME
        ) {
            bottom += character(if (kind == FieldKind.DATE_TIME) ":" else ".")
        }
        bottom += KeySpec("⌫", "Backspace", Action.BACKSPACE, weight = 1.25f, muted = true)
        bottom += KeySpec(enterLabel, enterLabel, Action.ENTER, weight = 1.5f, muted = true)
        addRow(bottom)
    }

    private fun renderPhone() {
        addRow(listOf("1", "2", "3").map(::character))
        addRow(listOf("4", "5", "6").map(::character))
        addRow(listOf("7", "8", "9").map(::character))
        addRow(listOf("+", "0", "*", "#").map(::character) + KeySpec(
            "⌫", "Backspace", Action.BACKSPACE, weight = 1.25f, muted = true,
        ))
        addRow(listOf(KeySpec(
            enterLabel, enterLabel, Action.ENTER, weight = 1f, muted = true,
        )))
    }

    private fun addRow(keys: List<KeySpec>, inset: Int = 0) {
        val row = LinearLayout(context).apply {
            orientation = HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(inset.dp(), 0, inset.dp(), 0)
        }

        keys.forEachIndexed { index, spec ->
            val button = createButton(spec)
            val params = LayoutParams(0, resources.getDimensionPixelSize(R.dimen.kt_key_height), spec.weight)
            params.marginStart = if (index == 0) 0 else 3.dp()
            params.marginEnd = 3.dp()
            row.addView(button, params)
        }

        addView(row, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT).apply {
            bottomMargin = 5.dp()
        })
    }

    private fun createButton(spec: KeySpec): Button {
        val displayed = if (shifted &&
            spec.action == Action.CHARACTER &&
            spec.value.length == 1 &&
            spec.value[0].isLetter()
        ) {
            spec.value.uppercase(Locale.getDefault())
        } else {
            spec.label
        }

        return Button(context).apply {
            text = displayed
            textSize = if (spec.action == Action.ENTER) 12f else 16f
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            isAllCaps = false
            contentDescription = spec.description
            minHeight = 0
            minWidth = 0
            minimumHeight = 0
            minimumWidth = 0
            stateListAnimator = null
            setPadding(0, 0, 0, 0)
            setTextColor(context.getColor(R.color.kt_ink))
            background = GradientDrawable().apply {
                setColor(context.getColor(
                    if (spec.muted) R.color.kt_surface_raised else R.color.kt_key,
                ))
                cornerRadius = 9.dp().toFloat()
                setStroke(1.dp(), context.getColor(R.color.kt_line))
            }
            setOnClickListener {
                when (spec.action) {
                    Action.CHARACTER -> {
                        onText(if (displayed.length == 1 && shifted && spec.value[0].isLetter()) displayed else spec.value)
                        if (shifted) {
                            shifted = false
                            render()
                        }
                    }
                    Action.SHIFT -> {
                        shifted = !shifted
                        render()
                    }
                    Action.SYMBOLS -> {
                        symbols = !symbols
                        render()
                    }
                    Action.BACKSPACE -> onBackspace()
                    Action.SPACE -> onText(" ")
                    Action.ENTER -> onEnter()
                }
            }
        }
    }

    private fun character(value: String) = KeySpec(
        label = value,
        description = value,
        value = value,
    )

    private fun actionLabel(options: Int): String {
        if (options and EditorInfo.IME_FLAG_NO_ENTER_ACTION != 0) return "Enter"
        return when (options and EditorInfo.IME_MASK_ACTION) {
            EditorInfo.IME_ACTION_GO -> "Go"
            EditorInfo.IME_ACTION_SEARCH -> "Search"
            EditorInfo.IME_ACTION_SEND -> "Send"
            EditorInfo.IME_ACTION_NEXT -> "Next"
            EditorInfo.IME_ACTION_PREVIOUS -> "Previous"
            EditorInfo.IME_ACTION_DONE -> "Done"
            else -> "Enter"
        }
    }

    private fun Int.dp(): Int = (this * resources.displayMetrics.density).toInt()
}
