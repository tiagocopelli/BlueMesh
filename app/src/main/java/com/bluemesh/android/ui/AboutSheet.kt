package com.bluemesh.android.ui

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bluemesh.android.R
import com.bluemesh.android.hotspot.HotspotActivity
import com.bluemesh.android.nostr.PoWPreferenceManager
import com.bluemesh.android.net.ArtiTorManager
import com.bluemesh.android.ui.theme.BitchatFontFamily
import com.bluemesh.android.ui.theme.BitchatMotion
import com.bluemesh.android.ui.theme.LocalBitchatPalette

/**
 * Bottom sheet displaying app information, settings and debug tools
 */

private val LocalSheetHorizontalPadding = 20.dp
private val LocalSheetCardShape = RoundedCornerShape(16.dp)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutSheet(
    isPresented: Boolean,
    onDismiss: () -> Unit,
    onShowDebug: (() -> Unit)? = null
) {
    if (!isPresented) return

    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme
    val palette = LocalBitchatPalette.current
    
    val listState = rememberLazyListState()
    val isScrolled by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0
        }
    }
    val topBarAlpha by animateFloatAsState(
        targetValue = if (isScrolled) 0.95f else 0f,
        label = "topBarAlpha"
    )

    var selectedTab by remember { mutableStateOf(AboutTab.Info) }

    com.bluemesh.android.core.ui.component.sheet.BitchatBottomSheet(
        onDismissRequest = onDismiss
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(top = 80.dp, bottom = 24.dp)
            ) {
                // Header with Tabs
                item(key = "header") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = LocalSheetHorizontalPadding)
                    ) {
                        AboutHero(
                            versionName = "1.0",
                            modifier = Modifier.padding(bottom = 24.dp)
                        )

                        TabRow(
                            selectedTabIndex = selectedTab.ordinal,
                            containerColor = Color.Transparent,
                            contentColor = colorScheme.primary,
                            indicator = { tabPositions ->
                                if (selectedTab.ordinal < tabPositions.size) {
                                    TabRowDefaults.SecondaryIndicator(
                                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab.ordinal]),
                                        color = colorScheme.primary
                                    )
                                }
                            },
                            divider = {}
                        ) {
                            AboutTab.entries.forEach { tab ->
                                Tab(
                                    selected = selectedTab == tab,
                                    onClick = { selectedTab = tab },
                                    text = {
                                        Text(
                                            text = when(tab) {
                                                AboutTab.Info -> "Informações"
                                                AboutTab.Settings -> "Configurações"
                                            },
                                            fontFamily = BitchatFontFamily,
                                            fontWeight = if (selectedTab == tab) FontWeight.Bold else FontWeight.Normal
                                        )
                                    }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }

                if (selectedTab == AboutTab.Info) {
                    item(key = "info_mesh") {
                        AboutFeatureCard(
                            title = stringResource(R.string.about_offline_mesh_title),
                            description = stringResource(R.string.about_offline_mesh_desc),
                            icon = Icons.Filled.Bluetooth,
                            iconTint = Color(0xFF007AFF)
                        )
                    }

                    item(key = "info_e2e") {
                        AboutFeatureCard(
                            title = stringResource(R.string.about_e2e_title),
                            description = stringResource(R.string.about_e2e_desc),
                            icon = Icons.Filled.Lock,
                            iconTint = Color(0xFF34C759)
                        )
                    }
                    
                    item(key = "info_spacer") {
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                } else {
                    // Settings Tab
                    item(key = "theme") {
                        val themePref by com.bluemesh.android.ui.theme.ThemePreferenceManager.themeFlow.collectAsState()
                        
                        Column {
                            AboutSectionLabel(text = "Aparência")
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = LocalSheetHorizontalPadding),
                                color = colorScheme.surface,
                                shape = LocalSheetCardShape
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        ThemeChip(
                                            label = stringResource(R.string.about_system),
                                            selected = themePref.isSystem,
                                            onClick = { com.bluemesh.android.ui.theme.ThemePreferenceManager.set(context, com.bluemesh.android.ui.theme.ThemePreference.System) },
                                            modifier = Modifier.weight(1f)
                                        )
                                        ThemeChip(
                                            label = stringResource(R.string.about_light),
                                            selected = themePref.isLight,
                                            onClick = { com.bluemesh.android.ui.theme.ThemePreferenceManager.set(context, com.bluemesh.android.ui.theme.ThemePreference.Light) },
                                            modifier = Modifier.weight(1f)
                                        )
                                        ThemeChip(
                                            label = stringResource(R.string.about_dark),
                                            selected = themePref.isDark,
                                            onClick = { com.bluemesh.android.ui.theme.ThemePreferenceManager.set(context, com.bluemesh.android.ui.theme.ThemePreference.Dark) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item(key = "settings") {
                        var backgroundEnabled by remember { mutableStateOf(com.bluemesh.android.service.MeshServicePreferences.isBackgroundEnabled(true)) }
                        val isTorFeatureAvailable = remember { ArtiTorManager.getInstance().isTorAvailable() }

                        Column {
                            AboutSectionLabel(text = "Geral")
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = LocalSheetHorizontalPadding),
                                color = colorScheme.surface,
                                shape = LocalSheetCardShape
                            ) {
                                Column {
                                    // Background Mode Toggle
                                    SettingsToggleRow(
                                        icon = Icons.Filled.Bluetooth,
                                        title = stringResource(R.string.about_background_title),
                                        subtitle = stringResource(R.string.about_background_desc),
                                        checked = backgroundEnabled,
                                        onCheckedChange = { enabled ->
                                            backgroundEnabled = enabled
                                            com.bluemesh.android.service.MeshServicePreferences.setBackgroundEnabled(enabled)
                                            if (!enabled) {
                                                com.bluemesh.android.service.MeshForegroundService.stop(context)
                                            } else {
                                                com.bluemesh.android.service.MeshForegroundService.start(context)
                                            }
                                        }
                                    )

                                    HorizontalDivider(
                                        modifier = Modifier.padding(start = 56.dp),
                                        color = colorScheme.outline.copy(alpha = 0.12f)
                                    )

                                    // Prepare App for Sharing Row - MODIFIED: PHASE DE TESTES
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                Toast.makeText(context, "No momento o app não está disponível para download, estamos em fase de testes", Toast.LENGTH_LONG).show()
                                            }
                                            .padding(horizontal = 16.dp, vertical = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CloudDownload,
                                            contentDescription = null,
                                            tint = colorScheme.primary.copy(alpha = 0.5f),
                                            modifier = Modifier.size(22.dp)
                                        )

                                        Spacer(modifier = Modifier.width(14.dp))

                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text(
                                                text = "Compartilhamento Offline",
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Medium,
                                                color = colorScheme.onSurface
                                            )
                                            Text(
                                                text = "O download não está disponível nesta versão de testes",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = colorScheme.onSurface.copy(alpha = 0.6f),
                                                lineHeight = 16.sp
                                            )
                                        }
                                    }
                                }
                            }

                            // Tor unavailable hint
                            if (!isTorFeatureAvailable) {
                                Text(
                                    text = stringResource(R.string.tor_not_available_in_this_build),
                                    fontSize = 12.sp,
                                    fontFamily = BitchatFontFamily,
                                    color = palette.textTertiary,
                                    modifier = Modifier.padding(
                                        start = LocalSheetHorizontalPadding + 16.dp,
                                        top = 8.dp
                                    )
                                )
                            }
                        }
                    }
                }

                // Footer
                item(key = "footer") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                start = LocalSheetHorizontalPadding,
                                end = LocalSheetHorizontalPadding,
                                top = 24.dp
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (selectedTab == AboutTab.Settings && onShowDebug != null) {
                            TextButton(onClick = onShowDebug) {
                                Text(
                                    text = stringResource(R.string.about_debug_settings),
                                    fontSize = 13.sp,
                                    fontFamily = BitchatFontFamily,
                                    color = colorScheme.primary
                                )
                            }
                        }
                        Text(
                            text = stringResource(R.string.about_footer),
                            fontSize = 11.sp,
                            fontFamily = BitchatFontFamily,
                            color = palette.textTertiary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                    }
                }
            }

            // TopBar
            Box(
                modifier = Modifier
                    .align(androidx.compose.ui.Alignment.TopCenter)
                    .fillMaxWidth()
                    .height(64.dp)
                    .background(colorScheme.background.copy(alpha = topBarAlpha))
            ) {
                val dismiss = com.bluemesh.android.core.ui.component.sheet.LocalSheetDismiss.current
                IconButton(
                    onClick = { dismiss?.invoke() ?: onDismiss() },
                    modifier = Modifier
                        .align(androidx.compose.ui.Alignment.CenterEnd)
                        .padding(horizontal = 16.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Fechar",
                        tint = colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun AboutFeatureCard(
    title: String,
    description: String,
    icon: ImageVector,
    iconTint: Color
) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = LocalSheetHorizontalPadding, vertical = 6.dp),
        color = colorScheme.surface,
        shape = LocalSheetCardShape
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(24.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onSurface
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.onSurface.copy(alpha = 0.7f),
                    lineHeight = 18.sp
                )
            }
        }
    }
}

@Composable
private fun AboutSectionLabel(text: String) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(horizontal = LocalSheetHorizontalPadding + 16.dp, vertical = 12.dp),
        fontSize = 11.sp
    )
}

@Composable
private fun ThemeChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val palette = LocalBitchatPalette.current
    
    val containerColor by animateColorAsState(
        targetValue = if (selected) colorScheme.primary.copy(alpha = 0.15f) else palette.inputButton,
        animationSpec = tween(BitchatMotion.STANDARD_MS, easing = FastOutSlowInEasing),
        label = "chipContainer"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) colorScheme.primary else colorScheme.onSurfaceVariant,
        animationSpec = tween(BitchatMotion.STANDARD_MS, easing = FastOutSlowInEasing),
        label = "chipContent"
    )
    val borderColor = if (selected) colorScheme.primary.copy(alpha = 0.5f) else Color.Transparent

    Surface(
        onClick = onClick,
        modifier = modifier.height(38.dp),
        shape = RoundedCornerShape(10.dp),
        color = containerColor,
        contentColor = contentColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                fontFamily = BitchatFontFamily
            )
        }
    }
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean = true,
    statusIndicator: (@Composable () -> Unit)? = null
) {
    val colorScheme = MaterialTheme.colorScheme
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled) { onCheckedChange(!checked) }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .background(colorScheme.primary.copy(alpha = 0.1f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        }
        
        Spacer(modifier = Modifier.width(16.dp))
        
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (enabled) colorScheme.onSurface else colorScheme.onSurface.copy(alpha = 0.38f)
                )
                if (statusIndicator != null) {
                    Spacer(modifier = Modifier.width(8.dp))
                    statusIndicator()
                }
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = if (enabled) colorScheme.onSurface.copy(alpha = 0.6f) else colorScheme.onSurface.copy(alpha = 0.38f),
                lineHeight = 16.sp
            )
        }
        
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            colors = SwitchDefaults.colors(
                checkedThumbColor = colorScheme.primary,
                checkedTrackColor = colorScheme.primary.copy(alpha = 0.5f)
            )
        )
    }
}
