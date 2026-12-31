package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.TabletMac
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.ClockTimeZoneOption
import com.example.data.GestureAction
import com.example.data.IconLaunchAnimation
import com.example.data.IconLoopAnimation
import com.example.data.IconMaskShape
import com.example.data.IconPackInfo
import com.example.data.IconPackStyle
import com.example.data.IconTouchEffect
import com.example.data.LauncherSettings
import com.example.data.TabletLayoutMode
import com.example.data.WallpaperPreset
import com.example.ui.glass.liquidGlassSurface
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MintSignal
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.PrismViolet
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun StudioSettingsScreen(
    settings: LauncherSettings,
    iconPacks: List<IconPackInfo>,
    isDefaultHome: Boolean,
    hasNotificationAccess: Boolean,
    isLightWallpaper: Boolean,
    onUpdateSettings: ((LauncherSettings) -> LauncherSettings) -> Unit,
    onStartTimer: (Int, Int, Int, Int) -> Unit,
    onPauseTimer: () -> Unit,
    onResumeTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onPickCustomWallpaper: () -> Unit,
    onRequestDefaultHome: () -> Unit,
    onOpenNotificationAccess: () -> Unit,
    onClose: () -> Unit,
) {
    BackHandler { onClose() }

    var selectedTab by remember { mutableIntStateOf(0) }
    val ink = if (isLightWallpaper) Color(0xFF0F172A) else Color(0xFFF8FAFC)
    val inkSub = if (isLightWallpaper) Color(0x990F172A) else Color(0x99CBD5E1)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(if (isLightWallpaper) Color(0x38F8FAFC) else Color(0x5A04070F))
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp),
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(Unit) {
                        var sum = 0f
                        detectVerticalDragGestures(
                            onDragStart = { sum = 0f },
                            onVerticalDrag = { _, d -> sum += d },
                            onDragEnd = { if (sum > 100f) onClose() },
                        )
                    }
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val previewLogo = if (LocalInspectionMode.current) {
                        painterResource(R.drawable.eleclauch_logo)
                    } else null
                    AsyncImage(
                        model = R.drawable.eleclauch_logo,
                        contentDescription = stringResource(R.string.cd_eleclauch_logo),
                        placeholder = previewLogo,
                        error = previewLogo,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp)),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            color = ink,
                            fontWeight = FontWeight.SemiBold,
                        ),
                    )
                }

                Box(
                    modifier = Modifier.liquidGlassSurface(
                        cornerRadius = 24.dp,
                        refractionMultiplier = 0.9f,
                        strokeAlpha = 0.48f,
                    ),
                ) {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("studio_close_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.cd_close),
                            tint = ink,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Master Liquid Glass Switch
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlassSurface(
                        cornerRadius = 26.dp,
                        refractionMultiplier = 1.3f,
                        strokeAlpha = 0.54f,
                    )
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Liquid Glass",
                    style = MaterialTheme.typography.titleMedium.copy(color = ink),
                )
                Switch(
                    checked = settings.liquidGlassEnabled,
                    onCheckedChange = { enabled ->
                        onUpdateSettings { it.copy(liquidGlassEnabled = enabled) }
                    },
                    modifier = Modifier.testTag("master_liquid_glass_switch"),
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = ElectricCyan,
                        uncheckedThumbColor = Color.White.copy(alpha = 0.85f),
                        uncheckedTrackColor = Color.White.copy(alpha = 0.2f),
                    ),
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Volume tab removed as requested; replaced with Timer & Timezone tab!
            val tabs = listOf(
                "Glass" to Icons.Rounded.AutoAwesome,
                "Icons" to Icons.Rounded.GridView,
                "Timer" to Icons.Rounded.Timer,
                "Setup" to Icons.Rounded.TouchApp,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlassSurface(cornerRadius = 22.dp, refractionMultiplier = 0.9f)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                tabs.forEachIndexed { index, (title, icon) ->
                    val active = selectedTab == index
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                if (active) Color.White.copy(alpha = 0.24f) else Color.Transparent
                            )
                            .border(
                                width = if (active) 1.dp else 0.dp,
                                color = if (active) Color.White.copy(alpha = 0.62f) else Color.Transparent,
                                shape = RoundedCornerShape(18.dp),
                            )
                            .clickable { selectedTab = index }
                            .testTag("studio_tab_${title.lowercase()}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = title,
                            tint = if (active) Color.White else inkSub,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = if (active) ink else inkSub,
                                fontSize = 12.sp,
                            ),
                            maxLines = 1,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                when (selectedTab) {
                    0 -> item {
                        GlassSettingsSection(
                            settings = settings,
                            ink = ink,
                            onUpdateSettings = onUpdateSettings,
                            onPickCustomWallpaper = onPickCustomWallpaper,
                        )
                    }
                    1 -> item {
                        IconsSettingsSection(
                            settings = settings,
                            iconPacks = iconPacks,
                            ink = ink,
                            onUpdateSettings = onUpdateSettings,
                        )
                    }
                    2 -> item {
                        TimerAndTimezoneSection(
                            settings = settings,
                            ink = ink,
                            onUpdateSettings = onUpdateSettings,
                            onStartTimer = onStartTimer,
                            onPauseTimer = onPauseTimer,
                            onResumeTimer = onResumeTimer,
                            onResetTimer = onResetTimer,
                        )
                    }
                    else -> item {
                        SetupAndGesturesSection(
                            settings = settings,
                            isDefaultHome = isDefaultHome,
                            hasNotificationAccess = hasNotificationAccess,
                            ink = ink,
                            onUpdateSettings = onUpdateSettings,
                            onRequestDefaultHome = onRequestDefaultHome,
                            onOpenNotificationAccess = onOpenNotificationAccess,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GlassSettingsSection(
    settings: LauncherSettings,
    ink: Color,
    onUpdateSettings: ((LauncherSettings) -> LauncherSettings) -> Unit,
    onPickCustomWallpaper: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        GlassCard {
            SettingSlider(
                label = "Refraction",
                value = settings.refraction,
                valueLabel = "${(settings.refraction * 100).toInt()}%",
                ink = ink,
                onChange = { v -> onUpdateSettings { it.copy(refraction = v) } },
            )
            SettingSlider(
                label = "Dispersion",
                value = settings.dispersion,
                valueLabel = "${(settings.dispersion * 100).toInt()}%",
                ink = ink,
                onChange = { v -> onUpdateSettings { it.copy(dispersion = v) } },
            )
            SettingSlider(
                label = "Blur",
                value = settings.blurRadius,
                valueLabel = "${(settings.blurRadius * 100).toInt()}%",
                ink = ink,
                onChange = { v -> onUpdateSettings { it.copy(blurRadius = v) } },
            )
            SettingSlider(
                label = "Clock Height",
                value = (settings.clockStretchFactor - 1.0f) / 0.95f,
                valueLabel = String.format(Locale.US, "%.1fx", settings.clockStretchFactor),
                ink = ink,
                onChange = { v -> onUpdateSettings { it.copy(clockStretchFactor = 1.0f + v * 0.95f) } },
            )
            ToggleRow(
                label = "Tilt Highlight",
                checked = settings.tiltHighlights,
                ink = ink,
                onToggle = { on -> onUpdateSettings { it.copy(tiltHighlights = on) } },
            )
        }

        val presets = listOf(
            WallpaperPreset.IOS26_OCEAN to R.drawable.img_wp_ios26_ocean,
            WallpaperPreset.IOS26_SUNSET to R.drawable.img_wp_ios26_sunset,
            WallpaperPreset.LIQUID_BLUE to R.drawable.img_wp_apple_wave,
            WallpaperPreset.TITANIUM to R.drawable.img_wp_apple_titanium,
            WallpaperPreset.GLASS_BLOOM to R.drawable.img_wp_apple_bloom,
        )

        GlassCard {
            Text(
                text = "Home Wallpaper",
                style = MaterialTheme.typography.titleMedium.copy(color = ink),
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                presets.forEach { (preset, resId) ->
                    val active = settings.wallpaperPreset == preset
                    Column(
                        modifier = Modifier
                            .width(90.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .border(
                                width = if (active) 2.dp else 1.dp,
                                color = if (active) Color.White else Color.White.copy(alpha = 0.22f),
                                shape = RoundedCornerShape(16.dp),
                            )
                            .clickable { onUpdateSettings { it.copy(wallpaperPreset = preset) } },
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        val preview = if (LocalInspectionMode.current) painterResource(resId) else null
                        AsyncImage(
                            model = resId,
                            contentDescription = preset.label,
                            placeholder = preview,
                            error = preview,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(0.68f),
                        )
                        Text(
                            text = preset.label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = if (active) Color.White else ink.copy(alpha = 0.8f),
                            ),
                            maxLines = 1,
                            modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Lock Screen Wallpaper",
                style = MaterialTheme.typography.titleMedium.copy(color = ink),
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                presets.forEach { (preset, resId) ->
                    val active = settings.lockWallpaperPreset == preset
                    Column(
                        modifier = Modifier
                            .width(90.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .border(
                                width = if (active) 2.dp else 1.dp,
                                color = if (active) Color.White else Color.White.copy(alpha = 0.22f),
                                shape = RoundedCornerShape(16.dp),
                            )
                            .clickable { onUpdateSettings { it.copy(lockWallpaperPreset = preset) } },
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        val preview = if (LocalInspectionMode.current) painterResource(resId) else null
                        AsyncImage(
                            model = resId,
                            contentDescription = "Lock ${preset.label}",
                            placeholder = preview,
                            error = preview,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(0.68f),
                        )
                        Text(
                            text = preset.label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = if (active) Color.White else ink.copy(alpha = 0.8f),
                            ),
                            maxLines = 1,
                            modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onPickCustomWallpaper,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("pick_wallpaper_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White.copy(alpha = 0.20f),
                    contentColor = ink,
                ),
                shape = RoundedCornerShape(16.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.PhotoLibrary,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Choose from Photos")
            }
        }
    }
}

@Composable
private fun IconsSettingsSection(
    settings: LauncherSettings,
    iconPacks: List<IconPackInfo>,
    ink: Color,
    onUpdateSettings: ((LauncherSettings) -> LauncherSettings) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        GlassCard {
            Text(
                text = "Icon Style",
                style = MaterialTheme.typography.titleMedium.copy(color = ink),
            )
            Spacer(modifier = Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                IconPackStyle.entries.forEach { pack ->
                    val active = settings.iconPackStyle == pack && settings.externalIconPackPackage == null
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                if (active) Color.White.copy(alpha = 0.22f)
                                else Color.White.copy(alpha = 0.08f)
                            )
                            .border(
                                width = 1.dp,
                                color = if (active) Color.White else Color.White.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(16.dp),
                            )
                            .clickable {
                                onUpdateSettings {
                                    it.copy(iconPackStyle = pack, externalIconPackPackage = null)
                                }
                            }
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = pack.label,
                            style = MaterialTheme.typography.titleMedium.copy(color = ink),
                        )
                        if (active) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = Color.White,
                            )
                        }
                    }
                }
            }

            if (iconPacks.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                iconPacks.forEach { ext ->
                    val active = settings.externalIconPackPackage == ext.packageName
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                if (active) PrismViolet.copy(alpha = 0.22f)
                                else Color.White.copy(alpha = 0.08f)
                            )
                            .clickable {
                                onUpdateSettings { it.copy(externalIconPackPackage = ext.packageName) }
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (ext.previewBitmap != null) {
                                Image(
                                    bitmap = ext.previewBitmap.asImageBitmap(),
                                    contentDescription = ext.label,
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(RoundedCornerShape(9.dp)),
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                            }
                            Text(
                                text = ext.label,
                                style = MaterialTheme.typography.bodyLarge.copy(color = ink),
                            )
                        }
                        if (active) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = PrismViolet)
                        }
                    }
                }
            }
        }

        // Rich Icon Animations & Loop Animations Card!
        GlassCard {
            Text(
                text = "Icon Animations",
                style = MaterialTheme.typography.titleMedium.copy(color = ink),
            )
            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Loop Animation",
                style = MaterialTheme.typography.labelLarge.copy(color = ink.copy(alpha = 0.8f)),
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                IconLoopAnimation.entries.forEach { loop ->
                    val active = settings.iconLoopAnimation == loop
                    ChipOption(
                        label = loop.label,
                        active = active,
                        ink = ink,
                        onClick = { onUpdateSettings { it.copy(iconLoopAnimation = loop) } },
                    )
                }
            }

            if (settings.iconLoopAnimation != IconLoopAnimation.NONE || settings.iconJiggleEnabled) {
                Spacer(modifier = Modifier.height(8.dp))
                SettingSlider(
                    label = "Loop Speed",
                    value = (settings.iconLoopSpeed - 0.4f) / 1.8f,
                    valueLabel = String.format(Locale.US, "%.1fx", settings.iconLoopSpeed),
                    ink = ink,
                    onChange = { v -> onUpdateSettings { it.copy(iconLoopSpeed = 0.4f + v * 1.8f) } },
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Launch Animation",
                style = MaterialTheme.typography.labelLarge.copy(color = ink.copy(alpha = 0.8f)),
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                IconLaunchAnimation.entries.forEach { anim ->
                    ChipOption(
                        label = anim.label,
                        active = settings.iconLaunchAnimation == anim,
                        ink = ink,
                        onClick = { onUpdateSettings { it.copy(iconLaunchAnimation = anim) } },
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Touch Press Effect",
                style = MaterialTheme.typography.labelLarge.copy(color = ink.copy(alpha = 0.8f)),
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                IconTouchEffect.entries.forEach { eff ->
                    Box(modifier = Modifier.weight(1f)) {
                        ChipOption(
                            label = eff.label,
                            active = settings.iconTouchEffect == eff,
                            ink = ink,
                            fillWidth = true,
                            onClick = { onUpdateSettings { it.copy(iconTouchEffect = eff) } },
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            ToggleRow(
                label = "Edit Jiggle Motion",
                checked = settings.iconJiggleEnabled,
                ink = ink,
                onToggle = { on -> onUpdateSettings { it.copy(iconJiggleEnabled = on) } },
            )
        }

        GlassCard {
            Text(
                text = "Shape & Grid",
                style = MaterialTheme.typography.titleMedium.copy(color = ink),
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                IconMaskShape.entries.forEach { shape ->
                    Box(modifier = Modifier.weight(1f)) {
                        ChipOption(
                            label = shape.label,
                            active = settings.iconMaskShape == shape,
                            ink = ink,
                            fillWidth = true,
                            onClick = { onUpdateSettings { it.copy(iconMaskShape = shape) } },
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(4, 5).forEach { cols ->
                    Box(modifier = Modifier.weight(1f)) {
                        ChipOption(
                            label = "${cols}×4",
                            active = settings.gridColumns == cols,
                            ink = ink,
                            fillWidth = true,
                            onClick = { onUpdateSettings { it.copy(gridColumns = cols) } },
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            SettingSlider(
                label = "Size",
                value = (settings.iconScale - 0.80f) / 0.40f,
                valueLabel = "${(settings.iconScale * 100).toInt()}%",
                ink = ink,
                onChange = { v -> onUpdateSettings { it.copy(iconScale = 0.80f + v * 0.40f) } },
            )
            ToggleRow(
                label = "Labels",
                checked = settings.showLabels,
                ink = ink,
                onToggle = { on -> onUpdateSettings { it.copy(showLabels = on) } },
            )
        }
    }
}

@Composable
private fun TimerAndTimezoneSection(
    settings: LauncherSettings,
    ink: Color,
    onUpdateSettings: ((LauncherSettings) -> LauncherSettings) -> Unit,
    onStartTimer: (Int, Int, Int, Int) -> Unit,
    onPauseTimer: () -> Unit,
    onResumeTimer: () -> Unit,
    onResetTimer: () -> Unit,
) {
    val timeZone = remember(settings.clockTimeZone) { settings.clockTimeZone.resolveTimeZone() }
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay((1000L - (nowMs % 1000L)).coerceAtLeast(100L))
        }
    }
    val nowDate = remember(nowMs) { Date(nowMs) }
    val liveClockText = remember(nowDate, timeZone, settings.use24HourClock) {
        val pattern = if (settings.use24HourClock) "HH:mm:ss" else "hh:mm:ss a"
        SimpleDateFormat(pattern, Locale.getDefault()).apply {
            this.timeZone = timeZone
        }.format(nowDate)
    }
    val liveDateText = remember(nowDate, timeZone) {
        SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault()).apply {
            this.timeZone = timeZone
        }.format(nowDate)
    }

    var pickDays by remember { mutableIntStateOf(0) }
    var pickHours by remember { mutableIntStateOf(0) }
    var pickMinutes by remember { mutableIntStateOf(5) }
    var pickSeconds by remember { mutableIntStateOf(0) }

    val remainingMs = when {
        settings.timerIsRunning && settings.timerTargetEpochMs > 0L ->
            (settings.timerTargetEpochMs - nowMs).coerceAtLeast(0L)
        settings.timerPausedRemainingMs > 0L -> settings.timerPausedRemainingMs
        else -> 0L
    }
    val hasTimer = remainingMs > 0L || settings.timerIsRunning

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Accurate Live World Clock & Timezone Selector (IST, UTC, EST, PST, etc.)
        GlassCard {
            Text(
                text = "Clock Timezone",
                style = MaterialTheme.typography.titleMedium.copy(color = ink),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = liveClockText,
                style = MaterialTheme.typography.displayMedium.copy(
                    fontFamily = MonoFontFamily,
                    color = Color.White,
                    fontWeight = FontWeight.Medium,
                    fontSize = 34.sp,
                ),
            )
            Text(
                text = "$liveDateText · ${timeZone.id}",
                style = MaterialTheme.typography.labelMedium.copy(
                    color = ink.copy(alpha = 0.72f),
                ),
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ClockTimeZoneOption.entries.forEach { tz ->
                    ChipOption(
                        label = tz.label,
                        active = settings.clockTimeZone == tz,
                        ink = ink,
                        onClick = { onUpdateSettings { it.copy(clockTimeZone = tz) } },
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            ToggleRow(
                label = "Show Seconds",
                checked = settings.showClockSeconds,
                ink = ink,
                onToggle = { on -> onUpdateSettings { it.copy(showClockSeconds = on) } },
            )
            ToggleRow(
                label = "24-Hour Format",
                checked = settings.use24HourClock,
                ink = ink,
                onToggle = { on -> onUpdateSettings { it.copy(use24HourClock = on) } },
            )
        }

        // Accurate Countdown Timer (Days / Hours / Minutes / Seconds)
        GlassCard {
            Text(
                text = "Countdown Timer",
                style = MaterialTheme.typography.titleMedium.copy(color = ink),
            )
            Spacer(modifier = Modifier.height(10.dp))

            if (hasTimer) {
                val totalSec = remainingMs / 1000L
                val d = totalSec / 86_400L
                val h = (totalSec % 86_400L) / 3600L
                val m = (totalSec % 3600L) / 60L
                val s = totalSec % 60L
                val formatted = String.format(Locale.US, "%02dd : %02dh : %02dm : %02ds", d, h, m, s)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White.copy(alpha = 0.14f))
                        .padding(vertical = 18.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = formatted,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = MonoFontFamily,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                        ),
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Button(
                        onClick = { if (settings.timerIsRunning) onPauseTimer() else onResumeTimer() },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = Color(0xFF0A0F1E),
                        ),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Icon(
                            imageVector = if (settings.timerIsRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (settings.timerIsRunning) "Pause" else "Resume", fontWeight = FontWeight.SemiBold)
                    }
                    Button(
                        onClick = onResetTimer,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White.copy(alpha = 0.18f),
                            contentColor = Color.White,
                        ),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Reset")
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TimerUnitStepper("Days", pickDays, 0..365, ink, Modifier.weight(1f)) { pickDays = it }
                    TimerUnitStepper("Hrs", pickHours, 0..23, ink, Modifier.weight(1f)) { pickHours = it }
                    TimerUnitStepper("Min", pickMinutes, 0..59, ink, Modifier.weight(1f)) { pickMinutes = it }
                    TimerUnitStepper("Sec", pickSeconds, 0..59, ink, Modifier.weight(1f)) { pickSeconds = it }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = { onStartTimer(pickDays, pickHours, pickMinutes, pickSeconds) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("start_timer_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Color(0xFF0A0F1E),
                    ),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Start Timer", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun TimerUnitStepper(
    label: String,
    value: Int,
    range: IntRange,
    ink: Color,
    modifier: Modifier = Modifier,
    onChange: (Int) -> Unit,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.10f))
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        IconButton(
            onClick = { onChange((value + 1).coerceIn(range)) },
        ) {
            Icon(Icons.Rounded.Add, contentDescription = "Increase $label", tint = Color.White, modifier = Modifier.size(18.dp))
        }
        Text(
            text = String.format(Locale.US, "%02d", value),
            style = MaterialTheme.typography.titleLarge.copy(
                fontFamily = MonoFontFamily,
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
            ),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(color = ink.copy(alpha = 0.72f)),
        )
        IconButton(
            onClick = { onChange((value - 1).coerceIn(range)) },
        ) {
            Icon(Icons.Rounded.Remove, contentDescription = "Decrease $label", tint = Color.White, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun SetupAndGesturesSection(
    settings: LauncherSettings,
    isDefaultHome: Boolean,
    hasNotificationAccess: Boolean,
    ink: Color,
    onUpdateSettings: ((LauncherSettings) -> LauncherSettings) -> Unit,
    onRequestDefaultHome: () -> Unit,
    onOpenNotificationAccess: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Default Launcher + Live Notification/Media Access
        GlassCard {
            Button(
                onClick = onRequestDefaultHome,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("set_default_launcher_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDefaultHome) MintSignal.copy(alpha = 0.24f) else Color.White,
                    contentColor = if (isDefaultHome) MintSignal else Color(0xFF060911),
                ),
                shape = RoundedCornerShape(16.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Home,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isDefaultHome) stringResource(R.string.already_default_launcher)
                    else stringResource(R.string.set_default_launcher),
                    fontWeight = FontWeight.SemiBold,
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = onOpenNotificationAccess,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("enable_notification_access_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (hasNotificationAccess) MintSignal.copy(alpha = 0.22f)
                    else Color.White.copy(alpha = 0.20f),
                    contentColor = if (hasNotificationAccess) MintSignal else Color.White,
                ),
                shape = RoundedCornerShape(16.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.NotificationsActive,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (hasNotificationAccess) "Notifications & Music Connected"
                    else "Enable Lock Screen Notifications & Music",
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                )
            }
        }

        // Tablet / iPad Mode Selector
        GlassCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.TabletMac,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Device Layout (iPad Option)",
                    style = MaterialTheme.typography.titleMedium.copy(color = ink),
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TabletLayoutMode.entries.forEach { mode ->
                    Box(modifier = Modifier.weight(1f)) {
                        ChipOption(
                            label = mode.label,
                            active = settings.tabletLayoutMode == mode,
                            ink = ink,
                            fillWidth = true,
                            onClick = { onUpdateSettings { it.copy(tabletLayoutMode = mode) } },
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            ToggleRow(
                label = "Lock Screen on Launch",
                checked = settings.showLockScreenOnLaunch,
                ink = ink,
                onToggle = { on -> onUpdateSettings { it.copy(showLockScreenOnLaunch = on) } },
            )
            ToggleRow(
                label = "Show Home Widgets",
                checked = settings.showWidgets,
                ink = ink,
                onToggle = { on -> onUpdateSettings { it.copy(showWidgets = on) } },
            )
        }

        GlassCard {
            GesturePickerRow(
                gesture = "Swipe Up",
                current = settings.gestureSwipeUp,
                ink = ink,
                onCycle = { next -> onUpdateSettings { it.copy(gestureSwipeUp = next) } },
            )
            GesturePickerRow(
                gesture = "Swipe Down",
                current = settings.gestureSwipeDown,
                ink = ink,
                onCycle = { next -> onUpdateSettings { it.copy(gestureSwipeDown = next) } },
            )
            GesturePickerRow(
                gesture = "Double Tap",
                current = settings.gestureDoubleTap,
                ink = ink,
                onCycle = { next -> onUpdateSettings { it.copy(gestureDoubleTap = next) } },
            )
            Spacer(modifier = Modifier.height(6.dp))
            ToggleRow(
                label = "Haptics",
                checked = settings.hapticsEnabled,
                ink = ink,
                icon = Icons.Rounded.Vibration,
                onToggle = { on -> onUpdateSettings { it.copy(hapticsEnabled = on) } },
            )
        }

        if (settings.hiddenPackages.isNotEmpty()) {
            GlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Visibility,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "${settings.hiddenPackages.size} hidden",
                            style = MaterialTheme.typography.bodyLarge.copy(color = ink),
                        )
                    }
                    Button(
                        onClick = { onUpdateSettings { it.copy(hiddenPackages = emptySet()) } },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White.copy(alpha = 0.2f),
                            contentColor = Color.White,
                        ),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Text("Restore")
                    }
                }
            }
        }
    }
}

@Composable
private fun ChipOption(
    label: String,
    active: Boolean,
    ink: Color,
    fillWidth: Boolean = false,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .then(if (fillWidth) Modifier.fillMaxWidth() else Modifier)
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (active) Color.White.copy(alpha = 0.26f)
                else Color.White.copy(alpha = 0.08f)
            )
            .border(
                width = if (active) 1.5.dp else 1.dp,
                color = if (active) Color.White else Color.White.copy(alpha = 0.16f),
                shape = RoundedCornerShape(14.dp),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                color = if (active) Color.White else ink.copy(alpha = 0.85f),
                fontSize = 12.sp,
                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
            ),
            maxLines = 1,
        )
    }
}

@Composable
private fun GlassCard(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlassSurface(
                cornerRadius = 26.dp,
                blurMixOverride = 0.85f,
                refractionMultiplier = 0.95f,
                strokeAlpha = 0.48f,
            )
            .padding(18.dp),
    ) {
        content()
    }
}

@Composable
private fun SettingSlider(
    label: String,
    value: Float,
    valueLabel: String,
    ink: Color,
    onChange: (Float) -> Unit,
) {
    Column(modifier = Modifier.padding(vertical = 2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(text = label, style = MaterialTheme.typography.bodyMedium.copy(color = ink))
            Text(text = valueLabel, style = MaterialTheme.typography.labelSmall.copy(color = Color.White))
        }
        Slider(
            value = value.coerceIn(0f, 1f),
            onValueChange = onChange,
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = Color.White,
                inactiveTrackColor = Color.White.copy(alpha = 0.22f),
            ),
        )
    }
}

@Composable
private fun ToggleRow(
    label: String,
    checked: Boolean,
    ink: Color,
    icon: ImageVector? = null,
    onToggle: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(10.dp))
            }
            Text(text = label, style = MaterialTheme.typography.bodyLarge.copy(color = ink))
        }
        Switch(
            checked = checked,
            onCheckedChange = onToggle,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color(0xFF0A0F1E),
                checkedTrackColor = Color.White,
                uncheckedThumbColor = Color.White.copy(alpha = 0.85f),
                uncheckedTrackColor = Color.White.copy(alpha = 0.20f),
            ),
        )
    }
}

@Composable
private fun GesturePickerRow(
    gesture: String,
    current: GestureAction,
    ink: Color,
    onCycle: (GestureAction) -> Unit,
) {
    val entries = GestureAction.entries
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable {
                val nextIndex = (entries.indexOf(current) + 1) % entries.size
                onCycle(entries[nextIndex])
            }
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = gesture, style = MaterialTheme.typography.bodyLarge.copy(color = ink))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White.copy(alpha = 0.16f))
                .padding(horizontal = 12.dp, vertical = 6.dp),
        ) {
            Text(
                text = current.label,
                style = MaterialTheme.typography.labelLarge.copy(color = Color.White),
            )
        }
    }
}
