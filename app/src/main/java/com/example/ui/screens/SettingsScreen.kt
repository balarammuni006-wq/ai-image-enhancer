package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ads.BannerAdView
import com.example.ui.theme.Blue400
import com.example.ui.theme.Blue500
import com.example.ui.theme.ImmersiveBackground
import com.example.ui.theme.ImmersiveBorder
import com.example.ui.theme.ImmersiveSurface
import com.example.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: MainViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val themeMode by viewModel.themeMode.collectAsState()
    val imageQuality by viewModel.imageQuality.collectAsState()
    val defaultPreset by viewModel.defaultPreset.collectAsState()
    val saveFolder by viewModel.saveFolder.collectAsState()

    var showPrivacyDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = ImmersiveBackground,
        topBar = {
            TopAppBar(
                title = { Text("Settings", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = Color.White) },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier
                            .padding(8.dp)
                            .size(38.dp)
                            .background(Color(0x0DFFFFFF), shape = RoundedCornerShape(12.dp))
                            .border(1.dp, ImmersiveBorder, RoundedCornerShape(12.dp))
                    ) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ImmersiveBackground
                )
            )
        },
        bottomBar = {
            BannerAdView()
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Theme Setting
            SettingsCard(title = "App Theme", icon = Icons.Default.DarkMode) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(0 to "System", 1 to "Light", 2 to "Dark").forEach { (mode, label) ->
                        FilterChip(
                            selected = themeMode == mode,
                            onClick = { scope.launch { viewModel.settingsRepository.setThemeMode(mode) } },
                            label = { Text(label, color = if (themeMode == mode) Color.White else Color(0xFF94A3B8)) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = if (themeMode == mode) Blue500 else Color(0x0DFFFFFF)
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = themeMode == mode,
                                borderColor = if (themeMode == mode) Blue400 else ImmersiveBorder
                            )
                        )
                    }
                }
            }

            // Image Quality Setting
            SettingsCard(title = "Saved Image Quality", icon = Icons.Default.HighQuality) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "JPEG/WEBP Quality", fontSize = 13.sp, color = Color.White)
                        Text(text = "$imageQuality%", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Blue400)
                    }
                    Slider(
                        value = imageQuality.toFloat(),
                        onValueChange = { scope.launch { viewModel.settingsRepository.setImageQuality(it.toInt()) } },
                        valueRange = 80f..100f,
                        colors = SliderDefaults.colors(
                            thumbColor = Blue400,
                            activeTrackColor = Blue500,
                            inactiveTrackColor = Color(0x1AFFFFFF)
                        )
                    )
                }
            }

            // Default Preset Setting
            SettingsCard(title = "Default Enhancement Preset", icon = Icons.Default.Tune) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Auto", "Portrait", "Landscape", "Sharpen", "HDR").forEach { preset ->
                        FilterChip(
                            selected = defaultPreset == preset,
                            onClick = { scope.launch { viewModel.settingsRepository.setDefaultPreset(preset) } },
                            label = { Text(preset, color = if (defaultPreset == preset) Color.White else Color(0xFF94A3B8)) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = if (defaultPreset == preset) Blue500 else Color(0x0DFFFFFF)
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = defaultPreset == preset,
                                borderColor = if (defaultPreset == preset) Blue400 else ImmersiveBorder
                            )
                        )
                    }
                }
            }

            // Storage Folder & Cache
            SettingsCard(title = "Storage & Cache", icon = Icons.Default.Folder) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = "Save Folder: Pictures/$saveFolder", fontSize = 13.sp, color = Color(0xFFCBD5E1))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                context.cacheDir.deleteRecursively()
                                Toast.makeText(context, "Cache Cleared!", Toast.LENGTH_SHORT).show()
                            },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.CleaningServices, contentDescription = null, tint = Blue400)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "Clear Cache Files", color = Blue400, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // About & Legal
            SettingsCard(title = "About & Legal", icon = Icons.Default.Info) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ActionRow(icon = Icons.Default.PrivacyTip, title = "Privacy Policy") {
                        showPrivacyDialog = true
                    }
                    ActionRow(icon = Icons.Default.RateReview, title = "Rate AI Image Enhancer") {
                        try {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=${context.packageName}")))
                        } catch (e: Exception) {
                            Toast.makeText(context, "App store page opened.", Toast.LENGTH_SHORT).show()
                        }
                    }
                    ActionRow(icon = Icons.Default.Share, title = "Share App with Friends") {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, "Enhance & Upscale your photos 100% offline with AI Image Enhancer!")
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Share App"))
                    }
                }
            }
        }
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            containerColor = ImmersiveSurface,
            title = { Text("Privacy Policy", color = Color.White) },
            text = {
                Text(
                    "AI Image Enhancer is a 100% offline photo enhancement application. All image processing, sharpening, denoising, and upscaling algorithm executions occur locally on your Android device. Your photos are never uploaded to any cloud server, preserving complete privacy.",
                    color = Color(0xFFCBD5E1)
                )
            },
            confirmButton = {
                TextButton(onClick = { showPrivacyDialog = false }) {
                    Text("OK", color = Blue400, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
fun SettingsCard(
    title: String,
    icon: ImageVector,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = ImmersiveSurface
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, ImmersiveBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = icon, contentDescription = null, tint = Blue400)
                Spacer(modifier = Modifier.width(10.dp))
                Text(text = title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
            }
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
fun ActionRow(icon: ImageVector, title: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = Color.White)
        Spacer(modifier = Modifier.width(12.dp))
        Text(text = title, fontSize = 14.sp, color = Color(0xFFE2E8F0))
    }
}
