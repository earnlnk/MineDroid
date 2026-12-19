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

package com.earnlnk.minedroid.upgrade

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * GitHub Releases API payload for `/repos/{owner}/{repo}/releases/latest`.
 */
@Serializable
data class GithubRelease(
    @SerialName("tag_name")
    val tagName: String,
    @SerialName("name")
    val name: String? = null,
    @SerialName("body")
    val body: String? = null,
    @SerialName("html_url")
    val htmlUrl: String,
    @SerialName("published_at")
    val publishedAt: String? = null,
    @SerialName("created_at")
    val createdAt: String? = null,
    @SerialName("prerelease")
    val prerelease: Boolean = false,
    @SerialName("draft")
    val draft: Boolean = false,
    @SerialName("assets")
    val assets: List<Asset> = emptyList()
) {
    @Serializable
    data class Asset(
        @SerialName("name")
        val name: String,
        @SerialName("browser_download_url")
        val browserDownloadUrl: String,
        @SerialName("size")
        val size: Long = 0L,
        @SerialName("content_type")
        val contentType: String? = null
    )

    /**
     * Converts this GitHub release into the launcher's [RemoteData] model so
     * existing upgrade dialogs continue working without changes.
     */
    fun toRemoteData(): RemoteData {
        val apkAssets = assets.filter { it.name.endsWith(".apk", ignoreCase = true) }
        val files = if (apkAssets.isNotEmpty()) {
            apkAssets.map { asset ->
                RemoteData.RemoteFile(
                    fileName = asset.name,
                    uri = asset.browserDownloadUrl,
                    arch = parseArchFromAssetName(asset.name),
                    size = asset.size
                )
            }
        } else {
            listOf(
                RemoteData.RemoteFile(
                    fileName = name?.takeIf { it.isNotBlank() } ?: tagName,
                    uri = htmlUrl,
                    arch = RemoteData.RemoteFile.Arch.ALL,
                    size = 0L
                )
            )
        }

        val releaseNotes = body?.takeIf { it.isNotBlank() } ?: htmlUrl
        val timestamp = publishedAt ?: createdAt ?: ""

        return RemoteData(
            code = parseVersionCode(tagName),
            version = tagName,
            createdAt = timestamp,
            files = files,
            defaultBody = RemoteData.RemoteBody(
                language = "en",
                markdown = releaseNotes
            ),
            bodies = emptyList()
        )
    }
}

/**
 * Strips leading `v`/`V` and trailing `-debug` (case-insensitive) from a version string.
 */
fun normalizeVersionString(version: String): String {
    var v = version.trim()
    if (v.startsWith("v", ignoreCase = true)) {
        v = v.substring(1)
    }
    if (v.endsWith("-debug", ignoreCase = true)) {
        v = v.substring(0, v.length - "-debug".length)
    }
    return v.trim()
}

/**
 * Extracts numeric semver segments from a version string (e.g. `v1.2.3-debug` -> `[1, 2, 3]`).
 */
private fun parseVersionSegments(version: String): List<Int> {
    val core = normalizeVersionString(version).substringBefore('-').substringBefore('+')
    if (core.isEmpty()) return emptyList()
    return core.split('.').map { segment ->
        segment.takeWhile { it.isDigit() }.toIntOrNull() ?: 0
    }
}

/**
 * Compares numeric semver segments of [remoteTag] against [currentVersion] after
 * stripping leading `v`/`V` and trailing `-debug`.
 * Returns `true` strictly when [remoteTag] is newer than [currentVersion].
 */
fun isNewerVersion(remoteTag: String, currentVersion: String): Boolean {
    val remoteParts = parseVersionSegments(remoteTag)
    val currentParts = parseVersionSegments(currentVersion)
    if (remoteParts.isEmpty() || currentParts.isEmpty()) return false

    val maxLen = maxOf(remoteParts.size, currentParts.size)
    for (i in 0 until maxLen) {
        val r = remoteParts.getOrElse(i) { 0 }
        val c = currentParts.getOrElse(i) { 0 }
        if (r != c) return r > c
    }
    return false
}

/**
 * Maps an APK filename to a [RemoteData.RemoteFile.Arch] value.
 */
fun parseArchFromAssetName(fileName: String): RemoteData.RemoteFile.Arch {
    val lower = fileName.lowercase()
    return when {
        "arm64" in lower || "aarch64" in lower -> RemoteData.RemoteFile.Arch.ARM64
        "x86_64" in lower || "amd64" in lower -> RemoteData.RemoteFile.Arch.X86_64
        "x86" in lower || "i686" in lower -> RemoteData.RemoteFile.Arch.X86
        "armeabi" in lower || "armv7" in lower || Regex("""(^|[^a-z0-9])arm([^a-z0-9]|$)""").containsMatchIn(lower) -> {
            RemoteData.RemoteFile.Arch.ARM
        }
        else -> RemoteData.RemoteFile.Arch.ALL
    }
}

private fun parseVersionCode(tagName: String): Int {
    val parts = parseVersionSegments(tagName)
    if (parts.isEmpty()) return 0
    val major = parts.getOrElse(0) { 0 }.coerceIn(0, 999)
    val minor = parts.getOrElse(1) { 0 }.coerceIn(0, 999)
    val patch = parts.getOrElse(2) { 0 }.coerceIn(0, 999)
    return major * 1_000_000 + minor * 1_000 + patch
}
