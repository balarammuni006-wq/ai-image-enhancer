package com.example.ui.screens

import android.app.Activity
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Compare
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ads.AdManager
import com.example.domain.models.EnhancementOptions
import com.example.domain.models.ImageFormat
import com.example.image.ImageUtils
import com.example.ui.theme.Blue400
import com.example.ui.theme.Blue500
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.ImmersiveBackground
import com.example.ui.theme.ImmersiveBorder
import com.example.ui.theme.ImmersiveSurface
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.ProcessingState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    viewModel: MainViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToCompare: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity

    val workingBitmap by viewModel.workingBitmap.collectAsState()
    val enhancedBitmap by viewModel.enhancedBitmap.collectAsState()
    val processingState by viewModel.processingState.collectAsState()
    val options by viewModel.enhancementOptions.collectAsState()
    val isRewardUnlocked by viewModel.isRewardUnlocked.collectAsState()
    val toastMessage by viewModel.toastMessage.collectAsState()

    var showControlsSheet by remember { mutableStateOf(false) }
    var showRewardAdDialog by remember { mutableStateOf(false) }

    LaunchedEffect(toastMessage) {
        toastMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.clearToastMessage()
        }
    }

    LaunchedEffect(processingState, enhancedBitmap, isRewardUnlocked) {
        if (processingState is ProcessingState.Done && enhancedBitmap != null && isRewardUnlocked) {
            viewModel.resetProcessingState()
            onNavigateToCompare()
        }
    }

    val displayBitmap = if (isRewardUnlocked && enhancedBitmap != null) {
        enhancedBitmap
    } else {
        workingBitmap
    }

    val onAutoEnhanceClick = {
        if (!isRewardUnlocked) {
            showRewardAdDialog = true
        } else {
            viewModel.processEnhancement()
        }
    }

    Scaffold(
        containerColor = ImmersiveBackground,
        topBar = {
            TopAppBar(
                title = { Text("AI Studio Editor", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = Color.White) },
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
                actions = {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        IconButton(
                            onClick = { viewModel.rotateImage(90f) },
                            modifier = Modifier
                                .size(38.dp)
                                .background(Color(0x0DFFFFFF), shape = RoundedCornerShape(12.dp))
                                .border(1.dp, ImmersiveBorder, RoundedCornerShape(12.dp))
                        ) {
                            Icon(imageVector = Icons.Default.RotateRight, contentDescription = "Rotate", tint = Color.White)
                        }
                        IconButton(
                            onClick = { viewModel.flipImage(horizontal = true, vertical = false) },
                            modifier = Modifier
                                .size(38.dp)
                                .background(Color(0x0DFFFFFF), shape = RoundedCornerShape(12.dp))
                                .border(1.dp, ImmersiveBorder, RoundedCornerShape(12.dp))
                        ) {
                            Icon(imageVector = Icons.Default.Flip, contentDescription = "Flip", tint = Color.White)
                        }
                        IconButton(
                            onClick = { viewModel.resetImage() },
                            modifier = Modifier
                                .size(38.dp)
                                .background(Color(0x0DFFFFFF), shape = RoundedCornerShape(12.dp))
                                .border(1.dp, ImmersiveBorder, RoundedCornerShape(12.dp))
                        ) {
                            Icon(imageVector = Icons.Default.Refresh, contentDescription = "Reset", tint = Color.White)
                        }
                        if (isRewardUnlocked && enhancedBitmap != null) {
                            IconButton(
                                onClick = onNavigateToCompare,
                                modifier = Modifier
                                    .size(38.dp)
                                    .background(Color(0x0DFFFFFF), shape = RoundedCornerShape(12.dp))
                                    .border(1.dp, ImmersiveBorder, RoundedCornerShape(12.dp))
                            ) {
                                Icon(imageVector = Icons.Default.Compare, contentDescription = "Compare", tint = Blue400)
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ImmersiveBackground
                )
            )
        },
        bottomBar = {
            SurfaceToolbar(
                isUnlocked = isRewardUnlocked && enhancedBitmap != null,
                isEnhanced = enhancedBitmap != null,
                onAutoEnhanceClick = onAutoEnhanceClick,
                onSettingsClick = { showControlsSheet = true },
                onSaveClick = {
                    if (activity != null) {
                        AdManager.onImageSaved(activity) {
                            viewModel.saveEnhancedImage(ImageFormat.JPEG) {}
                        }
                    } else {
                        viewModel.saveEnhancedImage(ImageFormat.JPEG) {}
                    }
                },
                onShareClick = {
                    displayBitmap?.let { bmp ->
                        val tempFile = ImageUtils.saveBitmapToAppCache(context, bmp, "share_img")
                        val shareUri = ImageUtils.getShareableUri(context, tempFile)
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "image/*"
                            putExtra(Intent.EXTRA_STREAM, shareUri)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        context.startActivity(Intent.createChooser(intent, "Share Image via"))
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(ImmersiveBackground),
            contentAlignment = Alignment.Center
        ) {
            if (displayBitmap != null) {
                androidx.compose.foundation.Image(
                    bitmap = displayBitmap.asImageBitmap(),
                    contentDescription = "Editing Image",
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable {
                            if (enhancedBitmap == null) {
                                onAutoEnhanceClick()
                            }
                        },
                    contentScale = ContentScale.Fit
                )
            } else {
                Text("No image selected", color = Color.White)
            }

            // Prominent "Auto Enhance" Floating Action Overlay
            if (displayBitmap != null && enhancedBitmap == null && processingState !is ProcessingState.Processing) {
                Card(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 24.dp, start = 20.dp, end = 20.dp)
                        .fillMaxWidth(0.9f)
                        .clickable { onAutoEnhanceClick() },
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = ImmersiveSurface.copy(alpha = 0.95f)
                    ),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, Blue400)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(
                                        Brush.linearGradient(listOf(Blue500, CyanAccent)),
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = "Auto Enhance",
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column {
                                Text(
                                    text = "Auto Enhance Photo",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = Color.White
                                )
                                Text(
                                    text = "Watch Ad to Enhance & View Before/After",
                                    fontSize = 11.sp,
                                    color = Color(0xFF94A3B8)
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.Default.LockOpen,
                            contentDescription = "Unlock",
                            tint = Blue400,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Lock Badge overlay if enhanced but ad not watched
            if (enhancedBitmap != null && !isRewardUnlocked) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                        .background(
                            Color.Black.copy(alpha = 0.85f),
                            shape = RoundedCornerShape(20.dp)
                        )
                        .border(1.dp, ImmersiveBorder, RoundedCornerShape(20.dp))
                        .clickable { showRewardAdDialog = true }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Locked",
                            tint = CyanAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Tap to Unlock HD",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Loading Progress Overlay during background processing
            if (processingState is ProcessingState.Processing) {
                val state = processingState as ProcessingState.Processing
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.88f)),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = ImmersiveSurface
                        ),
                        border = androidx.compose.foundation.BorderStroke(1.5.dp, Blue400)
                    ) {
                        Column(
                            modifier = Modifier.padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(
                                color = Blue400,
                                modifier = Modifier.size(52.dp)
                            )
                            Spacer(modifier = Modifier.height(20.dp))
                            Text(
                                text = state.progressText,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Applying AI Auto Enhancement...",
                                fontSize = 12.sp,
                                color = Color(0xFF94A3B8)
                            )
                        }
                    }
                }
            }
        }
    }

    // Rewarded Ad Dialog prompt
    if (showRewardAdDialog) {
        AlertDialog(
            onDismissRequest = { showRewardAdDialog = false },
            containerColor = ImmersiveSurface,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = Blue400
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Auto Enhance & Unlock HD", color = Color.White)
                }
            },
            text = {
                Text("Watch a short sponsored ad to automatically enhance your photo in HD quality and open the Before & After comparison screen.", color = Color(0xFFCBD5E1))
            },
            confirmButton = {
                Button(
                    onClick = {
                        showRewardAdDialog = false
                        if (activity != null) {
                            AdManager.showRewardedInterstitial(activity) {
                                viewModel.unlockReward()
                                viewModel.processEnhancement()
                            }
                        } else {
                            viewModel.unlockReward()
                            viewModel.processEnhancement()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Blue500),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(imageVector = Icons.Default.LockOpen, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Watch Ad & Auto Enhance", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRewardAdDialog = false }) {
                    Text("Cancel", color = Color(0xFF94A3B8))
                }
            }
        )
    }

    // Enhancement Bottom Sheet
    if (showControlsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showControlsSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = ImmersiveSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                Text(
                    text = "Offline AI Enhancement Settings",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Presets
                Text(text = "Presets", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = Color.White)
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Auto", "Portrait", "Landscape", "Sharpen", "HDR").forEach { preset ->
                        FilterChip(
                            selected = false,
                            onClick = { viewModel.applyPreset(preset) },
                            label = { Text(preset, color = Color.White) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = Color(0x0DFFFFFF)
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = false,
                                borderColor = ImmersiveBorder
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Upscaling Factor
                Text(text = "Offline AI Upscale", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = Color.White)
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(1 to "1X", 2 to "2X HD", 4 to "4X Ultra", 8 to "8X Max").forEach { (factor, label) ->
                        FilterChip(
                            selected = options.upscaleFactor == factor,
                            onClick = { viewModel.updateEnhancementOptions(options.copy(upscaleFactor = factor)) },
                            label = { Text(label, color = if (options.upscaleFactor == factor) Color.White else Color(0xFF94A3B8)) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = if (options.upscaleFactor == factor) Blue500 else Color(0x0DFFFFFF)
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = options.upscaleFactor == factor,
                                borderColor = if (options.upscaleFactor == factor) Blue400 else ImmersiveBorder
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Sliders
                SliderItem("Strength", options.strength, 0f, 1f) { v ->
                    viewModel.updateEnhancementOptions(options.copy(strength = v))
                }
                SliderItem("Brightness", options.brightness, -50f, 50f) { v ->
                    viewModel.updateEnhancementOptions(options.copy(brightness = v))
                }
                SliderItem("Contrast", options.contrast, 0.5f, 2.0f) { v ->
                    viewModel.updateEnhancementOptions(options.copy(contrast = v))
                }
                SliderItem("Saturation", options.saturation, 0.0f, 2.0f) { v ->
                    viewModel.updateEnhancementOptions(options.copy(saturation = v))
                }
                SliderItem("Sharpness", options.sharpness, 0f, 1f) { v ->
                    viewModel.updateEnhancementOptions(options.copy(sharpness = v))
                }
                SliderItem("Noise Reduction", options.noiseReduction, 0f, 1f) { v ->
                    viewModel.updateEnhancementOptions(options.copy(noiseReduction = v))
                }
                SliderItem("Clarity", options.clarity, 0f, 1f) { v ->
                    viewModel.updateEnhancementOptions(options.copy(clarity = v))
                }
                SliderItem("White Balance", options.whiteBalance, -50f, 50f) { v ->
                    viewModel.updateEnhancementOptions(options.copy(whiteBalance = v))
                }
                SliderItem("Shadow Recovery", options.shadowRecovery, 0f, 1f) { v ->
                    viewModel.updateEnhancementOptions(options.copy(shadowRecovery = v))
                }
                SliderItem("Highlight Recovery", options.highlightRecovery, 0f, 1f) { v ->
                    viewModel.updateEnhancementOptions(options.copy(highlightRecovery = v))
                }
                SliderItem("Skin Smoothing", options.skinSmoothing, 0f, 1f) { v ->
                    viewModel.updateEnhancementOptions(options.copy(skinSmoothing = v))
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Apply Enhancement Button
                Button(
                    onClick = {
                        showControlsSheet = false
                        viewModel.processEnhancement()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Blue500),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Enhance Photo Now", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun SliderItem(
    label: String,
    value: Float,
    minValue: Float,
    maxValue: Float,
    onValueChange: (Float) -> Unit
) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, fontSize = 13.sp, color = Color.White)
            Text(text = "%.2f".format(value), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Blue400)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = minValue..maxValue,
            colors = SliderDefaults.colors(
                thumbColor = Blue400,
                activeTrackColor = Blue500,
                inactiveTrackColor = Color(0x1AFFFFFF)
            )
        )
    }
}

@Composable
fun SurfaceToolbar(
    isUnlocked: Boolean,
    isEnhanced: Boolean,
    onAutoEnhanceClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onSaveClick: () -> Unit,
    onShareClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = ImmersiveSurface
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, ImmersiveBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = onAutoEnhanceClick,
                colors = ButtonDefaults.buttonColors(containerColor = Blue500),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Auto Enhance", color = Color.White, fontWeight = FontWeight.Bold)
            }

            IconButton(
                onClick = onSettingsClick,
                modifier = Modifier
                    .size(40.dp)
                    .background(Color(0x0DFFFFFF), shape = RoundedCornerShape(12.dp))
                    .border(1.dp, ImmersiveBorder, RoundedCornerShape(12.dp))
            ) {
                Icon(
                    imageVector = Icons.Default.Tune,
                    contentDescription = "Manual Settings",
                    tint = Color.White
                )
            }

            IconButton(
                onClick = onSaveClick,
                enabled = isUnlocked,
                modifier = Modifier
                    .size(40.dp)
                    .background(if (isUnlocked) Color(0x0DFFFFFF) else Color.Transparent, shape = RoundedCornerShape(12.dp))
                    .border(1.dp, if (isUnlocked) ImmersiveBorder else Color.Transparent, RoundedCornerShape(12.dp))
            ) {
                Icon(
                    imageVector = Icons.Default.Save,
                    contentDescription = "Save",
                    tint = if (isUnlocked) Blue400 else Color(0xFF475569)
                )
            }

            IconButton(
                onClick = onShareClick,
                enabled = isUnlocked,
                modifier = Modifier
                    .size(40.dp)
                    .background(if (isUnlocked) Color(0x0DFFFFFF) else Color.Transparent, shape = RoundedCornerShape(12.dp))
                    .border(1.dp, if (isUnlocked) ImmersiveBorder else Color.Transparent, RoundedCornerShape(12.dp))
            ) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = "Share",
                    tint = if (isUnlocked) Blue400 else Color(0xFF475569)
                )
            }
        }
    }
}
