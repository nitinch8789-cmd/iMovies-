package com.euthopiar.ui.settings.tv

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.euthopiar.core.addons.ManagedAddon
import com.euthopiar.core.addons.addonTransportBaseUrl
import com.euthopiar.core.model.PluginManifest
import com.euthopiar.tv.companion.PortalSection
import com.euthopiar.tv.companion.TvDialogPillButton
import com.euthopiar.tv.companion.TvStandaloneQrDialog
import com.euthopiar.ui.components.EuthopiarGlassDialog
import com.euthopiar.ui.components.LocalSnackbarController
import com.euthopiar.ui.components.tvClickable
import com.euthopiar.ui.icons.LucideIcons
import com.euthopiar.ui.settings.PluginManagerViewModel
import com.euthopiar.ui.theme.AppFontFamily
import com.euthopiar.ui.theme.Dimens
import com.euthopiar.ui.theme.HairlineWidth
import com.euthopiar.ui.theme.LocalReduceMotion
import kotlinx.coroutines.launch

enum class PluginsTab(val label: String) {
    REPOSITORIES("Repositories"),
    ADDONS("Addons"),
    SCRAPERS("Scrapers")
}

@Composable
fun TvPluginsSettingsPane(
    onOpenQrPortal: (PortalSection) -> Unit,
    viewModel: PluginManagerViewModel = viewModel()
) {
    val snackbar = LocalSnackbarController.current
    val reduceMotion = LocalReduceMotion.current
    val focusScope = rememberCoroutineScope()
    val installedPlugins by viewModel.installedPlugins.collectAsState()
    val providerRepos by viewModel.providerRepos.collectAsState()
    val repositoryUrls by viewModel.repositoryUrls.collectAsState()
    val addonsState by viewModel.addonsUiState.collectAsState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()
    val testingIds by viewModel.testingPluginIds.collectAsState()
    val healthMap by viewModel.pluginHealthMap.collectAsState()
    val p2pStreamsEnabled by viewModel.p2pStreamsEnabled.collectAsState()
    val hasActiveDebrid by viewModel.hasActiveDebrid.collectAsState()

    var selectedTab by rememberSaveable { mutableStateOf(PluginsTab.REPOSITORIES) }
    var inspectingRepoUrl by remember { mutableStateOf<String?>(null) }
    var lastOpenedRepoUrl by remember { mutableStateOf<String?>(null) }
    val repoRowRequesters = remember { mutableMapOf<String, FocusRequester>() }
    var showKeyboardAddRepo by remember { mutableStateOf(false) }
    var showKeyboardAddAddon by remember { mutableStateOf(false) }
    var repoToDelete by remember { mutableStateOf<String?>(null) }
    var addonToDelete by remember { mutableStateOf<ManagedAddon?>(null) }
    var scraperToDelete by remember { mutableStateOf<PluginManifest?>(null) }
    var configureAddonQr by remember { mutableStateOf<Pair<String, String>?>(null) }

    val closeRepoAndRestoreFocus: () -> Unit = {
        val returnUrl = inspectingRepoUrl ?: lastOpenedRepoUrl
        inspectingRepoUrl = null
        focusScope.launch {
            withFrameNanos { }
            withFrameNanos { }
            returnUrl?.let { url ->
                repoRowRequesters[url]?.let { req -> runCatching { req.requestFocus() } }
            }
        }
    }

    BackHandler(enabled = inspectingRepoUrl != null) { closeRepoAndRestoreFocus() }

    AnimatedContent(
        targetState = inspectingRepoUrl,
        transitionSpec = {
            if (reduceMotion) {
                fadeIn(snap()) togetherWith fadeOut(snap())
            } else if (targetState != null) {
                (fadeIn(tween(180, easing = LinearOutSlowInEasing)) +
                    slideInHorizontally(tween(190, easing = LinearOutSlowInEasing)) { it / 16 })
                    .togetherWith(fadeOut(tween(110, easing = FastOutSlowInEasing)))
            } else {
                (fadeIn(tween(170, easing = LinearOutSlowInEasing)) +
                    slideInHorizontally(tween(180, easing = LinearOutSlowInEasing)) { -it / 18 })
                    .togetherWith(fadeOut(tween(110, easing = FastOutSlowInEasing)))
            }
        },
        label = "tvPluginsRepoSubpageTransition"
    ) { activeRepo ->
        if (activeRepo != null) {
            TvRepoPluginsInlineView(repoUrl = activeRepo, viewModel = viewModel, onBack = closeRepoAndRestoreFocus)
        } else {
            TvPluginsMainContentColumn(
                selectedTab = selectedTab, isRefreshing = isRefreshing,
                repositoryUrls = repositoryUrls.toList(), providerRepos = providerRepos,
                addons = addonsState.addons, installedPlugins = installedPlugins,
                testingIds = testingIds, healthMap = healthMap, repoRowRequesters = repoRowRequesters,
                p2pStreamsEnabled = p2pStreamsEnabled, hasActiveDebrid = hasActiveDebrid,
                onToggleP2pStreams = viewModel::setP2pStreamsEnabled,
                onSelectTab = { selectedTab = it }, onOpenQrPortal = onOpenQrPortal,
                onSyncOfficial = { viewModel.syncCommunityRepository { ok, msg -> snackbar.show(msg ?: if (ok) "Official repositories synced" else "Sync failed") } },
                onUpdateAll = { viewModel.updateAllReposAndAddons { _, msg -> snackbar.show(msg) } },
                onKeyboardAdd = { if (selectedTab == PluginsTab.ADDONS) showKeyboardAddAddon = true else showKeyboardAddRepo = true },
                onOpenRepo = { url -> lastOpenedRepoUrl = url; inspectingRepoUrl = url },
                onDeleteRepo = { repoToDelete = it },
                onToggleAddon = { url, en -> viewModel.toggleAddon(url, en) },
                onConfigureAddonQr = { title, cfgUrl -> configureAddonQr = title to cfgUrl },
                onRefreshAddon = { viewModel.refreshAddon(it); snackbar.show("Refreshing addon manifest...") },
                onDeleteAddon = { addonToDelete = it },
                onToggleScraper = viewModel::togglePluginEnabled,
                onTestScraper = { m -> viewModel.testPlugin(m) },
                onDeleteScraper = { scraperToDelete = it }
            )
        }
    }

    TvPluginsDialogsHost(
        showKeyboardAddRepo = showKeyboardAddRepo, showKeyboardAddAddon = showKeyboardAddAddon,
        repoToDelete = repoToDelete, addonToDelete = addonToDelete,
        scraperToDelete = scraperToDelete, configureAddonQr = configureAddonQr,
        onDismissAddRepo = { showKeyboardAddRepo = false }, onDismissAddAddon = { showKeyboardAddAddon = false },
        onDismissDeleteRepo = { repoToDelete = null }, onDismissDeleteAddon = { addonToDelete = null },
        onDismissDeleteScraper = { scraperToDelete = null }, onDismissConfigureQr = { configureAddonQr = null },
        viewModel = viewModel
    )
}

@Composable
private fun TvPluginsMainContentColumn(
    selectedTab: PluginsTab,
    isRefreshing: Boolean,
    repositoryUrls: List<String>,
    providerRepos: List<PluginManagerViewModel.ProviderRepoInfo>,
    addons: List<ManagedAddon>,
    installedPlugins: List<PluginManifest>,
    testingIds: Set<String>,
    healthMap: Map<String, PluginManagerViewModel.PluginHealth>,
    repoRowRequesters: MutableMap<String, FocusRequester>,
    p2pStreamsEnabled: Boolean,
    hasActiveDebrid: Boolean,
    onToggleP2pStreams: (Boolean) -> Unit,
    onSelectTab: (PluginsTab) -> Unit,
    onOpenQrPortal: (PortalSection) -> Unit,
    onSyncOfficial: () -> Unit,
    onUpdateAll: () -> Unit,
    onKeyboardAdd: () -> Unit,
    onOpenRepo: (String) -> Unit,
    onDeleteRepo: (String) -> Unit,
    onToggleAddon: (String, Boolean) -> Unit,
    onConfigureAddonQr: (String, String) -> Unit,
    onRefreshAddon: (String) -> Unit,
    onDeleteAddon: (ManagedAddon) -> Unit,
    onToggleScraper: (PluginManifest) -> Unit,
    onTestScraper: (PluginManifest) -> Unit,
    onDeleteScraper: (PluginManifest) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        TvSettingsPhoneBannerCard(
            title = "Manage Plugins & Addons from Phone",
            subtitle = "Manage repos, addons, and scrapers from phone",
            buttonText = "Open QR",
            onOpenQr = { onOpenQrPortal(if (selectedTab == PluginsTab.ADDONS) PortalSection.ADDONS else PortalSection.PLUGINS) }
        )
        TvPluginsQuickActionsRow(
            selectedTab = selectedTab, isRefreshing = isRefreshing,
            onSyncOfficial = onSyncOfficial, onUpdateAll = onUpdateAll, onKeyboardAdd = onKeyboardAdd
        )
        TvSettingsToggleRow(
            title = "Allow P2P torrent streams",
            subtitle = when {
                p2pStreamsEnabled -> "Streams torrents from peers (needs active seeds/Wi-Fi, or Debrid)"
                hasActiveDebrid -> "Peer swarm off — Torrents stream via Debrid HTTPS"
                else -> "P2P off — Direct HTTPS / HLS streams only"
            },
            checked = p2pStreamsEnabled,
            showDivider = false,
            onCheckedChange = onToggleP2pStreams
        )
        TvPluginsTabBar(
            selectedTab = selectedTab, reposCount = repositoryUrls.size,
            addonsCount = addons.size, scrapersCount = installedPlugins.size, onSelectTab = onSelectTab
        )
        TvPluginsActiveTabContent(
            selectedTab = selectedTab, repositoryUrls = repositoryUrls, providerRepos = providerRepos,
            addons = addons, installedPlugins = installedPlugins, testingIds = testingIds,
            healthMap = healthMap, repoRowRequesters = repoRowRequesters, onOpenRepo = onOpenRepo,
            onDeleteRepo = onDeleteRepo, onToggleAddon = onToggleAddon, onConfigureAddonQr = onConfigureAddonQr,
            onRefreshAddon = onRefreshAddon, onDeleteAddon = onDeleteAddon, onToggleScraper = onToggleScraper,
            onTestScraper = onTestScraper, onDeleteScraper = onDeleteScraper
        )
    }
}

@Composable
private fun TvPluginsTabBar(
    selectedTab: PluginsTab,
    reposCount: Int,
    addonsCount: Int,
    scrapersCount: Int,
    onSelectTab: (PluginsTab) -> Unit
) {
    val masterFocus = LocalTvSettingsMasterFocusRequester.current
    val trackShape = RoundedCornerShape(12.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(trackShape)
            .background(Color.White.copy(alpha = 0.055f), trackShape)
            .border(HairlineWidth, Color.White.copy(alpha = 0.09f), trackShape)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        PluginsTab.entries.forEachIndexed { idx, tab ->
            val count = when (tab) {
                PluginsTab.REPOSITORIES -> reposCount
                PluginsTab.ADDONS -> addonsCount
                PluginsTab.SCRAPERS -> scrapersCount
            }
            val label = when (tab) {
                PluginsTab.REPOSITORIES -> "Repos ($count)"
                PluginsTab.ADDONS -> "Addons ($count)"
                PluginsTab.SCRAPERS -> "Scrapers ($count)"
            }
            TvSegmentedChipButton(
                label = label,
                isSelected = selectedTab == tab,
                onClick = { onSelectTab(tab) },
                modifier = Modifier
                    .weight(1f)
                    .focusProperties {
                        if (idx == 0 && masterFocus != null) left = masterFocus
                        if (idx == PluginsTab.entries.lastIndex) right = FocusRequester.Cancel
                    }
            )
        }
    }
}

@Composable
private fun TvPluginsActiveTabContent(
    selectedTab: PluginsTab,
    repositoryUrls: List<String>,
    providerRepos: List<PluginManagerViewModel.ProviderRepoInfo>,
    addons: List<ManagedAddon>,
    installedPlugins: List<PluginManifest>,
    testingIds: Set<String>,
    healthMap: Map<String, PluginManagerViewModel.PluginHealth>,
    repoRowRequesters: MutableMap<String, FocusRequester>,
    onOpenRepo: (String) -> Unit,
    onDeleteRepo: (String) -> Unit,
    onToggleAddon: (String, Boolean) -> Unit,
    onConfigureAddonQr: (String, String) -> Unit,
    onRefreshAddon: (String) -> Unit,
    onDeleteAddon: (ManagedAddon) -> Unit,
    onToggleScraper: (PluginManifest) -> Unit,
    onTestScraper: (PluginManifest) -> Unit,
    onDeleteScraper: (PluginManifest) -> Unit
) {
    when (selectedTab) {
        PluginsTab.REPOSITORIES -> TvRepositoriesListSection(repositoryUrls, providerRepos, repoRowRequesters, onOpenRepo, onDeleteRepo)
        PluginsTab.ADDONS -> TvAddonsListSection(addons, onToggleAddon, onConfigureAddonQr, onRefreshAddon, onDeleteAddon)
        PluginsTab.SCRAPERS -> TvScrapersListSection(installedPlugins, testingIds, healthMap, onToggleScraper, onTestScraper, onDeleteScraper)
    }
}

@Composable
private fun TvPluginsQuickActionsRow(
    selectedTab: PluginsTab,
    isRefreshing: Boolean,
    onSyncOfficial: () -> Unit,
    onUpdateAll: () -> Unit,
    onKeyboardAdd: () -> Unit
) {
    val masterFocus = LocalTvSettingsMasterFocusRequester.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TvDialogPillButton(
            text = "Sync Official",
            isPrimary = false,
            enabled = !isRefreshing,
            onClick = onSyncOfficial,
            modifier = Modifier
                .weight(1f)
                .focusProperties { if (masterFocus != null) left = masterFocus }
        )
        TvDialogPillButton(
            text = if (isRefreshing) "Updating..." else "Update All",
            isPrimary = false,
            enabled = !isRefreshing,
            onClick = onUpdateAll,
            modifier = Modifier.weight(1f)
        )
        TvDialogPillButton(
            text = if (selectedTab == PluginsTab.ADDONS) "Add Addon" else "Add Repo",
            isPrimary = false,
            onClick = onKeyboardAdd,
            modifier = Modifier
                .weight(1f)
                .focusProperties { right = FocusRequester.Cancel }
        )
    }
}

@Composable
private fun TvRepositoriesListSection(
    repositoryUrls: List<String>,
    providerRepos: List<PluginManagerViewModel.ProviderRepoInfo>,
    repoRowRequesters: MutableMap<String, FocusRequester>,
    onOpenRepo: (String) -> Unit,
    onDeleteRepo: (String) -> Unit
) {
    if (repositoryUrls.isEmpty()) {
        TvEmptySectionNotice("No repositories installed. Use QR Portal or Sync Official for curated Euthopiar & Nuvio JS sources.")
        return
    }
    val uniqueRepos = repositoryUrls.distinct()
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        uniqueRepos.forEachIndexed { idx, url ->
            val info = providerRepos.find { it.url == url }
            val name = info?.name ?: url.substringAfterLast("/").substringBefore(".json").ifBlank { url }
            val host = url.removePrefix("https://").removePrefix("http://").substringBefore("/")
            val rowRequester = remember(url) { repoRowRequesters.getOrPut(url) { FocusRequester() } }
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TvSettingsActionRow(
                        title = name,
                        subtitle = "${info?.plugins?.size ?: 0} scrapers · $host",
                        valueText = "Browse",
                        showDivider = false,
                        onClick = { onOpenRepo(url) },
                        modifier = Modifier.weight(1f).focusRequester(rowRequester)
                    )
                    TvCompactIconButton(icon = LucideIcons.Delete, contentDescription = "Delete $name", onClick = { onDeleteRepo(url) })
                }
                if (idx < uniqueRepos.lastIndex) {
                    HorizontalDivider(thickness = HairlineWidth, color = Color.White.copy(alpha = 0.08f), modifier = Modifier.padding(horizontal = 16.dp))
                }
            }
        }
    }
}

@Composable
private fun TvAddonsListSection(
    addons: List<ManagedAddon>,
    onToggle: (String, Boolean) -> Unit,
    onConfigureQr: (String, String) -> Unit,
    onRefresh: (String) -> Unit,
    onDelete: (ManagedAddon) -> Unit
) {
    if (addons.isEmpty()) {
        TvEmptySectionNotice("No Stremio addons installed.")
        return
    }
    val uniqueAddons = addons.distinctBy { it.manifestUrl }
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        uniqueAddons.forEachIndexed { idx, addon ->
            val configurable = addon.manifest?.behaviorHints?.configurable == true
            val configUrl = remember(addon.manifestUrl) {
                val base = addonTransportBaseUrl(addon.manifestUrl)
                val q = addon.manifestUrl.substringAfter("?", "")
                if (q.isNotBlank()) "$base/configure?$q" else "$base/configure"
            }
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth().alpha(if (addon.enabled) 1f else 0.58f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val resources = addon.manifest?.resources.orEmpty().map { it.name.lowercase() }.distinct()
                    val streamCapable = "stream" in resources
                    val resourceSummary = when {
                        addon.isRefreshing -> "Checking manifest..."
                        addon.errorMessage != null -> "Error: ${addon.errorMessage}"
                        addon.manifest == null -> "Manifest not loaded · tap refresh"
                        streamCapable -> "Video streams supported · ${resources.joinToString()}"
                        else -> "No video streams · ${resources.joinToString().ifBlank { "no resources" }}"
                    }
                    TvSettingsToggleRow(
                        title = "${addon.displayTitle} · v${addon.manifest?.version ?: "?"}",
                        subtitle = resourceSummary,
                        checked = addon.enabled,
                        showDivider = false,
                        onCheckedChange = { onToggle(addon.manifestUrl, it) },
                        modifier = Modifier.weight(1f)
                    )
                    if (configurable) {
                        TvCompactIconButton(icon = LucideIcons.QrCode, contentDescription = "Configure ${addon.displayTitle} via QR", onClick = { onConfigureQr(addon.displayTitle, configUrl) })
                    }
                    TvCompactIconButton(icon = LucideIcons.Refresh, contentDescription = "Refresh ${addon.displayTitle}", onClick = { onRefresh(addon.manifestUrl) })
                    TvCompactIconButton(icon = LucideIcons.Delete, contentDescription = "Remove ${addon.displayTitle}", onClick = { onDelete(addon) })
                }
                if (idx < uniqueAddons.lastIndex) {
                    HorizontalDivider(thickness = HairlineWidth, color = Color.White.copy(alpha = 0.08f), modifier = Modifier.padding(horizontal = 16.dp))
                }
            }
        }
    }
}

@Composable
private fun TvScrapersListSection(
    scrapers: List<PluginManifest>,
    testingIds: Set<String>,
    healthMap: Map<String, PluginManagerViewModel.PluginHealth>,
    onToggle: (PluginManifest) -> Unit,
    onTest: (PluginManifest) -> Unit,
    onDelete: (PluginManifest) -> Unit
) {
    if (scrapers.isEmpty()) {
        TvEmptySectionNotice("No scrapers installed yet.")
        return
    }
    val uniqueScrapers = scrapers.distinctBy { it.id }
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        uniqueScrapers.forEachIndexed { idx, manifest ->
            val isTesting = testingIds.contains(manifest.id)
            val health = healthMap[manifest.id]
            val healthLabel = when {
                isTesting -> "Testing..."
                health == null -> "v${manifest.versionName.ifBlank { manifest.version.toString() }}"
                health.isWorking -> health.message
                else -> "Not responding"
            }
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth().alpha(if (manifest.isEnabled) 1f else 0.58f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TvSettingsToggleRow(
                        title = manifest.name,
                        subtitle = "$healthLabel · ${manifest.description.ifBlank { "Concurrent stream scraper" }}",
                        checked = manifest.isEnabled,
                        showDivider = false,
                        onCheckedChange = { onToggle(manifest) },
                        modifier = Modifier.weight(1f)
                    )
                    TvCompactIconButton(icon = LucideIcons.Speed, contentDescription = "Test ${manifest.name}", isLoading = isTesting, onClick = { onTest(manifest) })
                    if (!manifest.isBuiltIn) {
                        TvCompactIconButton(icon = LucideIcons.Delete, contentDescription = "Uninstall ${manifest.name}", onClick = { onDelete(manifest) })
                    }
                }
                if (idx < uniqueScrapers.lastIndex) {
                    HorizontalDivider(thickness = HairlineWidth, color = Color.White.copy(alpha = 0.08f), modifier = Modifier.padding(horizontal = 16.dp))
                }
            }
        }
    }
}

@Composable
private fun TvEmptySectionNotice(text: String) {
    Box(
        modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp, horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = TextStyle(fontFamily = AppFontFamily, fontSize = 16.sp, lineHeight = 22.sp, color = Color.White.copy(alpha = 0.54f))
        )
    }
}

@Composable
internal fun TvCompactIconButton(
    icon: ImageVector,
    contentDescription: String,
    isLoading: Boolean = false,
    onClick: () -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = Modifier
            .size(Dimens.minTouchTarget)
            .clip(shape)
            .background(if (focused) Color.White else Color.White.copy(alpha = 0.06f), shape)
            .tvClickable(
                shape = shape,
                enabled = !isLoading,
                focusedScale = 1.05f,
                pressScale = 0.96f,
                unfocusedBorderWidth = 0.dp,
                unfocusedBorderColor = Color.Transparent,
                focusedBorderWidth = 0.dp,
                focusedElevation = 0.dp,
                onFocusChange = { focused = it },
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = if (focused) Color(0xFF0B0B0F) else Color.White,
                strokeWidth = 2.dp,
                modifier = Modifier.size(18.dp)
            )
        } else {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (focused) Color(0xFF0B0B0F) else Color.White.copy(alpha = 0.78f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun TvPluginsDialogsHost(
    showKeyboardAddRepo: Boolean,
    showKeyboardAddAddon: Boolean,
    repoToDelete: String?,
    addonToDelete: ManagedAddon?,
    scraperToDelete: PluginManifest?,
    configureAddonQr: Pair<String, String>?,
    onDismissAddRepo: () -> Unit,
    onDismissAddAddon: () -> Unit,
    onDismissDeleteRepo: () -> Unit,
    onDismissDeleteAddon: () -> Unit,
    onDismissDeleteScraper: () -> Unit,
    onDismissConfigureQr: () -> Unit,
    viewModel: PluginManagerViewModel
) {
    val snackbar = LocalSnackbarController.current
    if (showKeyboardAddRepo) {
        TvSettingsTextInputDialog(
            title = "Add Plugin Repository",
            subtitle = "Supports Euthopiar Official & Nuvio JS repos, or use Manage from Phone (QR).",
            placeholder = "https://example.com/manifest.json",
            confirmText = "Install Repo",
            onConfirm = { url ->
                if (url.isNotBlank()) {
                    viewModel.addRepository(url) { ok, msg -> snackbar.show(msg ?: if (ok) "Repository added" else "Invalid repository URL") }
                }
                onDismissAddRepo()
            },
            onDismiss = onDismissAddRepo
        )
    }
    if (showKeyboardAddAddon) {
        TvSettingsTextInputDialog(
            title = "Install Stremio Addon",
            subtitle = "Enter an HTTPS or stremio:// manifest.json URL for catalogs, Debrid & streams.",
            placeholder = "https://addon.example.com/manifest.json",
            confirmText = "Install Addon",
            onConfirm = { url ->
                if (url.isNotBlank()) {
                    viewModel.installAddon(url) { ok, msg -> snackbar.show(msg ?: if (ok) "Addon installed" else "Could not install addon") }
                }
                onDismissAddAddon()
            },
            onDismiss = onDismissAddAddon
        )
    }
    repoToDelete?.let { url ->
        EuthopiarGlassDialog(
            title = "Remove Repository?",
            message = "Removes $url and its scraped providers from this TV.",
            confirmText = "Remove",
            dismissText = "Cancel",
            isDestructive = true,
            onConfirm = { viewModel.removeRepository(url); onDismissDeleteRepo() },
            onDismiss = onDismissDeleteRepo
        )
    }
    addonToDelete?.let { addon ->
        EuthopiarGlassDialog(
            title = "Remove ${addon.displayTitle}?",
            message = "Uninstalls this Stremio addon from Euthopiar TV.",
            confirmText = "Remove",
            dismissText = "Cancel",
            isDestructive = true,
            onConfirm = { viewModel.removeAddon(addon.manifestUrl); onDismissDeleteAddon() },
            onDismiss = onDismissDeleteAddon
        )
    }
    scraperToDelete?.let { plugin ->
        EuthopiarGlassDialog(
            title = "Uninstall ${plugin.name}?",
            message = "Removes this scraper provider from Euthopiar TV.",
            confirmText = "Uninstall",
            dismissText = "Cancel",
            isDestructive = true,
            onConfirm = { viewModel.uninstallPlugin(plugin) { snackbar.show("Uninstalled ${plugin.name}") }; onDismissDeleteScraper() },
            onDismiss = onDismissDeleteScraper
        )
    }
    configureAddonQr?.let { (title, cfgUrl) ->
        TvStandaloneQrDialog(
            title = "Configure $title",
            subtitle = "Scan with phone to customize, then paste the updated URL in Phone Portal.",
            qrUrl = cfgUrl,
            onDismiss = onDismissConfigureQr
        )
    }
}
