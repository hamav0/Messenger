package com.hamav.messenger.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.hamav.messenger.R
import com.hamav.messenger.ui.components.AmbientBackdrop
import com.hamav.messenger.ui.components.GlassSurface
import com.hamav.messenger.ui.theme.AppLanguage
import com.hamav.messenger.ui.theme.AppLocaleManager
import com.hamav.messenger.ui.theme.LocalAppearance

@Composable
fun LoginScreen(
    errorMessage: String? = null,
    onClearError: () -> Unit = {},
    onLoginClick: (login: String, password: String) -> Unit,
    onRegisterClick: (login: String, password: String) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    val appearance = LocalAppearance.current
    val context = LocalContext.current
    val currentLanguage = remember { AppLocaleManager.getCurrentLanguage(context) }

    var isRegisterMode by remember { mutableStateOf(false) }
    var login by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    val passwordsMismatchText = stringResource(R.string.notIdenticalPasswords)

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = appearance.primaryTextColor,
        unfocusedTextColor = appearance.primaryTextColor,
        focusedBorderColor = appearance.accentColor,
        unfocusedBorderColor = Color.White.copy(alpha = 0.35f),
        focusedLabelColor = appearance.accentColor,
        unfocusedLabelColor = appearance.secondaryTextColor,
        cursorColor = appearance.accentColor
    )

    AmbientBackdrop(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .imePadding()
                .padding(horizontal = 24.dp)
        ) {
            // Переключатель языка в верхней части экрана
            GlassSurface(
                style = appearance.cardGlassStyle(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AppLanguage.entries.forEach { lang ->
                        FilterChip(
                            selected = currentLanguage == lang,
                            onClick = { AppLocaleManager.setLanguage(context, lang) },
                            label = {
                                Text(
                                    text = stringResource(lang.labelResId),
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        )
                    }
                }
            }

            // Основная карточка входа / регистрации
            GlassSurface(
                style = appearance.cardGlassStyle(),
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isRegisterMode) {
                            stringResource(R.string.registration)
                        } else {
                            stringResource(R.string.enterText)
                        },
                        style = MaterialTheme.typography.headlineMedium,
                        color = appearance.primaryTextColor
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = !isRegisterMode,
                            onClick = {
                                isRegisterMode = false
                                confirmPassword = ""
                                localError = null
                                onClearError()
                            },
                            label = { Text(stringResource(R.string.enter)) }
                        )
                        FilterChip(
                            selected = isRegisterMode,
                            onClick = {
                                isRegisterMode = true
                                confirmPassword = ""
                                localError = null
                                onClearError()
                            },
                            label = { Text(stringResource(R.string.registration)) }
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = login,
                        onValueChange = {
                            login = it
                            localError = null
                            onClearError()
                        },
                        label = { Text(stringResource(R.string.login)) },
                        colors = fieldColors,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            localError = null
                            onClearError()
                        },
                        label = { Text(stringResource(R.string.password)) },
                        colors = fieldColors,
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (isRegisterMode) {
                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = confirmPassword,
                            onValueChange = {
                                confirmPassword = it
                                localError = null
                                onClearError()
                            },
                            label = { Text(stringResource(R.string.repeatPassword)) },
                            colors = fieldColors,
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    val displayedError = localError ?: errorMessage
                    if (!displayedError.isNullOrEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = displayedError,
                            style = MaterialTheme.typography.bodySmall,
                            color = appearance.warningColor
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = {
                            if (isRegisterMode) {
                                if (password.trim() != confirmPassword.trim()) {
                                    localError = passwordsMismatchText
                                } else {
                                    localError = null
                                    onRegisterClick(login.trim(), password.trim())
                                }
                            } else {
                                localError = null
                                onLoginClick(login.trim(), password.trim())

                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = appearance.accentColor,
                            contentColor = Color(0xFF0D1117)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (isRegisterMode) {
                                stringResource(R.string.createAccount)
                            } else {
                                stringResource(R.string.enter)
                            }
                        )
                    }
                }
            }
        }
    }

}