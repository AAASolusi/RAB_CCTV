package com.example.presentation.screens

import android.content.Context
import android.content.Intent
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.CctvProject
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.buildRabBreakdown
import com.example.data.formatRupiah
import com.example.presentation.components.DonutBreakdownChart
import com.example.presentation.components.EmptyStateView
import com.example.presentation.components.RoundedCard
import com.example.presentation.components.SegmentedPillTabs
import com.example.presentation.components.SmartGradientButton
import com.example.presentation.components.SmartOutlineButton
import com.example.presentation.components.WavyBlueHeader
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.ActivePillBlue
import com.example.ui.theme.BackgroundIce
import com.example.ui.theme.BorderSoft
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.SecondaryNavy
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SurfaceSubtle
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TabularNumberStyle
import com.example.ui.theme.TextSecondary
import java.io.File
import java.io.FileOutputStream

@Composable
fun RabResultScreen(
    projectsState: UiState<List<CctvProject>>,
    selectedProjectId: String?,
    profileState: UiState<UserProfile?>,
    onSelectProject: (String) -> Unit,
    onOpenNewProject: () -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    val projects = (projectsState as? UiState.Success)?.data.orEmpty()
    val profile = (profileState as? UiState.Success)?.data
    val marginPercent = profile?.defaultMarginPercent?.toInt() ?: 0

    val activeProject = projects.firstOrNull { it.id == selectedProjectId } ?: projects.firstOrNull()
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Rincian, 1 = Grafik, 2 = Ringkasan

    val previewCamera = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_camera_dome)
    } else null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundIce)
    ) {
        WavyBlueHeader(
            title = "Hasil Perhitungan",
            leadingIcon = null,
            bottomPadding = 20.dp
        )

        if (activeProject == null) {
            Box(modifier = Modifier.fillMaxSize().padding(bottom = 110.dp)) {
                EmptyStateView(
                    icon = Icons.Rounded.Description,
                    title = "Belum ada dokumen RAB",
                    subtitle = "Buat proyek CCTV terlebih dahulu agar aplikasi dapat menghitung rincian perangkat, material, jasa & grafik biaya.",
                    actionText = "Buat Proyek Sekarang",
                    onAction = onOpenNewProject
                )
            }
            return@Column
        }

        val breakdown = remember(activeProject, marginPercent) {
            buildRabBreakdown(activeProject, marginPercent = marginPercent)
        }
        val eqCost = breakdown.filter { it.category == "Perangkat" }.sumOf { it.subtotal }
        val matCost = breakdown.filter { it.category == "Material" }.sumOf { it.subtotal }
        val svcCost = breakdown.filter { it.category == "Jasa" }.sumOf { it.subtotal }
        val grandTotal = eqCost + matCost + svcCost

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.CenterHorizontally)
                .verticalScroll(rememberScrollState())
                .padding(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Project switcher chips if user has multiple projects
            if (projects.size > 1) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    projects.forEach { proj ->
                        FilterChip(
                            selected = proj.id == activeProject.id,
                            onClick = { onSelectProject(proj.id) },
                            label = { Text(proj.title) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimaryBlue,
                                selectedLabelColor = Color.White,
                                containerColor = SurfaceWhite
                            )
                        )
                    }
                }
            }

            // Success Status Header matching mockup
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(SuccessGreen),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Estimasi Material\nSiap Digunakan",
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = SecondaryNavy,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 23.sp
                        )
                    )
                    Text(
                        text = "${activeProject.title} • ${activeProject.clientName}",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = AccentOrange,
                    modifier = Modifier.size(28.dp)
                )
            }

            SegmentedPillTabs(
                options = listOf("Rincian", "Grafik", "Ringkasan"),
                selectedIndex = selectedTab,
                onSelect = { selectedTab = it }
            )

            // Total Biaya Hero Card matching mockup
            RoundedCard(
                backgroundColor = SurfaceSubtle.copy(alpha = 0.7f),
                borderColor = BorderSoft,
                contentPadding = PaddingValues(vertical = 18.dp, horizontal = 16.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Total Biaya" + if (marginPercent > 0) " (inc. margin $marginPercent%)" else "",
                        style = MaterialTheme.typography.titleSmall.copy(color = SecondaryNavy, fontWeight = FontWeight.Medium)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = formatRupiah(grandTotal),
                        style = TabularNumberStyle.copy(
                            fontSize = 30.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = PrimaryBlue
                        )
                    )
                }
            }

            when (selectedTab) {
                0 -> {
                    // Donut chart + Compact Detail Kebutuhan
                    RoundedCard {
                        DonutBreakdownChart(
                            equipmentCost = eqCost,
                            materialCost = matCost,
                            serviceCost = svcCost
                        )
                    }

                    Text(
                        text = "Detail Kebutuhan",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = SecondaryNavy,
                            fontWeight = FontWeight.Bold
                        )
                    )

                    RoundedCard(contentPadding = PaddingValues(vertical = 8.dp, horizontal = 14.dp)) {
                        breakdown.forEachIndexed { idx, item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (idx == 0) {
                                    AsyncImage(
                                        model = R.drawable.img_camera_dome,
                                        contentDescription = item.name,
                                        placeholder = previewCamera,
                                        error = previewCamera,
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier
                                            .size(46.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Color.White)
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(46.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(ActivePillBlue),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = item.category.take(3).uppercase(),
                                            color = PrimaryBlue,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.name,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            color = SecondaryNavy,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    Text(
                                        text = "${item.qty} ${item.unit} • ${item.spec}",
                                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                                    )
                                }
                                Text(
                                    text = formatRupiah(item.subtotal),
                                    style = TabularNumberStyle.copy(
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SecondaryNavy
                                    )
                                )
                            }
                            if (idx != breakdown.lastIndex) {
                                HorizontalDivider(color = BorderSoft)
                            }
                        }
                    }
                }
                1 -> {
                    RoundedCard {
                        Text("Distribusi Biaya Proyek", style = MaterialTheme.typography.titleMedium.copy(color = SecondaryNavy, fontWeight = FontWeight.Bold))
                        Spacer(modifier = Modifier.height(14.dp))
                        DonutBreakdownChart(eqCost, matCost, svcCost)
                        Spacer(modifier = Modifier.height(18.dp))
                        CostRow("Total Perangkat", eqCost, PrimaryBlue)
                        Spacer(modifier = Modifier.height(8.dp))
                        CostRow("Total Material & Kabel", matCost, AccentOrange)
                        Spacer(modifier = Modifier.height(8.dp))
                        CostRow("Total Jasa Instalasi", svcCost, SuccessGreen)
                    }
                }
                else -> {
                    RoundedCard {
                        Text("Ringkasan Penawaran (Quotation)", style = MaterialTheme.typography.titleMedium.copy(color = SecondaryNavy, fontWeight = FontWeight.Bold))
                        Spacer(modifier = Modifier.height(10.dp))
                        SummaryMetaRow("Vendor / Perusahaan", profile?.companyName?.ifBlank { "RAB CCTV Smart" } ?: "RAB CCTV Smart")
                        SummaryMetaRow("Pelanggan", activeProject.clientName)
                        SummaryMetaRow("Lokasi", activeProject.location)
                        SummaryMetaRow("Tipe Bangunan", activeProject.buildingType)
                        SummaryMetaRow("Merek Sistem", activeProject.brand)
                        SummaryMetaRow("Jumlah Titik", "${activeProject.cameraCount} Kamera")
                        SummaryMetaRow("Estimasi Kabel", "${activeProject.cableMeters} Meter")
                        SummaryMetaRow("Area Tercover Denah", "${activeProject.coveragePercent}%")
                        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = BorderSoft)
                        SummaryMetaRow("Total Penawaran", formatRupiah(grandTotal), boldBlue = true)
                    }
                }
            }

            // Bottom Action Buttons matching mockup ("Export PDF" & "Bagikan")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SmartOutlineButton(
                    text = "Export PDF",
                    icon = Icons.Rounded.PictureAsPdf,
                    onClick = {
                        val saved = exportRabPdf(context, activeProject, breakdown, grandTotal, profile?.companyName ?: "RAB CCTV Smart")
                        onNotify(saved)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("export_pdf_btn")
                )
                SmartGradientButton(
                    text = "Bagikan",
                    icon = Icons.Rounded.Share,
                    onClick = {
                        val text = buildString {
                            appendLine("QUOTATION RAB CCTV SMART")
                            appendLine("Proyek: ${activeProject.title}")
                            appendLine("Pelanggan: ${activeProject.clientName}")
                            appendLine("Lokasi: ${activeProject.location}")
                            appendLine("Merek: ${activeProject.brand} (${activeProject.cameraCount} Kamera)")
                            appendLine("------------------------")
                            breakdown.forEach {
                                appendLine("- ${it.name} (${it.qty} ${it.unit}): ${formatRupiah(it.subtotal)}")
                            }
                            appendLine("------------------------")
                            appendLine("TOTAL: ${formatRupiah(grandTotal)}")
                        }
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "RAB ${activeProject.title}")
                            putExtra(Intent.EXTRA_TEXT, text)
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Bagikan RAB"))
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("share_rab_btn")
                )
            }
        }
    }
}

@Composable
private fun CostRow(label: String, amount: Long, color: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium.copy(color = SecondaryNavy))
        Text(formatRupiah(amount), style = TabularNumberStyle.copy(fontWeight = FontWeight.Bold, color = color))
    }
}

@Composable
private fun SummaryMetaRow(label: String, value: String, boldBlue: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary))
        Text(
            value,
            style = TabularNumberStyle.copy(
                fontWeight = if (boldBlue) FontWeight.ExtraBold else FontWeight.SemiBold,
                color = if (boldBlue) PrimaryBlue else SecondaryNavy,
                fontSize = if (boldBlue) 16.sp else 13.sp
            )
        )
    }
}

private fun exportRabPdf(
    context: Context,
    project: CctvProject,
    items: List<com.example.data.RabLineItem>,
    grandTotal: Long,
    companyName: String
): String {
    return try {
        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = doc.startPage(pageInfo)
        val canvas = page.canvas

        val titlePaint = Paint().apply { textSize = 20f; isFakeBoldText = true; color = android.graphics.Color.rgb(14, 47, 87) }
        val bluePaint = Paint().apply { textSize = 14f; isFakeBoldText = true; color = android.graphics.Color.rgb(23, 105, 210) }
        val bodyPaint = Paint().apply { textSize = 11f; color = android.graphics.Color.rgb(21, 43, 70) }
        val boldPaint = Paint().apply { textSize = 12f; isFakeBoldText = true; color = android.graphics.Color.rgb(21, 43, 70) }

        var y = 52f
        canvas.drawText("QUOTATION / RAB CCTV SMART", 40f, y, titlePaint)
        y += 22f
        canvas.drawText(companyName, 40f, y, bluePaint)
        y += 28f
        canvas.drawText("Proyek: ${project.title}", 40f, y, boldPaint); y += 18f
        canvas.drawText("Pelanggan: ${project.clientName} | Lokasi: ${project.location}", 40f, y, bodyPaint); y += 18f
        canvas.drawText("Sistem: ${project.brand} • ${project.cameraCount} Kamera • ${project.cableMeters}m Kabel • HDD ${project.hddTerabytes}TB", 40f, y, bodyPaint)
        y += 28f
        canvas.drawLine(40f, y, 555f, y, bodyPaint)
        y += 20f

        canvas.drawText("Item Pekerjaan / Material", 40f, y, boldPaint)
        canvas.drawText("Qty", 360f, y, boldPaint)
        canvas.drawText("Subtotal", 455f, y, boldPaint)
        y += 14f
        canvas.drawLine(40f, y, 555f, y, bodyPaint)
        y += 20f

        items.forEach { line ->
            canvas.drawText(line.name.take(44), 40f, y, bodyPaint)
            canvas.drawText("${line.qty} ${line.unit}", 360f, y, bodyPaint)
            canvas.drawText(formatRupiah(line.subtotal), 455f, y, bodyPaint)
            y += 20f
        }
        y += 10f
        canvas.drawLine(40f, y, 555f, y, boldPaint)
        y += 26f
        canvas.drawText("TOTAL PENAWARAN", 40f, y, titlePaint)
        canvas.drawText(formatRupiah(grandTotal), 410f, y, bluePaint)

        doc.finishPage(page)
        val outDir = File(context.cacheDir, "rab_exports").apply { mkdirs() }
        val safeName = project.title.replace(Regex("[^a-zA-Z0-9_]"), "_").take(28)
        val pdfFile = File(outDir, "RAB_${safeName}.pdf")
        FileOutputStream(pdfFile).use { doc.writeTo(it) }
        doc.close()
        "PDF berhasil dibuat: ${pdfFile.name}"
    } catch (e: Exception) {
        "Gagal membuat PDF: ${e.localizedMessage}"
    }
}
