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

package com.earnlnk.minedroid.ui.screens.content.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.earnlnk.minedroid.R
import com.earnlnk.minedroid.game.plugin.Plugin
import com.earnlnk.minedroid.game.plugin.PluginAutoInstaller
import com.earnlnk.minedroid.game.plugin.PluginLoader
import com.earnlnk.minedroid.game.plugin.driver.Driver
import com.earnlnk.minedroid.game.plugin.driver.DriverPluginManager
import com.earnlnk.minedroid.game.renderer.ConfigurableRenderer
import com.earnlnk.minedroid.game.renderer.LoadedRenderer
import com.earnlnk.minedroid.game.renderer.Renderers
import com.earnlnk.minedroid.game.renderer.config.RendererConfigChanges
import com.earnlnk.minedroid.game.renderer.loadRenderer
import com.earnlnk.minedroid.game.version.installed.GraphicsApi
import com.earnlnk.minedroid.path.URL_CLOUD_DRIVE_DRIVER_PLUGINS
import com.earnlnk.minedroid.path.URL_CLOUD_RENDERER_PLUGINS
import com.earnlnk.minedroid.path.URL_GITHUB_DRIVER_PLUGINS
import com.earnlnk.minedroid.path.URL_GITHUB_RENDERER_PLUGINS
import com.earnlnk.minedroid.setting.RendererSettings
import com.earnlnk.minedroid.setting.enums.ResolutionRule
import com.earnlnk.minedroid.setting.unit.floatRange
import com.earnlnk.minedroid.ui.base.BaseScreen
import com.earnlnk.minedroid.ui.components.AnimatedColumn
import com.earnlnk.minedroid.ui.components.IntInputField
import com.earnlnk.minedroid.ui.components.SimpleAlertDialog
import com.earnlnk.minedroid.ui.components.TitleAndSummary
import com.earnlnk.minedroid.ui.components.animated
import com.earnlnk.minedroid.ui.components.verticalScrollWithBar
import com.earnlnk.minedroid.ui.screens.NestedNavKey
import com.earnlnk.minedroid.ui.screens.NormalNavKey
import com.earnlnk.minedroid.ui.screens.TitledNavKey
import com.earnlnk.minedroid.ui.screens.content.settings.layouts.CardPosition
import com.earnlnk.minedroid.ui.screens.content.settings.layouts.IntSliderSettingsCard
import com.earnlnk.minedroid.ui.screens.content.settings.layouts.ListSettingsCard
import com.earnlnk.minedroid.ui.screens.content.settings.layouts.SettingsCard
import com.earnlnk.minedroid.ui.screens.content.settings.layouts.SettingsCardColumn
import com.earnlnk.minedroid.ui.screens.content.settings.layouts.SwitchSettingsCard
import com.earnlnk.minedroid.utils.animation.getAnimateTween
import com.earnlnk.minedroid.utils.customResolutionRange
import com.earnlnk.minedroid.utils.device.checkVulkanSupport
import com.earnlnk.minedroid.utils.ensureCustomResolutionInitialized
import com.earnlnk.minedroid.utils.getRealScreenSize
import com.earnlnk.minedroid.utils.isAdrenoGPU
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.earnlnk.minedroid.viewmodel.EventViewModel
import com.earnlnk.minedroid.viewmodel.sendDLPlugin

@Composable
fun RendererSettingsScreen(
    key: NestedNavKey.Settings,
    settingsScreenKey: TitledNavKey?,
    mainScreenKey: TitledNavKey?,
    eventViewModel: EventViewModel,
) {
    BaseScreen(
        Triple(key, mainScreenKey, false),
        Triple(NormalNavKey.Settings.Renderer, settingsScreenKey, false)
    ) { isVisible ->
        AnimatedColumn(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScrollWithBar(state = rememberScrollState())
                .padding(all = 12.dp),
            isVisible = isVisible
        ) {
            var pluginRefreshTick by remember { mutableIntStateOf(0) }

            AnimatedItem { ctx ->
                val context = LocalContext.current
                val scope = rememberCoroutineScope()
                var isDownloadingModules by remember { mutableStateOf(false) }
                var moduleStatusText by remember { mutableStateOf<String?>(null) }

                SettingsCardColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animated(ctx)
                ) {
                    SettingsCard(
                        modifier = Modifier.fillMaxWidth(),
                        position = CardPosition.Single
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(all = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Not sure what to pick? Use NG-GL4ES for most phones (works everywhere), MobileGlues/ANGLE for newer MC 1.17+ shaders, or Kopper Zink/Turnip for Snapdragon Adreno.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    enabled = !isDownloadingModules,
                                    onClick = {
                                        isDownloadingModules = true
                                        moduleStatusText = "Preparing plugin downloads..."
                                        scope.launch {
                                            try {
                                                PluginAutoInstaller.downloadRecommendedModules(
                                                    context = context,
                                                    onProgress = { status -> moduleStatusText = status }
                                                )
                                            } finally {
                                                isDownloadingModules = false
                                            }
                                        }
                                    }
                                ) {
                                    Text(
                                        text = if (isDownloadingModules) {
                                            "Downloading Modules..."
                                        } else {
                                            "Download All Vulkan & Renderer Modules"
                                        }
                                    )
                                }
                                OutlinedButton(
                                    onClick = {
                                        scope.launch {
                                            moduleStatusText = "Refreshing plugins..."
                                            withContext(Dispatchers.IO) {
                                                Renderers.init(true)
                                                PluginLoader.loadAllPlugins(context, true)
                                                if (Renderers.getRenderers().isNotEmpty()) {
                                                    Renderers.setCurrentRenderer(
                                                        RendererSettings.renderer.getValue()
                                                    )
                                                }
                                            }
                                            pluginRefreshTick++
                                            moduleStatusText =
                                                "Plugins refreshed (${Renderers.getRenderers().size} renderers, ${DriverPluginManager.getDriverList().size} drivers)."
                                        }
                                    }
                                ) {
                                    Text(text = "Refresh Plugins")
                                }
                            }
                            moduleStatusText?.let { status ->
                                Text(
                                    text = status,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            AnimatedItem { ctx ->
                SettingsCardColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animated(ctx)
                ) {
                    val availableRenderers = remember(pluginRefreshTick) {
                        Renderers.getRenderers().toList()
                    }
                    val currentRendererId = RendererSettings.renderer.state
                    val currentRenderer = remember(currentRendererId, availableRenderers) {
                        availableRenderers.firstOrNull {
                            it.getUniqueIdentifier() == currentRendererId
                        } ?: availableRenderers.firstOrNull()
                    }
                    val configurableRenderer = remember(currentRenderer) {
                        (currentRenderer as? ConfigurableRenderer)
                            ?.takeIf { it.configSpec.entries.isNotEmpty() }
                    }
                    var showConfigDialog by remember { mutableStateOf(false) }

                    val configRevision = RendererConfigChanges.revision
                    val loadedRenderers by produceState(
                        initialValue = emptyMap(),
                        key1 = configRevision,
                        key2 = pluginRefreshTick
                    ) {
                        value = withContext(Dispatchers.IO) {
                            availableRenderers.associateBy({ it.getUniqueIdentifier() }) { renderer ->
                                loadRenderer(renderer, version = null)
                            }
                        }
                    }

                    ListSettingsCard(
                        modifier = Modifier.fillMaxWidth(),
                        position = CardPosition.Top,
                        unit = RendererSettings.renderer,
                        items = availableRenderers,
                        title = stringResource(R.string.settings_renderer_global_renderer_title),
                        summary = stringResource(R.string.settings_renderer_global_renderer_summary),
                        getItemText = { it.getRendererName() },
                        getItemId = { it.getUniqueIdentifier() },
                        getItemSummary = { renderer ->
                            loadedRenderers[renderer.getUniqueIdentifier()]?.let {
                                RendererSummaryLayout(it)
                            }
                        },
                        trailingIcon = {
                            if (configurableRenderer != null) {
                                IconButton(
                                    onClick = { showConfigDialog = true }
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_settings_filled),
                                        contentDescription = stringResource(R.string.settings_renderer_config_title)
                                    )
                                }
                            }
                            IconButton(
                                onClick = {
                                    eventViewModel.sendDLPlugin(
                                        githubLink = URL_GITHUB_RENDERER_PLUGINS,
                                        cloudDrives = listOf(
                                            EventViewModel.Event.DownloadPlugins.CloudDrive(
                                                language = "zh",
                                                link = URL_CLOUD_RENDERER_PLUGINS
                                            )
                                        )
                                    )
                                }
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_download_2_filled),
                                    contentDescription = stringResource(R.string.generic_download)
                                )
                            }
                        }
                    )

                    if (showConfigDialog && configurableRenderer != null) {
                        RendererConfigDialog(
                            renderer = configurableRenderer,
                            onDismissRequest = { showConfigDialog = false }
                        )
                    }

                    SwitchSettingsCard(
                        modifier = Modifier.fillMaxWidth(),
                        position = CardPosition.Middle,
                        unit = RendererSettings.sfpewPluginLayer,
                        enabled = currentRenderer is Plugin,
                        title = stringResource(R.string.settings_renderer_sfpew_plugin_layer_title),
                        summary = stringResource(R.string.settings_renderer_sfpew_plugin_layer_summary)
                    )

                    SwitchSettingsCard(
                        modifier = Modifier.fillMaxWidth(),
                        position = CardPosition.Middle,
                        unit = RendererSettings.sfpewRelaxedContext,
                        enabled = currentRenderer?.let { renderer ->
                            renderer.supportsSfpewByDefault() ||
                            // 如果是插件，需要看是否给插件启用了这个玩意
                            (renderer is Plugin && RendererSettings.sfpewPluginLayer.state)
                        } == true,
                        title = stringResource(R.string.renderer_config_sfpew_relaxed_context_title),
                        summary = stringResource(R.string.renderer_config_sfpew_relaxed_context_desc)
                    )

                    val hasVulkanSupport = checkVulkanSupport(LocalContext.current.packageManager)
                    if (hasVulkanSupport) {
                        var adrenoGPUAlert by remember { mutableStateOf(false) }

                        SwitchSettingsCard(
                            modifier = Modifier.fillMaxWidth(),
                            position = CardPosition.Middle,
                            unit = RendererSettings.zinkPreferSystemDriver,
                            title = stringResource(R.string.settings_renderer_vulkan_driver_system_title),
                            summary = stringResource(R.string.settings_renderer_vulkan_driver_system_summary),
                            onCheckedChange = { checked ->
                                if (checked && isAdrenoGPU()) adrenoGPUAlert = true
                            }
                        )

                        if (adrenoGPUAlert) {
                            SimpleAlertDialog(
                                title = stringResource(R.string.generic_warning),
                                text = stringResource(R.string.settings_renderer_zink_driver_adreno),
                                onConfirm = {
                                    RendererSettings.zinkPreferSystemDriver.save(true)
                                    adrenoGPUAlert = false
                                },
                                onDismiss = {
                                    RendererSettings.zinkPreferSystemDriver.save(false)
                                    adrenoGPUAlert = false
                                }
                            )
                        }
                    }

                    val availableDrivers = remember(pluginRefreshTick) {
                        DriverPluginManager.getDriverList().toList()
                    }
                    val vulkanDriverEnabled = !hasVulkanSupport || !RendererSettings.zinkPreferSystemDriver.state
                    ListSettingsCard(
                        modifier = Modifier.fillMaxWidth(),
                        position = CardPosition.Middle,
                        unit = RendererSettings.vulkanDriver,
                        items = availableDrivers,
                        title = stringResource(R.string.settings_renderer_global_vulkan_driver_title),
                        summary = if (!hasVulkanSupport) {
                            "System Vulkan is not reported on this device. Install a Turnip/Vulkan driver plugin or use NG-GL4ES."
                        } else if (RendererSettings.zinkPreferSystemDriver.state) {
                            "Using the system Vulkan driver (disable \"Use System Vulkan Driver\" above to pick a plugin)."
                        } else {
                            null
                        },
                        getItemText = { it.name },
                        getItemId = { it.id },
                        getItemSummary = {
                            DriverSummaryLayout(it)
                        },
                        trailingIcon = {
                            IconButton(
                                onClick = {
                                    eventViewModel.sendDLPlugin(
                                        githubLink = URL_GITHUB_DRIVER_PLUGINS,
                                        cloudDrives = listOf(
                                            EventViewModel.Event.DownloadPlugins.CloudDrive(
                                                language = "zh",
                                                link = URL_CLOUD_DRIVE_DRIVER_PLUGINS
                                            )
                                        )
                                    )
                                }
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_download_2_filled),
                                    contentDescription = stringResource(R.string.generic_download)
                                )
                            }
                        },
                        enabled = vulkanDriverEnabled
                    )

                    ListSettingsCard(
                        modifier = Modifier.fillMaxWidth(),
                        position = CardPosition.Bottom,
                        unit = RendererSettings.graphicsApi,
                        items = GraphicsApi.entries,
                        title = stringResource(R.string.settings_game_graphics_api_title),
                        summary = stringResource(R.string.settings_game_graphics_api_summary),
                        getItemText = {
                            when (it) {
                                GraphicsApi.DEFAULT -> stringResource(R.string.settings_game_graphics_api_default)
                                GraphicsApi.DEFAULT_OPENGL -> stringResource(R.string.settings_game_graphics_api_default_opengl)
                                else -> it.displayName
                            }
                        }
                    )
                }
            }

            AnimatedItem { ctx ->
                SettingsCardColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animated(ctx)
                ) {
                    val context = LocalContext.current

                    Column(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // 分辨率规则
                        val resolutionRule = RendererSettings.resolutionRule.state
                        ListSettingsCard(
                            modifier = Modifier.fillMaxWidth(),
                            position = CardPosition.Top,
                            unit = RendererSettings.resolutionRule,
                            items = ResolutionRule.entries,
                            title = stringResource(R.string.settings_renderer_resolution_rule_title),
                            summary = stringResource(R.string.settings_renderer_resolution_rule_summary),
                            getItemText = { stringResource(it.nameRes) },
                            onValueChange = { rule ->
                                // 自定义分辨率尚未初始化时，以屏幕真实宽高填充
                                if (rule == ResolutionRule.CUSTOM) {
                                    ensureCustomResolutionInitialized(context)
                                }
                            }
                        )

                        // 百分比分辨率
                        AnimatedVisibility(
                            visible = resolutionRule == ResolutionRule.PERCENTAGE,
                            enter = fadeIn(animationSpec = getAnimateTween()) +
                                    expandVertically(animationSpec = getAnimateTween()),
                            exit = fadeOut(animationSpec = getAnimateTween()) +
                                    shrinkVertically(animationSpec = getAnimateTween())
                        ) {
                            IntSliderSettingsCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 2.dp),
                                position = CardPosition.Middle,
                                unit = RendererSettings.resolutionRatio,
                                title = stringResource(R.string.settings_renderer_resolution_scale_title),
                                summary = stringResource(R.string.settings_renderer_resolution_scale_summary),
                                valueRange = RendererSettings.resolutionRatio.floatRange,
                                suffix = "%",
                                fineTuningControl = true
                            )
                        }

                        // 自定义分辨率
                        AnimatedVisibility(
                            visible = resolutionRule == ResolutionRule.CUSTOM,
                            enter = fadeIn(animationSpec = getAnimateTween()) +
                                    expandVertically(animationSpec = getAnimateTween()),
                            exit = fadeOut(animationSpec = getAnimateTween()) +
                                    shrinkVertically(animationSpec = getAnimateTween())
                        ) {
                            CustomResolutionSettingsCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 2.dp),
                                position = CardPosition.Middle
                            )
                        }
                    }

                    SwitchSettingsCard(
                        modifier = Modifier.fillMaxWidth(),
                        position = CardPosition.Bottom,
                        unit = RendererSettings.gameFullScreen,
                        title = stringResource(R.string.settings_renderer_full_screen_title),
                        summary = stringResource(R.string.settings_renderer_full_screen_summary)
                    )
                }
            }

            AnimatedItem { ctx ->
                SettingsCardColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animated(ctx)
                ) {
                    SwitchSettingsCard(
                        modifier = Modifier.fillMaxWidth(),
                        position = CardPosition.Top,
                        unit = RendererSettings.sustainedPerformance,
                        title = stringResource(R.string.settings_renderer_sustained_performance_title),
                        summary = stringResource(R.string.settings_renderer_sustained_performance_summary)
                    )

                    SwitchSettingsCard(
                        modifier = Modifier.fillMaxWidth(),
                        position = CardPosition.Middle,
                        unit = RendererSettings.requestMaxRefreshRate,
                        title = stringResource(R.string.settings_renderer_max_refresh_rate_title),
                        summary = stringResource(R.string.settings_renderer_max_refresh_rate_summary)
                    )

                    SwitchSettingsCard(
                        modifier = Modifier.fillMaxWidth(),
                        position = CardPosition.Middle,
                        unit = RendererSettings.vsyncInZink,
                        title = stringResource(R.string.settings_renderer_vsync_in_zink_title),
                        summary = stringResource(R.string.settings_renderer_vsync_in_zink_summary)
                    )

                    SwitchSettingsCard(
                        modifier = Modifier.fillMaxWidth(),
                        position = CardPosition.Bottom,
                        unit = RendererSettings.dumpShaders,
                        title = stringResource(R.string.settings_renderer_shader_dump_title),
                        summary = stringResource(R.string.settings_renderer_shader_dump_summary)
                    )
                }
            }
        }
    }
}

@Composable
fun RendererSummaryLayout(renderer: LoadedRenderer) {
    FlowRow(
        modifier = Modifier.alpha(0.7f),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        with(renderer.renderer) {
            getRendererSummary()?.let { summary ->
                Text(text = summary, style = MaterialTheme.typography.labelSmall)
            }
        }

        val minVer = renderer.getDisplayMinMCVersion()
        val maxVer = renderer.getDisplayMaxMCVersion()

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (minVer != null || maxVer != null) {
                Text(text = stringResource(R.string.renderer_version_support), style = MaterialTheme.typography.labelSmall)

                minVer?.let {
                    Text(text = ">= $it", style = MaterialTheme.typography.labelSmall)
                }

                maxVer?.let {
                    Text(text = "<= $it", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

@Composable
fun DriverSummaryLayout(driver: Driver) {
    with(driver) {
        summary?.let { text ->
            Text(
                modifier = Modifier.alpha(0.7f),
                text = text, style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

@Composable
private fun CustomResolutionSettingsCard(
    modifier: Modifier = Modifier,
    position: CardPosition = CardPosition.Middle
) {
    val context = LocalContext.current
    val screenSize = remember(context) { getRealScreenSize(context) }

    SettingsCard(
        modifier = modifier,
        position = position
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TitleAndSummary(
                title = stringResource(R.string.settings_renderer_resolution_scale_title),
                summary = stringResource(R.string.settings_renderer_resolution_custom_summary)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IntInputField(
                    modifier = Modifier.weight(1f),
                    value = RendererSettings.customResolutionWidth.state,
                    permitted = customResolutionRange(screenSize.width),
                    label = stringResource(R.string.settings_renderer_resolution_custom_width),
                    onValueChange = { RendererSettings.customResolutionWidth.save(it) }
                )
                IntInputField(
                    modifier = Modifier.weight(1f),
                    value = RendererSettings.customResolutionHeight.state,
                    permitted = customResolutionRange(screenSize.height),
                    label = stringResource(R.string.settings_renderer_resolution_custom_height),
                    onValueChange = { RendererSettings.customResolutionHeight.save(it) }
                )
            }
        }
    }
}