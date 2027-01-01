package com.example.presentation.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Cable
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.Dvr
import androidx.compose.material.icons.rounded.SettingsInputComponent
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.formatRupiah
import com.example.data.recommendedDvrChannels
import com.example.presentation.components.RoundedCard
import com.example.presentation.components.SegmentedPillTabs
import com.example.presentation.components.SmartGradientButton
import com.example.presentation.components.WavyBlueHeader
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.ActivePillBlue
import com.example.ui.theme.BackgroundIce
import com.example.ui.theme.BottomSheetShape
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.SecondaryNavy
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TabularNumberStyle
import com.example.ui.theme.TextSecondary
import kotlin.math.ceil

private data class CalcTool(
    val id: String,
    val title: String,
    val subtitle: String,
    val group: String, // "Kabel" or "Perangkat"
    val icon: ImageVector,
    val tint: Color,
    val bg: Color
)

@Composable
fun SmartCalculatorScreen(
    onOpenAiAssistant: () -> Unit,
    onCreateProjectFromCalc: () -> Unit
) {
    val tabs = listOf("Semua", "Kabel", "Perangkat")
    var selectedTab by remember { mutableIntStateOf(0) }
    var activeTool by remember { mutableStateOf<CalcTool?>(null) }

    val tools = remember {
        listOf(
            CalcTool("cable", "Kalkulator Kabel", "Hitung panjang kabel & cadangan", "Kabel", Icons.Rounded.Cable, PrimaryBlue, ActivePillBlue),
            CalcTool("dvr", "DVR / NVR", "Rekomendasi channel ideal", "Perangkat", Icons.Rounded.Dvr, SecondaryNavy, Color(0xFFE7EDF5)),
            CalcTool("hdd", "Storage (HDD)", "Hitung kapasitas hari rekaman", "Perangkat", Icons.Rounded.Storage, Color(0xFF1D6CE0), ActivePillBlue),
            CalcTool("psu", "Power Supply", "Daya total kamera & Ampere", "Perangkat", Icons.Rounded.Bolt, AccentOrange, Color(0xFFFFF2E2)),
            CalcTool("conduit", "Conduit & Aksesoris", "Pipa, junction box & konektor", "Kabel", Icons.Rounded.SettingsInputComponent, Color(0xFF475569), Color(0xFFECF1F6)),
            CalcTool("labor", "Biaya Instalasi", "Jasa pemasangan & margin", "Kabel", Icons.Rounded.Construction, SuccessGreen, Color(0xFFE5F6EF))
        )
    }

    val filtered = when (selectedTab) {
        1 -> tools.filter { it.group == "Kabel" }
        2 -> tools.filter { it.group == "Perangkat" }
        else -> tools
    }

    val previewRobot = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_ai_robot)
    } else null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundIce)
    ) {
        WavyBlueHeader(
            title = "Smart Calculator",
            leadingIcon = null,
            bottomPadding = 20.dp
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SegmentedPillTabs(
                    options = tabs,
                    selectedIndex = selectedTab,
                    onSelect = { selectedTab = it }
                )
                Spacer(modifier = Modifier.height(6.dp))
            }

            items(filtered, key = { it.id }) { tool ->
                RoundedCard(
                    onClick = { activeTool = tool },
                    contentPadding = PaddingValues(14.dp),
                    modifier = Modifier.testTag("calc_tool_${tool.id}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(tool.bg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = tool.icon,
                                contentDescription = tool.title,
                                tint = tool.tint,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tool.title,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = SecondaryNavy,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = tool.subtitle,
                                style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Buka",
                            tint = PrimaryBlue
                        )
                    }
                }
            }

            // AI Assistant Banner matching Smart Calculator mockup
            item {
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(Color(0xFFCDE2FF), Color(0xFF8CBAF8))
                            )
                        )
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = R.drawable.img_ai_robot,
                            contentDescription = "AI Assistant Mascot",
                            placeholder = previewRobot,
                            error = previewRobot,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(78.dp)
                                .clip(RoundedCornerShape(20.dp))
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "AI Assistant",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    color = SecondaryNavy,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Rekomendasi terbaik\nuntuk proyek Anda",
                                style = MaterialTheme.typography.bodyMedium.copy(color = SecondaryNavy.copy(alpha = 0.8f))
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(SurfaceWhite),
                            contentAlignment = Alignment.Center
                        ) {
                            androidx.compose.material3.IconButton(
                                onClick = onOpenAiAssistant,
                                modifier = Modifier.testTag("calc_open_ai_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = "Buka AI Assistant",
                                    tint = PrimaryBlue
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (activeTool != null) {
        CalculatorDetailSheet(
            tool = activeTool!!,
            onDismiss = { activeTool = null },
            onApplyToNewProject = {
                activeTool = null
                onCreateProjectFromCalc()
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CalculatorDetailSheet(
    tool: CalcTool,
    onDismiss: () -> Unit,
    onApplyToNewProject: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var cameras by remember { mutableFloatStateOf(4f) }
    var avgDistance by remember { mutableFloatStateOf(22f) }
    var retentionDays by remember { mutableFloatStateOf(30f) }
    var bitrateMbps by remember { mutableFloatStateOf(2f) }
    var ratePerPoint by remember { mutableFloatStateOf(325000f) }

    val camInt = cameras.toInt().coerceAtLeast(1)
    val distInt = avgDistance.toInt()
    val cableTotal = ceil(camInt * distInt * 1.15).toInt()
    val rollsNeeded = ceil(cableTotal / 100.0).toInt()
    val dvrCh = recommendedDvrChannels(camInt)
    val gbPerDay = (bitrateMbps * 86400.0 / 8.0 / 1024.0) * camInt
    val tbNeeded = ceil((gbPerDay * retentionDays) / 1024.0).toInt().coerceAtLeast(1)
    val totalAmp = ceil(camInt * 1.2 * 1.25).toInt().coerceAtLeast(5)
    val conduitBars = ceil(cableTotal / 2.9).toInt()
    val laborTotal = (camInt * ratePerPoint.toLong())

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = BottomSheetShape,
        containerColor = SurfaceWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = tool.title,
                style = MaterialTheme.typography.headlineMedium.copy(color = SecondaryNavy, fontWeight = FontWeight.Bold)
            )
            Text(
                text = tool.subtitle,
                style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
            )

            // Common slider: Jumlah Kamera
            SliderControl(
                label = "Jumlah Kamera",
                valueText = "$camInt Unit",
                value = cameras,
                range = 1f..32f,
                onValueChange = { cameras = it }
            )

            when (tool.id) {
                "cable", "conduit" -> {
                    SliderControl(
                        label = "Rata-rata Jarak per Kamera",
                        valueText = "$distInt Meter",
                        value = avgDistance,
                        range = 5f..80f,
                        onValueChange = { avgDistance = it }
                    )
                }
                "hdd" -> {
                    SliderControl(
                        label = "Lama Rekaman",
                        valueText = "${retentionDays.toInt()} Hari",
                        value = retentionDays,
                        range = 7f..90f,
                        onValueChange = { retentionDays = it }
                    )
                    SliderControl(
                        label = "Bitrate per Kamera (H.265+)",
                        valueText = "${"%.1f".format(bitrateMbps)} Mbps",
                        value = bitrateMbps,
                        range = 1f..8f,
                        onValueChange = { bitrateMbps = it }
                    )
                }
                "labor" -> {
                    SliderControl(
                        label = "Tarif Jasa per Titik",
                        valueText = formatRupiah(ratePerPoint.toLong()),
                        value = ratePerPoint,
                        range = 150000f..750000f,
                        onValueChange = { ratePerPoint = it }
                    )
                }
            }

            // Result Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(ActivePillBlue)
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Hasil Perhitungan",
                        style = MaterialTheme.typography.labelLarge.copy(color = PrimaryBlue)
                    )
                    when (tool.id) {
                        "cable" -> {
                            Text("$cableTotal Meter (+15% safety)", style = TabularNumberStyle.copy(fontSize = 22.sp, fontWeight = FontWeight.Bold, color = SecondaryNavy))
                            Text("Kebutuhan: $rollsNeeded Roll (100m/roll) • Est. ${formatRupiah(cableTotal * 9500L)}", style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary))
                        }
                        "dvr" -> {
                            Text("XVR / NVR $dvrCh Channel", style = TabularNumberStyle.copy(fontSize = 22.sp, fontWeight = FontWeight.Bold, color = SecondaryNavy))
                            Text("Tersisa ${dvrCh - camInt} channel cadangan untuk ekspansi.", style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary))
                        }
                        "hdd" -> {
                            Text("HDD Surveillance $tbNeeded TB", style = TabularNumberStyle.copy(fontSize = 22.sp, fontWeight = FontWeight.Bold, color = SecondaryNavy))
                            Text("Konsumsi harian: ${"%.1f".format(gbPerDay)} GB/hari untuk $camInt kamera.", style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary))
                        }
                        "psu" -> {
                            Text("Power Supply 12V ${totalAmp}A", style = TabularNumberStyle.copy(fontSize = 22.sp, fontWeight = FontWeight.Bold, color = SecondaryNavy))
                            Text("Sudah termasuk headroom daya 25% untuk IR malam hari.", style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary))
                        }
                        "conduit" -> {
                            Text("$conduitBars Batang Pipa Conduit", style = TabularNumberStyle.copy(fontSize = 22.sp, fontWeight = FontWeight.Bold, color = SecondaryNavy))
                            Text("${camInt * 2} konektor BNC/DC • $camInt Junction Box IP65.", style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary))
                        }
                        else -> {
                            Text(formatRupiah(laborTotal), style = TabularNumberStyle.copy(fontSize = 22.sp, fontWeight = FontWeight.Bold, color = SecondaryNavy))
                            Text("Mencakup tarik kabel, pasang kamera, setting DVR & online HP.", style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            SmartGradientButton(
                text = "Gunakan untuk Proyek Baru",
                onClick = onApplyToNewProject,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(22.dp))
        }
    }
}

@Composable
private fun SliderControl(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.bodyMedium.copy(color = SecondaryNavy, fontWeight = FontWeight.Medium))
            Text(valueText, style = TabularNumberStyle.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue))
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = PrimaryBlue,
                activeTrackColor = PrimaryBlue,
                inactiveTrackColor = ActivePillBlue
            )
        )
    }
}
