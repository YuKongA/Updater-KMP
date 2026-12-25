package ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import data.repository.LoginState
import org.jetbrains.compose.resources.stringResource
import top.yukonga.miuix.kmp.basic.Checkbox
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.glass.GlassDialog
import top.yukonga.miuix.kmp.glass.GlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.glass.GlassTextField
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Blocklist
import top.yukonga.miuix.kmp.icon.symbol.RemoveContact
import top.yukonga.miuix.kmp.icon.symbol.Rename
import top.yukonga.miuix.kmp.symbol.toImageVector
import top.yukonga.miuix.kmp.theme.MiuixTheme
import updater.app.shared.generated.resources.Res
import updater.app.shared.generated.resources.account
import updater.app.shared.generated.resources.cancel
import updater.app.shared.generated.resources.global
import updater.app.shared.generated.resources.login
import updater.app.shared.generated.resources.logout
import updater.app.shared.generated.resources.logout_confirm
import updater.app.shared.generated.resources.password
import updater.app.shared.generated.resources.save_password
import updater.app.shared.generated.resources.send_email_code
import updater.app.shared.generated.resources.send_phone_code
import updater.app.shared.generated.resources.submit
import updater.app.shared.generated.resources.verification_code
import updater.app.shared.generated.resources.verifying
import viewmodel.LoginEvent

@Composable
private fun LoginToggleOption(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .toggleable(
                value = checked,
                role = Role.Checkbox,
                onValueChange = onCheckedChange,
            )
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Checkbox(
            state = ToggleableState(checked),
            onClick = null,
        )
        Text(
            text = title,
            style = MiuixTheme.textStyles.body1,
            modifier = Modifier.padding(start = 8.dp),
        )
    }
}

@Composable
fun LoginDialog(
    show: Boolean,
    loginState: LoginState,
    accountState: TextFieldState,
    passwordState: TextFieldState,
    global: Boolean,
    savePassword: Boolean,
    showTicketInput: Boolean,
    availableTwoFactorOptions: List<Int>,
    isVerifying: Boolean,
    ticketState: TextFieldState,
    isVerificationRequested: Boolean,
    isLoggingIn: Boolean,
    onShowDialog: () -> Unit,
    onEvent: (LoginEvent) -> Unit,
    backdrop: Backdrop,
) {
    val focusManager = LocalFocusManager.current
    val isLoggedIn = loginState is LoginState.LoggedIn
    val icon = when (loginState) {
        is LoginState.LoggedIn -> MiuixIcons.Symbol.Blocklist.toImageVector()
        else -> MiuixIcons.Symbol.RemoveContact.toImageVector()
    }

    IconButton(
        onClick = {
            focusManager.clearFocus()
            onShowDialog()
        },
    ) {
        Icon(
            imageVector = icon,
            tint = MiuixTheme.colorScheme.onSurface,
            contentDescription = stringResource(Res.string.login),
        )
    }

    GlassDialog(
        show = show && !isLoggedIn,
        backdrop = backdrop,
        title = stringResource(Res.string.login),
        onDismissRequest = { onEvent(LoginEvent.DismissDialog) },
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 320.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                        GlassTextField(
                            state = accountState,
                            label = stringResource(Res.string.account),
                            modifier = Modifier.fillMaxWidth(),
                            lineLimits = TextFieldLineLimits.SingleLine,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            onKeyboardAction = KeyboardActionHandler {
                                focusManager.moveFocus(FocusDirection.Down)
                            },
                        )

                        var passwordVisibility by rememberSaveable { mutableStateOf(false) }
                        val passwordMask = remember {
                            OutputTransformation {
                                val count = length
                                var index = 0
                                while (index < count) {
                                    replace(index, index + 1, "•")
                                    index++
                                }
                            }
                        }
                        GlassTextField(
                            state = passwordState,
                            label = stringResource(Res.string.password),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 16.dp),
                            lineLimits = TextFieldLineLimits.SingleLine,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done,
                            ),
                            onKeyboardAction = KeyboardActionHandler { focusManager.clearFocus() },
                            outputTransformation = if (passwordVisibility) null else passwordMask,
                            trailingIcon = {
                                IconButton(
                                    modifier = Modifier.padding(end = 6.dp),
                                    onClick = { passwordVisibility = !passwordVisibility },
                                    content = {
                                        Icon(
                                            imageVector = MiuixIcons.Symbol.Rename.toImageVector(),
                                            tint = if (passwordVisibility) {
                                                MiuixTheme.colorScheme.primary
                                            } else {
                                                MiuixTheme.colorScheme.onSecondaryContainer
                                            },
                                            contentDescription = null,
                                        )
                                    },
                                )
                            },
                        )

                        AnimatedVisibility(visible = showTicketInput) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 16.dp),
                            ) {
                                AnimatedVisibility(
                                    visible = availableTwoFactorOptions.isNotEmpty() &&
                                            !isVerificationRequested,
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        if (availableTwoFactorOptions.contains(4)) {
                                            GlassDialogButton(
                                                modifier = Modifier.fillMaxWidth(),
                                                role = GlassDialogButtonRole.Primary,
                                                onClick = { onEvent(LoginEvent.SelectTwoFactorMethod(4)) },
                                            ) {
                                                Text(
                                                    text = stringResource(Res.string.send_phone_code),
                                                    style = MiuixTheme.textStyles.button,
                                                )
                                            }
                                        }
                                        if (availableTwoFactorOptions.contains(8)) {
                                            GlassDialogButton(
                                                modifier = Modifier.fillMaxWidth(),
                                                role = GlassDialogButtonRole.Primary,
                                                onClick = { onEvent(LoginEvent.SelectTwoFactorMethod(8)) },
                                            ) {
                                                Text(
                                                    text = stringResource(Res.string.send_email_code),
                                                    style = MiuixTheme.textStyles.button,
                                                )
                                            }
                                        }
                                        GlassDialogButton(
                                            modifier = Modifier.fillMaxWidth(),
                                            role = GlassDialogButtonRole.Normal,
                                            onClick = { onEvent(LoginEvent.CancelTicket) },
                                        ) {
                                            Text(
                                                text = stringResource(Res.string.cancel),
                                                style = MiuixTheme.textStyles.button,
                                            )
                                        }
                                    }
                                }

                                AnimatedVisibility(visible = isVerificationRequested) {
                                    Column {
                                        GlassTextField(
                                            state = ticketState,
                                            label = stringResource(Res.string.verification_code),
                                            modifier = Modifier.fillMaxWidth(),
                                            lineLimits = TextFieldLineLimits.SingleLine,
                                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                            onKeyboardAction = KeyboardActionHandler { focusManager.clearFocus() },
                                        )
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(top = 16.dp),
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        ) {
                                            GlassDialogButton(
                                                modifier = Modifier.weight(1f),
                                                enabled = !isVerifying && ticketState.text.isNotBlank(),
                                                role = GlassDialogButtonRole.Primary,
                                                onClick = { onEvent(LoginEvent.SubmitTwoFactor) },
                                            ) {
                                                Text(
                                                    text = if (isVerifying) {
                                                        stringResource(Res.string.verifying)
                                                    } else {
                                                        stringResource(Res.string.submit)
                                                    },
                                                    style = MiuixTheme.textStyles.button,
                                                )
                                            }
                                            GlassDialogButton(
                                                modifier = Modifier.weight(1f),
                                                role = GlassDialogButtonRole.Normal,
                                                onClick = { onEvent(LoginEvent.CancelTicket) },
                                            ) {
                                                Text(
                                                    text = stringResource(Res.string.cancel),
                                                    style = MiuixTheme.textStyles.button,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        AnimatedVisibility(visible = !showTicketInput) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                LoginToggleOption(
                                    title = stringResource(Res.string.global),
                                    checked = global,
                                    onCheckedChange = { onEvent(LoginEvent.GlobalChanged(it)) },
                                    modifier = Modifier.weight(1f),
                                )
                                LoginToggleOption(
                                    title = stringResource(Res.string.save_password),
                                    checked = savePassword,
                                    onCheckedChange = { onEvent(LoginEvent.SavePasswordChanged(it)) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
            }

            Spacer(Modifier.height(12.dp))
            AnimatedVisibility(visible = !showTicketInput) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    GlassDialogButton(
                        modifier = Modifier.weight(1f),
                        enabled = !isLoggingIn,
                        role = GlassDialogButtonRole.Primary,
                        onClick = { onEvent(LoginEvent.LoginClicked) },
                    ) {
                        Text(
                            text = stringResource(Res.string.login),
                            style = MiuixTheme.textStyles.button,
                        )
                    }
                    GlassDialogButton(
                        modifier = Modifier.weight(1f),
                        role = GlassDialogButtonRole.Normal,
                        onClick = { onEvent(LoginEvent.DismissDialog) },
                    ) {
                        Text(
                            text = stringResource(Res.string.cancel),
                            style = MiuixTheme.textStyles.button,
                        )
                    }
                }
            }
        }
    }

    GlassDialog(
        show = show && isLoggedIn,
        backdrop = backdrop,
        title = stringResource(Res.string.logout),
        summary = stringResource(Res.string.logout_confirm),
        onDismissRequest = { onEvent(LoginEvent.DismissDialog) },
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            GlassDialogButton(
                modifier = Modifier.weight(1f),
                role = GlassDialogButtonRole.Destructive,
                onClick = { onEvent(LoginEvent.LogoutClicked) },
            ) {
                Text(
                    text = stringResource(Res.string.logout),
                    style = MiuixTheme.textStyles.button,
                )
            }
            GlassDialogButton(
                modifier = Modifier.weight(1f),
                role = GlassDialogButtonRole.Normal,
                onClick = { onEvent(LoginEvent.DismissDialog) },
            ) {
                Text(
                    text = stringResource(Res.string.cancel),
                    style = MiuixTheme.textStyles.button,
                )
            }
        }
    }
}
