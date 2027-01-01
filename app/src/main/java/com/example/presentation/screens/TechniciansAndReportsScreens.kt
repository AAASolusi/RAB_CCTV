package com.example.presentation.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CctvProject
import com.example.data.NotificationItem
import com.example.data.TechnicianRecord
import com.example.data.UiState
import com.example.data.formatRupiah
import com.example.presentation.components.DonutBreakdownChart
import com.example.presentation.components.EmptyStateView
import com.example.presentation.components.RoundedCard
import com.example.presentation.components.SmartGradientButton
import com.example.presentation.components.SmartTextField
import com.example.presentation.components.StatusBadge
import com.example.presentation.components.WavyBlueHeader
import com.example.ui.theme.ActivePillBlue
import com.example.ui.theme.BackgroundIce
import com.example.ui.theme.BottomSheetShape
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.SecondaryNavy
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TabularNumberStyle
import com.example.ui.theme.TextSecondary

@Composable
fun TechniciansScreen(
    techniciansState: UiState<List<TechnicianRecord>>,
    onBack: () -> Unit,
    onAddTechnician: (name: String, role: String, phone: String, projectTitle: String, warrantyMonths: Long, status: String) -> Unit,
    onDeleteTechnician: (String) -> Unit
) {
    var showAdd by remember { mutableStateOf(false) }
    val list = (techniciansState as? UiState.Success)?.data.orEmpty()

    Column(modifier = Modifier.fillMaxSize().background(BackgroundIce)) {
        WavyBlueHeader(
            title = "Teknisi & Garansi",
            onLeadingClick = onBack,
            trailingContent = {
                IconButton(onClick = { showAdd = true }) {
                    Icon(Icons.Rounded.Add, contentDescription = "Tambah Teknisi", tint = Color.White)
                }
            }
        )

        if (list.isEmpty()) {
            EmptyStateView(
                icon = Icons.Rounded.Engineering,
                title = "Belum ada data teknisi",
                subtitle = "Catat penugasan teknisi dan masa garansi instalasi proyek Anda.",
                actionText = "Tambah Teknisi",
                onAction = { showAdd = true }
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().widthIn(max = 720.dp).align(Alignment.CenterHorizontally),
                contentPadding = PaddingValues(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(list, key = { it.id }) { tech ->
                    RoundedCard {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier.size(48.dp).clip(CircleShape).background(ActivePillBlue),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Engineering, contentDescription = null, tint = PrimaryBlue)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(tech.name, style = MaterialTheme.typography.titleMedium.copy(color = SecondaryNavy, fontWeight = FontWeight.Bold))
                                Text("${tech.role} • ${tech.phone.ifBlank { "-" }}", style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
                            }
                            StatusBadge(tech.status)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Garansi ${tech.warrantyMonths} bulan" + if (tech.activeProjectTitle.isNotBlank()) " • ${tech.activeProjectTitle}" else "",
                                    style = MaterialTheme.typography.bodySmall.copy(color = SecondaryNavy)
                                )
                            }
                            IconButton(onClick = { onDeleteTechnician(tech.id) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Hapus", tint = ErrorRed)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAdd) {
        AddTechnicianSheet(
            onDismiss = { showAdd = false },
            onSave = { n, r, p, pt, wm, st ->
                showAdd = false
                onAddTechnician(n, r, p, pt, wm, st)
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddTechnicianSheet(
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, Long, String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("Teknisi Instalasi") }
    var phone by remember { mutableStateOf("") }
    var projTitle by remember { mutableStateOf("") }
    var warranty by remember { mutableStateOf("12") }
    var status by remember { mutableStateOf("TERSEDIA") }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, shape = BottomSheetShape, containerColor = SurfaceWhite) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Tambah Teknisi / Garansi", style = MaterialTheme.typography.headlineMedium.copy(color = SecondaryNavy, fontWeight = FontWeight.Bold))
            SmartTextField(name, { name = it }, "Nama Teknisi")
            SmartTextField(role, { role = it }, "Peran / Keahlian")
            SmartTextField(phone, { phone = it }, "No. Telepon", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
            SmartTextField(projTitle, { projTitle = it }, "Proyek Ditugaskan (Opsional)")
            SmartTextField(warranty, { warranty = it.filter(Char::isDigit) }, "Masa Garansi (Bulan)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("TERSEDIA", "BERTUGAS", "GARANSI").forEach { st ->
                    FilterChip(selected = status == st, onClick = { status = st }, label = { Text(st) })
                }
            }
            SmartGradientButton(
                text = "Simpan Data",
                enabled = name.isNotBlank(),
                onClick = { onSave(name, role, phone, projTitle, (warranty.toLongOrNull() ?: 12L).coerceIn(0L, 60L), status) },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(22.dp))
        }
    }
}

@Composable
fun ReportsScreen(
    projectsState: UiState<List<CctvProject>>,
    onBack: () -> Unit
) {
    val projects = (projectsState as? UiState.Success)?.data.orEmpty()
    val totalEq = projects.sumOf { it.equipmentCost }
    val totalMat = projects.sumOf { it.materialCost }
    val totalSvc = projects.sumOf { it.serviceCost }
    val totalAll = totalEq + totalMat + totalSvc
    val totalCams = projects.sumOf { it.cameraCount }

    Column(modifier = Modifier.fillMaxSize().background(BackgroundIce)) {
        WavyBlueHeader(title = "Laporan & Statistik", onLeadingClick = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.CenterHorizontally)
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                RoundedCard(modifier = Modifier.weight(1f)) {
                    Text("Total Proyek", style = MaterialTheme.typography.labelMedium.copy(color = TextSecondary))
                    Text("${projects.size}", style = TabularNumberStyle.copy(fontSize = 26.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue))
                }
                RoundedCard(modifier = Modifier.weight(1f)) {
                    Text("Total Kamera", style = MaterialTheme.typography.labelMedium.copy(color = TextSecondary))
                    Text("$totalCams Unit", style = TabularNumberStyle.copy(fontSize = 26.sp, fontWeight = FontWeight.Bold, color = SecondaryNavy))
                }
            }

            RoundedCard {
                Text("Akumulasi Nilai RAB", style = MaterialTheme.typography.labelLarge.copy(color = TextSecondary))
                Spacer(modifier = Modifier.height(4.dp))
                Text(formatRupiah(totalAll), style = TabularNumberStyle.copy(fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = PrimaryBlue))
                Spacer(modifier = Modifier.height(16.dp))
                if (totalAll > 0L) {
                    DonutBreakdownChart(totalEq, totalMat, totalSvc)
                } else {
                    Text("Belum ada data proyek untuk ditampilkan.", style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary))
                }
            }

            RoundedCard {
                Text("Distribusi Merek Proyek", style = MaterialTheme.typography.titleMedium.copy(color = SecondaryNavy, fontWeight = FontWeight.Bold))
                Spacer(modifier = Modifier.height(10.dp))
                val grouped = projects.groupBy { it.brand }
                if (grouped.isEmpty()) {
                    Text("Belum ada proyek terdaftar.", style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary))
                } else {
                    grouped.forEach { (brand, list) ->
                        val ratio = list.size.toFloat() / projects.size.coerceAtLeast(1).toFloat()
                        Column(modifier = Modifier.padding(vertical = 6.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(brand, style = MaterialTheme.typography.bodyMedium.copy(color = SecondaryNavy, fontWeight = FontWeight.SemiBold))
                                Text("${list.size} proyek", style = TabularNumberStyle.copy(fontSize = 13.sp, color = PrimaryBlue))
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)).background(ActivePillBlue)) {
                                Box(modifier = Modifier.fillMaxWidth(ratio).height(8.dp).clip(RoundedCornerShape(50)).background(PrimaryBlue))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationsScreen(
    notificationsState: UiState<List<NotificationItem>>,
    onBack: () -> Unit,
    onMarkRead: (String) -> Unit
) {
    val list = (notificationsState as? UiState.Success)?.data.orEmpty()

    Column(modifier = Modifier.fillMaxSize().background(BackgroundIce)) {
        WavyBlueHeader(title = "Notifikasi", onLeadingClick = onBack)

        if (list.isEmpty()) {
            EmptyStateView(
                icon = Icons.Rounded.Notifications,
                title = "Belum ada notifikasi",
                subtitle = "Pembaruan proyek, RAB, dan jadwal garansi akan muncul di sini."
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().widthIn(max = 720.dp).align(Alignment.CenterHorizontally),
                contentPadding = PaddingValues(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(list, key = { it.id }) { notif ->
                    RoundedCard(
                        backgroundColor = if (notif.unread) ActivePillBlue.copy(alpha = 0.65f) else SurfaceWhite,
                        onClick = { if (notif.unread) onMarkRead(notif.id) }
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier.size(10.dp).clip(CircleShape)
                                    .background(if (notif.unread) PrimaryBlue else Color.Transparent)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(notif.title, style = MaterialTheme.typography.titleSmall.copy(color = SecondaryNavy, fontWeight = FontWeight.Bold))
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(notif.message, style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
                            }
                        }
                    }
                }
            }
        }
    }
}
