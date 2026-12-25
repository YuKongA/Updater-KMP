package ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import data.DeviceListSource
import org.jetbrains.compose.resources.stringResource
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.glass.GlassCard
import top.yukonga.miuix.kmp.glass.GlassDialog
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.glass.GlassDropdownPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme
import ui.components.GlassDialogTextButton
import ui.components.LocalPageBackdrop
import updater.app.shared.generated.resources.Res
import updater.app.shared.generated.resources.cancel
import updater.app.shared.generated.resources.device_list_embedded
import updater.app.shared.generated.resources.device_list_no_updates
import updater.app.shared.generated.resources.device_list_remote
import updater.app.shared.generated.resources.device_list_settings
import updater.app.shared.generated.resources.device_list_source
import updater.app.shared.generated.resources.device_list_update_failed
import updater.app.shared.generated.resources.device_list_update_now
import updater.app.shared.generated.resources.device_list_updated
import updater.app.shared.generated.resources.device_list_updating
import updater.app.shared.generated.resources.device_list_version
import viewmodel.DeviceListUpdateState

@Composable
fun DeviceListDialog(
    show: Boolean,
    source: DeviceListSource,
    version: String,
    updateState: DeviceListUpdateState,
    onSourceChange: (DeviceListSource) -> Unit,
    onRefresh: () -> Unit,
    onDismissRequest: () -> Unit,
) {
    val updateButtonText = when (updateState) {
        DeviceListUpdateState.Idle -> stringResource(Res.string.device_list_update_now)
        DeviceListUpdateState.Updating -> stringResource(Res.string.device_list_updating)
        DeviceListUpdateState.Updated -> stringResource(Res.string.device_list_updated)
        DeviceListUpdateState.NoUpdates -> stringResource(Res.string.device_list_no_updates)
        DeviceListUpdateState.Failed -> stringResource(Res.string.device_list_update_failed)
    }
    val isRemote = source == DeviceListSource.REMOTE

    GlassDialog(
        show = show,
        backdrop = LocalPageBackdrop.current,
        title = stringResource(Res.string.device_list_settings),
        onDismissRequest = onDismissRequest,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                insideMargin = PaddingValues(0.dp),
            ) {
                GlassDropdownPreference(
                    onSelectedIndexChange = { index ->
                        val next = if (index == 0) DeviceListSource.REMOTE else DeviceListSource.EMBEDDED
                        onSourceChange(next)
                    },
                    items = listOf(
                        stringResource(Res.string.device_list_remote),
                        stringResource(Res.string.device_list_embedded),
                    ),
                    selectedIndex = if (isRemote) 0 else 1,
                    title = stringResource(Res.string.device_list_source),
                    // Inside GlassDialog, avoid sampling the page backdrop through the dialog and scrim.
                    backdrop = null,
                    insideMargin = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                )
                AnimatedVisibility(
                    visible = isRemote,
                    enter = fadeIn() + expandVertically(expandFrom = Alignment.Top),
                    exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Top),
                ) {
                    BasicComponent(
                        title = stringResource(Res.string.device_list_version),
                        endActions = {
                            Text(
                                text = version.ifEmpty { "-" },
                                modifier = Modifier.padding(end = 8.dp),
                                fontSize = MiuixTheme.textStyles.body2.fontSize,
                                color = MiuixTheme.colorScheme.onSurfaceVariantActions,
                                textAlign = TextAlign.End,
                            )
                        },
                        insideMargin = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    )
                }
            }
            AnimatedVisibility(
                visible = isRemote,
                enter = fadeIn() + expandVertically(expandFrom = Alignment.Top),
                exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Top),
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Spacer(Modifier.height(12.dp))
                    GlassDialogTextButton(
                        text = updateButtonText,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = updateState == DeviceListUpdateState.Idle,
                        role = GlassDialogButtonRole.Primary,
                        onClick = onRefresh,
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            GlassDialogTextButton(
                text = stringResource(Res.string.cancel),
                modifier = Modifier.fillMaxWidth(),
                role = GlassDialogButtonRole.Normal,
                onClick = onDismissRequest,
            )
        }
    }
}
