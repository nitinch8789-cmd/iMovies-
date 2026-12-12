package com.euthopiar.ui.settings.tv

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.euthopiar.core.model.ContentRegionPreset
import com.euthopiar.data.preferences.CardScaleMode
import com.euthopiar.data.preferences.Top10Style
import com.euthopiar.ui.components.EuthopiarGlassDialog
import com.euthopiar.ui.icons.LucideIcons
import com.euthopiar.ui.settings.pages.AppearanceSettingsViewModel
import com.euthopiar.ui.theme.AppFontFamily
import com.euthopiar.ui.theme.HairlineWidth
import kotlinx.coroutines.launch

private val TV_PRIMARY_REGIONS = listOf(
    ContentRegionPreset.GLOBAL,
    ContentRegionPreset.INDIA_ALL,
    ContentRegionPreset.UNITED_STATES,
    ContentRegionPreset.UNITED_KINGDOM,
    ContentRegionPreset.SOUTH_KOREA,
    ContentRegionPreset.JAPAN
)

private val TV_INDIA_SUBREGIONS = listOf(
    ContentRegionPreset.INDIA_ALL,
    ContentRegionPreset.SOUTH_INDIA_ALL,
    ContentRegionPreset.SOUTH_INDIA_TELUGU,
    ContentRegionPreset.SOUTH_INDIA_TAMIL,
    ContentRegionPreset.SOUTH_INDIA_MALAYALAM,
    ContentRegionPreset.SOUTH_INDIA_KANNADA,
    ContentRegionPreset.NORTH_INDIA_HINDI
)

private enum class TvAppearanceSubView { NONE, REGION, INDIA_FOCUS }

@Composable
fun TvAppearanceSettingsPane(
    viewModel: AppearanceSettingsViewModel = viewModel()
) {
    val amoledMode by viewModel.amoledMode.collectAsState()
    val reduceMotion by viewModel.reduceMotion.collectAsState()
    val regionPreset by viewModel.contentRegionPreset.collectAsState()
    val cardScaleMode by viewModel.cardScaleMode.collectAsState()
    val top10Style by viewModel.top10Style.collectAsState()

    var activeSubView by remember { mutableStateOf(TvAppearanceSubView.NONE) }
    var showResetDialog by remember { mutableStateOf(false) }
    val detailFocusMemory = LocalTvSettingsDetailFocusMemory.current
    val detailBucket = LocalTvSettingsDetailBucket.current
    val focusScope = androidx.compose.runtime.rememberCoroutineScope()
    val closeSubViewAndRestoreFocus: () -> Unit = {
        activeSubView = TvAppearanceSubView.NONE
        focusScope.launch {
            androidx.compose.runtime.withFrameNanos { }
            androidx.compose.runtime.withFrameNanos { }
            if (detailBucket != null) {
                detailFocusMemory?.requesterForBucket(detailBucket)?.let { req ->
                    runCatching { req.requestFocus() }
                }
            }
        }
    }

    BackHandler(enabled = activeSubView != TvAppearanceSubView.NONE) {
        closeSubViewAndRestoreFocus()
    }

    when (activeSubView) {
        TvAppearanceSubView.REGION -> TvAppearanceRegionSubView(
            title = "Catalog region",
            subtitle = "Tailors Home trending rails and regional Top 10 rankings",
            presets = TV_PRIMARY_REGIONS,
            selected = if (regionPreset.isIndianRegion) ContentRegionPreset.INDIA_ALL else regionPreset,
            labelFor = { if (it == ContentRegionPreset.INDIA_ALL) "India" else it.displayName },
            onSelect = { viewModel.setContentRegionPreset(it); closeSubViewAndRestoreFocus() },
            onBack = closeSubViewAndRestoreFocus
        )
        TvAppearanceSubView.INDIA_FOCUS -> TvAppearanceRegionSubView(
            title = "India language focus",
            subtitle = "Prioritize Hindi, Telugu, Tamil, Malayalam, Kannada, or Punjabi releases",
            presets = TV_INDIA_SUBREGIONS,
            selected = regionPreset,
            labelFor = { it.displayName },
            onSelect = { viewModel.setContentRegionPreset(it); closeSubViewAndRestoreFocus() },
            onBack = closeSubViewAndRestoreFocus
        )
        TvAppearanceSubView.NONE -> Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            TvAppearanceLivePreviewCard(
                amoledMode = amoledMode,
                cardScaleMode = cardScaleMode,
                top10Style = top10Style
            )
            TvAppearanceDisplayAndRegionSection(
                amoledMode = amoledMode,
                reduceMotion = reduceMotion,
                regionPreset = regionPreset,
                onAmoledSelected = viewModel::setAmoledMode,
                onReduceMotionChange = viewModel::setReduceMotion,
                onOpenRegion = { activeSubView = TvAppearanceSubView.REGION },
                onOpenIndia = { activeSubView = TvAppearanceSubView.INDIA_FOCUS }
            )
            TvAppearanceLayoutSection(
                cardScaleMode = cardScaleMode,
                top10Style = top10Style,
                onCardScaleSelected = viewModel::setCardScaleMode,
                onTop10Selected = viewModel::setTop10Style,
                onRequestReset = { showResetDialog = true }
            )
        }
    }

    if (showResetDialog) {
        EuthopiarGlassDialog(
            title = "Reset Appearance Defaults?",
            message = "Restores OLED display mode, Global region, and Flagship card scale.",
            confirmText = "Reset",
            dismissText = "Cancel",
            icon = LucideIcons.Refresh,
            onConfirm = { viewModel.resetDefaults(); showResetDialog = false },
            onDismiss = { showResetDialog = false }
        )
    }
}

@Composable
private fun TvAppearanceRegionSubView(
    title: String,
    subtitle: String,
    presets: List<ContentRegionPreset>,
    selected: ContentRegionPreset,
    labelFor: (ContentRegionPreset) -> String,
    onSelect: (ContentRegionPreset) -> Unit,
    onBack: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        TvSettingsInlineBackHeader(
            parentLabel = "Appearance",
            title = title,
            subtitle = subtitle,
            onBack = onBack
        )
        Spacer(modifier = Modifier.height(4.dp))
        presets.forEachIndexed { idx, preset ->
            TvSettingsActionRow(
                title = labelFor(preset),
                subtitle = preset.subtitle,
                isSelected = preset == selected,
                showChevron = false,
                showDivider = idx < presets.lastIndex,
                onClick = { onSelect(preset) }
            )
        }
    }
}

@Composable
private fun TvAppearanceDisplayAndRegionSection(
    amoledMode: Boolean,
    reduceMotion: Boolean,
    regionPreset: ContentRegionPreset,
    onAmoledSelected: (Boolean) -> Unit,
    onReduceMotionChange: (Boolean) -> Unit,
    onOpenRegion: () -> Unit,
    onOpenIndia: () -> Unit
) {
    TvSettingsSectionHeader("Display & Motion")
    TvSettingsSegmentedRow(
        title = "TV display theme",
        subtitle = if (amoledMode) "Pure #000000 black for OLED panels" else "Deep graphite ambient canvas",
        options = listOf(true, false),
        selected = amoledMode,
        labelProvider = { if (it) "OLED Pure Black" else "Ambient Dark" },
        onSelected = onAmoledSelected
    )
    TvSettingsToggleRow(
        title = "Reduce motion",
        subtitle = "Use instant fades instead of spring transitions",
        checked = reduceMotion,
        showDivider = false,
        onCheckedChange = onReduceMotionChange
    )

    TvSettingsSectionHeader("Catalog & Region")
    if (regionPreset.isIndianRegion) {
        TvSettingsActionRow(
            title = "India language focus",
            subtitle = "Prioritize regional Indian languages",
            valueText = regionPreset.cleanName,
            showDivider = false,
            onClick = onOpenIndia
        )
    }
    TvSettingsActionRow(
        title = "Catalog region",
        subtitle = "Regional trending rails and Top 10",
        valueText = if (regionPreset.isIndianRegion) "India" else regionPreset.cleanName,
        showDivider = regionPreset.isIndianRegion,
        onClick = onOpenRegion
    )

}

@Composable
private fun TvAppearanceLayoutSection(
    cardScaleMode: CardScaleMode,
    top10Style: Top10Style,
    onCardScaleSelected: (CardScaleMode) -> Unit,
    onTop10Selected: (Top10Style) -> Unit,
    onRequestReset: () -> Unit
) {
    TvSettingsSectionHeader("10-Foot Layout")
    TvSettingsSegmentedRow(
        title = "Showcase card size",
        subtitle = "16:9 card size across rows and grids",
        options = CardScaleMode.entries,
        selected = cardScaleMode,
        labelProvider = { it.label },
        onSelected = onCardScaleSelected
    )
    TvSettingsSegmentedRow(
        title = "Top 10 row style",
        subtitle = top10Style.description,
        options = Top10Style.entries,
        selected = top10Style,
        labelProvider = { it.label },
        showDivider = false,
        onSelected = onTop10Selected
    )
    Spacer(modifier = Modifier.height(12.dp))
    TvSettingsActionRow(
        title = "Reset appearance defaults",
        subtitle = "Restore default display settings",
        showChevron = false,
        showDivider = false,
        onClick = onRequestReset
    )
}

@Composable
private fun TvAppearanceLivePreviewCard(
    amoledMode: Boolean,
    cardScaleMode: CardScaleMode,
    top10Style: Top10Style
) {
    val shape = RoundedCornerShape(14.dp)
    val bgModifier = if (amoledMode) {
        Modifier.background(Color.Black)
    } else {
        Modifier.background(Brush.verticalGradient(listOf(Color(0xFF15161C), Color(0xFF0B0C10))))
    }
    val cardCount = when (cardScaleMode) {
        CardScaleMode.COMPACT -> 4
        CardScaleMode.BALANCED -> 3
        CardScaleMode.FLAGSHIP -> 2
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .then(bgModifier)
            .border(HairlineWidth, Color.White.copy(alpha = 0.14f), shape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TvPreviewSectionLabel()
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            for (index in 1..cardCount) {
                val isFirst = index == 1
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (top10Style == Top10Style.PosterTinted) {
                        Text(
                            text = "0$index",
                            style = TextStyle(
                                fontFamily = AppFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 22.sp,
                                fontFeatureSettings = "tnum",
                                color = Color.White.copy(alpha = if (isFirst) 0.88f else 0.36f)
                            )
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(16f / 9f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White.copy(alpha = if (isFirst) 0.11f else 0.05f))
                            .border(
                                width = if (isFirst) 1.dp else HairlineWidth,
                                color = Color.White.copy(alpha = if (isFirst) 0.72f else 0.14f),
                                shape = RoundedCornerShape(8.dp)
                            )
                    ) {
                        if (top10Style == Top10Style.GlassTab) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(6.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color.Black.copy(alpha = 0.70f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "0$index",
                                    style = TextStyle(fontFamily = AppFontFamily, fontWeight = FontWeight.Medium, fontSize = 14.sp, fontFeatureSettings = "tnum", color = Color.White)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TvPreviewSectionLabel() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "Top 10 on TV",
            style = TextStyle(
                fontFamily = AppFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                color = Color.White
            )
        )
        HorizontalDivider(thickness = HairlineWidth, color = Color.White.copy(alpha = 0.16f), modifier = Modifier.weight(1f))
    }
}
