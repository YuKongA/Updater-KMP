package ui.components

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.text.TextRange

/**
 * Keeps an editable [TextFieldState] in sync with string state owned by a ViewModel.
 *
 * External model updates reset the editor without echoing back through [onValueChange],
 * while local edits preserve cursor selection and IME composition.
 */
@Composable
fun rememberSyncedTextFieldState(
    value: String,
    onValueChange: (String) -> Unit,
): TextFieldState {
    val field = remember { TextFieldState(value, TextRange.Zero) }
    val currentValue by rememberUpdatedState(value)
    val updateValue by rememberUpdatedState(onValueChange)
    LaunchedEffect(field) {
        var lastValue = value
        var lastText = value
        snapshotFlow { currentValue to field.text }.collect { (model, input) ->
            val modelChanged = model != lastValue
            lastValue = model
            if (modelChanged && model != lastText && !model.contentEquals(input)) {
                lastText = model
                field.setTextAndPlaceCursorAtEnd(model)
            } else if (!lastText.contentEquals(input)) {
                lastText = input.toString()
                if (lastText != model) updateValue(lastText)
            }
        }
    }
    return field
}
