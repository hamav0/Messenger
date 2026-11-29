package com.hamav.messenger.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.hamav.messenger.R
import com.hamav.messenger.ui.components.AmbientBackdrop
import com.hamav.messenger.ui.components.GlassSurface
import com.hamav.messenger.ui.theme.LocalAppearance

@Composable
fun KeySettingsScreen(
    chatTitle: String,
    hasActiveKey: Boolean,
    onBackClick: () -> Unit,
    onSaveKey: (keyInput: String) -> Unit,
    onClearKey: () -> Unit,
    modifier: Modifier = Modifier
) {
    val appearance = LocalAppearance.current
    var keyDraft by remember { mutableStateOf("") }

    AmbientBackdrop(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            GlassSurface(
                style = appearance.cardGlassStyle(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            painter = painterResource(R.drawable.back_button),
                            contentDescription = stringResource(id = R.string.back_button),
                            tint = appearance.primaryTextColor
                        )
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    Text(
                        text = stringResource(id = R.string.key_settings_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = appearance.primaryTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            GlassSurface(
                style = appearance.cardGlassStyle(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = chatTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = appearance.primaryTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            painter = painterResource(
                                id = if (hasActiveKey) R.drawable.activekey else R.drawable.keyoff
                            ),
                            contentDescription = stringResource(
                                id = if (hasActiveKey) R.string.activeKey else R.string.keyOff
                            ),
                            tint = if (hasActiveKey) appearance.accentColor else appearance.secondaryTextColor,
                            modifier = Modifier.size(24.dp)
                        )

                        Text(
                            text = stringResource(
                                id = if (hasActiveKey) R.string.activeKey else R.string.keyOff
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = appearance.secondaryTextColor
                        )
                    }

                    Text(
                        text = stringResource(R.string.cryptoDescription),
                        style = MaterialTheme.typography.bodySmall,
                        color = appearance.secondaryTextColor
                    )

                    OutlinedTextField(
                        value = keyDraft,
                        onValueChange = { keyDraft = it },
                        placeholder = {
                            Text(
                                text = stringResource(id = R.string.key_input_hint),
                                color = appearance.secondaryTextColor
                            )
                        },
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            color = appearance.primaryTextColor
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = appearance.primaryTextColor,
                            unfocusedTextColor = appearance.primaryTextColor,
                            focusedBorderColor = appearance.accentColor,
                            unfocusedBorderColor = appearance.secondaryTextColor.copy(alpha = 0.45f),
                            cursorColor = appearance.accentColor
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                if (keyDraft.isNotEmpty()) {
                                    onSaveKey(keyDraft)
                                    keyDraft = ""
                                }
                            },
                            enabled = keyDraft.isNotEmpty(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = appearance.accentColor,
                                contentColor = Color(0xFF0D1117)
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(stringResource(id = R.string.save_key_button))
                        }

                        OutlinedButton(
                            onClick = {
                                keyDraft = ""
                                onClearKey()
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = stringResource(id = R.string.clear_key_button),
                                color = appearance.primaryTextColor
                            )
                        }
                    }
                }
            }
        }
    }
}
