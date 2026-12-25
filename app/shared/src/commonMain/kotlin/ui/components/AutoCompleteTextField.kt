package ui.components

import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.rememberTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType.Companion.LongPress
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.glass.GlassPopupDefaults
import top.yukonga.miuix.kmp.glass.GlassPopupItem
import top.yukonga.miuix.kmp.glass.glass
import top.yukonga.miuix.kmp.material.drawEdgeStroke
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import kotlin.math.roundToInt

/**
 * Holds the single non-blocking suggestion popup shown by editable fields on the page.
 *
 * Anchor coordinates are stored outside snapshot state so scrolling does not trigger
 * recomposition of the text fields.
 */
@Stable
class AutoCompletePopupState {
    var owner: Any? by mutableStateOf(null)
        private set

    var items by mutableStateOf(emptyList<String>())
        private set

    var anchorBounds: Rect by mutableStateOf(Rect.Zero)
        private set

    var onSelect: (String) -> Unit = {}
        private set

    fun show(
        owner: Any,
        anchorBounds: Rect?,
        items: List<String>,
        onSelect: (String) -> Unit,
    ) {
        if (this.owner !== owner) this.owner = owner
        if (anchorBounds != null && this.anchorBounds != anchorBounds) {
            this.anchorBounds = anchorBounds
        }
        if (this.items != items) this.items = items
        this.onSelect = onSelect
    }

    fun updateAnchorBounds(owner: Any, bounds: Rect) {
        if (this.owner === owner && this.anchorBounds != bounds) {
            this.anchorBounds = bounds
        }
    }

    fun hide(owner: Any) {
        if (this.owner === owner) {
            // Keep anchorBounds and items intact so the exit fade-out stays anchored in place.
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
    val showPopup = isFocused && currentText.isNotEmpty() && filteredList.isNotEmpty()
    val hapticFeedback = LocalHapticFeedback.current
    val focusManager = LocalFocusManager.current
    val owner = remember { Any() }
    val coordinatesHolder = remember { CoordinatesHolder() }

    DisposableEffect(owner, popupState) {
        onDispose { popupState.hide(owner) }
    }
    SideEffect {
        if (showPopup) {
            val bounds = coordinatesHolder.coordinates
                ?.takeIf { it.isAttached }
                ?.boundsInWindow()
            popupState.show(
                owner = owner,
                anchorBounds = bounds,
                items = filteredList,
                onSelect = { item ->
                    textState.setTextAndPlaceCursorAtEnd(item)
                    onValueChange(item)
                    hapticFeedback.performHapticFeedback(LongPress)
                    focusManager.clearFocus()
                },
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
                .onGloballyPositioned { coordinates ->
                    coordinatesHolder.coordinates = coordinates
                    if (popupState.owner === owner && coordinates.isAttached) {
                        popupState.updateAnchorBounds(owner, coordinates.boundsInWindow())
                    }
                }
                .onFocusChanged { focusState ->
                    isFocused = focusState.isFocused
                }
        )
    }
}

private class CoordinatesHolder {
    var coordinates: LayoutCoordinates? = null
}

/**
 * Non-blocking glass suggestion overlay placed in the root [BoxScope].
 *
 * Unlike [top.yukonga.miuix.kmp.glass.GlassPopup], this host does not install a full-screen
 * pointer-consuming dismiss layer so the user can keep editing, move the cursor, or scroll
 * while suggestions are visible.
 */
@Composable
fun BoxScope.AutoCompletePopupHost(
    state: AutoCompletePopupState,
    backdrop: Backdrop?,
) {
    val owner = state.owner
    val visible = owner != null && state.items.isNotEmpty()
    val visuals = GlassPopupDefaults.visuals()
    val shape = GlassPopupDefaults.shape()
    val density = LocalDensity.current
    val gapPx = with(density) { 6.dp.roundToPx() }
    val marginPx = with(density) { GlassPopupDefaults.SafeMargin.roundToPx() }
    val hostOrigin = remember { HostOriginHolder() }
    val visibility = remember { MutableTransitionState(false) }
    LaunchedEffect(visible) {
        visibility.targetState = visible
    }
    val transition = rememberTransition(visibility, label = "autoCompletePopup")
    val scale by transition.animateFloat(
        transitionSpec = {
            if (targetState) {
                spring(dampingRatio = 0.82f, stiffness = 420f)
            } else {
                tween(durationMillis = 140)
            }
        },
        label = "autoCompleteScale",
    ) { if (it) 1f else 0.86f }
    val alpha by transition.animateFloat(
        transitionSpec = {
            tween(durationMillis = if (targetState) 150 else 120)
        },
        label = "autoCompleteAlpha",
    ) { if (it) 1f else 0f }

    if (!visibility.currentState && !visibility.targetState) return

    var placedAbove by remember { mutableStateOf(false) }

    Layout(
        modifier = Modifier
            .matchParentSize()
            .imePadding()
            .onGloballyPositioned { hostOrigin.origin = it.positionInWindow() },
        content = {
            val surfaceModifier = if (backdrop != null && isRuntimeShaderSupported()) {
                Modifier.glass(
                    backdrop = backdrop,
                    shape = shape,
                    style = visuals.style,
                    alpha = visuals.alpha,
                    material = visuals.material,
                    stroke = visuals.stroke,
                    shading = false,
                )
            } else {
                Modifier
                    .background(visuals.containerColor, shape)
                    .drawWithContent {
                        drawContent()
                        visuals.stroke?.let { drawEdgeStroke(shape, it, visuals.alpha) }
                    }
            }
            Column(
                modifier = Modifier
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        this.alpha = alpha
                        transformOrigin = TransformOrigin(0f, if (placedAbove) 1f else 0f)
                    }
                    .widthIn(min = 200.dp, max = 288.dp)
                    .heightIn(max = 280.dp)
                    .clip(shape)
                    .then(surfaceModifier)
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = GlassPopupDefaults.ContentPaddingVertical),
            ) {
                state.items.forEach { item ->
                    GlassPopupItem(
                        text = item,
                        modifier = Modifier.focusProperties { canFocus = false },
                        onClick = {
                            val currentOwner = state.owner
                            if (currentOwner != null) {
                                val onSelect = state.onSelect
                                state.hide(currentOwner)
                                onSelect(item)
                            }
                        },
                    )
                }
            }
        },
    ) { measurables, constraints ->
        val anchorBounds = state.anchorBounds
        val panel = measurables.first().measure(
            constraints.copy(minWidth = 0, minHeight = 0),
        )
        val origin = hostOrigin.origin
        val maxX = (constraints.maxWidth - panel.width - marginPx).coerceAtLeast(marginPx)
        val x = (anchorBounds.left - origin.x).roundToInt().coerceIn(marginPx, maxX)
        val belowY = (anchorBounds.bottom - origin.y).roundToInt() + gapPx
        val aboveY = (anchorBounds.top - origin.y).roundToInt() - gapPx - panel.height
        val maxY = (constraints.maxHeight - panel.height - marginPx).coerceAtLeast(marginPx)
        val fitsBelow = belowY + panel.height <= constraints.maxHeight - marginPx
        val showAbove = !fitsBelow && aboveY >= marginPx
        if (placedAbove != showAbove) placedAbove = showAbove
        val y = if (fitsBelow) {
            belowY.coerceAtLeast(marginPx)
        } else if (showAbove) {
            aboveY
        } else {
            belowY.coerceIn(marginPx, maxY)
        }
        layout(constraints.maxWidth, constraints.maxHeight) {
            panel.placeRelative(x, y)
        }
    }
}

private class HostOriginHolder {
    var origin: Offset = Offset.Zero
}
