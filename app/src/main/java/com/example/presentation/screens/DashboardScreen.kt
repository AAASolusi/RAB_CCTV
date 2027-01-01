package com.example.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.CctvProject
import com.example.data.NotificationItem
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.formatRupiah
import com.example.data.formatRupiahCompact
import com.example.presentation.components.EmptyStateView
import com.example.presentation.components.RoundedCard
import com.example.presentation.components.SmartGradientButton
import com.example.presentation.components.StatusBadge
import com.example.presentation.components.WavyBlueHeader
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.ActivePillBlue
import com.example.ui.theme.BackgroundIce
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.PrimaryBlueBright
import com.example.ui.theme.PrimaryBlueDark
import com.example.ui.theme.SecondaryNavy
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TabularNumberStyle
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun DashboardScreen(
    profileState: UiState<UserProfile?>,
    projectsState: UiState<List<CctvProject>>,
    notificationsState: UiState<List<NotificationItem>>,
    onOpenNewProject: () -> Unit,
    onOpenCalculator: () -> Unit,
    onOpenFloorPlan: () -> Unit,
    onOpenCatalog: () -> Unit,
    onOpenRab: () -> Unit,
    onOpenTechnicians: () -> Unit,
    onOpenReports: () -> Unit,
    onOpenAiAssistant: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenSettings: () -> Unit,
    onSelectProject: (String) -> Unit
) {
    val projects = (projectsState as? UiState.Success)?.data.orEmpty()
    val notifications = (notificationsState as? UiState.Success)?.data.orEmpty()
    val unreadCount = notifications.count { it.unread }
    val activeCount = projects.count { it.status == "ACTIVE" || it.status == "SURVEY" }
    val totalValue = projects.sumOf { it.totalCost }
    val profileName = (profileState as? UiState.Success)?.data?.displayName?.ifBlank { "Teknisi" } ?: "Teknisi"

    val previewHouse = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_hero_house)
    } else null

    val previewRobot = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_ai_robot)
    } else null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundIce)
    ) {
        WavyBlueHeader(
            title = "Dashboard",
            leadingIcon = Icons.Rounded.Menu,
            leadingContentDescription = "Pengaturan",
            onLeadingClick = onOpenSettings,
            bottomPadding = 20.dp,
            trailingContent = {
                Box(modifier = Modifier.padding(end = 4.dp)) {
                    IconButton(
                        onClick = onOpenNotifications,
                        modifier = Modifier.testTag("dashboard_notifications_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = "Notifikasi",
                            tint = Color.White
                        )
                    }
                    if (unreadCount > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = (-6).dp, y = 8.dp)
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(ErrorRed),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = unreadCount.coerceAtMost(9).toString(),
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Greeting
            item {
                Column {
                    Text(
                        text = "Halo, ${profileName.substringBefore(" ")} 👋",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            color = SecondaryNavy,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Mari wujudkan proyek CCTV terbaik hari ini",
                        style = MaterialTheme.typography.bodyLarge.copy(color = TextSecondary)
                    )
                }
            }

            // Big Blue KPI Card matching mockup
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(
                            elevation = 14.dp,
                            shape = RoundedCornerShape(22.dp),
                            spotColor = PrimaryBlue.copy(alpha = 0.35f)
                        )
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(PrimaryBlueDark, PrimaryBlue, PrimaryBlueBright)
                            )
                        )
                        .padding(vertical = 20.dp, horizontal = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        KpiMetric(
                            value = projects.size.toString(),
                            label = "Total Proyek",
                            modifier = Modifier.weight(1f)
                        )
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(42.dp)
                                .background(Color.White.copy(alpha = 0.25f))
                        )
                        KpiMetric(
                            value = activeCount.toString(),
                            label = "Aktif",
                            modifier = Modifier.weight(1f)
                        )
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(42.dp)
                                .background(Color.White.copy(alpha = 0.25f))
                        )
                        KpiMetric(
                            value = if (totalValue > 0L) formatRupiahCompact(totalValue) else "Rp 0",
                            label = "Nilai Proyek",
                            modifier = Modifier.weight(1.25f)
                        )
                    }
                }
            }

            // Primary CTA "+ Proyek Baru >"
            item {
                SmartGradientButton(
                    text = "Proyek Baru",
                    icon = Icons.Rounded.Add,
                    trailingIcon = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    onClick = onOpenNewProject,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dashboard_new_project_btn")
                )
            }

            // Hero Promo Banner with modern Indonesian house photo
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(152.dp)
                        .shadow(10.dp, RoundedCornerShape(22.dp), spotColor = SecondaryNavy.copy(alpha = 0.16f))
                        .clip(RoundedCornerShape(22.dp))
                        .clickable { onOpenCatalog() }
                ) {
                    AsyncImage(
                        model = R.drawable.img_hero_house,
                        contentDescription = "Inspirasi Instalasi CCTV Modern",
                        placeholder = previewHouse,
                        error = previewHouse,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        SecondaryNavy.copy(alpha = 0.85f),
                                        SecondaryNavy.copy(alpha = 0.35f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(AccentOrange)
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = "MULTI-BRAND",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Keamanan lebih baik\ndengan CCTV Smart",
                                color = Color.White,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    lineHeight = 22.sp
                                )
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color.White),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "Lihat Katalog",
                                tint = PrimaryBlue,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }

            // Menu Utama 3x2 Grid matching mockup
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Menu Utama",
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = SecondaryNavy,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onOpenReports() }
                            .padding(horizontal = 6.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Lihat Semua",
                            color = PrimaryBlue,
                            style = MaterialTheme.typography.labelLarge
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForwardIos,
                            contentDescription = null,
                            tint = PrimaryBlue,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        QuickMenuTile("Kalkulator", Icons.Rounded.Calculate, onOpenCalculator, Modifier.weight(1f))
                        QuickMenuTile("Denah", Icons.Rounded.Map, onOpenFloorPlan, Modifier.weight(1f))
                        QuickMenuTile("Material", Icons.Rounded.Inventory2, onOpenCatalog, Modifier.weight(1f))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        QuickMenuTile("RAB", Icons.Rounded.Description, onOpenRab, Modifier.weight(1f))
                        QuickMenuTile("Teknisi", Icons.Rounded.Engineering, onOpenTechnicians, Modifier.weight(1f))
                        QuickMenuTile("Laporan", Icons.Rounded.Assessment, onOpenReports, Modifier.weight(1f))
                    }
                }
            }

            // Quick AI Assistant Banner
            item {
                RoundedCard(
                    onClick = onOpenAiAssistant,
                    backgroundColor = ActivePillBlue,
                    borderColor = PrimaryBlue.copy(alpha = 0.2f),
                    contentPadding = PaddingValues(14.dp),
                    modifier = Modifier.testTag("dashboard_ai_card")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = R.drawable.img_ai_robot,
                            contentDescription = "AI Assistant CCTV",
                            placeholder = previewRobot,
                            error = previewRobot,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(58.dp)
                                .clip(RoundedCornerShape(16.dp))
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "AI Assistant",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = SecondaryNavy,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = AccentOrange,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = "Tanya rekomendasi kamera, kabel & RAB instan",
                                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(SurfaceWhite),
                            contentAlignment = Alignment.Center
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

            // Recent Projects Preview
            item {
                Text(
                    text = "Proyek Terbaru",
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = SecondaryNavy,
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            if (projects.isEmpty()) {
                item {
                    RoundedCard {
                        EmptyStateView(
                            icon = Icons.Rounded.Videocam,
                            title = "Belum ada proyek CCTV",
                            subtitle = "Buat proyek pertama Anda untuk mulai mengatur denah kamera & menghitung RAB otomatis.",
                            actionText = "Buat Proyek Pertama",
                            onAction = onOpenNewProject
                        )
                    }
                }
            } else {
                items(projects.take(3), key = { it.id }) { project ->
                    ProjectSummaryCard(
                        project = project,
                        onClick = { onSelectProject(project.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun KpiMetric(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            color = Color.White,
            style = TabularNumberStyle.copy(
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.85f),
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1
        )
    }
}

@Composable
private fun QuickMenuTile(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    RoundedCard(
        modifier = modifier,
        onClick = onClick,
        elevation = 6.dp,
        contentPadding = PaddingValues(vertical = 16.dp, horizontal = 8.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(ActivePillBlue),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = PrimaryBlue,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ProjectSummaryCard(
    project: CctvProject,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    RoundedCard(
        modifier = modifier.fillMaxWidth(),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(ActivePillBlue),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Videocam,
                    contentDescription = null,
                    tint = PrimaryBlue,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = project.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = SecondaryNavy,
                        fontWeight = FontWeight.SemiBold
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${project.clientName} • ${project.cameraCount} Kam ${project.brand}",
                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            StatusBadge(status = project.status)
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${project.buildingType} • ${project.location}",
                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = formatRupiah(project.totalCost),
                style = TabularNumberStyle.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryBlue
                )
            )
        }
    }
}
