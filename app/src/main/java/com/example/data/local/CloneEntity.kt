package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class CloneEngineMode(val label: String, val subtitle: String) {
  WEB_SANDBOX(
    label = "Direct Copy",
    subtitle = "Runs inside Zerocrypt Christmas with isolated logins, data & background keep-alive",
  ),
  WORK_PROFILE(
    label = "Direct Copy",
    subtitle = "Runs directly on device with background session tracking",
  ),
  MULTI_TASK(
    label = "Direct Copy",
    subtitle = "Runs directly in a separate app window with background tracking",
  ),
}

enum class WorkspaceTag(val label: String) {
  WORK("Work"),
  PERSONAL("Personal"),
  GAMING("Gaming"),
  PRIVATE("Private"),
}

@Entity(tableName = "clones")
data class CloneEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val displayName: String,
  val sourcePackageName: String,
  val engineMode: String = CloneEngineMode.WEB_SANDBOX.name,
  val workspaceTag: String = WorkspaceTag.WORK.name,
  val sandboxProfileId: String,
  val webUrl: String = "",
  val badgeColorHex: Long = 0xFF38BDF8,
  val desktopUserAgent: Boolean = false,
  val isPinLocked: Boolean = false,
  val launchCount: Int = 0,
  val lastLaunchedAt: Long = 0L,
  val createdAt: Long = System.currentTimeMillis(),
) {
  val modeEnum: CloneEngineMode
    get() = CloneEngineMode.entries.firstOrNull { it.name == engineMode } ?: CloneEngineMode.WEB_SANDBOX

  val tagEnum: WorkspaceTag
    get() = WorkspaceTag.entries.firstOrNull { it.name == workspaceTag } ?: WorkspaceTag.WORK
}
