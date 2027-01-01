package com.example.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CctvProject
import com.example.data.DefaultCatalogData
import com.example.data.UiState
import com.example.data.formatRupiah
import com.example.presentation.components.EmptyStateView
import com.example.presentation.components.RoundedCard
import com.example.presentation.components.SmartGradientButton
import com.example.presentation.components.SmartOutlineButton
import com.example.presentation.components.SmartTextField
import com.example.presentation.components.StatusBadge
import com.example.presentation.components.WavyBlueHeader
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.ActivePillBlue
import com.example.ui.theme.BackgroundIce
import com.example.ui.theme.BottomSheetShape
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.SecondaryNavy
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TabularNumberStyle
import com.example.ui.theme.TextSecondary

@Composable
fun ProjectsScreen(
    projectsState: UiState<List<CctvProject>>,
    onOpenNewProject: () -> Unit,
    onSelectProject: (String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("SEMUA") }
    val filters = listOf("SEMUA", "ACTIVE", "SURVEY", "QUOTATION", "COMPLETED", "DRAFT")

    val allProjects = (projectsState as? UiState.Success)?.data.orEmpty()
    val filtered = allProjects.filter { p ->
        val matchesStatus = selectedFilter == "SEMUA" || p.status == selectedFilter
        val matchesSearch = searchQuery.isBlank() ||
            p.title.contains(searchQuery, ignoreCase = true) ||
            p.clientName.contains(searchQuery, ignoreCase = true) ||
            p.location.contains(searchQuery, ignoreCase = true)
        matchesStatus && matchesSearch
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundIce)
    ) {
        WavyBlueHeader(
            title = "Proyek & Pelanggan",
            leadingIcon = null,
            bottomPadding = 20.dp,
            trailingContent = {
                IconButton(
                    onClick = onOpenNewProject,
                    modifier = Modifier.testTag("projects_add_btn")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Tambah Proyek", tint = Color.White)
                }
            }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.CenterHorizontally)
        ) {
            Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)) {
                SmartTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = "Cari proyek atau pelanggan",
                    leadingIcon = Icons.Rounded.Search
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    filters.forEach { f ->
                        val label = when (f) {
                            "SEMUA" -> "Semua"
                            "ACTIVE" -> "Aktif"
                            "SURVEY" -> "Survey"
                            "QUOTATION" -> "Quotation"
                            "COMPLETED" -> "Selesai"
                            else -> "Draft"
                        }
                        FilterChip(
                            selected = selectedFilter == f,
                            onClick = { selectedFilter = f },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimaryBlue,
                                selectedLabelColor = Color.White,
                                containerColor = SurfaceWhite
                            )
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize().padding(bottom = 110.dp)) {
                    EmptyStateView(
                        icon = Icons.Rounded.Folder,
                        title = if (allProjects.isEmpty()) "Belum ada proyek tersimpan" else "Proyek tidak ditemukan",
                        subtitle = "Tambahkan data proyek & pelanggan untuk mulai membuat denah kamera dan RAB otomatis.",
                        actionText = "Tambah Proyek",
                        onAction = onOpenNewProject
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 18.dp, end = 18.dp, bottom = 120.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filtered, key = { it.id }) { project ->
                        ProjectSummaryCard(
                            project = project,
                            onClick = { onSelectProject(project.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ProjectDetailScreen(
    project: CctvProject?,
    onBack: () -> Unit,
    onOpenFloorPlan: () -> Unit,
    onOpenRab: () -> Unit,
    onOpenAi: () -> Unit,
    onChangeStatus: (String) -> Unit,
    onDelete: () -> Unit
) {
    var showDeleteDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundIce)
    ) {
        WavyBlueHeader(
            title = project?.title ?: "Detail Proyek",
            onLeadingClick = onBack,
            trailingContent = {
                if (project != null) {
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Hapus Proyek", tint = Color.White)
                    }
                }
            }
        )

        if (project == null) {
            EmptyStateView(
                icon = Icons.Rounded.Folder,
                title = "Proyek tidak ditemukan",
                subtitle = "Data proyek mungkin telah dihapus.",
                actionText = "Kembali",
                onAction = onBack
            )
            return@Column
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.CenterHorizontally)
                .verticalScroll(rememberScrollState())
                .padding(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            RoundedCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = project.title,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                color = SecondaryNavy,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${project.buildingType} • Merek ${project.brand}",
                            style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                        )
                    }
                    StatusBadge(status = project.status)
                }

                Spacer(modifier = Modifier.height(14.dp))
                DetailInfoRow(Icons.Rounded.Person, project.clientName)
                if (project.clientPhone.isNotBlank()) {
                    DetailInfoRow(Icons.Rounded.Phone, project.clientPhone)
                }
                DetailInfoRow(Icons.Rounded.LocationOn, project.location)
            }

            // Technical Spec Summary
            RoundedCard {
                Text(
                    text = "Spesifikasi Teknis & Estimasi",
                    style = MaterialTheme.typography.titleMedium.copy(color = SecondaryNavy, fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MiniStatTile("${project.cameraCount}", "Kamera", Modifier.weight(1f))
                    MiniStatTile("${project.cableMeters}m", "Kabel", Modifier.weight(1f))
                    MiniStatTile("${project.dvrChannel} Ch", "DVR/NVR", Modifier.weight(1f))
                    MiniStatTile("${project.hddTerabytes} TB", "HDD", Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Total Estimasi RAB", style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary))
                    Text(
                        text = formatRupiah(project.totalCost),
                        style = TabularNumberStyle.copy(
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryBlue
                        )
                    )
                }
            }

            // Status Switcher
            RoundedCard {
                Text(
                    text = "Ubah Status Proyek",
                    style = MaterialTheme.typography.titleMedium.copy(color = SecondaryNavy, fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DefaultCatalogData.projectStatuses.forEach { st ->
                        FilterChip(
                            selected = project.status == st,
                            onClick = { onChangeStatus(st) },
                            label = { Text(st) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimaryBlue,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }

            // Quick Actions
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SmartOutlineButton(
                    text = "Atur Denah",
                    icon = Icons.Rounded.Map,
                    onClick = onOpenFloorPlan,
                    modifier = Modifier.weight(1f)
                )
                SmartGradientButton(
                    text = "Lihat RAB",
                    icon = Icons.Rounded.Description,
                    onClick = onOpenRab,
                    modifier = Modifier.weight(1f)
                )
            }

            SmartGradientButton(
                text = "Konsultasi AI Assistant",
                icon = Icons.Rounded.AutoAwesome,
                useAccentOrange = true,
                onClick = onOpenAi,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (showDeleteDialog && project != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Hapus Proyek?") },
            text = { Text("Proyek \"${project.title}\" akan dihapus permanen dari cloud.") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    onDelete()
                }) {
                    Text("Hapus", color = ErrorRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun DetailInfoRow(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(
        modifier = Modifier.padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium.copy(color = SecondaryNavy))
    }
}

@Composable
private fun MiniStatTile(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(ActivePillBlue)
            .padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = TabularNumberStyle.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
        )
        Text(label, style = MaterialTheme.typography.labelSmall.copy(color = SecondaryNavy))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewProjectBottomSheet(
    onDismiss: () -> Unit,
    onCreate: (
        title: String,
        clientName: String,
        clientPhone: String,
        location: String,
        buildingType: String,
        brand: String,
        cameraCount: Int,
        cableMeters: Int,
        hddTb: Int,
        notes: String
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember { mutableStateOf("") }
    var clientName by remember { mutableStateOf("") }
    var clientPhone by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var buildingType by remember { mutableStateOf("Rumah") }
    var brand by remember { mutableStateOf("Dahua") }
    var camerasText by remember { mutableStateOf("4") }
    var cableText by remember { mutableStateOf("100") }
    var hddText by remember { mutableStateOf("1") }
    var notes by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = BottomSheetShape,
        containerColor = SurfaceWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Tambah Proyek CCTV Baru",
                style = MaterialTheme.typography.headlineMedium.copy(color = SecondaryNavy, fontWeight = FontWeight.Bold)
            )
            SmartTextField(title, { title = it }, "Nama Proyek", placeholder = "Contoh: CCTV Rumah Bpk Andi")
            SmartTextField(clientName, { clientName = it }, "Nama Pelanggan", placeholder = "Contoh: Andi Wijaya")
            SmartTextField(
                clientPhone,
                { clientPhone = it },
                "No. Telepon / WhatsApp",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
            )
            SmartTextField(location, { location = it }, "Alamat Lokasi", placeholder = "Contoh: Jakarta Selatan")

            Text("Tipe Bangunan", style = MaterialTheme.typography.labelLarge.copy(color = SecondaryNavy))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DefaultCatalogData.buildingTypes.forEach { bt ->
                    FilterChip(
                        selected = buildingType == bt,
                        onClick = { buildingType = bt },
                        label = { Text(bt) }
                    )
                }
            }

            Text("Merek Utama CCTV", style = MaterialTheme.typography.labelLarge.copy(color = SecondaryNavy))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DefaultCatalogData.brands.drop(1).forEach { br ->
                    FilterChip(
                        selected = brand == br,
                        onClick = { brand = br },
                        label = { Text(br) }
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SmartTextField(
                    camerasText,
                    { camerasText = it.filter(Char::isDigit) },
                    "Kamera",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                SmartTextField(
                    cableText,
                    { cableText = it.filter(Char::isDigit) },
                    "Kabel (m)",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                SmartTextField(
                    hddText,
                    { hddText = it.filter(Char::isDigit) },
                    "HDD (TB)",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
            }

            SmartTextField(
                notes,
                { notes = it },
                "Catatan Proyek (Opsional)",
                singleLine = false,
                maxLines = 3
            )

            Spacer(modifier = Modifier.height(4.dp))
            SmartGradientButton(
                text = "Simpan & Hitung RAB Otomatis",
                enabled = title.isNotBlank() && clientName.isNotBlank(),
                onClick = {
                    val cams = (camerasText.toIntOrNull() ?: 4).coerceIn(1, 128)
                    val cable = (cableText.toIntOrNull() ?: (cams * 25)).coerceIn(10, 10000)
                    val hdd = (hddText.toIntOrNull() ?: 1).coerceIn(1, 32)
                    onCreate(
                        title.trim(),
                        clientName.trim(),
                        clientPhone.trim(),
                        location.trim().ifBlank { "Indonesia" },
                        buildingType,
                        brand,
                        cams,
                        cable,
                        hdd,
                        notes.trim()
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("save_new_project_btn")
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
