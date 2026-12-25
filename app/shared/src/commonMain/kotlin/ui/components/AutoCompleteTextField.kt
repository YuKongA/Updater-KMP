package ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.hapticfeedback.HapticFeedbackType.Companion.LongPress
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.glass.GlassPopup
import top.yukonga.miuix.kmp.glass.GlassPopupItem
import top.yukonga.miuix.kmp.glass.GlassPopupSizing

/**
 * Holds the single suggestion popup shown by the editable fields on the page.
 *
 * Miuix Glass popups render relative to the page root rather than the small
 * LazyColumn item that owns the field, so the active field publishes its anchor
 * bounds and item callbacks here and the page renders one [AutoCompletePopupHost].
 */
@Stable
class AutoCompletePopupState {
    var owner: Any? by mutableStateOf(null)
        private set

    var anchorBounds by mutableStateOf(Rect.Zero)
        private set

    var items by mutableStateOf(emptyList<String>())
        private set

    var onSelect: (String) -> Unit = {}
        private set

    var onDismiss: () -> Unit = {}
        private set

    fun show(
        owner: Any,
        anchorBounds: Rect,
        items: List<String>,
        onSelect: (String) -> Unit,
        onDismiss: () -> Unit,
    ) {
        if (this.owner !== owner) this.owner = owner
        if (this.anchorBounds != anchorBounds) this.anchorBounds = anchorBounds
        if (this.items != items) this.items = items
        this.onSelect = onSelect
        this.onDismiss = onDismiss
    }

    fun hide(owner: Any) {
        if (this.owner === owner) {
            this.owner = null
        }
    }
}

@Composable
fun AutoCompleteTextField(
    text: String,
    items: List<String>,
    onValueChange: (String) -> Unit,
    label: String,
    popupState: AutoCompletePopupState,
) {
    val textState = rememberSyncedTextFieldState(text, onValueChange)
    val currentText = textState.text.toString()
    val filteredList = remember(currentText, items) {
        items.filter {
            it.startsWith(currentText, ignoreCase = true) ||
                    it.contains(currentText, ignoreCase = true) ||
                    it.replace(" ", "").contains(currentText, ignoreCase = true)
        }.sortedBy { !it.startsWith(currentText, ignoreCase = true) }
    }
    var isFocused by remember { mutableStateOf(false) }
    var anchorBounds by remember { mutableStateOf(Rect.Zero) }
    val showPopup = isFocused && currentText.isNotEmpty() && filteredList.isNotEmpty()
    val hapticFeedback = LocalHapticFeedback.current
    val focusManager = LocalFocusManager.current
    val density = LocalDensity.current
    val gapPx = with(density) { 6.dp.toPx() }
    val owner = remember { Any() }

    DisposableEffect(owner, popupState) {
        onDispose { popupState.hide(owner) }
    }
    LaunchedEffect(showPopup, anchorBounds, filteredList, popupState) {
        if (showPopup && anchorBounds != Rect.Zero) {
            popupState.show(
                owner = owner,
                anchorBounds = Rect(
                    left = anchorBounds.left,
                    top = anchorBounds.bottom + gapPx,
                    right = anchorBounds.right,
                    bottom = anchorBounds.bottom + gapPx,
                ),
                items = filteredList,
                onSelect = { item ->
                    textState.setTextAndPlaceCursorAtEnd(item)
                    hapticFeedback.performHapticFeedback(LongPress)
                    focusManager.clearFocus()
                },
                onDismiss = { focusManager.clearFocus() },
            )
        } else {
            popupState.hide(owner)
        }
    }

    Box(
        modifier = Modifier
            .padding(horizontal = 12.dp)
            .padding(bottom = 12.dp)
            .fillMaxWidth()
    ) {
        TextField(
            state = textState,
            insideMargin = DpSize(16.dp, 20.dp),
            label = label,
            lineLimits = TextFieldLineLimits.SingleLine,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            onKeyboardAction = KeyboardActionHandler { focusManager.clearFocus() },
            modifier = Modifier
                .fillMaxWidth()
                .onGloballyPositioned { anchorBounds = it.boundsInWindow() }
                .onFocusChanged { focusState ->
                    isFocused = focusState.isFocused
                }
        )
    }
}

/**
 * Full-page anchor for the suggestion [GlassPopup].
 *
 * Must be placed in the page root [BoxScope] so the popup is not clipped by the
 * LazyColumn item, and outside the recorded backdrop subtree to avoid sampling
 * the popup itself.
 */
@Composable
fun BoxScope.AutoCompletePopupHost(
    state: AutoCompletePopupState,
    backdrop: Backdrop,
) {
    val owner = state.owner
    GlassPopup(
        show = owner != null,
        onDismissRequest = {
            if (owner != null) {
                state.hide(owner)
            }
            state.onDismiss()
        },
        anchorBounds = state.anchorBounds,
        backdrop = backdrop,
        sizing = GlassPopupSizing(
            minWidth = 200.dp,
            maxWidth = 288.dp,
            maxHeight = 280.dp,
        ),
        horizontalAlignment = Alignment.Start,
    ) {
        state.items.forEach { item ->
            GlassPopupItem(
                text = item,
                onClick = {
                    val onSelect = state.onSelect
                    if (owner != null) {
                        state.hide(owner)
                    }
                    onSelect(item)
                },
            )
        }
    }
}
