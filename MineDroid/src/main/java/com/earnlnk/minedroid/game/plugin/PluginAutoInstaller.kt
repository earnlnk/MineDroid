/*
 * MineDroid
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

package com.earnlnk.minedroid.game.plugin

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.earnlnk.minedroid.path.DOWNLOAD_OKHTTP_CLIENT
import com.earnlnk.minedroid.path.GLOBAL_CLIENT
import com.earnlnk.minedroid.path.GLOBAL_JSON
import com.earnlnk.minedroid.path.URL_GITHUB_DRIVER_PLUGINS
import com.earnlnk.minedroid.path.URL_GITHUB_NATIVE_LIB_PLUGINS
import com.earnlnk.minedroid.path.URL_GITHUB_RENDERER_PLUGINS
import com.earnlnk.minedroid.path.URL_USER_AGENT
import com.earnlnk.minedroid.utils.device.Architecture
import com.earnlnk.minedroid.utils.logging.Logger
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import okhttp3.Request
import java.io.File

private const val TAG = "PluginAutoInstaller"

private const val API_DRIVER_TURNIP =
    "https://api.github.com/repos/FCL-Team/FCLDriverPlugin/releases/tags/Turnip"
private const val API_DRIVER_LATEST =
    "https://api.github.com/repos/FCL-Team/FCLDriverPlugin/releases/latest"

private const val API_RENDERER_TAG =
    "https://api.github.com/repos/ShirosakiMio/FCLRendererPlugin/releases/tags/Renderer"
private const val API_RENDERER_LATEST =
    "https://api.github.com/repos/ShirosakiMio/FCLRendererPlugin/releases/latest"

private const val API_NATIVE_LIB_LATEST =
    "https://api.github.com/repos/ZalithLauncher/NativeLibPlugin/releases/latest"

/**
 * Fetches plugin APKs from official GitHub releases, saves them to app cache,
 * and hands each APK to Android's standard package installer UI.
 */
object PluginAutoInstaller {

    @Serializable
    private data class GitHubRelease(
        @SerialName("tag_name") val tagName: String = "",
        val assets: List<GitHubAsset> = emptyList(),
    )

    @Serializable
    private data class GitHubAsset(
        val name: String = "",
        @SerialName("browser_download_url") val browserDownloadUrl: String = "",
        val size: Long = 0L,
    )

    private data class PluginSource(
        val displayName: String,
        val primaryApiUrl: String,
        val fallbackApiUrl: String?,
        val fallbackWebUrl: String,
    )

    private val DRIVER_SOURCE = PluginSource(
        displayName = "Turnip / Vulkan Driver Plugin",
        primaryApiUrl = API_DRIVER_TURNIP,
        fallbackApiUrl = API_DRIVER_LATEST,
        fallbackWebUrl = URL_GITHUB_DRIVER_PLUGINS,
    )

    private val RENDERER_SOURCE = PluginSource(
        displayName = "Renderer Plugin",
        primaryApiUrl = API_RENDERER_TAG,
        fallbackApiUrl = API_RENDERER_LATEST,
        fallbackWebUrl = URL_GITHUB_RENDERER_PLUGINS,
    )

    private val NATIVE_LIB_SOURCE = PluginSource(
        displayName = "NativeLib Plugin",
        primaryApiUrl = API_NATIVE_LIB_LATEST,
        fallbackApiUrl = null,
        fallbackWebUrl = URL_GITHUB_NATIVE_LIB_PLUGINS,
    )

    suspend fun downloadVulkanDriverPlugin(
        context: Context,
        onProgress: (String) -> Unit = {},
    ): Boolean = downloadAndPromptInstall(context, DRIVER_SOURCE, onProgress)

    suspend fun downloadRendererPlugin(
        context: Context,
        onProgress: (String) -> Unit = {},
    ): Boolean = downloadAndPromptInstall(context, RENDERER_SOURCE, onProgress)

    suspend fun downloadNativeLibPlugin(
        context: Context,
        onProgress: (String) -> Unit = {},
    ): Boolean = downloadAndPromptInstall(context, NATIVE_LIB_SOURCE, onProgress)

    /**
     * Downloads all recommended Vulkan/renderer plugin modules sequentially and
     * launches Android's installer confirmation for each downloaded APK.
     *
     * @return the number of modules for which the installer prompt was launched.
     */
    suspend fun downloadRecommendedModules(
        context: Context,
        onProgress: (String) -> Unit = {},
    ): Int {
        val sources = listOf(DRIVER_SOURCE, RENDERER_SOURCE, NATIVE_LIB_SOURCE)
        var succeeded = 0
        sources.forEachIndexed { index, source ->
            onProgress("(${index + 1}/${sources.size}) Checking ${source.displayName}...")
            if (downloadAndPromptInstall(context, source, onProgress)) {
                succeeded++
            }
        }
        onProgress(
            if (succeeded == sources.size) {
                "All $succeeded modules ready. Confirm each install, then tap Refresh Plugins."
            } else {
                "Started $succeeded/${sources.size} module installers. Check browser for any fallback links."
            }
        )
        return succeeded
    }

    private suspend fun downloadAndPromptInstall(
        context: Context,
        source: PluginSource,
        onProgress: (String) -> Unit,
    ): Boolean {
        return try {
            onProgress("Fetching ${source.displayName} release info...")
            val release = fetchRelease(source.primaryApiUrl)
                ?: source.fallbackApiUrl?.let { fetchRelease(it) }
                ?: run {
                    Logger.warning(TAG, "No release info found for ${source.displayName}; opening browser fallback.")
                    onProgress("Could not reach GitHub API for ${source.displayName}. Opening release page...")
                    openBrowserFallback(context, source.fallbackWebUrl)
                    return false
                }

            val asset = pickBestApkAsset(release.assets)
                ?: run {
                    Logger.warning(TAG, "No matching APK asset found for ${source.displayName}; opening browser fallback.")
                    onProgress("No matching APK found for ${source.displayName}. Opening release page...")
                    openBrowserFallback(context, source.fallbackWebUrl)
                    return false
                }

            onProgress("Downloading ${asset.name}...")
            val apkFile = downloadAssetToCache(context, asset)
            onProgress("Launching installer for ${asset.name}...")
            launchApkInstaller(context, apkFile)
            true
        } catch (e: Exception) {
            Logger.error(TAG, "Failed to auto-install ${source.displayName}", e)
            onProgress("Download failed for ${source.displayName}: ${e.message ?: "network error"}. Opening release page...")
            openBrowserFallback(context, source.fallbackWebUrl)
            false
        }
    }

    private suspend fun fetchRelease(apiUrl: String): GitHubRelease? = withContext(Dispatchers.IO) {
        runCatching {
            val responseText = GLOBAL_CLIENT.get(apiUrl) {
                header(HttpHeaders.Accept, "application/vnd.github+json")
            }.bodyAsText()
            GLOBAL_JSON.decodeFromString<GitHubRelease>(responseText)
        }.onFailure { e ->
            Logger.warning(TAG, "Release lookup failed for $apiUrl: ${e.message}")
        }.getOrNull()
    }

    private fun pickBestApkAsset(assets: List<GitHubAsset>): GitHubAsset? {
        val apkAssets = assets.filter {
            it.name.endsWith(".apk", ignoreCase = true) && it.browserDownloadUrl.isNotBlank()
        }
        if (apkAssets.isEmpty()) return null

        val deviceArch = Architecture.getDeviceArchitecture()
        val archMatch = apkAssets.firstOrNull { asset ->
            val name = asset.name.lowercase()
            when (deviceArch) {
                Architecture.ARCH_ARM64 ->
                    name.contains("arm64-v8a") || name.contains("arm64") || name.contains("aarch64")
                Architecture.ARCH_ARM ->
                    (name.contains("armeabi-v7a") || name.contains("arm32") || name.contains("aarch32") || name.contains("arm")) &&
                        !name.contains("arm64")
                Architecture.ARCH_X86_64 ->
                    name.contains("x86_64") || name.contains("amd64")
                Architecture.ARCH_X86 ->
                    name.contains("x86") && !name.contains("x86_64")
                else -> false
            }
        }
        if (archMatch != null) return archMatch

        val universalMatch = apkAssets.firstOrNull { asset ->
            val name = asset.name.lowercase()
            name.contains("universal") || name.contains("all")
        }
        return universalMatch ?: apkAssets.first()
    }

    private suspend fun downloadAssetToCache(context: Context, asset: GitHubAsset): File =
        withContext(Dispatchers.IO) {
            val downloadDir = File(context.cacheDir, "plugin_downloads").apply { mkdirs() }
            val safeName = asset.name.replace(Regex("[^a-zA-Z0-9._-]"), "_")
            val targetFile = File(downloadDir, safeName)
            val tempFile = File(downloadDir, "$safeName.tmp")

            val request = Request.Builder()
                .url(asset.browserDownloadUrl)
                .header("User-Agent", URL_USER_AGENT)
                .build()

            DOWNLOAD_OKHTTP_CLIENT.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    error("HTTP ${response.code}")
                }
                val body = response.body ?: error("Empty response body")
                body.byteStream().use { input ->
                    tempFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
            }

            if (targetFile.exists()) {
                targetFile.delete()
            }
            if (!tempFile.renameTo(targetFile)) {
                tempFile.copyTo(targetFile, overwrite = true)
                tempFile.delete()
            }
            targetFile
        }

    private suspend fun launchApkInstaller(context: Context, apkFile: File) =
        withContext(Dispatchers.Main) {
            val apkUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.provider",
                apkFile
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(apkUri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }

    private suspend fun openBrowserFallback(context: Context, url: String) =
        withContext(Dispatchers.Main) {
            runCatching {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            }.onFailure { e ->
                Logger.error(TAG, "Failed to open fallback URL $url", e)
            }
        }
}
