// File: app/src/main/java/com/ebanking/bear/ui/screens/AuthScreen.kt
@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.ebanking.bear.ui.screens

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ebanking.bear.ui.components.BearAsset
import com.ebanking.bear.ui.components.BearKitIcon
import com.ebanking.bear.ui.state.AuthMode
import com.ebanking.bear.ui.state.AuthUiState
import com.ebanking.bear.ui.state.BearBankViewModel
import com.ebanking.bear.ui.theme.EBankingBearTheme
import com.example.R

@Composable
fun AuthScreen(
    viewModel: BearBankViewModel,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    val authState by viewModel.authState.collectAsStateWithLifecycle()

    AuthScreenContent(
        state = authState,
        snackbarHostState = snackbarHostState,
        onModeChanged = viewModel::onAuthModeChanged,
        onFullNameChanged = viewModel::onFullNameChanged,
        onUsernameChanged = viewModel::onUsernameChanged,
        onPinChanged = viewModel::onAuthPinChanged,
        onTogglePinVisibility = viewModel::onToggleAuthPinVisibility,
        onSubmit = viewModel::submitAuth,
        modifier = modifier
    )
}

@Composable
fun AuthScreenContent(
    state: AuthUiState,
    snackbarHostState: SnackbarHostState,
    onModeChanged: (AuthMode) -> Unit,
    onFullNameChanged: (String) -> Unit,
    onUsernameChanged: (String) -> Unit,
    onPinChanged: (String) -> Unit,
    onTogglePinVisibility: () -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val motionScheme = MaterialTheme.motionScheme
    val scrollState = rememberScrollState()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            colorScheme.primaryContainer.copy(alpha = 0.42f),
                            colorScheme.background,
                            colorScheme.background
                        )
                    )
                )
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .verticalScroll(scrollState)
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(8.dp))

                Surface(
                    shape = CircleShape,
                    tonalElevation = 6.dp,
                    shadowElevation = 8.dp,
                    border = BorderStroke(2.dp, colorScheme.secondary.copy(alpha = 0.75f)),
                    modifier = Modifier.size(92.dp)
                ) {
                    BearKitIcon(
                        asset = BearAsset.BEAR_AVATAR,
                        contentDescription = stringResource(id = R.string.app_name),
                        size = 92.dp,
                        shape = CircleShape
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = stringResource(id = R.string.app_name),
                    style = MaterialTheme.typography.headlineLarge,
                    color = colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(id = R.string.app_tagline),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(24.dp))

                ExpressiveAuthModeSwitch(
                    selectedMode = state.mode,
                    onModeSelected = onModeChanged
                )

                Spacer(modifier = Modifier.height(20.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.extraLarge,
                    colors = CardDefaults.cardColors(
                        containerColor = colorScheme.surfaceContainerLow
                    ),
                    border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.55f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        AnimatedVisibility(
                            visible = state.mode == AuthMode.REGISTER,
                            enter = fadeIn(motionScheme.defaultEffectsSpec()) +
                                expandVertically(motionScheme.defaultSpatialSpec()),
                            exit = fadeOut(motionScheme.fastEffectsSpec()) +
                                shrinkVertically(motionScheme.fastSpatialSpec())
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                Surface(
                                    shape = MaterialTheme.shapes.medium,
                                    color = colorScheme.secondaryContainer.copy(alpha = 0.75f),
                                    border = BorderStroke(
                                        1.dp,
                                        colorScheme.secondary.copy(alpha = 0.35f)
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        BearKitIcon(
                                            asset = BearAsset.WELCOME_GIFT,
                                            contentDescription = null,
                                            size = 44.dp,
                                            shape = RoundedCornerShape(14.dp)
                                        )
                                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text(
                                                text = stringResource(id = R.string.auth_register_info_title),
                                                style = MaterialTheme.typography.titleSmall,
                                                color = colorScheme.onSecondaryContainer
                                            )
                                            Text(
                                                text = stringResource(id = R.string.auth_register_info_body),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = colorScheme.onSecondaryContainer.copy(alpha = 0.88f)
                                            )
                                        }
                                    }
                                }

                                OutlinedTextField(
                                    value = state.fullName,
                                    onValueChange = onFullNameChanged,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("auth_full_name_input"),
                                    label = { Text(stringResource(id = R.string.auth_full_name_label)) },
                                    placeholder = { Text("Contoh: Nabila Beruang") },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Rounded.Badge,
                                            contentDescription = null
                                        )
                                    },
                                    singleLine = true,
                                    shape = MaterialTheme.shapes.medium,
                                    keyboardOptions = KeyboardOptions(
                                        capitalization = KeyboardCapitalization.Words,
                                        imeAction = ImeAction.Next
                                    )
                                )
                            }
                        }

                        OutlinedTextField(
                            value = state.username,
                            onValueChange = onUsernameChanged,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_username_input"),
                            label = { Text(stringResource(id = R.string.auth_username_label)) },
                            placeholder = { Text("contoh: bearlover") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.AlternateEmail,
                                    contentDescription = null
                                )
                            },
                            singleLine = true,
                            shape = MaterialTheme.shapes.medium,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Ascii,
                                imeAction = ImeAction.Next
                            )
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = state.pin,
                                onValueChange = onPinChanged,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("auth_pin_input"),
                                label = { Text(stringResource(id = R.string.auth_pin_label)) },
                                placeholder = { Text("6 digit angka") },
                                leadingIcon = {
                                    BearKitIcon(
                                        asset = BearAsset.PIN_LOCK,
                                        contentDescription = null,
                                        size = 28.dp,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                },
                                trailingIcon = {
                                    IconButton(
                                        onClick = onTogglePinVisibility,
                                        modifier = Modifier.testTag("auth_pin_visibility_toggle")
                                    ) {
                                        Icon(
                                            imageVector = if (state.isPinVisible) {
                                                Icons.Rounded.VisibilityOff
                                            } else {
                                                Icons.Rounded.Visibility
                                            },
                                            contentDescription = if (state.isPinVisible) {
                                                "Sembunyikan PIN"
                                            } else {
                                                "Intip PIN"
                                            }
                                        )
                                    }
                                },
                                visualTransformation = if (state.isPinVisible) {
                                    VisualTransformation.None
                                } else {
                                    PasswordVisualTransformation()
                                },
                                singleLine = true,
                                shape = MaterialTheme.shapes.medium,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.NumberPassword,
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(onDone = { onSubmit() })
                            )

                            PinProgressDots(filledCount = state.pin.length)
                        }

                        AnimatedVisibility(
                            visible = !state.errorMessage.isNullOrBlank(),
                            enter = fadeIn(motionScheme.fastEffectsSpec()) +
                                expandVertically(motionScheme.fastSpatialSpec()),
                            exit = fadeOut(motionScheme.fastEffectsSpec()) +
                                shrinkVertically(motionScheme.fastSpatialSpec())
                        ) {
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = colorScheme.errorContainer
                            ) {
                                Text(
                                    text = state.errorMessage.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colorScheme.onErrorContainer,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp)
                                )
                            }
                        }

                        Button(
                            onClick = onSubmit,
                            enabled = !state.isLoading,
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colorScheme.primary,
                                contentColor = colorScheme.onPrimary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .testTag("auth_submit_button")
                        ) {
                            if (state.isLoading) {
                                LoadingIndicator(
                                    modifier = Modifier.size(28.dp),
                                    color = colorScheme.onPrimary
                                )
                            } else {
                                Text(
                                    text = if (state.mode == AuthMode.LOGIN) {
                                        stringResource(id = R.string.auth_login_button)
                                    } else {
                                        stringResource(id = R.string.auth_register_button)
                                    },
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "Suplai Terkunci 4.000 Bear • Kurs Dinamis Rp 500 – Rp 1.000",
                    style = MaterialTheme.typography.labelMedium,
                    color = colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun ExpressiveAuthModeSwitch(
    selectedMode: AuthMode,
    onModeSelected: (AuthMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val motionScheme = MaterialTheme.motionScheme

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp),
        shape = CircleShape,
        color = colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.5f))
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp)
        ) {
            val tabWidth = maxWidth / 2
            val indicatorOffset by animateDpAsState(
                targetValue = if (selectedMode == AuthMode.LOGIN) 0.dp else tabWidth,
                animationSpec = motionScheme.fastSpatialSpec(),
                label = "auth_mode_indicator_offset"
            )

            Box(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .width(tabWidth)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(colorScheme.primary)
            )

            Row(modifier = Modifier.fillMaxSize()) {
                val loginTextColor by animateColorAsState(
                    targetValue = if (selectedMode == AuthMode.LOGIN) {
                        colorScheme.onPrimary
                    } else {
                        colorScheme.onSurfaceVariant
                    },
                    animationSpec = motionScheme.fastEffectsSpec(),
                    label = "login_tab_color"
                )
                val registerTextColor by animateColorAsState(
                    targetValue = if (selectedMode == AuthMode.REGISTER) {
                        colorScheme.onPrimary
                    } else {
                        colorScheme.onSurfaceVariant
                    },
                    animationSpec = motionScheme.fastEffectsSpec(),
                    label = "register_tab_color"
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .clickable { onModeSelected(AuthMode.LOGIN) }
                        .testTag("auth_tab_login"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(id = R.string.auth_tab_login),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = loginTextColor
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .clickable { onModeSelected(AuthMode.REGISTER) }
                        .testTag("auth_tab_register"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(id = R.string.auth_tab_register),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = registerTextColor
                    )
                }
            }
        }
    }
}

@Composable
private fun PinProgressDots(
    filledCount: Int,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val motionScheme = MaterialTheme.motionScheme
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
    ) {
        repeat(6) { index ->
            val isFilled = index < filledCount
            val dotColor by animateColorAsState(
                targetValue = if (isFilled) {
                    colorScheme.secondary
                } else {
                    colorScheme.outlineVariant
                },
                animationSpec = motionScheme.fastEffectsSpec(),
                label = "pin_dot_$index"
            )
            Box(
                modifier = Modifier
                    .width(24.dp)
                    .height(5.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
        }
    }
}

@Preview(name = "Auth Light", showBackground = true)
@Composable
private fun AuthScreenLightPreview() {
    EBankingBearTheme(darkTheme = false) {
        AuthScreenContent(
            state = AuthUiState(
                mode = AuthMode.REGISTER,
                fullName = "Raka Bear",
                username = "rakabear",
                pin = "1234"
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onModeChanged = {},
            onFullNameChanged = {},
            onUsernameChanged = {},
            onPinChanged = {},
            onTogglePinVisibility = {},
            onSubmit = {}
        )
    }
}

@Preview(name = "Auth Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AuthScreenDarkPreview() {
    EBankingBearTheme(darkTheme = true) {
        AuthScreenContent(
            state = AuthUiState(
                mode = AuthMode.LOGIN,
                username = "bearcouple",
                pin = "123456"
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onModeChanged = {},
            onFullNameChanged = {},
            onUsernameChanged = {},
            onPinChanged = {},
            onTogglePinVisibility = {},
            onSubmit = {}
        )
    }
}
