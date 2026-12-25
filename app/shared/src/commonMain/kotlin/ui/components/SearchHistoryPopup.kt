package ui.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import data.DataHelper
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.glass.GlassDropdownPopup
import top.yukonga.miuix.kmp.glass.GlassPopupDefaults
import top.yukonga.miuix.kmp.glass.GlassPopupSizing
import top.yukonga.miuix.kmp.squircle.squircleClip
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.MiuixIndication

/**
 * Holds the anchored search-history dropdown hosted at the page root.
 *
 * Anchor coordinates are stored outside snapshot state so scrolling the list does not
 * invalidate the popup host; bounds are snapshotted only when opening.
 */
@Stable
class SearchHistoryPopupState {
    var expanded: Boolean by mutableStateOf(false)
        private set

    var anchorBounds: Rect by mutableStateOf(Rect.Zero)
        private set

    internal var anchorCoordinates: LayoutCoordinates? = null

    fun open() {
        val coordinates = anchorCoordinates?.takeIf { it.isAttached }
        if (coordinates != null) {
            anchorBounds = coordinates.boundsInWindow()
        }
        expanded = true
    }

    fun dismiss() {
        expanded = false
    }
}

private fun DataHelper.SearchHistoryEntry.historyTitle(): String =
    "${deviceName.ifEmpty { "Unknown" }} ($codeName)"

private fun DataHelper.SearchHistoryEntry.historySummary(): String =
    "$deviceRegion-$deviceCarrier-$androidVersion-$systemVersion"

/**
 * A search-history option row that wraps long titles/summaries instead of
 * truncating them with an ellipsis (the stock GlassPopupItem is single-line).
 */
@Composable
private fun SearchHistoryPopupItem(
    title: String,
    summary: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressedColor = GlassPopupDefaults.itemPressedColor()
    val indication = remember(pressedColor) {
        MiuixIndication(
            color = pressedColor.copy(alpha = 1f),
            pressAlpha = pressedColor.alpha,
        )
    }
    val color = if (selected) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.onSurfaceContainer
    val summaryColor = MiuixTheme.colorScheme.onSurfaceContainerVariant

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = GlassPopupDefaults.ItemMinHeight)
            .padding(horizontal = GlassPopupDefaults.ItemPressInset)
            .squircleClip(GlassPopupDefaults.ItemPressRadius)
            .selectable(
                selected = selected,
                interactionSource = interactionSource,
                indication = indication,
                role = Role.RadioButton,
                onClick = onClick,
            )
            .padding(
                horizontal = GlassPopupDefaults.ItemPaddingHorizontal - GlassPopupDefaults.ItemPressInset,
                vertical = GlassPopupDefaults.ItemPaddingVertical,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = MiuixTheme.textStyles.body1.fontSize,
                fontWeight = FontWeight.Medium,
                color = color,
            )
            Text(
                text = summary,
                style = MiuixTheme.textStyles.body2,
                color = summaryColor,
            )
        }
        Icon(
            imageVector = AppSymbols.OkMax,
            contentDescription = null,
            modifier = Modifier
                .padding(start = GlassPopupDefaults.ItemIconGap)
                .size(GlassPopupDefaults.ItemTickSize),
            tint = if (selected) MiuixTheme.colorScheme.primary else Color.Transparent,
        )
    }
}

/**
 * Full-page anchor for the search-history [GlassDropdownPopup].
 */
@Composable
fun BoxScope.SearchHistoryPopupHost(
    state: SearchHistoryPopupState,
    backdrop: Backdrop?,
    searchHistory: List<DataHelper.SearchHistoryEntry>,
    selectedIndex: Int,
    onSelect: (Int, DataHelper.SearchHistoryEntry) -> Unit,
) {
    val hapticFeedback = LocalHapticFeedback.current
    GlassDropdownPopup(
        show = state.expanded,
        onDismissRequest = { state.dismiss() },
        anchorBounds = state.anchorBounds,
        backdrop = backdrop,
        sizing = GlassPopupSizing(maxHeight = 280.dp),
    ) {
        searchHistory.forEachIndexed { index, entry ->
            SearchHistoryPopupItem(
                title = entry.historyTitle(),
                summary = entry.historySummary(),
                selected = selectedIndex == index,
                onClick = {
                    hapticFeedback.performHapticFeedback(HapticFeedbackType.Confirm)
                    state.dismiss()
                    onSelect(index, entry)
                },
            )
        }
    }
}
