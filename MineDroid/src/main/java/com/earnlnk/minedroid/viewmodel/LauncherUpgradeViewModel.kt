/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */

package com.earnlnk.minedroid.viewmodel

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.earnlnk.minedroid.BuildConfig
import com.earnlnk.minedroid.R
import com.earnlnk.minedroid.path.GLOBAL_CLIENT
import com.earnlnk.minedroid.path.GLOBAL_JSON
import com.earnlnk.minedroid.ui.components.MarqueeText
import com.earnlnk.minedroid.ui.components.SimpleListDialog
import com.earnlnk.minedroid.ui.screens.content.elements.DisabledAlpha
import com.earnlnk.minedroid.ui.upgrade.UpgradeDialog
import com.earnlnk.minedroid.ui.upgrade.UpgradeFilesDialog
import com.earnlnk.minedroid.upgrade.GithubRelease
import com.earnlnk.minedroid.upgrade.RemoteData
import com.earnlnk.minedroid.upgrade.TooFrequentOperationException
import com.earnlnk.minedroid.upgrade.UpgradePrefs
import com.earnlnk.minedroid.upgrade.isNewerVersion
import com.earnlnk.minedroid.utils.logging.Logger
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

private const val TAG = "LauncherUpgradeVM"
private const val GITHUB_LATEST_RELEASE_URL =
    "https://api.github.com/repos/earnlnk/MineDroid/releases/latest"

sealed interface LauncherUpgradeOperation {
    data object None : LauncherUpgradeOperation
    /** 已检查到启动器存在新版本，展示更新信息 */
    data class Upgrade(val data: RemoteData) : LauncherUpgradeOperation
    /** 选择要安装的安装包文件 */
    data class SelectApk(val data: RemoteData) : LauncherUpgradeOperation
    /** 打开网盘分享 */
    data class OpenCloudDrive(val cloudDrive: RemoteData.CloudDrive) : LauncherUpgradeOperation
}

/**
 * 用于记录启动器更新 ViewModel
 */
class LauncherUpgradeViewModel: ViewModel() {
    var operation by mutableStateOf<LauncherUpgradeOperation>(LauncherUpgradeOperation.None)

    private val checkMutex = Mutex()

    /**
     * 检查是否在限频时间内
     * @param time 限频时间（毫秒）
     * @param lastCheckTime 上次检查的时间戳
     */
    private fun isWithinRateLimit(
        time: Long,
        lastCheckTime: Long
    ): Boolean {
        val currentTime = System.currentTimeMillis()
        if (lastCheckTime > currentTime) {
            //用户调整到了未来的时间，无法正常判断
            //直接允许进行检查
            return false
        }
        return currentTime - lastCheckTime < time
    }

    /**
     * 更新最后一次检查的时间
     */
    private fun updateLastCheckTime() {
        UpgradePrefs.lastUpgradeCheck = System.currentTimeMillis()
    }

    /**
     * Checks GitHub Releases API on every cold app open.
     * Guards against concurrent duplicate requests with [checkMutex.tryLock].
     * Silent on offline, HTTP 404/403/429, or when already up to date.
     */
    fun checkOnAppStart(
        onIsLatest: suspend () -> Unit = {}
    ) {
        viewModelScope.launch {
            if (!checkMutex.tryLock()) {
                Logger.info(TAG, "App start check: Already in progress, skipping")
                return@launch
            }
            try {
                val release = fetchLatestGithubRelease() ?: return@launch
                checkForUpgrade(
                    release = release,
                    lastIgnoredTag = UpgradePrefs.lastIgnoredReleaseTag,
                    ignoreDismissedVersions = true,
                    onUpgrade = { data ->
                        operation = LauncherUpgradeOperation.Upgrade(data)
                    },
                    onIsLatest = onIsLatest
                )
                updateLastCheckTime()
            } finally {
                checkMutex.unlock()
            }
        }
    }

    /**
     * 用户在设置内手动点击检查更新
     * @param onInProgress 准备检查更新
     * @param onIsLatest 当前启动器是最新版
     */
    suspend fun checkManually(
        onInProgress: suspend () -> Unit = {},
        onIsLatest: suspend () -> Unit = {}
    ): Boolean {
        return checkMutex.withLock {
            if (
                isWithinRateLimit(
                    time = TimeUnit.SECONDS.toMillis(5L),
                    lastCheckTime = UpgradePrefs.lastUpgradeCheck
                )
            ) throw TooFrequentOperationException()

            onInProgress()

            val release = fetchLatestGithubRelease()
            updateLastCheckTime()
            if (release != null) {
                checkForUpgrade(
                    release = release,
                    lastIgnoredTag = UpgradePrefs.lastIgnoredReleaseTag,
                    ignoreDismissedVersions = false,
                    onUpgrade = { data ->
                        operation = LauncherUpgradeOperation.Upgrade(data)
                    },
                    onIsLatest = onIsLatest
                )
                true
            } else {
                false
            }
        }
    }

    /**
     * Fetches the latest published release from GitHub Releases API using [GLOBAL_CLIENT] and [GLOBAL_JSON].
     * Returns `null` on offline, HTTP 404/403/429, or parsing errors.
     */
    private suspend fun fetchLatestGithubRelease(): GithubRelease? {
        return withContext(Dispatchers.IO) {
            try {
                val body = GLOBAL_CLIENT.get(GITHUB_LATEST_RELEASE_URL) {
                    header(HttpHeaders.Accept, "application/vnd.github+json")
                }.bodyAsText()
                val release = GLOBAL_JSON.decodeFromString(GithubRelease.serializer(), body)
                if (release.draft || release.prerelease) {
                    Logger.info(TAG, "Latest GitHub release is draft/prerelease (${release.tagName}), ignoring")
                    null
                } else {
                    release
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: ClientRequestException) {
                when (e.response.status) {
                    HttpStatusCode.NotFound,
                    HttpStatusCode.Forbidden,
                    HttpStatusCode.TooManyRequests -> {
                        Logger.info(TAG, "GitHub release check returned HTTP ${e.response.status.value}, skipping silently")
                    }
                    else -> {
                        Logger.warning(TAG, "GitHub release check failed with HTTP ${e.response.status.value}", e)
                    }
                }
                null
            } catch (e: Exception) {
                Logger.warning(TAG, "Failed to check GitHub Releases for launcher upgrade", e)
                null
            }
        }
    }

    /**
     * Compares [release.tagName] against [BuildConfig.VERSION_NAME] using numeric semver segments.
     */
    private suspend fun checkForUpgrade(
        release: GithubRelease,
        lastIgnoredTag: String?,
        ignoreDismissedVersions: Boolean,
        onUpgrade: suspend (RemoteData) -> Unit,
        onIsLatest: suspend () -> Unit = {}
    ) {
        val currentVersion = BuildConfig.VERSION_NAME
        if (isNewerVersion(remoteTag = release.tagName, currentVersion = currentVersion)) {
            if (ignoreDismissedVersions && lastIgnoredTag == release.tagName) {
                Logger.info(
                    TAG,
                    "Launcher update detected: $currentVersion -> ${release.tagName}, but ignored by user"
                )
            } else {
                Logger.info(
                    TAG,
                    "Launcher update detected: $currentVersion -> ${release.tagName}, dialog shown to user"
                )
                onUpgrade(release.toRemoteData())
            }
        } else {
            Logger.info(
                TAG,
                "Launcher is running the latest version: $currentVersion (remote: ${release.tagName})"
            )
            onIsLatest()
        }
    }
}

@Composable
fun LauncherUpgradeOperation(
    operation: LauncherUpgradeOperation,
    onChanged: (LauncherUpgradeOperation) -> Unit,
    onIgnoredClick: (code: Int, tag: String) -> Unit,
    onLinkClick: (String) -> Unit
) {
    when (operation) {
        is LauncherUpgradeOperation.None -> {}
        is LauncherUpgradeOperation.Upgrade -> {
            UpgradeDialog(
                data = operation.data,
                onDismissRequest = {
                    onChanged(LauncherUpgradeOperation.None)
                },
                onFilesClick = {
                    onChanged(LauncherUpgradeOperation.SelectApk(operation.data))
                },
                onIgnored = {
                    onIgnoredClick(operation.data.code, operation.data.version)
                },
                onLinkClick = onLinkClick,
                onCloudDriveClick = { cloudDrive ->
                    onChanged(LauncherUpgradeOperation.OpenCloudDrive(cloudDrive))
                }
            )
        }
        is LauncherUpgradeOperation.SelectApk -> {
            UpgradeFilesDialog(
                data = operation.data,
                onDismissRequest = {
                    onChanged(LauncherUpgradeOperation.None)
                },
                onFileSelected = { file ->
                    onLinkClick(file.uri)
                    onChanged(LauncherUpgradeOperation.None)
                }
            )
        }
        is LauncherUpgradeOperation.OpenCloudDrive -> {
            val current by remember(operation) {
                mutableStateOf<RemoteData.CloudDrive.Link?>(null)
            }
            SimpleListDialog(
                title = stringResource(R.string.upgrade_cloud_drive),
                items = operation.cloudDrive.links,
                onItemSelected = { link ->
                    onLinkClick(link.link)
                },
                onDismissRequest = {
                    onChanged(LauncherUpgradeOperation.None)
                },
                current = current,
                itemLayout = { item, isCurrent, onClick ->
                    CloudDriveLayout(
                        link = item,
                        selected = isCurrent,
                        onClick = onClick
                    )
                },
                showConfirm = true,
                confirmText = {
                    MarqueeText(text = stringResource(R.string.generic_confirm))
                }
            )
        }
    }
}


@Composable
private fun CloudDriveLayout(
    link: RemoteData.CloudDrive.Link,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Row(
        modifier = modifier
            .clip(shape = MaterialTheme.shapes.large)
            .clickable(enabled = enabled, onClick = onClick),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = selected,
            onClick = onClick,
            enabled = enabled
        )
        Column(
            modifier = Modifier.alpha(if (enabled) 1.0f else DisabledAlpha),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            //网盘名称
            MarqueeText(
                modifier = Modifier.fillMaxWidth(),
                text = link.name,
                style = MaterialTheme.typography.labelMedium
            )
            //网盘链接
            MarqueeText(
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(0.7f),
                text = link.link,
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}