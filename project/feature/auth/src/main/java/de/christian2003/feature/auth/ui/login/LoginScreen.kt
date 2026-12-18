package de.christian2003.feature.auth.ui.login

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import de.christian2003.feature.auth.viewmodels.LoginViewModel
import kotlinx.coroutines.CoroutineScope
import de.christian2003.feature.auth.R
import de.christian2003.core.ui.composables.LoadingIndicatorButton
import de.christian2003.core.ui.composables.TextInput
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


/**
 * Screen through which the user can login to the app.
 *
 * @param viewModel             View model.
 * @param onContinue            Callback invoked to continue to the app after login.
 * @param onNavigateToRecovery  Callback invoked to navigate to the recovery.
 * @param onBiometricUnlock     Callback invoked to unlock using biometrics.
 */
@Composable
internal fun LoginScreen(
    viewModel: LoginViewModel,
    onContinue: () -> Unit,
    onNavigateToRecovery: () -> Unit,
    onBiometricUnlock: suspend () -> Boolean
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val coroutineScope: CoroutineScope = rememberCoroutineScope()
    val errorPassword: String = stringResource(R.string.login_errorPassword)
    val focusRequester: FocusRequester = remember { FocusRequester() }

    val invokeOnFinish: () -> Unit = {
        coroutineScope.launch(Dispatchers.Default) {
            keyboardController?.hide()
            viewModel.unlockMasterKey()
            if (!viewModel.isUnlockingMasterKey && viewModel.isPasswordValid) {
                withContext(Dispatchers.Main) {
                    onContinue()
                }
            }
        }
    }

    val invokeOnBiometricUnlock: () -> Unit = {
        coroutineScope.launch {
            val result: Boolean = onBiometricUnlock()
            if (result) {
                onContinue()
            }
        }
    }

    LaunchedEffect(Unit) {
        if (viewModel.areBiometricsConfigured && !viewModel.skipBiometricsPrompt) {
            invokeOnBiometricUnlock()
        }
        else {
            //Safe calls required: When rotating the screen, the focus requester is not instantiated
            //for a very short period of time, during which this Launched effect is called. Without
            //this safe call, the app would crash throwing an IllegalStateException.
            focusRequester?.requestFocus()
        }
    }

    Scaffold(
        topBar = {
            TopBar()
        },
        modifier = Modifier.imePadding()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(
                    horizontal = dimensionResource(de.christian2003.core.ui.R.dimen.margin_horizontal)
                )
        ) {
            //Content:
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                Image(
                    painter = rememberAsyncImagePainter(de.christian2003.core.ui.R.mipmap.launcher),
                    contentDescription = "",
                    modifier = Modifier.size(dimensionResource(de.christian2003.core.ui.R.dimen.image_l))
                )
                Text(
                    text = stringResource(R.string.login_hint),
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(vertical = dimensionResource(de.christian2003.core.ui.R.dimen.padding_vertical))
                )
                TextInput(
                    value = viewModel.password,
                    onValueChange = {
                        viewModel.password = it
                    },
                    label = stringResource(R.string.login_passwordLabel),
                    isPassword = true,
                    errorMessage = if (viewModel.isPasswordValid) { null } else { errorPassword },
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            invokeOnFinish()
                        }
                    ),
                    focusRequester = focusRequester
                )
                TextButton(
                    onClick = onNavigateToRecovery
                ) {
                    Text(stringResource(R.string.login_buttonRecovery))
                }
            }

            //Buttons:
            Column {
                if (viewModel.areBiometricsConfigured) {
                    OutlinedButton(
                        onClick = invokeOnBiometricUnlock,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                painter = painterResource(de.christian2003.core.ui.R.drawable.ic_biometrics),
                                contentDescription = "",
                                modifier = Modifier.padding(end = 8.dp)
                            )
                            Text(stringResource(de.christian2003.core.ui.R.string.button_biometrics))
                        }
                    }
                }
                LoadingIndicatorButton(
                    label = stringResource(de.christian2003.core.ui.R.string.button_login),
                    isLoading = viewModel.isUnlockingMasterKey,
                    onClick = invokeOnFinish,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = dimensionResource(de.christian2003.core.ui.R.dimen.padding_vertical))
                )
            }
        }
    }
}


/**
 * Top app bar for the screen.
 */
@Composable
private fun TopBar() {
    CenterAlignedTopAppBar(
        title = {
            Text(stringResource(R.string.login_title))
        }
    )
}
