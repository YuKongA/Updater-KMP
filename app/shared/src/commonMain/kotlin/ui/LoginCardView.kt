package ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import data.repository.LoginState
import org.jetbrains.compose.resources.stringResource
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme
import ui.components.AppSymbols
import updater.app.shared.generated.resources.Res
import updater.app.shared.generated.resources.logged_in
import updater.app.shared.generated.resources.login
import updater.app.shared.generated.resources.login_desc
import updater.app.shared.generated.resources.login_expired
import updater.app.shared.generated.resources.login_expired_desc
import updater.app.shared.generated.resources.no_account
import updater.app.shared.generated.resources.using_v2
import utils.isWeb
import viewmodel.LoginUiState

@Composable
fun LoginCardView(
    loginUi: LoginUiState,
    isDarkTheme: Boolean,
    onShowLoginDialog: () -> Unit,
) {
    val focusManager = LocalFocusManager.current
    val loginState = loginUi.loginState
    val isLoggedIn = loginState is LoginState.LoggedIn
    val title = when (loginState) {
        is LoginState.LoggedIn -> stringResource(Res.string.logged_in)
        is LoginState.NotLoggedIn -> stringResource(Res.string.no_account)
        is LoginState.Expired -> stringResource(Res.string.login_expired)
    }
    val summary = when (loginState) {
        is LoginState.LoggedIn -> stringResource(Res.string.using_v2)
        is LoginState.NotLoggedIn -> stringResource(Res.string.login_desc)
        is LoginState.Expired -> stringResource(Res.string.login_expired_desc)
    }
    val statusIcon = if (isLoggedIn) AppSymbols.Ok else AppSymbols.Info
    val actionIcon = if (isLoggedIn) AppSymbols.Blocklist else AppSymbols.RemoveContact
    val color = when {
        isDarkTheme && isLoggedIn -> Color(0xFF1A3825)
        isDarkTheme && !isLoggedIn -> Color(0xFF310808)
        !isDarkTheme && isLoggedIn -> Color(0xFFDFFAE4)
        else -> Color(0xFFF8E2E2)
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(all = 12.dp),
        colors = CardDefaults.defaultColors(color = color),
        insideMargin = PaddingValues(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Icon(
                modifier = Modifier.padding(start = 8.dp),
                imageVector = statusIcon,
                tint = MiuixTheme.colorScheme.onSurface,
                contentDescription = null,
            )
            Column(
                modifier = Modifier.padding(start = 20.dp),
            ) {
                Text(
                    text = if (!isWeb()) title else "WebPage",
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = summary,
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            if (!isWeb()) {
                IconButton(
                    onClick = {
                        focusManager.clearFocus()
                        onShowLoginDialog()
                    },
                    holdDownState = loginUi.showLoginDialog,
                ) {
                    Icon(
                        imageVector = actionIcon,
                        tint = MiuixTheme.colorScheme.onSurface,
                        contentDescription = stringResource(Res.string.login),
                    )
                }
            }
        }
    }
}
