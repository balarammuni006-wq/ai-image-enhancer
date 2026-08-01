package com.example.ui.screens

import android.app.Activity
import android.content.Intent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Compare
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ads.AdManager
import com.example.domain.models.ImageFormat
import com.example.image.ImageUtils
import com.example.ui.theme.Blue400
import com.example.ui.theme.Blue500
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.ImmersiveBackground
import com.example.ui.theme.ImmersiveBorder
import com.example.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompareScreen(
    viewModel: MainViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity

    val originalBitmap by viewModel.originalBitmap.collectAsState()
    val enhancedBitmap by viewModel.enhancedBitmap.collectAsState()

    var sliderPosition by remember { mutableFloatStateOf(0.5f) }
    var scale by remember { mutableFloatStateOf(1f) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }

    Scaffold(
        containerColor = ImmersiveBackground,
        topBar = {
            TopAppBar(
                title = { Text("Before & After Compare", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = Color.White) },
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
                    Row(
                        modifier = Modifier.padding(end = 8.dp),
                        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(
                            onClick = {
                                if (activity != null) {
                                    AdManager.onImageSaved(activity) {
                                        viewModel.saveEnhancedImage(ImageFormat.JPEG) {}
                                    }
                                } else {
                                    viewModel.saveEnhancedImage(ImageFormat.JPEG) {}
                                }
                            },
                            modifier = Modifier
                                .size(38.dp)
                                .background(Color(0x0DFFFFFF), shape = RoundedCornerShape(12.dp))
                                .border(1.dp, ImmersiveBorder, RoundedCornerShape(12.dp))
                        ) {
                            Icon(imageVector = Icons.Default.Save, contentDescription = "Save", tint = Blue400)
                        }

                        IconButton(
                            onClick = {
                                enhancedBitmap?.let { bmp ->
                                    val tempFile = ImageUtils.saveBitmapToAppCache(context, bmp, "share_img")
                                    val shareUri = ImageUtils.getShareableUri(context, tempFile)
                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                        type = "image/*"
                                        putExtra(Intent.EXTRA_STREAM, shareUri)
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    context.startActivity(Intent.createChooser(intent, "Share Image via"))
                                }
                            },
                            modifier = Modifier
                                .size(38.dp)
                                .background(Color(0x0DFFFFFF), shape = RoundedCornerShape(12.dp))
                                .border(1.dp, ImmersiveBorder, RoundedCornerShape(12.dp))
                        ) {
                            Icon(imageVector = Icons.Default.Share, contentDescription = "Share", tint = Blue400)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ImmersiveBackground
                )
            )
        },
        bottomBar = {
            Surface(
                color = ImmersiveBackground.copy(alpha = 0.95f),
                border = androidx.compose.foundation.BorderStroke(1.dp, ImmersiveBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = {
                            if (activity != null) {
                                AdManager.onImageSaved(activity) {
                                    viewModel.saveEnhancedImage(ImageFormat.JPEG) {}
                                }
                            } else {
                                viewModel.saveEnhancedImage(ImageFormat.JPEG) {}
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Blue500),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Download,
                            contentDescription = "Download HD Image",
                            tint = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Download Enhanced HD Image",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(ImmersiveBackground)
        ) {
            val orig = originalBitmap
            val enh = enhancedBitmap

            if (orig != null && enh != null) {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .clipToBounds()
                        .pointerInput(Unit) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                scale = (scale * zoom).coerceIn(1f, 5f)
                                if (scale > 1f) {
                                    offsetX += pan.x
                                    offsetY += pan.y
                                } else {
                                    offsetX = 0f
                                    offsetY = 0f
                                }
                            }
                        }
                ) {
                    val containerWidth = constraints.maxWidth.toFloat()
                    val containerHeight = constraints.maxHeight.toFloat()
                    val splitX = containerWidth * sliderPosition

                    val origImage = remember(orig) { orig.asImageBitmap() }
                    val enhImage = remember(enh) { enh.asImageBitmap() }

                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer(
                                scaleX = scale,
                                scaleY = scale,
                                translationX = offsetX,
                                translationY = offsetY
                            )
                    ) {
                        // Draw Original on Left
                        clipPath(Path().apply {
                            addRect(Rect(0f, 0f, splitX, containerHeight))
                        }) {
                            drawImage(
                                image = origImage,
                                dstSize = androidx.compose.ui.unit.IntSize(containerWidth.toInt(), containerHeight.toInt())
                            )
                        }

                        // Draw Enhanced on Right
                        clipPath(Path().apply {
                            addRect(Rect(splitX, 0f, containerWidth, containerHeight))
                        }) {
                            drawImage(
                                image = enhImage,
                                dstSize = androidx.compose.ui.unit.IntSize(containerWidth.toInt(), containerHeight.toInt())
                            )
                        }

                        // Divider Line
                        drawLine(
                            color = Blue400,
                            start = Offset(splitX, 0f),
                            end = Offset(splitX, containerHeight),
                            strokeWidth = 6f
                        )
                    }

                    // Draggable Slider Handle
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(Unit) {
                                detectDragGestures { change, dragAmount ->
                                    change.consume()
                                    sliderPosition = (sliderPosition + dragAmount.x / containerWidth).coerceIn(0.05f, 0.95f)
                                }
                            }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .align(Alignment.CenterStart)
                                .graphicsLayer {
                                    translationX = splitX - 24.dp.toPx()
                                }
                                .background(Blue500, shape = CircleShape)
                                .border(1.5.dp, Color.White, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Compare,
                                contentDescription = "Drag Handle",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }

                // Top Labels for Before and After
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween
                ) {
                    LabelChip("BEFORE (Original)")
                    LabelChip("AFTER (AI Enhanced)")
                }
            } else {
                Text("Images not loaded", color = Color.White, modifier = Modifier.align(Alignment.Center))
            }
        }
    }
}

@Composable
fun LabelChip(text: String) {
    Surface(
        color = Color.Black.copy(alpha = 0.7f),
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(
            text = text,
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}
