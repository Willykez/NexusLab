package com.example.feature.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.VpnKey
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.designsystem.NexusBadge
import com.example.core.designsystem.NexusCosmicBackground
import com.example.core.designsystem.NexusGlassCard
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NexusTheme

@Composable
fun InviteGateScreen(
    onVerifyCode: (String, (String) -> Unit) -> Unit
) {
    var code by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val nc = NexusTheme.colors
    NexusCosmicBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Column(
                modifier = Modifier.widthIn(max = 460.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_invite_gate),
                    contentDescription = stringResource(R.string.cd_invite_gate),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                        .clip(RoundedCornerShape(20.dp)),
                    contentScale = ContentScale.Crop
                )
                NexusBadge(
                    label = "INVITATION-ONLY WORKSPACE",
                    color = nc.accentMint,
                    containerColor = nc.mintMuted,
                    icon = Icons.Rounded.Lock
                )
                Text(
                    text = "NexusLab",
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Public sign-ups are disabled. Enter an active invitation code verified against SHA-256 hashes in the local database.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                NexusGlassCard {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = code,
                        onValueChange = {
                            code = it.uppercase()
                            errorMsg = null
                        },
                        label = { Text("Invitation Code") },
                        placeholder = { Text("NEXUS-2026") },
                        leadingIcon = {
                            Icon(Icons.Rounded.VpnKey, contentDescription = null)
                        },
                        isError = errorMsg != null,
                        supportingText = {
                            if (errorMsg != null) {
                                Text(errorMsg!!, color = MaterialTheme.colorScheme.error)
                            } else {
                                Text(
                                    "Seeded test codes: NEXUS-2026 (active), OLD-1042 (revoked)",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("invite_code_input")
                    )
                    Button(
                        onClick = { onVerifyCode(code) { errorMsg = it } },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("verify_invite_button")
                    ) {
                        Text("Verify & Enter Workspace")
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        TextButton(
                            onClick = {
                                code = "NEXUS-2026"
                                errorMsg = null
                            }
                        ) {
                            Text("Fill active test code")
                        }
                        Spacer(Modifier.padding(horizontal = 4.dp))
                        TextButton(
                            onClick = {
                                code = "OLD-1042"
                                errorMsg = null
                            }
                        ) {
                            Text("Test revoked")
                        }
                    }
                }
            }
        }
    }
}
}
