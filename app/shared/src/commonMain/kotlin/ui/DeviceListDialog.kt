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
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.glass.GlassCard
import top.yukonga.miuix.kmp.glass.GlassDialog
import top.yukonga.miuix.kmp.glass.GlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.glass.GlassDropdownPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme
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
    backdrop: Backdrop,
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
        backdrop = backdrop,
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
                    backdrop = backdrop,
                    insideMargin = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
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
                                text = version,
                                fontSize = MiuixTheme.textStyles.body2.fontSize,
                                color = MiuixTheme.colorScheme.onSurfaceVariantActions,
                                textAlign = TextAlign.End,
                            )
                        },
                        insideMargin = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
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
                    GlassDialogButton(
                        modifier = Modifier.fillMaxWidth(),
                        enabled = updateState == DeviceListUpdateState.Idle,
                        role = GlassDialogButtonRole.Primary,
                        onClick = onRefresh,
                    ) {
                        Text(
                            text = updateButtonText,
                            style = MiuixTheme.textStyles.button,
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            GlassDialogButton(
                modifier = Modifier.fillMaxWidth(),
                role = GlassDialogButtonRole.Normal,
                onClick = onDismissRequest,
            ) {
                Text(
                    text = stringResource(Res.string.cancel),
                    style = MiuixTheme.textStyles.button,
                )
            }
        }
    }
}
