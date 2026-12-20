package dev.keeltype.app.ime

import android.inputmethodservice.InputMethodService
import android.os.SystemClock
import android.icu.text.BreakIterator
import android.text.InputType
import android.view.InputDevice
import android.view.KeyCharacterMap
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import dev.keeltype.app.input.FieldPolicy
import dev.keeltype.app.keyboard.KeyboardSurface
import java.util.Locale

class KeelTypeImeService : InputMethodService() {
    private var fieldPolicy = FieldPolicy.from(null)
    private var inputActive = false
    private var keyboardSurface: KeyboardSurface? = null

    override fun onCreateInputView(): View {
        return KeyboardSurface(
            context = this,
            onText = ::commitText,
            onBackspace = ::deleteBackward,
            onEnter = ::performEnter,
        ).also {
            keyboardSurface = it
            it.configure(fieldPolicy, currentInputEditorInfo)
        }
    }

    override fun onStartInput(attribute: EditorInfo, restarting: Boolean) {
        super.onStartInput(attribute, restarting)
        fieldPolicy = FieldPolicy.from(attribute)
        inputActive = true
    }

    override fun onStartInputView(info: EditorInfo, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        fieldPolicy = FieldPolicy.from(info)
        keyboardSurface?.configure(fieldPolicy, info)
    }

    override fun onFinishInput() {
        super.onFinishInput()
        inputActive = false
        fieldPolicy = FieldPolicy.from(null)
    }

    private fun commitText(value: String) {
        if (!inputActive) return
        val connection = currentInputConnection ?: return

        if (currentInputEditorInfo?.inputType == InputType.TYPE_NULL) {
            sendRawCharacters(connection, value)
        } else {
            connection.commitText(value, 1)
        }
    }

    private fun sendRawCharacters(connection: InputConnection, value: String) {
        value.forEach { character ->
            val mapping = rawKeyFor(character) ?: return@forEach
            val (keyCode, shifted) = mapping
            val downTime = SystemClock.uptimeMillis()
            val flags = KeyEvent.FLAG_SOFT_KEYBOARD or KeyEvent.FLAG_KEEP_TOUCH_MODE
            val metaState = if (shifted) KeyEvent.META_SHIFT_ON else 0
            val down = KeyEvent(
                downTime, downTime, KeyEvent.ACTION_DOWN, keyCode, 0, metaState,
                KeyCharacterMap.VIRTUAL_KEYBOARD, 0, flags, InputDevice.SOURCE_KEYBOARD,
            )
            val up = KeyEvent(
                downTime, SystemClock.uptimeMillis(), KeyEvent.ACTION_UP, keyCode, 0, metaState,
                KeyCharacterMap.VIRTUAL_KEYBOARD, 0, flags, InputDevice.SOURCE_KEYBOARD,
            )
            connection.sendKeyEvent(down)
            connection.sendKeyEvent(up)
        }
    }

    private fun rawKeyFor(character: Char): Pair<Int, Boolean>? = when {
        character in 'a'..'z' ->
            (KeyEvent.KEYCODE_A + (character - 'a')) to false
        character in 'A'..'Z' ->
            (KeyEvent.KEYCODE_A + (character - 'A')) to true
        character in '0'..'9' ->
            (KeyEvent.KEYCODE_0 + (character - '0')) to false
        else -> when (character) {
            ' ' -> KeyEvent.KEYCODE_SPACE to false
            ',' -> KeyEvent.KEYCODE_COMMA to false
            '<' -> KeyEvent.KEYCODE_COMMA to true
            '.' -> KeyEvent.KEYCODE_PERIOD to false
            '>' -> KeyEvent.KEYCODE_PERIOD to true
            '/' -> KeyEvent.KEYCODE_SLASH to false
            '?' -> KeyEvent.KEYCODE_SLASH to true
            ';' -> KeyEvent.KEYCODE_SEMICOLON to false
            ':' -> KeyEvent.KEYCODE_SEMICOLON to true
            '-' -> KeyEvent.KEYCODE_MINUS to false
            '_' -> KeyEvent.KEYCODE_MINUS to true
            '=' -> KeyEvent.KEYCODE_EQUALS to false
            '+' -> KeyEvent.KEYCODE_EQUALS to true
            ''' -> KeyEvent.KEYCODE_APOSTROPHE to false
            '"' -> KeyEvent.KEYCODE_APOSTROPHE to true
            '[' -> KeyEvent.KEYCODE_LEFT_BRACKET to false
            '{' -> KeyEvent.KEYCODE_LEFT_BRACKET to true
            ']' -> KeyEvent.KEYCODE_RIGHT_BRACKET to false
            '}' -> KeyEvent.KEYCODE_RIGHT_BRACKET to true
            '\\' -> KeyEvent.KEYCODE_BACKSLASH to false
            '|' -> KeyEvent.KEYCODE_BACKSLASH to true
            '`' -> KeyEvent.KEYCODE_GRAVE to false
            '~' -> KeyEvent.KEYCODE_GRAVE to true
            '!' -> KeyEvent.KEYCODE_1 to true
            '@' -> KeyEvent.KEYCODE_2 to true
            '#' -> KeyEvent.KEYCODE_3 to true
            '
        if (!inputActive) return
        val connection = currentInputConnection ?: return

        if (!fieldPolicy.allowsEditorContext) {
            sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL)
            return
        }

        val selected = connection.getSelectedText(0)
        if (!selected.isNullOrEmpty()) {
            connection.commitText("", 1)
            return
        }

        val beforeCursor = connection.getTextBeforeCursor(64, 0)?.toString()
        if (beforeCursor.isNullOrEmpty()) {
            sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL)
            return
        }

        val boundaries = BreakIterator.getCharacterInstance(Locale.getDefault())
        boundaries.setText(beforeCursor)
        val previousBoundary = boundaries.preceding(beforeCursor.length)
        if (previousBoundary == BreakIterator.DONE) {
            sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL)
            return
        }

        val deleteLength = beforeCursor.length - previousBoundary
        if (deleteLength > 0) {
            connection.deleteSurroundingText(deleteLength, 0)
        } else {
            sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL)
        }
    }

    private fun performEnter() {
        if (!inputActive) return
        val connection = currentInputConnection ?: return
        val editor = currentInputEditorInfo
        val options = editor?.imeOptions ?: EditorInfo.IME_ACTION_NONE
        val action = options and EditorInfo.IME_MASK_ACTION
        val suppressAction = options and EditorInfo.IME_FLAG_NO_ENTER_ACTION != 0

        if (!suppressAction &&
            action != EditorInfo.IME_ACTION_NONE &&
            action != EditorInfo.IME_ACTION_UNSPECIFIED
        ) {
            if (!connection.performEditorAction(action)) {
                sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER)
            }
        } else if (editor?.inputType == InputType.TYPE_NULL) {
            sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER)
        } else {
            connection.commitText("\n", 1)
        }
    }
}
 -> KeyEvent.KEYCODE_4 to true
            '%' -> KeyEvent.KEYCODE_5 to true
            '^' -> KeyEvent.KEYCODE_6 to true
            '&' -> KeyEvent.KEYCODE_7 to true
            '*' -> KeyEvent.KEYCODE_8 to true
            '(' -> KeyEvent.KEYCODE_9 to true
            ')' -> KeyEvent.KEYCODE_0 to true
            else -> null
        }
    }

    private fun deleteBackward() {
        if (!inputActive) return
        val connection = currentInputConnection ?: return

        if (!fieldPolicy.allowsEditorContext) {
            sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL)
            return
        }

        val selected = connection.getSelectedText(0)
        if (!selected.isNullOrEmpty()) {
            connection.commitText("", 1)
            return
        }

        val beforeCursor = connection.getTextBeforeCursor(64, 0)?.toString()
        if (beforeCursor.isNullOrEmpty()) {
            sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL)
            return
        }

        val boundaries = BreakIterator.getCharacterInstance(Locale.getDefault())
        boundaries.setText(beforeCursor)
        val previousBoundary = boundaries.preceding(beforeCursor.length)
        if (previousBoundary == BreakIterator.DONE) {
            sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL)
            return
        }

        val deleteLength = beforeCursor.length - previousBoundary
        if (deleteLength > 0) {
            connection.deleteSurroundingText(deleteLength, 0)
        } else {
            sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL)
        }
    }

    private fun performEnter() {
        if (!inputActive) return
        val connection = currentInputConnection ?: return
        val editor = currentInputEditorInfo
        val options = editor?.imeOptions ?: EditorInfo.IME_ACTION_NONE
        val action = options and EditorInfo.IME_MASK_ACTION
        val suppressAction = options and EditorInfo.IME_FLAG_NO_ENTER_ACTION != 0

        if (!suppressAction &&
            action != EditorInfo.IME_ACTION_NONE &&
            action != EditorInfo.IME_ACTION_UNSPECIFIED
        ) {
            if (!connection.performEditorAction(action)) {
                sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER)
            }
        } else if (editor?.inputType == InputType.TYPE_NULL) {
            sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER)
        } else {
            connection.commitText("\n", 1)
        }
    }
}
