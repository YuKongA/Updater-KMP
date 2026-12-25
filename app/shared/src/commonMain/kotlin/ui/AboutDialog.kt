package ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import misc.VersionInfo
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.glass.GlassDialog
import top.yukonga.miuix.kmp.glass.GlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.theme.MiuixTheme
import updater.app.shared.generated.resources.Res
import updater.app.shared.generated.resources.about
import updater.app.shared.generated.resources.app_name
import updater.app.shared.generated.resources.close
import updater.app.shared.generated.resources.icon
import updater.app.shared.generated.resources.join_channel
import updater.app.shared.generated.resources.opensource_info
import updater.app.shared.generated.resources.view_source

@Composable
fun AboutDialog(
    show: Boolean,
    onShow: () -> Unit,
    onDismissRequest: () -> Unit,
    backdrop: Backdrop,
) {
    val focusManager = LocalFocusManager.current

    GlassIconButton(
        onClick = {
            onShow()
            focusManager.clearFocus()
        },
        backdrop = backdrop,
    ) {
        Image(
            painter = painterResource(Res.drawable.icon),
            contentDescription = "About",
            modifier = Modifier.size(24.dp),
        )
    }

    GlassDialog(
        show = show,
        backdrop = backdrop,
        title = stringResource(Res.string.about),
        onDismissRequest = onDismissRequest,
    ) {
        val uriHandler = LocalUriHandler.current
        Row(
            modifier = Modifier.padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(Res.drawable.icon),
                contentDescription = "Icon",
                modifier = Modifier.size(45.dp),
            )
            Column {
                Text(
                    text = stringResource(Res.string.app_name),
                    style = MiuixTheme.textStyles.title3,
                )
                Text(
                    text = VersionInfo.VERSION_NAME + " (" + VersionInfo.VERSION_CODE + ")",
                    style = MiuixTheme.textStyles.body2,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                )
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = stringResource(Res.string.view_source) + " ")
            Text(
                text = AnnotatedString(
                    text = "GitHub",
                    spanStyle = SpanStyle(
                        textDecoration = TextDecoration.Underline,
                        color = MiuixTheme.colorScheme.primary,
                    ),
                ),
                modifier = Modifier.clickable(
                    onClick = {
                        uriHandler.openUri("https://github.com/YuKongA/Updater-KMP")
                    },
                ),
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = stringResource(Res.string.join_channel) + " ")
            Text(
                text = AnnotatedString(
                    text = "Telegram",
                    spanStyle = SpanStyle(
                        textDecoration = TextDecoration.Underline,
                        color = MiuixTheme.colorScheme.primary,
                    ),
                ),
                modifier = Modifier.clickable(
                    onClick = {
                        uriHandler.openUri("https://t.me/YuKongA13579")
                    },
                ),
            )
        }
        Text(
            modifier = Modifier.padding(top = 12.dp),
            text = stringResource(Res.string.opensource_info),
            style = MiuixTheme.textStyles.body2,
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
        )
        Spacer(Modifier.height(16.dp))
        GlassDialogButton(
            modifier = Modifier.fillMaxWidth(),
            role = GlassDialogButtonRole.Normal,
            onClick = onDismissRequest,
        ) {
            Text(
                text = stringResource(Res.string.close),
                style = MiuixTheme.textStyles.button,
            )
        }
    }
}
