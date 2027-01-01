package com.example.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RemoveCircleOutline
import androidx.compose.material.icons.rounded.RotateRight
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material.icons.rounded.ZoomOut
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.CameraMarker
import com.example.data.CctvProject
import com.example.presentation.components.CameraPlacementCanvas
import com.example.presentation.components.RoundedCard
import com.example.presentation.components.SegmentedPillTabs
import com.example.presentation.components.SmartGradientButton
import com.example.presentation.components.WavyBlueHeader
import com.example.presentation.viewmodel.AiPlanState
import com.example.presentation.viewmodel.AiViewModel
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.ActivePillBlue
import com.example.ui.theme.BackgroundIce
import com.example.ui.theme.BorderSoft
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorRedSoft
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.SecondaryNavy
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TabularNumberStyle
import com.example.ui.theme.TextSecondary

@Composable
fun FloorPlanScreen(
    project: CctvProject?,
    aiViewModel: AiViewModel,
    onBack: () -> Unit,
    onOpenSettings: () -> Unit,
    onSaveFloorPlan: (List<CameraMarker>, Int) -> Unit
) {
    val initialMarkers = remember(project?.id) {
        val decoded = project?.cameraMarkers?.mapNotNull { CameraMarker.decode(it) }.orEmpty()
        if (decoded.isNotEmpty()) decoded else CameraMarker.defaultFourCorner
    }

    var markers by remember(project?.id) { mutableStateOf(initialMarkers) }
    var selectedCamera by remember { mutableIntStateOf(0) }
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Denah, 1 = 3D, 2 = AI
    var zoomScale by remember { mutableFloatStateOf(1.0f) }

    val aiPlanState by aiViewModel.planState.collectAsStateWithLifecycle()
    val coveragePercent = remember(markers.size) {
        (68 + markers.size * 7 + if (markers.size >= 4) 2 else 0).coerceIn(40, 99)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundIce)
    ) {
        WavyBlueHeader(
            title = "Denah Proyek",
            onLeadingClick = onBack,
            trailingContent = {
                IconButton(onClick = onOpenSettings) {
                    Icon(Icons.Rounded.Settings, contentDescription = "Pengaturan", tint = Color.White)
                }
            }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.CenterHorizontally)
                .verticalScroll(rememberScrollState())
                .padding(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SegmentedPillTabs(
                options = listOf("Denah", "3D", "AI"),
                selectedIndex = selectedTab,
                onSelect = { idx ->
                    selectedTab = idx
                    if (idx == 2 && aiPlanState is AiPlanState.Idle) {
                        aiViewModel.requestFloorPlanRecommendation(
                            buildingType = project?.buildingType ?: "Rumah",
                            cameraCount = markers.size,
                            notes = project?.notes.orEmpty()
                        )
                    }
                }
            )

            if (selectedTab != 2) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(390.dp)
                ) {
                    CameraPlacementCanvas(
                        markers = markers,
                        selectedIndex = selectedCamera,
                        zoomScale = zoomScale,
                        is3dMode = selectedTab == 1,
                        onSelectCamera = { selectedCamera = it },
                        onMoveCamera = { idx, nx, ny ->
                            markers = markers.toMutableList().apply {
                                val old = this[idx]
                                this[idx] = old.copy(x = nx, y = ny)
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )

                    // Floating Vertical Toolbar on right edge matching mockup
                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = 8.dp)
                            .shadow(10.dp, RoundedCornerShape(22.dp), spotColor = SecondaryNavy.copy(alpha = 0.2f))
                            .clip(RoundedCornerShape(22.dp))
                            .background(SurfaceWhite.copy(alpha = 0.95f))
                            .border(1.dp, BorderSoft, RoundedCornerShape(22.dp))
                            .padding(vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        IconButton(onClick = { zoomScale = (zoomScale - 0.15f).coerceAtLeast(0.85f) }) {
                            Icon(Icons.Rounded.ZoomOut, contentDescription = "Perkecil", tint = SecondaryNavy, modifier = Modifier.size(20.dp))
                        }
                        IconButton(onClick = { zoomScale = (zoomScale + 0.15f).coerceAtMost(1.8f) }) {
                            Icon(Icons.Rounded.ZoomIn, contentDescription = "Perbesar", tint = SecondaryNavy, modifier = Modifier.size(20.dp))
                        }
                        IconButton(onClick = {
                            if (selectedCamera in markers.indices) {
                                markers = markers.toMutableList().apply {
                                    val old = this[selectedCamera]
                                    this[selectedCamera] = old.copy(angleDeg = (old.angleDeg + 45f) % 360f)
                                }
                            }
                        }) {
                            Icon(Icons.Rounded.RotateRight, contentDescription = "Putar Arah Kamera", tint = PrimaryBlue, modifier = Modifier.size(20.dp))
                        }
                        IconButton(onClick = {
                            if (markers.size < 16) {
                                val next = CameraMarker(
                                    x = (0.25f + (markers.size % 4) * 0.16f).coerceIn(0.1f, 0.9f),
                                    y = (0.25f + (markers.size / 4) * 0.16f).coerceIn(0.1f, 0.9f),
                                    angleDeg = (markers.size * 60f) % 360f,
                                    type = "Dome"
                                )
                                markers = markers + next
                                selectedCamera = markers.lastIndex
                            }
                        }) {
                            Icon(Icons.Rounded.AddCircleOutline, contentDescription = "Tambah Kamera", tint = PrimaryBlue, modifier = Modifier.size(20.dp))
                        }
                        IconButton(onClick = {
                            if (markers.size > 1 && selectedCamera in markers.indices) {
                                markers = markers.toMutableList().apply { removeAt(selectedCamera) }
                                selectedCamera = selectedCamera.coerceAtMost(markers.lastIndex)
                            }
                        }) {
                            Icon(Icons.Rounded.RemoveCircleOutline, contentDescription = "Hapus Kamera", tint = ErrorRed, modifier = Modifier.size(20.dp))
                        }
                    }
                }

                Text(
                    text = "Geser ikon kamera pada denah untuk memindahkan posisi, lalu gunakan ikon putar untuk mengatur sudut pandang.",
                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                )
            } else {
                // AI Recommendation Tab powered by Firebase AI Logic
                RoundedCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = AccentOrange)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Analisis Denah AI",
                            style = MaterialTheme.typography.titleMedium.copy(color = SecondaryNavy, fontWeight = FontWeight.Bold)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))

                    when (val state = aiPlanState) {
                        is AiPlanState.Loading -> {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                CircularProgressIndicator(color = PrimaryBlue)
                                Spacer(modifier = Modifier.height(12.dp))
                                Text("Menganalisis titik blind spot & kebutuhan kabel...", style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary))
                            }
                        }
                        is AiPlanState.Success -> {
                            val rec = state.data
                            Text(rec.summary, style = MaterialTheme.typography.bodyMedium.copy(color = SecondaryNavy))
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                AiStatBox("${rec.recommendedCameras} Unit", "Kamera", Modifier.weight(1f))
                                AiStatBox("${rec.estimatedCableMeters} m", "Kabel", Modifier.weight(1f))
                                AiStatBox("${rec.recommendedDvrChannel} Ch", "DVR", Modifier.weight(1f))
                                AiStatBox("${rec.recommendedHddTb} TB", "HDD", Modifier.weight(1f))
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Merek Rekomendasi: ${rec.recommendedBrand}",
                                style = MaterialTheme.typography.labelLarge.copy(color = PrimaryBlue)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            rec.placementTips.forEach { tip ->
                                Row(
                                    modifier = Modifier.padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(16.dp).padding(top = 2.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(tip, style = MaterialTheme.typography.bodyMedium.copy(color = SecondaryNavy))
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            SmartGradientButton(
                                text = "Analisis Ulang dengan AI",
                                icon = Icons.Rounded.AutoAwesome,
                                onClick = {
                                    aiViewModel.requestFloorPlanRecommendation(
                                        buildingType = project?.buildingType ?: "Rumah",
                                        cameraCount = markers.size,
                                        notes = project?.notes.orEmpty()
                                    )
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        is AiPlanState.Error -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(ErrorRedSoft)
                                    .padding(12.dp)
                            ) {
                                Text(state.message, color = ErrorRed, style = MaterialTheme.typography.bodySmall)
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            SmartGradientButton(
                                text = "Coba Analisis Lagi",
                                onClick = {
                                    aiViewModel.requestFloorPlanRecommendation(
                                        buildingType = project?.buildingType ?: "Rumah",
                                        cameraCount = markers.size,
                                        notes = project?.notes.orEmpty()
                                    )
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        AiPlanState.Idle -> {
                            SmartGradientButton(
                                text = "Jalankan Analisis Denah AI",
                                icon = Icons.Rounded.AutoAwesome,
                                onClick = {
                                    aiViewModel.requestFloorPlanRecommendation(
                                        buildingType = project?.buildingType ?: "Rumah",
                                        cameraCount = markers.size,
                                        notes = project?.notes.orEmpty()
                                    )
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            // Twin Stat Cards matching mockup
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                RoundedCard(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(ActivePillBlue),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Videocam, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "${markers.size} Kamera",
                            style = TabularNumberStyle.copy(
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = SecondaryNavy
                            )
                        )
                    }
                }

                RoundedCard(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Area Tercover", style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary))
                            Text(
                                text = "$coveragePercent%",
                                style = TabularNumberStyle.copy(
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SecondaryNavy
                                )
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(SuccessGreen),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }

            SmartGradientButton(
                text = "Simpan Denah",
                onClick = { onSaveFloorPlan(markers, coveragePercent) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("save_floor_plan_btn")
            )
        }
    }
}

@Composable
private fun AiStatBox(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(ActivePillBlue)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, style = TabularNumberStyle.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue))
        Text(label, style = MaterialTheme.typography.labelSmall.copy(color = SecondaryNavy))
    }
}
