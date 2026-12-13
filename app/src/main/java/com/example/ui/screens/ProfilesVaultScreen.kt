package com.example.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.ThemeMode
import com.example.sandbox.ActiveSandboxSession
import com.example.ui.components.ConfigureVaultPinDialog
import com.example.ui.viewmodel.TwinSpaceUiState

@Composable
fun ProfilesVaultScreen(
  uiState: TwinSpaceUiState,
  onRefreshProfiles: () -> Unit,
  onResumeActiveSession: (ActiveSandboxSession) -> Unit,
  onStopActiveSession: (String) -> Unit,
  onStopAllSessions: () -> Unit,
  onSaveVaultPin: (String) -> Unit,
  onRemoveVaultPin: () -> Unit,
  onSelectThemeMode: (ThemeMode) -> Unit,
  onToggleKeepBackgroundAlive: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
) {
  var showPinDialog by remember { mutableStateOf(false) }

  if (showPinDialog) {
    ConfigureVaultPinDialog(
      hasExistingPin = uiState.vaultSettings.hasVaultPin,
      onSavePin = onSaveVaultPin,
      onRemovePin = onRemoveVaultPin,
      onDismiss = { showPinDialog = false },
    )
  }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 720.dp),
      contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text = "Runtime & Vault",
              style = MaterialTheme.typography.headlineSmall,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = "Background execution, lock PIN & theme",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          IconButton(
            onClick = onRefreshProfiles,
            modifier = Modifier.testTag("refresh_profiles_button"),
          ) {
            Icon(
              imageVector = Icons.Default.Refresh,
              contentDescription = "Refresh active runtime",
              tint = MaterialTheme.colorScheme.primary,
            )
          }
        }
      }

      if (uiState.activeSessions.isNotEmpty()) {
        item {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "RUNNING IN BACKGROUND (${uiState.activeSessions.size})",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
              )
              TextButton(onClick = onStopAllSessions) {
                Icon(
                  imageVector = Icons.Default.StopCircle,
                  contentDescription = null,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Stop All")
              }
            }
            Surface(
              shape = RoundedCornerShape(22.dp),
              color = MaterialTheme.colorScheme.surface,
              modifier =
                Modifier.fillMaxWidth()
                  .border(
                    0.75.dp,
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                    RoundedCornerShape(22.dp),
                  ),
            ) {
              Column(modifier = Modifier.fillMaxWidth()) {
                uiState.activeSessions.forEachIndexed { index, session ->
                  if (index > 0) {
                    HorizontalDivider(
                      thickness = 0.75.dp,
                      color = MaterialTheme.colorScheme.outline.copy(alpha = 0.16f),
                      modifier = Modifier.padding(horizontal = 16.dp),
                    )
                  }
                  Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Column(modifier = Modifier.weight(1f)) {
                      Text(
                        text = session.displayName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                      Text(
                        text =
                          if (session.isWebSession) session.currentUrl.ifBlank { "Live Background App" }
                          else session.packageName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    FilledTonalButton(
                      onClick = { onResumeActiveSession(session) },
                      shape = RoundedCornerShape(14.dp),
                      colors =
                        ButtonDefaults.filledTonalButtonColors(
                          containerColor = MaterialTheme.colorScheme.primaryContainer,
                          contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
                      modifier = Modifier.height(48.dp),
                    ) {
                      Text("Open")
                    }
                    IconButton(onClick = { onStopActiveSession(session.sessionKey) }) {
                      Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Stop ${session.displayName}",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                  }
                }
              }
            }
          }
        }
      }

      item {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "BACKGROUND & SECURITY",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 4.dp),
          )
          Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier =
              Modifier.fillMaxWidth()
                .border(
                  0.75.dp,
                  MaterialTheme.colorScheme.outline.copy(alpha = 0.18f),
                  RoundedCornerShape(22.dp),
                ),
          ) {
            Column(modifier = Modifier.fillMaxWidth()) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(12.dp),
                  modifier = Modifier.weight(1f),
                ) {
                  Icon(
                    imageVector = Icons.Default.Bolt,
                    contentDescription = "Keep copied apps alive in background",
                    tint = MaterialTheme.colorScheme.primary,
                  )
                  Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                      text = "Background Keep-Alive",
                      style = MaterialTheme.typography.titleSmall,
                      fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                      text =
                        if (uiState.vaultSettings.keepBackgroundAlive) {
                          "Copied & APKed apps keep running in background even when you quit (${uiState.activeSessions.size} live)"
                        } else {
                          "Stop background service when exiting apps"
                        },
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
                Switch(
                  checked = uiState.vaultSettings.keepBackgroundAlive,
                  onCheckedChange = onToggleKeepBackgroundAlive,
                  modifier = Modifier.testTag("keep_background_alive_switch"),
                )
              }

              HorizontalDivider(
                thickness = 0.75.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.16f),
                modifier = Modifier.padding(horizontal = 16.dp),
              )

              Row(
                modifier =
                  Modifier.fillMaxWidth()
                    .clickable { showPinDialog = true }
                    .padding(16.dp)
                    .testTag("vault_pin_row"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(12.dp),
                  modifier = Modifier.weight(1f),
                ) {
                  Icon(
                    imageVector =
                      if (uiState.vaultSettings.hasVaultPin) Icons.Default.Lock
                      else Icons.Default.Security,
                    contentDescription = "Vault PIN security",
                    tint = MaterialTheme.colorScheme.primary,
                  )
                  Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                      text = "Vault Passcode Lock",
                      style = MaterialTheme.typography.titleSmall,
                      fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                      text =
                        if (uiState.vaultSettings.hasVaultPin) "PIN enabled for locked app copies"
                        else "Set a 4–6 digit lock PIN",
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
                FilledTonalButton(
                  onClick = { showPinDialog = true },
                  shape = RoundedCornerShape(14.dp),
                  colors =
                    ButtonDefaults.filledTonalButtonColors(
                      containerColor = MaterialTheme.colorScheme.primaryContainer,
                      contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ),
                  modifier = Modifier.height(48.dp).testTag("configure_pin_button"),
                ) {
                  Text(if (uiState.vaultSettings.hasVaultPin) "Manage" else "Set PIN")
                }
              }

              HorizontalDivider(
                thickness = 0.75.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.16f),
                modifier = Modifier.padding(horizontal = 16.dp),
              )

              Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                  Icon(
                    imageVector = Icons.Default.Palette,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                  )
                  Text(
                    text = "Appearance",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                  )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  ThemeMode.entries.forEach { mode ->
                    FilterChip(
                      selected = uiState.vaultSettings.themeMode == mode,
                      onClick = { onSelectThemeMode(mode) },
                      label = { Text(mode.label) },
                      shape = RoundedCornerShape(20.dp),
                      border = null,
                      colors =
                        FilterChipDefaults.filterChipColors(
                          containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                          selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        ),
                      modifier = Modifier.testTag("theme_chip_${mode.name.lowercase()}"),
                    )
                  }
                }
              }
            }
          }
        }
      }

      item { Spacer(modifier = Modifier.height(72.dp)) }
    }
  }
}
