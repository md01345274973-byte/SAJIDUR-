package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.MovieCreation
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MovieCreation
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.StudioPreferences
import com.example.data.model.BUILTIN_TEMPLATES
import com.example.data.model.ColorPreset
import com.example.data.model.SoundEffectItem
import com.example.data.model.StudioTemplate
import com.example.data.model.VfxType
import com.example.data.model.VideoProject
import com.example.engine.DeviceCapabilities
import com.example.engine.MediaUtils
import com.example.ui.components.SajidurBrandMark
import com.example.ui.components.StudioBadge
import com.example.ui.theme.BrandAmber
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandCyan
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.StudioTheme
import com.example.viewmodel.HomeTab
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    activeTab: HomeTab,
    recentProjects: List<VideoProject>,
    preferences: StudioPreferences,
    capabilities: DeviceCapabilities,
    cacheSizeMb: Float,
    isImporting: Boolean,
    previewingSfxId: String?,
    onSelectTab: (HomeTab) -> Unit,
    onCreateNewProject: () -> Unit,
    onImportVideos: (List<Uri>) -> Unit,
    onImportPhotos: (List<Uri>) -> Unit,
    onOpenProject: (VideoProject) -> Unit,
    onDuplicateProject: (VideoProject) -> Unit,
    onDeleteProject: (String) -> Unit,
    onApplyTemplate: (StudioTemplate) -> Unit,
    onLaunchVfx: (VfxType) -> Unit,
    onLaunchColorPreset: (ColorPreset) -> Unit,
    onPreviewSfx: (SoundEffectItem) -> Unit,
    onStopSfxPreview: () -> Unit,
    onUseSfxInEditor: (SoundEffectItem) -> Unit,
    onUpdateDefaultRes: (String) -> Unit,
    onUpdateDefaultFps: (Int) -> Unit,
    onUpdateDefaultBitrate: (Int) -> Unit,
    onToggleAutoSave: (Boolean) -> Unit,
    onToggleProxyPreview: (Boolean) -> Unit,
    onToggleSkinToneGuard: (Boolean) -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onClearCache: () -> Unit
) {
    val palette = StudioTheme.palette
    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 8)
    ) { uris -> if (uris.isNotEmpty()) onImportVideos(uris) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 12)
    ) { uris -> if (uris.isNotEmpty()) onImportPhotos(uris) }

    Scaffold(
        containerColor = palette.canvas,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            NavigationBar(
                containerColor = palette.surface,
                tonalElevation = if (palette.isDark) 0.dp else 4.dp,
                windowInsets = WindowInsets.navigationBars
            ) {
                val items = listOf(
                    Triple(HomeTab.STUDIO, Icons.Rounded.MovieCreation, Icons.Outlined.MovieCreation),
                    Triple(HomeTab.SOUNDS, Icons.Rounded.MusicNote, Icons.Outlined.MusicNote),
                    Triple(HomeTab.TEMPLATES, Icons.Rounded.Style, Icons.Outlined.Style),
                    Triple(HomeTab.EFFECTS, Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome),
                    Triple(HomeTab.SETTINGS, Icons.Rounded.Settings, Icons.Outlined.Settings)
                )
                items.forEach { (tab, selectedIcon, unselectedIcon) ->
                    val selected = activeTab == tab
                    NavigationBarItem(
                        selected = selected,
                        onClick = { onSelectTab(tab) },
                        icon = {
                            Icon(
                                imageVector = if (selected) selectedIcon else unselectedIcon,
                                contentDescription = tab.label
                            )
                        },
                        label = {
                            Text(
                                text = tab.label,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 10.sp,
                                maxLines = 1
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = if (tab == HomeTab.SOUNDS) palette.pink else palette.primary,
                            selectedTextColor = if (tab == HomeTab.SOUNDS) palette.pink else palette.primary,
                            indicatorColor = if (tab == HomeTab.SOUNDS) palette.pink.copy(alpha = 0.14f) else palette.primaryGlow,
                            unselectedIconColor = palette.textSecondary,
                            unselectedTextColor = palette.textSecondary
                        ),
                        modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            AnimatedContent(
                targetState = activeTab,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "home_tab_transition",
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 840.dp)
            ) { tab ->
                when (tab) {
                    HomeTab.STUDIO -> StudioDashboardContent(
                        recentProjects = recentProjects,
                        isImporting = isImporting,
                        isDarkMode = preferences.darkModeEnabled,
                        onToggleDarkMode = { onToggleDarkMode(!preferences.darkModeEnabled) },
                        onCreateNew = onCreateNewProject,
                        onImportVideo = {
                            videoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                        },
                        onImportPhotos = {
                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        onOpenProject = onOpenProject,
                        onDuplicateProject = onDuplicateProject,
                        onDeleteProject = onDeleteProject,
                        onSelectTemplate = onApplyTemplate,
                        onOpenSounds = { onSelectTab(HomeTab.SOUNDS) },
                        onSeeAllTemplates = { onSelectTab(HomeTab.TEMPLATES) }
                    )
                    HomeTab.SOUNDS -> FunnySoundsLibraryScreen(
                        previewingSfxId = previewingSfxId,
                        onPreviewSfx = onPreviewSfx,
                        onStopPreview = onStopSfxPreview,
                        onAddSfxToEditor = onUseSfxInEditor
                    )
                    HomeTab.TEMPLATES -> TemplatesBrowserContent(onApplyTemplate = onApplyTemplate)
                    HomeTab.EFFECTS -> EffectsCatalogContent(
                        onLaunchVfx = onLaunchVfx,
                        onLaunchColorPreset = onLaunchColorPreset
                    )
                    HomeTab.SETTINGS -> SettingsContent(
                        preferences = preferences,
                        capabilities = capabilities,
                        cacheSizeMb = cacheSizeMb,
                        onUpdateDefaultRes = onUpdateDefaultRes,
                        onUpdateDefaultFps = onUpdateDefaultFps,
                        onUpdateDefaultBitrate = onUpdateDefaultBitrate,
                        onToggleAutoSave = onToggleAutoSave,
                        onToggleProxyPreview = onToggleProxyPreview,
                        onToggleSkinToneGuard = onToggleSkinToneGuard,
                        onToggleDarkMode = onToggleDarkMode,
                        onClearCache = onClearCache
                    )
                }
            }
        }
    }
}

@Composable
private fun StudioDashboardContent(
    recentProjects: List<VideoProject>,
    isImporting: Boolean,
    isDarkMode: Boolean,
    onToggleDarkMode: () -> Unit,
    onCreateNew: () -> Unit,
    onImportVideo: () -> Unit,
    onImportPhotos: () -> Unit,
    onOpenProject: (VideoProject) -> Unit,
    onDuplicateProject: (VideoProject) -> Unit,
    onDeleteProject: (String) -> Unit,
    onSelectTemplate: (StudioTemplate) -> Unit,
    onOpenSounds: () -> Unit,
    onSeeAllTemplates: () -> Unit
) {
    val palette = StudioTheme.palette
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Brand Top Bar with instant Light/Dark toggle
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SajidurBrandMark()
                Surface(
                    onClick = onToggleDarkMode,
                    shape = CircleShape,
                    color = palette.surface,
                    border = BorderStroke(1.dp, palette.outline),
                    shadowElevation = if (palette.isDark) 0.dp else 2.dp,
                    modifier = Modifier.size(48.dp).testTag("theme_toggle_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isDarkMode) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = "Toggle Dark or White theme",
                            tint = if (isDarkMode) palette.secondary else palette.primary,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
            }
        }

        // Bright White-Studio / Dark-Studio Hero Banner
        item {
            val heroRes = if (palette.isDark) R.drawable.img_hero_studio else R.drawable.img_hero_white_studio
            val previewPainter = if (LocalInspectionMode.current) painterResource(heroRes) else null

            Surface(
                shape = RoundedCornerShape(24.dp),
                shadowElevation = if (palette.isDark) 0.dp else 8.dp,
                border = BorderStroke(
                    1.dp,
                    if (palette.isDark) palette.primary.copy(alpha = 0.45f) else Color.White
                ),
                color = palette.surface,
                modifier = Modifier.fillMaxWidth().height(216.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    AsyncImage(
                        model = heroRes,
                        contentDescription = "Sajidur Pro creative studio banner",
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    0f to palette.surface.copy(alpha = if (palette.isDark) 0.94f else 0.92f),
                                    0.64f to palette.surface.copy(alpha = if (palette.isDark) 0.70f else 0.65f),
                                    1f to Color.Transparent
                                )
                            )
                    )
                    Column(
                        modifier = Modifier.fillMaxSize().padding(20.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StudioBadge("14 PRO LUTs", palette.primary)
                            StudioBadge("28 FUNNY SFX", palette.pink)
                        }
                        Column {
                            Text(
                                text = "Create stunning\nvideos effortlessly.",
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 24.sp,
                                lineHeight = 28.sp,
                                color = palette.textPrimary
                            )
                            Spacer(Modifier.height(14.dp))
                            Surface(
                                onClick = onCreateNew,
                                shape = RoundedCornerShape(14.dp),
                                color = Color.Transparent,
                                shadowElevation = 4.dp,
                                modifier = Modifier
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Brush.horizontalGradient(listOf(BrandBlue, BrandCyan, BrandAmber)))
                                    .testTag("create_new_project_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 18.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.Add, "Create New Project", tint = Color.White, modifier = Modifier.size(20.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = if (isImporting) "Importing…" else "Create New Project",
                                        fontFamily = OutfitFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Quick Import Actions
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                QuickImportCard(
                    title = "Import Video",
                    subtitle = "MP4, MOV, MKV",
                    icon = Icons.Rounded.VideoLibrary,
                    gradient = listOf(BrandBlue, BrandCyan),
                    onClick = onImportVideo,
                    modifier = Modifier.weight(1f).testTag("import_video_button")
                )
                QuickImportCard(
                    title = "Import Photos",
                    subtitle = "Multi-clip reel",
                    icon = Icons.Rounded.PhotoLibrary,
                    gradient = listOf(Color(0xFFF59E0B), BrandAmber),
                    onClick = onImportPhotos,
                    modifier = Modifier.weight(1f).testTag("import_photos_button")
                )
            }
        }

        // Highlight Banner for New Funny Sound Effects Library
        item {
            Surface(
                onClick = onOpenSounds,
                shape = RoundedCornerShape(18.dp),
                color = Color.Transparent,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.horizontalGradient(palette.funnyGradient))
                    .testTag("open_funny_sounds_banner")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Text("😂", fontSize = 26.sp)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Funny Sound Effects Studio",
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp,
                                color = Color.White
                            )
                            Text(
                                text = "Comedy, Reactions & Meme WAVs — Preview & drag to timeline",
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.92f)
                            )
                        }
                    }
                    Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.25f), modifier = Modifier.size(36.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.PlayArrow, "Open Funny Sounds", tint = Color.White)
                        }
                    }
                }
            }
        }

        // Recent Projects
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Recent Projects", style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
                Text("${recentProjects.size} SAVED", fontFamily = JetBrainsMonoFamily, fontSize = 10.sp, color = palette.textTertiary)
            }
        }

        if (recentProjects.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = palette.surface,
                    border = BorderStroke(1.dp, palette.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier.size(52.dp).clip(CircleShape).background(palette.primaryGlow),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.AutoFixHigh, null, tint = palette.primary, modifier = Modifier.size(26.dp))
                        }
                        Spacer(Modifier.height(10.dp))
                        Text("Start your first masterpiece", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Import a video, photos, or launch a template below. All edits auto-save locally.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textSecondary
                        )
                    }
                }
            }
        } else {
            items(recentProjects, key = { it.id }) { proj ->
                RecentProjectCard(
                    project = proj,
                    onOpen = { onOpenProject(proj) },
                    onDuplicate = { onDuplicateProject(proj) },
                    onDelete = { onDeleteProject(proj.id) }
                )
            }
        }

        // Featured Templates
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Pro Templates", style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
                Text(
                    text = "See all",
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.primary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onSeeAllTemplates() }
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                )
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(BUILTIN_TEMPLATES.take(4), key = { it.id }) { tpl ->
                    TemplatePreviewCard(template = tpl, onClick = { onSelectTemplate(tpl) }, modifier = Modifier.width(190.dp))
                }
            }
        }
        item { Spacer(Modifier.height(14.dp)) }
    }
}

@Composable
private fun QuickImportCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    gradient: List<Color>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = StudioTheme.palette
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = palette.surface,
        shadowElevation = if (palette.isDark) 0.dp else 3.dp,
        border = BorderStroke(1.dp, palette.outline),
        modifier = modifier.height(82.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(44.dp).clip(RoundedCornerShape(13.dp)).background(Brush.linearGradient(gradient)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, title, tint = Color.White, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                Text(subtitle, fontFamily = JetBrainsMonoFamily, fontSize = 10.sp, color = palette.textSecondary)
            }
        }
    }
}

@Composable
private fun RecentProjectCard(
    project: VideoProject,
    onOpen: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit
) {
    val palette = StudioTheme.palette
    var menuExpanded by remember { mutableStateOf(false) }
    val dateText = remember(project.updatedAt) {
        SimpleDateFormat("MMM d, HH:mm", Locale.US).format(Date(project.updatedAt))
    }
    val thumbModel: Any? = remember(project.clips) {
        val firstUri = project.clips.firstOrNull()?.uri
        when {
            firstUri == null -> R.drawable.img_template_cinematic
            firstUri.startsWith("res://") -> firstUri.removePrefix("res://").toIntOrNull() ?: R.drawable.img_template_cinematic
            else -> Uri.parse(firstUri)
        }
    }

    Surface(
        onClick = onOpen,
        shape = RoundedCornerShape(16.dp),
        color = palette.surface,
        shadowElevation = if (palette.isDark) 0.dp else 2.dp,
        border = BorderStroke(1.dp, palette.outline),
        modifier = Modifier.fillMaxWidth().testTag("project_card_${project.id}")
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(width = 84.dp, height = 60.dp).clip(RoundedCornerShape(10.dp)).background(palette.surfaceHigh)) {
                AsyncImage(model = thumbModel, contentDescription = project.title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(4.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color.Black.copy(alpha = 0.78f))
                        .padding(horizontal = 5.dp, vertical = 1.dp)
                ) {
                    Text(MediaUtils.formatShortDuration(project.totalDurationMs), fontFamily = JetBrainsMonoFamily, fontSize = 9.sp, color = Color.White)
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(project.title, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${project.clips.size} clips", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                    Text("• ${project.aspectRatio.label}", fontFamily = JetBrainsMonoFamily, fontSize = 10.sp, color = palette.secondary)
                    Text("• $dateText", style = MaterialTheme.typography.bodySmall, color = palette.textTertiary)
                }
            }
            Box {
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(Icons.Rounded.MoreVert, "Project options", tint = palette.textSecondary)
                }
                DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }, containerColor = palette.surface) {
                    DropdownMenuItem(
                        text = { Text("Open in Editor", color = palette.textPrimary) },
                        leadingIcon = { Icon(Icons.Rounded.PlayArrow, null, tint = palette.primary) },
                        onClick = { menuExpanded = false; onOpen() }
                    )
                    DropdownMenuItem(
                        text = { Text("Duplicate", color = palette.textPrimary) },
                        leadingIcon = { Icon(Icons.Outlined.ContentCopy, null, tint = palette.secondary) },
                        onClick = { menuExpanded = false; onDuplicate() }
                    )
                    DropdownMenuItem(
                        text = { Text("Delete", color = palette.rose) },
                        leadingIcon = { Icon(Icons.Outlined.DeleteOutline, null, tint = palette.rose) },
                        onClick = { menuExpanded = false; onDelete() }
                    )
                }
            }
        }
    }
}

@Composable
fun TemplatePreviewCard(
    template: StudioTemplate,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = StudioTheme.palette
    val resId = when (template.backdropKey) {
        "neon" -> R.drawable.img_template_neon
        "golden" -> R.drawable.img_template_golden
        else -> R.drawable.img_template_cinematic
    }
    val previewPainter = if (LocalInspectionMode.current) painterResource(resId) else null

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = palette.surface,
        shadowElevation = if (palette.isDark) 0.dp else 3.dp,
        border = BorderStroke(1.dp, palette.outline),
        modifier = modifier
    ) {
        Column {
            Box(modifier = Modifier.fillMaxWidth().aspectRatio(4f / 3f)) {
                AsyncImage(model = resId, contentDescription = template.title, placeholder = previewPainter, error = previewPainter, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(0.35f to Color.Transparent, 1f to Color.Black.copy(alpha = 0.72f))))
                StudioBadge(template.category.uppercase(), Color.White, Modifier.align(Alignment.TopStart).padding(8.dp))
                Text(template.sampleHeadline, fontFamily = OutfitFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = Color.White, modifier = Modifier.align(Alignment.BottomStart).padding(10.dp))
            }
            Column(modifier = Modifier.padding(10.dp)) {
                Text(template.title, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(template.durationLabel, fontFamily = JetBrainsMonoFamily, fontSize = 10.sp, color = palette.textSecondary)
            }
        }
    }
}
