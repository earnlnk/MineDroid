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

package com.earnlnk.minedroid

import com.earnlnk.minedroid.path.GLOBAL_CLIENT
import com.earnlnk.minedroid.path.URL_PROJECT_INFO
import com.earnlnk.minedroid.path.URL_PROJECT_INFO_GITEE
import com.earnlnk.minedroid.path.URL_PROJECT_INFO_MIAWA
import com.earnlnk.minedroid.upgrade.GithubContentApi
import com.earnlnk.minedroid.utils.isChinaMainland
import com.earnlnk.minedroid.utils.network.NamedTextSource
import com.earnlnk.minedroid.utils.network.safeBodyAsJson
import com.earnlnk.minedroid.utils.network.safeBodyAsText
import com.earnlnk.minedroid.utils.network.withRetry
import com.earnlnk.minedroid.utils.string.decodeBase64
import io.ktor.client.request.*

// "MineDroid"
private val encoded = byteArrayOf(77, 105, 110, 101, 68, 114, 111, 105, 100)
fun launcherName(): String = String(encoded, Charsets.UTF_8)

/** Project metadata sources (independent MineDroid repository) */
fun projectInfoSources(
    path: String,
    mainland: Boolean = isChinaMainland()
): List<NamedTextSource> {
    val github = source("github") {
        val api = GLOBAL_CLIENT.get("$URL_PROJECT_INFO/$path").safeBodyAsJson<GithubContentApi>()
        decodeBase64(api.content)
    }
    return listOf(github)
}

private fun source(name: String, fetch: suspend () -> String) = NamedTextSource(name) {
    withRetry(logTag = "ProjectInfo-$name", maxRetries = 2) { fetch() }
}
