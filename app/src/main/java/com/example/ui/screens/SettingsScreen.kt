package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.OpenWith
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SwipeVertical
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppSection
import com.example.model.ClinicProfile
import com.example.model.GitHubCompilerState
import com.example.model.MenuBarPosition
import com.example.model.MenuDockSide
import com.example.model.ObsidianAccentPreset
import com.example.model.ObsidianThemeConfig
import com.example.model.TemperatureUnit
import com.example.network.GitHubCompilerClient
import com.example.ui.components.ObsidianBlockContainer
import com.example.ui.components.rememberResponsiveMenuPadding
import com.example.ui.components.tabIcon
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalObsidianTheme
import com.example.ui.theme.PlusJakartaSansFamily
import com.example.ui.theme.SpaceGroteskFamily
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    isDarkMode: Boolean,
    obsidianConfig: ObsidianThemeConfig,
    temperatureUnit: TemperatureUnit,
    menuPosition: MenuBarPosition,
    showMenuBarText: Boolean,
    showGridLinesOnPad: Boolean,
    clinicProfile: ClinicProfile,
    gitHubCompiler: GitHubCompilerState,
    onSetDarkMode: (Boolean) -> Unit,
    onSetTemperatureUnit: (TemperatureUnit) -> Unit,
    onUpdateObsidianTheme: ((ObsidianThemeConfig) -> ObsidianThemeConfig) -> Unit,
    onResetObsidianTheme: () -> Unit,
    onUpdateMenuPosition: (MenuDockSide, Float) -> Unit,
    onToggleMenuBarText: (Boolean) -> Unit,
    onToggleGridLinesOnPad: (Boolean) -> Unit,
    onUpdateClinicProfile: ((ClinicProfile) -> ClinicProfile) -> Unit,
    onUpdateGitHubCompiler: ((GitHubCompilerState) -> GitHubCompilerState) -> Unit,
    onFetchGitHubRuns: () -> Unit,
    onTriggerGitHubCompile: () -> Unit,
    onWorkflowYamlCopied: () -> Unit,
    onJumpToSection: (AppSection) -> Unit,
    modifier: Modifier = Modifier
) {
    val obsidian = LocalObsidianTheme.current
    val clipboardManager = LocalClipboardManager.current
    val scrollState = rememberScrollState()
    val (startPad, endPad) = rememberResponsiveMenuPadding(menuPosition.dockSide)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(start = startPad, end = endPad, top = 10.dp, bottom = 18.dp)
            .testTag("settings_screen"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Framed Obsidian Header Title "Vault Settings"
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = obsidian.blockSurface,
                border = BorderStroke(1.dp, obsidian.borderColor)
            ) {
                Text(
                    text = "Vault Settings",
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = obsidian.inkPrimary,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                )
            }

            Text(
                text = "OBSIDIAN PAGE THEME",
                fontFamily = JetBrainsMonoFamily,
                fontSize = 11.sp,
                color = obsidian.accentColor,
                fontWeight = FontWeight.Bold
            )
        }

        // CARD 1: CLINICAL VITALS & TEMPERATURE UNIT SELECTOR
        ObsidianBlockContainer(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            elevated = false
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(obsidian.accentSoftBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Thermostat,
                            contentDescription = null,
                            tint = obsidian.accentColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Clinical Vitals & Temperature Unit",
                            fontFamily = SpaceGroteskFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = obsidian.inkPrimary
                        )
                        Text(
                            text = "Select permanent temperature unit for the Home Pad & Records",
                            fontFamily = PlusJakartaSansFamily,
                            fontSize = 11.sp,
                            color = obsidian.inkSecondary
                        )
                    }
                }

                // Temperature Unit Selector Pills (°F vs °C)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TemperatureUnit.entries.forEach { unit ->
                        val selected = temperatureUnit == unit
                        Surface(
                            onClick = { onSetTemperatureUnit(unit) },
                            shape = RoundedCornerShape(6.dp),
                            color = if (selected) obsidian.accentColor else obsidian.elevatedSurface,
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (selected) obsidian.accentColor else obsidian.borderColor
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("select_temp_unit_${unit.name.lowercase()}")
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp)
                            ) {
                                Text(
                                    text = unit.symbol,
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = if (selected) obsidian.onAccentColor else obsidian.inkPrimary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = unit.displayName,
                                    fontFamily = PlusJakartaSansFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 11.sp,
                                    color = if (selected) obsidian.onAccentColor.copy(alpha = 0.9f) else obsidian.inkSecondary
                                )
                            }
                        }
                    }
                }

                // Permanent Units Reference Summary
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = obsidian.pageBackground,
                    border = BorderStroke(1.dp, obsidian.borderColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Permanent Vitals Units: Age (yrs) • Weight (kg) • BP (mmHg) • HR (bpm) • Temp (${temperatureUnit.symbol}) • SpO2 (%)",
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 10.sp,
                        color = obsidian.inkSecondary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                    )
                }
            }
        }

        // CARD 2: OBSIDIAN PAGE & VAULT APPEARANCE
        ObsidianBlockContainer(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            elevated = false
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(obsidian.accentSoftBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Palette,
                                contentDescription = null,
                                tint = obsidian.accentColor,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Obsidian Page Theme",
                                fontFamily = SpaceGroteskFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                color = obsidian.inkPrimary
                            )
                            Text(
                                text = "Flat distraction-free markdown page & vault color scheme",
                                fontFamily = PlusJakartaSansFamily,
                                fontSize = 11.sp,
                                color = obsidian.inkSecondary
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = onResetObsidianTheme,
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, obsidian.borderColor)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "Reset Theme",
                            tint = obsidian.inkPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Reset",
                            fontSize = 11.sp,
                            color = obsidian.inkPrimary
                        )
                    }
                }

                // Dual Obsidian Base Color Scheme Cards (Obsidian Dark vs Paper Light)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ObsidianModeCard(
                        title = "Obsidian Dark",
                        subtitle = "#1E1E1E Matte Vault",
                        icon = Icons.Filled.DarkMode,
                        selected = isDarkMode,
                        bgColor = Color(0xFF1E1E1E),
                        textColor = Color(0xFFDCDCDC),
                        accentColor = obsidian.accentColor,
                        onClick = { onSetDarkMode(true) },
                        testTag = "select_dark_mode_card",
                        modifier = Modifier.weight(1f)
                    )

                    ObsidianModeCard(
                        title = "Obsidian Light",
                        subtitle = "#FBFBF9 Warm Paper",
                        icon = Icons.Filled.LightMode,
                        selected = !isDarkMode,
                        bgColor = Color(0xFFFBFBF9),
                        textColor = Color(0xFF1E1E1E),
                        accentColor = obsidian.accentColor,
                        onClick = { onSetDarkMode(false) },
                        testTag = "select_light_mode_card",
                        modifier = Modifier.weight(1f)
                    )
                }

                // Master Dark Mode Switch
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Dark Page Color Scheme",
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = obsidian.inkPrimary
                        )
                        Text(
                            text = if (isDarkMode) "Active: Obsidian Dark (#1E1E1E)" else "Active: Obsidian Light (#FBFBF9)",
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 11.sp,
                            color = obsidian.inkSecondary
                        )
                    }
                    Switch(
                        checked = isDarkMode,
                        onCheckedChange = onSetDarkMode,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = obsidian.onAccentColor,
                            checkedTrackColor = obsidian.accentColor
                        ),
                        modifier = Modifier.testTag("settings_dark_mode_switch")
                    )
                }

                HorizontalDivider(thickness = 1.dp, color = obsidian.borderColor)

                // Obsidian Accent Color Picker
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Vault Accent Color",
                        fontFamily = PlusJakartaSansFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = obsidian.inkPrimary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ObsidianAccentPreset.entries.forEach { preset ->
                            val selected = obsidianConfig.accentPreset == preset
                            val swatch = Color(if (isDarkMode) preset.darkAccentHex else preset.lightAccentHex)
                            Surface(
                                onClick = { onUpdateObsidianTheme { it.copy(accentPreset = preset) } },
                                shape = RoundedCornerShape(6.dp),
                                color = if (selected) obsidian.accentSoftBg else obsidian.pageBackground,
                                border = BorderStroke(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) swatch else obsidian.borderColor
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(swatch)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = preset.label.substringAfter(" "),
                                        fontFamily = JetBrainsMonoFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 10.sp,
                                        color = obsidian.inkPrimary,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(thickness = 1.dp, color = obsidian.borderColor)

                // Frontmatter Header Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Show Frontmatter Properties Header",
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = obsidian.inkPrimary
                        )
                        Text(
                            text = "Display 'PROPERTIES • PATIENT VITALS' metadata header on Home page",
                            fontFamily = PlusJakartaSansFamily,
                            fontSize = 11.sp,
                            color = obsidian.inkSecondary
                        )
                    }
                    Switch(
                        checked = obsidianConfig.showFrontmatterHeader,
                        onCheckedChange = { enabled ->
                            onUpdateObsidianTheme { it.copy(showFrontmatterHeader = enabled) }
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = obsidian.onAccentColor,
                            checkedTrackColor = obsidian.accentColor
                        )
                    )
                }

                // High Contrast Structural Borders Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "High-Contrast Page Borders",
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = obsidian.inkPrimary
                        )
                        Text(
                            text = "Sharpen 1dp structural divider lines across blocks and tables",
                            fontFamily = PlusJakartaSansFamily,
                            fontSize = 11.sp,
                            color = obsidian.inkSecondary
                        )
                    }
                    Switch(
                        checked = obsidianConfig.highContrastBorders,
                        onCheckedChange = { enabled ->
                            onUpdateObsidianTheme { it.copy(highContrastBorders = enabled) }
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = obsidian.onAccentColor,
                            checkedTrackColor = obsidian.accentColor
                        )
                    )
                }

                // Ruled Lines Switch
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.GridOn,
                            contentDescription = null,
                            tint = obsidian.accentColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Column {
                            Text(
                                text = "Ruled Lines on Home Note Pad",
                                fontFamily = PlusJakartaSansFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                color = obsidian.inkPrimary
                            )
                            Text(
                                text = "Overlay horizontal ruled guide lines on the Home editor page",
                                fontFamily = PlusJakartaSansFamily,
                                fontSize = 11.sp,
                                color = obsidian.inkSecondary
                            )
                        }
                    }
                    Switch(
                        checked = showGridLinesOnPad,
                        onCheckedChange = onToggleGridLinesOnPad,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = obsidian.onAccentColor,
                            checkedTrackColor = obsidian.accentColor
                        ),
                        modifier = Modifier.testTag("ruled_pad_switch")
                    )
                }
            }
        }

        // CARD 3: MOVABLE PILL MENU BAR DISPLAY (ICONS VS TEXT) & POSITION
        ObsidianBlockContainer(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            elevated = false
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(obsidian.accentSoftBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.OpenWith,
                            contentDescription = null,
                            tint = obsidian.accentColor,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Pill Menu Bar Icons & Position",
                            fontFamily = SpaceGroteskFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = obsidian.inkPrimary
                        )
                        Text(
                            text = "Swipe up/down to switch tabs • Hold & drag to move menu bar",
                            fontFamily = PlusJakartaSansFamily,
                            fontSize = 11.sp,
                            color = obsidian.inkSecondary
                        )
                    }
                }

                // Menu Bar Text vs Icons Toggle Switch
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Show Vertical Text Instead of Tab Icons",
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = obsidian.inkPrimary
                        )
                        Text(
                            text = if (showMenuBarText) {
                                "Active: Vertical Text (HOME, RECORDS, DRUGS, DX&CO, SETTINGS)"
                            } else {
                                "Active: Tab Icons Only (Turn on to restore vertical text)"
                            },
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 11.sp,
                            color = obsidian.inkSecondary
                        )
                    }
                    Switch(
                        checked = showMenuBarText,
                        onCheckedChange = onToggleMenuBarText,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = obsidian.onAccentColor,
                            checkedTrackColor = obsidian.accentColor
                        ),
                        modifier = Modifier.testTag("menu_bar_text_toggle_switch")
                    )
                }

                HorizontalDivider(thickness = 1.dp, color = obsidian.borderColor)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MenuDockSide.entries.forEach { side ->
                        val selected = menuPosition.dockSide == side
                        Surface(
                            onClick = { onUpdateMenuPosition(side, menuPosition.verticalBias) },
                            shape = RoundedCornerShape(percent = 50),
                            color = if (selected) obsidian.accentColor else obsidian.elevatedSurface,
                            border = BorderStroke(1.dp, if (selected) obsidian.accentColor else obsidian.borderColor),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("dock_menu_${side.name.lowercase()}")
                        ) {
                            Text(
                                text = "Dock ${side.name}",
                                fontFamily = SpaceGroteskFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (selected) obsidian.onAccentColor else obsidian.inkPrimary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 10.dp)
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Vertical Edge Position",
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = obsidian.inkPrimary
                        )
                        Text(
                            text = "${(menuPosition.verticalBias * 100).roundToInt()}%",
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = obsidian.accentColor
                        )
                    }
                    Slider(
                        value = menuPosition.verticalBias,
                        onValueChange = { v -> onUpdateMenuPosition(menuPosition.dockSide, v) },
                        valueRange = -0.82f..0.82f,
                        colors = SliderDefaults.colors(
                            thumbColor = obsidian.accentColor,
                            activeTrackColor = obsidian.accentColor,
                            inactiveTrackColor = obsidian.borderColor
                        ),
                        modifier = Modifier.testTag("menu_vertical_offset_slider")
                    )
                }
            }
        }

        // CARD 4: DOCTOR & HOSPITAL PRESCRIPTION FOOTER PROFILE
        ObsidianBlockContainer(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            elevated = false
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(obsidian.accentSoftBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocalHospital,
                            contentDescription = null,
                            tint = obsidian.accentColor,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Doctor & Hospital Seal Profile",
                            fontFamily = SpaceGroteskFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = obsidian.inkPrimary
                        )
                        Text(
                            text = "Synchronized directly with the Home Prescription Pad",
                            fontFamily = PlusJakartaSansFamily,
                            fontSize = 12.sp,
                            color = obsidian.inkSecondary
                        )
                    }
                }

                OutlinedTextField(
                    value = clinicProfile.doctorName,
                    onValueChange = { value -> onUpdateClinicProfile { it.copy(doctorName = value) } },
                    label = { Text("Doctor Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_doctor_name_input")
                )

                OutlinedTextField(
                    value = clinicProfile.signatureSealText,
                    onValueChange = { value -> onUpdateClinicProfile { it.copy(signatureSealText = value) } },
                    label = { Text("Signature / Seal Registration Code") },
                    singleLine = true,
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_seal_input")
                )

                OutlinedTextField(
                    value = clinicProfile.hospitalName,
                    onValueChange = { value -> onUpdateClinicProfile { it.copy(hospitalName = value) } },
                    label = { Text("Hospital Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_hospital_name_input")
                )

                OutlinedTextField(
                    value = clinicProfile.address,
                    onValueChange = { value -> onUpdateClinicProfile { it.copy(address = value) } },
                    label = { Text("Hospital Address") },
                    singleLine = true,
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = clinicProfile.contact,
                    onValueChange = { value -> onUpdateClinicProfile { it.copy(contact = value) } },
                    label = { Text("Contact Phone & Email") },
                    singleLine = true,
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // CARD 5: GITHUB APP APK COMPILER (CI/CD WORKFLOW & REMOTE DISPATCH)
        ObsidianBlockContainer(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            elevated = false
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(obsidian.accentSoftBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Build,
                                contentDescription = null,
                                tint = obsidian.accentColor,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "GitHub App APK Compiler",
                                fontFamily = SpaceGroteskFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = obsidian.inkPrimary
                            )
                            Text(
                                text = "Bundled ${GitHubCompilerClient.WORKFLOW_PATH} + Remote CI Trigger",
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 10.sp,
                                color = obsidian.inkSecondary
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            clipboardManager.setText(AnnotatedString(GitHubCompilerClient.WORKFLOW_YAML_CONTENT))
                            onWorkflowYamlCopied()
                        },
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, obsidian.borderColor),
                        modifier = Modifier.testTag("copy_github_workflow_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ContentCopy,
                            contentDescription = "Copy Workflow YAML",
                            tint = obsidian.accentColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Copy YAML",
                            fontSize = 11.sp,
                            color = obsidian.inkPrimary
                        )
                    }
                }

                // Toggle Workflow YAML Preview
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Preview Bundled GitHub Actions Compiler YAML",
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = obsidian.inkPrimary
                        )
                        Text(
                            text = "Compiles APK automatically with JDK 21, Android SDK 36 & Gradle 9.3.1",
                            fontFamily = PlusJakartaSansFamily,
                            fontSize = 11.sp,
                            color = obsidian.inkSecondary
                        )
                    }
                    Switch(
                        checked = gitHubCompiler.showWorkflowYamlPreview,
                        onCheckedChange = { show ->
                            onUpdateGitHubCompiler { it.copy(showWorkflowYamlPreview = show) }
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = obsidian.onAccentColor,
                            checkedTrackColor = obsidian.accentColor
                        ),
                        modifier = Modifier.testTag("toggle_github_yaml_preview")
                    )
                }

                if (gitHubCompiler.showWorkflowYamlPreview) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = obsidian.pageBackground,
                        border = BorderStroke(1.dp, obsidian.borderColor),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = GitHubCompilerClient.WORKFLOW_YAML_CONTENT,
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 10.sp,
                            lineHeight = 14.sp,
                            color = obsidian.inkPrimary,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                HorizontalDivider(thickness = 1.dp, color = obsidian.borderColor)

                // Repository & Branch Inputs
                OutlinedTextField(
                    value = gitHubCompiler.repositorySlug,
                    onValueChange = { v -> onUpdateGitHubCompiler { it.copy(repositorySlug = v) } },
                    label = { Text("GitHub Repository (owner/repo)") },
                    placeholder = { Text("e.g. drsnk98/medglass-rx") },
                    singleLine = true,
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("github_repo_slug_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = gitHubCompiler.branchName,
                        onValueChange = { v -> onUpdateGitHubCompiler { it.copy(branchName = v) } },
                        label = { Text("Branch") },
                        singleLine = true,
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("github_branch_input")
                    )

                    OutlinedTextField(
                        value = gitHubCompiler.workflowFileName,
                        onValueChange = { v -> onUpdateGitHubCompiler { it.copy(workflowFileName = v) } },
                        label = { Text("Workflow File") },
                        singleLine = true,
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier
                            .weight(1.3f)
                            .testTag("github_workflow_file_input")
                    )
                }

                // Build Variant Selector (debug vs release)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listOf("debug" to "Debug APK", "release" to "Release APK").forEach { (variant, title) ->
                        val selected = gitHubCompiler.buildVariant == variant
                        Surface(
                            onClick = { onUpdateGitHubCompiler { it.copy(buildVariant = variant) } },
                            shape = RoundedCornerShape(6.dp),
                            color = if (selected) obsidian.accentColor else obsidian.elevatedSurface,
                            border = BorderStroke(1.dp, if (selected) obsidian.accentColor else obsidian.borderColor),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("github_variant_$variant")
                        ) {
                            Text(
                                text = title,
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = if (selected) obsidian.onAccentColor else obsidian.inkPrimary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 9.dp)
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = gitHubCompiler.personalAccessToken,
                    onValueChange = { v -> onUpdateGitHubCompiler { it.copy(personalAccessToken = v) } },
                    label = { Text("GitHub Personal Access Token (Required for Dispatch)") },
                    placeholder = { Text("ghp_... or github_pat_...") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("github_pat_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onFetchGitHubRuns,
                        enabled = !gitHubCompiler.isLoading,
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, obsidian.borderColor),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("github_check_runs_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "Check Builds",
                            tint = obsidian.inkPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Check Builds",
                            fontFamily = SpaceGroteskFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = obsidian.inkPrimary
                        )
                    }

                    Button(
                        onClick = onTriggerGitHubCompile,
                        enabled = !gitHubCompiler.isLoading,
                        shape = RoundedCornerShape(6.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = obsidian.accentColor,
                            contentColor = obsidian.onAccentColor
                        ),
                        modifier = Modifier
                            .weight(1.2f)
                            .testTag("github_compile_apk_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = "Compile APK on GitHub",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Compile APK",
                            fontFamily = SpaceGroteskFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }

                // Compiler Status Box
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = obsidian.pageBackground,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (gitHubCompiler.isError) Color(0xFFE57373) else obsidian.borderColor
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = gitHubCompiler.lastResultMessage,
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 11.sp,
                            color = if (gitHubCompiler.isError) Color(0xFFE57373) else obsidian.inkPrimary
                        )

                        gitHubCompiler.recentRuns.forEach { run ->
                            HorizontalDivider(thickness = 0.5.dp, color = obsidian.borderColor)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${run.name} • ${run.headBranch}@${run.headShaShort}",
                                        fontFamily = PlusJakartaSansFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 11.sp,
                                        color = obsidian.inkPrimary
                                    )
                                    Text(
                                        text = run.createdAt,
                                        fontFamily = JetBrainsMonoFamily,
                                        fontSize = 9.sp,
                                        color = obsidian.inkSecondary
                                    )
                                }
                                Text(
                                    text = (run.conclusion.ifBlank { run.status }).uppercase(),
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    color = obsidian.accentColor
                                )
                            }
                        }
                    }
                }
            }
        }

        // CARD 6: QUICK SECTION JUMP PILLS (WITH TAB ICONS)
        ObsidianBlockContainer(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            elevated = false
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.SwipeVertical,
                        contentDescription = null,
                        tint = obsidian.accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Section Cycle Quick Jump & Tab Icons",
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = obsidian.inkPrimary
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AppSection.entries.forEach { sec ->
                        val active = sec == AppSection.SETTINGS
                        Surface(
                            onClick = { onJumpToSection(sec) },
                            shape = RoundedCornerShape(6.dp),
                            color = if (active) obsidian.accentColor else obsidian.elevatedSurface,
                            border = BorderStroke(1.dp, if (active) obsidian.accentColor else obsidian.borderColor),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_jump_${sec.name.lowercase()}")
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 2.dp)
                            ) {
                                Icon(
                                    imageVector = sec.tabIcon(),
                                    contentDescription = sec.displayTitle,
                                    tint = if (active) obsidian.onAccentColor else obsidian.inkPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = sec.verticalTitle,
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.sp,
                                    color = if (active) obsidian.onAccentColor else obsidian.inkPrimary,
                                    textAlign = TextAlign.Center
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
private fun ObsidianModeCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    bgColor: Color,
    textColor: Color,
    accentColor: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val obsidian = LocalObsidianTheme.current
    val shape = RoundedCornerShape(8.dp)

    Box(
        modifier = modifier
            .clip(shape)
            .background(bgColor)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) accentColor else obsidian.borderColor,
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(12.dp)
            .testTag(testTag)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = textColor,
                    modifier = Modifier.size(18.dp)
                )
                if (selected) {
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = accentColor
                    ) {
                        Text(
                            text = "ACTIVE",
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = textColor
            )
            Text(
                text = subtitle,
                fontFamily = JetBrainsMonoFamily,
                fontSize = 10.sp,
                color = textColor.copy(alpha = 0.72f)
            )
        }
    }
}
