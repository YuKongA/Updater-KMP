package ui.components

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.flow.drop

/**
 * Keeps an editable [TextFieldState] in sync with string state owned by a ViewModel.
 *
 * Local edits flow back through [onValueChange] without resetting the cursor; only
 * a value change initiated outside the field (for example selecting search history)
 * replaces the editor contents.
 */
@Composable
fun rememberSyncedTextFieldState(
    text: String,
    onValueChange: (String) -> Unit,
): TextFieldState {
    val state = rememberTextFieldState(text)
    val currentOnValueChange by rememberUpdatedState(onValueChange)

    LaunchedEffect(text) {
        if (state.text.toString() != text) {
            state.setTextAndPlaceCursorAtEnd(text)
        }
    }
    LaunchedEffect(state) {
        snapshotFlow { state.text.toString() }
            .drop(1)
            .collect { currentOnValueChange(it) }
    }
    return state
}
