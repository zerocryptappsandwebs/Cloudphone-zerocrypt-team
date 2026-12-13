package com.example.ui.screens

import android.graphics.drawable.Drawable
import android.text.format.DateUtils
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.CloneEngineMode
import com.example.data.local.CloneEntity
import com.example.data.local.WorkspaceTag
import com.example.sandbox.ActiveSandboxRegistry
import com.example.sandbox.ActiveSandboxSession
import com.example.ui.components.AppIconImage
import com.example.ui.viewmodel.TwinSpaceUiState

@Composable
fun ClonesWorkspaceScreen(
  uiState: TwinSpaceUiState,
  loadAppIcon: (String) -> Drawable?,
  onSelectTagFilter: (WorkspaceTag?) -> Unit,
  onLaunchClone: (CloneEntity) -> Unit,
  onEditClone: (CloneEntity) -> Unit,
  onResetSandbox: (CloneEntity) -> Unit,
  onDeleteClone: (CloneEntity) -> Unit,
  onResumeActiveSession: (ActiveSandboxSession) -> Unit,
  onStopActiveSession: (String) -> Unit,
  onStopAllSessions: () -> Unit,
  onBrowseAppsClick: () -> Unit,
  onImportApkClick: () -> Unit,
  onCreateCustomWebClone: () -> Unit,
  onOpenProfilesTab: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 720.dp),
      contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        WorkspaceTopHeader(
          totalClones = uiState.clones.size,
          osProfileCount = uiState.deviceProfiles.size,
          activeBackgroundCount = uiState.activeSessions.size,
          multiProfileWebSupported = uiState.multiProfileWebSupported,
          onOpenProfilesTab = onOpenProfilesTab,
        )
      }

      if (uiState.activeSessions.isNotEmpty()) {
        item {
          ActiveBackgroundSessionsCard(
            sessions = uiState.activeSessions,
            onResumeSession = onResumeActiveSession,
            onStopSession = onStopActiveSession,
            onStopAll = onStopAllSessions,
          )
        }
      }

      if (uiState.clones.isNotEmpty()) {
        item {
          LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
              FilterChip(
                selected = uiState.selectedTagFilter == null,
                onClick = { onSelectTagFilter(null) },
                label = { Text("All (${uiState.clones.size})") },
                shape = RoundedCornerShape(20.dp),
                border = null,
                colors =
                  FilterChipDefaults.filterChipColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                  ),
                modifier = Modifier.testTag("filter_chip_all"),
              )
            }
            items(WorkspaceTag.entries) { tag ->
              val count = uiState.clones.count { it.tagEnum == tag }
              FilterChip(
                selected = uiState.selectedTagFilter == tag,
                onClick = { onSelectTagFilter(tag) },
                label = { Text("${tag.label} ($count)") },
                shape = RoundedCornerShape(20.dp),
                border = null,
                colors =
                  FilterChipDefaults.filterChipColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                  ),
                modifier = Modifier.testTag("filter_chip_${tag.name.lowercase()}"),
              )
            }
          }
        }
      }

      if (uiState.filteredClones.isEmpty()) {
        item {
          AnimatedVisibility(
            visible = true,
            enter = fadeIn() + slideInVertically { it / 8 },
          ) {
            EmptyWorkspaceCard(
              hasAnyClones = uiState.clones.isNotEmpty(),
              onBrowseAppsClick = onBrowseAppsClick,
              onImportApkClick = onImportApkClick,
              onCreateCustomWebClone = onCreateCustomWebClone,
            )
          }
        }
      } else {
        items(uiState.filteredClones, key = { it.id }) { clone ->
          val icon =
            remember(clone.sourcePackageName) {
              if (clone.sourcePackageName.isNotBlank()) loadAppIcon(clone.sourcePackageName)
              else null
            }
          val isBackgroundLive =
            uiState.activeSessions.any {
              it.sessionKey == ActiveSandboxRegistry.sessionKeyForClone(clone.id)
            }
          CloneInstanceCard(
            clone = clone,
            appIcon = icon,
            isBackgroundLive = isBackgroundLive,
            onRun = { onLaunchClone(clone) },
            onEdit = { onEditClone(clone) },
            onReset = { onResetSandbox(clone) },
            onDelete = { onDeleteClone(clone) },
          )
        }
      }

      item { Spacer(modifier = Modifier.height(76.dp)) }
    }
  }
}

@Composable
private fun WorkspaceTopHeader(
  totalClones: Int,
  osProfileCount: Int,
  activeBackgroundCount: Int,
  multiProfileWebSupported: Boolean,
  onOpenProfilesTab: () -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Image(
      painter = painterResource(id = R.drawable.ic_launcher_zerocrypt),
      contentDescription = "Zerocrypt Christmas brand emblem",
      contentScale = ContentScale.Crop,
      modifier = Modifier.size(44.dp).clip(RoundedCornerShape(13.dp)),
    )
    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(
        text = "Zerocrypt Christmas",
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text =
          buildString {
            append("Cloud Twin Holiday")
            append(" • ")
            append("$totalClones clones")
            if (activeBackgroundCount > 0) append(" • $activeBackgroundCount live")
          },
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
      modifier = Modifier.clip(RoundedCornerShape(20.dp)).clickable(onClick = onOpenProfilesTab),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
      ) {
        Icon(
          imageVector = Icons.Default.AcUnit,
          contentDescription = null,
          tint =
            if (activeBackgroundCount > 0) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.secondary,
          modifier = Modifier.size(13.dp),
        )
        Text(
          text =
            when {
              activeBackgroundCount > 0 -> "$activeBackgroundCount LIVE"
              multiProfileWebSupported -> "HOLIDAY"
              else -> "WINTER"
            },
          style = MaterialTheme.typography.labelSmall,
          color =
            if (activeBackgroundCount > 0) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.secondary,
        )
      }
    }
  }
}

@Composable
private fun ActiveBackgroundSessionsCard(
  sessions: List<ActiveSandboxSession>,
  onResumeSession: (ActiveSandboxSession) -> Unit,
  onStopSession: (String) -> Unit,
  onStopAll: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(22.dp),
    color = MaterialTheme.colorScheme.surface,
    modifier =
      Modifier.fillMaxWidth()
        .border(
          width = 0.75.dp,
          color = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
          shape = RoundedCornerShape(22.dp),
        )
        .testTag("active_background_sessions_card"),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Box(
            modifier =
              Modifier.size(8.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary)
          )
          Text(
            text = "Running in Background (${sessions.size})",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
          )
        }
        TextButton(onClick = onStopAll, modifier = Modifier.testTag("stop_all_bg_button")) {
          Icon(
            imageVector = Icons.Default.StopCircle,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text("Stop All")
        }
      }

      Spacer(modifier = Modifier.height(6.dp))

      sessions.forEachIndexed { index, session ->
        if (index > 0) {
          HorizontalDivider(
            thickness = 0.75.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
            modifier = Modifier.padding(vertical = 8.dp),
          )
        }
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text = session.displayName,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.SemiBold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text =
                if (session.isWebSession) session.currentUrl.ifBlank { "Live Sandbox" }
                else session.packageName,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          Spacer(modifier = Modifier.width(8.dp))
          FilledTonalButton(
            onClick = { onResumeSession(session) },
            shape = RoundedCornerShape(14.dp),
            colors =
              ButtonDefaults.filledTonalButtonColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
              ),
            modifier = Modifier.height(48.dp).testTag("resume_bg_${session.sessionKey}"),
          ) {
            Text("Resume")
          }
          IconButton(
            onClick = { onStopSession(session.sessionKey) },
            modifier = Modifier.testTag("stop_bg_${session.sessionKey}"),
          ) {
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

@Composable
private fun EmptyWorkspaceCard(
  hasAnyClones: Boolean,
  onBrowseAppsClick: () -> Unit,
  onImportApkClick: () -> Unit,
  onCreateCustomWebClone: () -> Unit,
) {
  Column(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 28.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    Image(
      painter = painterResource(id = R.drawable.img_zerocrypt_logo),
      contentDescription = "Zerocrypt Christmas Logo",
      contentScale = ContentScale.Crop,
      modifier = Modifier.size(128.dp).clip(RoundedCornerShape(26.dp)),
    )
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Text(
        text = if (hasAnyClones) "No matching clones" else "Zerocrypt Christmas Edition",
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
      )
      Text(
        text =
          if (hasAnyClones) {
            "Try another workspace filter above or create a new clone."
          } else {
            "Clone installed apps, drop .apk or .html files, or run festive background sandboxes."
          },
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )
    }

    Button(
      onClick = onBrowseAppsClick,
      shape = RoundedCornerShape(16.dp),
      modifier = Modifier.fillMaxWidth().height(50.dp).testTag("empty_browse_apps_button"),
    ) {
      Icon(
        imageVector = Icons.Default.Apps,
        contentDescription = null,
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text("Browse Apps & Catalog", fontWeight = FontWeight.SemiBold)
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      FilledTonalButton(
        onClick = onImportApkClick,
        shape = RoundedCornerShape(16.dp),
        colors =
          ButtonDefaults.filledTonalButtonColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f),
            contentColor = MaterialTheme.colorScheme.onSurface,
          ),
        modifier = Modifier.weight(1f).height(48.dp).testTag("empty_import_apk_button"),
      ) {
        Icon(
          imageVector = Icons.Default.UploadFile,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text("Load File")
      }
      FilledTonalButton(
        onClick = onCreateCustomWebClone,
        shape = RoundedCornerShape(16.dp),
        colors =
          ButtonDefaults.filledTonalButtonColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f),
            contentColor = MaterialTheme.colorScheme.onSurface,
          ),
        modifier = Modifier.weight(1f).height(48.dp).testTag("empty_new_web_clone_button"),
      ) {
        Icon(
          imageVector = Icons.Default.Add,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text("Web App")
      }
    }
  }
}

@Composable
private fun CloneInstanceCard(
  clone: CloneEntity,
  appIcon: Drawable?,
  isBackgroundLive: Boolean,
  onRun: () -> Unit,
  onEdit: () -> Unit,
  onReset: () -> Unit,
  onDelete: () -> Unit,
) {
  var menuExpanded by remember { mutableStateOf(false) }
  val accentColor = Color(clone.badgeColorHex)
  val lastRunText =
    if (clone.lastLaunchedAt > 0L) {
      DateUtils.getRelativeTimeSpanString(
          clone.lastLaunchedAt,
          System.currentTimeMillis(),
          DateUtils.MINUTE_IN_MILLIS,
        )
        .toString()
    } else {
      "New"
    }

  Surface(
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surface,
    modifier =
      Modifier.fillMaxWidth()
        .border(
          width = 0.75.dp,
          color =
            if (isBackgroundLive) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
            else MaterialTheme.colorScheme.outline.copy(alpha = 0.18f),
          shape = RoundedCornerShape(20.dp),
        )
        .testTag("clone_card_${clone.id}"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      AppIconImage(
        drawable = appIcon,
        fallbackLabel = clone.displayName,
        accentColor = accentColor,
        size = 48.dp,
        showCloneBadge = true,
      )
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = clone.displayName,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
          )
          if (clone.isPinLocked) {
            Icon(
              imageVector = Icons.Default.Lock,
              contentDescription = "PIN protected",
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(14.dp),
            )
          }
          if (isBackgroundLive) {
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
            ) {
              Text(
                text = "LIVE",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
              )
            }
          }
        }
        Text(
          text =
            when {
              clone.modeEnum == CloneEngineMode.WEB_SANDBOX && clone.webUrl.isNotBlank() ->
                clone.webUrl.removePrefix("https://").removePrefix("http://")
              clone.sourcePackageName.isNotBlank() -> clone.sourcePackageName
              else -> clone.sandboxProfileId
            },
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = "${clone.modeEnum.label} • ${clone.tagEnum.label} • $lastRunText",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Spacer(modifier = Modifier.width(8.dp))
      FilledTonalButton(
        onClick = onRun,
        shape = RoundedCornerShape(14.dp),
        contentPadding = PaddingValues(horizontal = 14.dp),
        colors =
          ButtonDefaults.filledTonalButtonColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
          ),
        modifier = Modifier.height(48.dp).testTag("run_clone_${clone.id}"),
      ) {
        Icon(
          imageVector = Icons.Default.PlayArrow,
          contentDescription = null,
          modifier = Modifier.size(17.dp),
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(if (isBackgroundLive) "Resume" else "Run")
      }
      Box {
        IconButton(
          onClick = { menuExpanded = true },
          modifier = Modifier.testTag("clone_menu_${clone.id}"),
        ) {
          Icon(
            imageVector = Icons.Default.MoreVert,
            contentDescription = "Clone options for ${clone.displayName}",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        DropdownMenu(
          expanded = menuExpanded,
          onDismissRequest = { menuExpanded = false },
        ) {
          DropdownMenuItem(
            text = { Text("Configure") },
            leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) },
            onClick = {
              menuExpanded = false
              onEdit()
            },
          )
          if (clone.modeEnum == CloneEngineMode.WEB_SANDBOX) {
            DropdownMenuItem(
              text = { Text("Clear Sandbox Data") },
              leadingIcon = { Icon(Icons.Default.DeleteSweep, contentDescription = null) },
              onClick = {
                menuExpanded = false
                onReset()
              },
            )
          }
          DropdownMenuItem(
            text = { Text("Delete Clone", color = MaterialTheme.colorScheme.error) },
            leadingIcon = {
              Icon(
                Icons.Default.DeleteOutline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
              )
            },
            onClick = {
              menuExpanded = false
              onDelete()
            },
          )
        }
      }
    }
  }
}
