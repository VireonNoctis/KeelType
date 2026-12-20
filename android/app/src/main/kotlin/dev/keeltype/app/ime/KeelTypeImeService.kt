package dev.keeltype.app.ime

import android.inputmethodservice.InputMethodService
import android.icu.text.BreakIterator
import android.text.InputType
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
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
            value.forEach(::sendKeyChar)
        } else {
            connection.commitText(value, 1)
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
