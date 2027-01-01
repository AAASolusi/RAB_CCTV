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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.data.AaaSolusiGateClient
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.signOutUser
import com.example.presentation.components.RoundedCard
import com.example.presentation.components.SmartGradientButton
import com.example.presentation.components.SmartOutlineButton
import com.example.presentation.components.SmartTextField
import com.example.presentation.components.WavyBlueHeader
import com.example.ui.theme.ActivePillBlue
import com.example.ui.theme.BackgroundIce
import com.example.ui.theme.BorderSoft
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.SecondaryNavy
import com.example.ui.theme.TextSecondary
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

@Composable
fun AccountScreen(
    profileState: UiState<UserProfile?>,
    onOpenSettings: () -> Unit,
    onOpenCatalog: () -> Unit,
    onOpenTechnicians: () -> Unit,
    onOpenReports: () -> Unit,
    onCheckUpdate: () -> Unit,
    onSignedOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    val authUser = Firebase.auth.currentUser
    val profile = (profileState as? UiState.Success)?.data
    val displayName = profile?.displayName?.ifBlank { authUser?.displayName ?: "Teknisi CCTV" }
        ?: authUser?.displayName ?: "Teknisi CCTV"
    val companyName = profile?.companyName?.ifBlank { "Smart Security Indonesia" } ?: "Smart Security Indonesia"
    val email = authUser?.email ?: profile?.email.orEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundIce)
    ) {
        WavyBlueHeader(
            title = "Akun & Profil",
            leadingIcon = null,
            bottomPadding = 20.dp
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.CenterHorizontally)
                .verticalScroll(rememberScrollState())
                .padding(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Profile Card
            RoundedCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(ActivePillBlue),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Person, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(34.dp))
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(displayName, style = MaterialTheme.typography.titleLarge.copy(color = SecondaryNavy, fontWeight = FontWeight.Bold))
                        Text(companyName, style = MaterialTheme.typography.bodyMedium.copy(color = PrimaryBlue, fontWeight = FontWeight.Medium))
                        if (email.isNotBlank()) {
                            Text(email, style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
                        }
                    }
                }
            }

            // Menu List
            RoundedCard(contentPadding = PaddingValues(vertical = 4.dp, horizontal = 14.dp)) {
                AccountMenuRow("Pengaturan Perusahaan & Margin", Icons.Rounded.Settings, onOpenSettings)
                HorizontalDivider(color = BorderSoft)
                AccountMenuRow("Katalog Material Multi-Brand", Icons.Rounded.Inventory2, onOpenCatalog)
                HorizontalDivider(color = BorderSoft)
                AccountMenuRow("Tim Teknisi & Garansi", Icons.Rounded.Engineering, onOpenTechnicians)
                HorizontalDivider(color = BorderSoft)
                AccountMenuRow("Laporan & Statistik Proyek", Icons.Rounded.Assessment, onOpenReports)
                HorizontalDivider(color = BorderSoft)
                AccountMenuRow("Cek Pembaruan & Lisensi", Icons.Rounded.Refresh, onCheckUpdate)
            }

            RoundedCard {
                Text("Info Aplikasi", style = MaterialTheme.typography.titleSmall.copy(color = SecondaryNavy, fontWeight = FontWeight.Bold))
                Spacer(modifier = Modifier.height(6.dp))
                Text("RAB CCTV Smart v1.0", style = MaterialTheme.typography.bodyMedium.copy(color = PrimaryBlue))
                Text(
                    "Desain Premium Modern Blue White dengan Floating Capsule Navigation, Cloud Firestore Sync & Gemini AI Assistant.",
                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                )
            }

            SmartOutlineButton(
                text = "Keluar Akun",
                icon = Icons.AutoMirrored.Rounded.Logout,
                onClick = {
                    AaaSolusiGateClient.clearSavedSession(context)
                    signOutUser(credentialManager, scope, onSignedOut)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("logout_button")
            )
        }
    }
}

@Composable
private fun AccountMenuRow(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    androidx.compose.material3.Surface(
        onClick = onClick,
        color = Color.Transparent,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(38.dp).clip(CircleShape).background(ActivePillBlue),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge.copy(color = SecondaryNavy, fontWeight = FontWeight.Medium),
                modifier = Modifier.weight(1f)
            )
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = TextSecondary)
        }
    }
}

@Composable
fun SettingsScreen(
    profileState: UiState<UserProfile?>,
    onBack: () -> Unit,
    onSaveProfile: (displayName: String, companyName: String, phone: String, email: String, address: String, marginPercent: Long) -> Unit
) {
    val authUser = Firebase.auth.currentUser
    val existing = (profileState as? UiState.Success)?.data

    var displayName by remember(existing?.displayName) { mutableStateOf(existing?.displayName ?: authUser?.displayName ?: "Teknisi CCTV") }
    var companyName by remember(existing?.companyName) { mutableStateOf(existing?.companyName ?: "Smart Security Indonesia") }
    var phone by remember(existing?.phone) { mutableStateOf(existing?.phone.orEmpty()) }
    var email by remember(existing?.email) { mutableStateOf(existing?.email ?: authUser?.email.orEmpty()) }
    var address by remember(existing?.address) { mutableStateOf(existing?.address.orEmpty()) }
    var marginText by remember(existing?.defaultMarginPercent) { mutableStateOf((existing?.defaultMarginPercent ?: 20L).toString()) }

    Column(modifier = Modifier.fillMaxSize().background(BackgroundIce)) {
        WavyBlueHeader(title = "Pengaturan Quotation", onLeadingClick = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.CenterHorizontally)
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            RoundedCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Business, contentDescription = null, tint = PrimaryBlue)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Identitas Perusahaan / Vendor", style = MaterialTheme.typography.titleMedium.copy(color = SecondaryNavy, fontWeight = FontWeight.Bold))
                }
                Spacer(modifier = Modifier.height(12.dp))
                SmartTextField(displayName, { displayName = it }, "Nama Teknisi / Pemilik")
                Spacer(modifier = Modifier.height(10.dp))
                SmartTextField(companyName, { companyName = it }, "Nama Usaha / CV")
                Spacer(modifier = Modifier.height(10.dp))
                SmartTextField(phone, { phone = it }, "Nomor WhatsApp / Telp", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
                Spacer(modifier = Modifier.height(10.dp))
                SmartTextField(email, { email = it }, "Email Bisnis", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email))
                Spacer(modifier = Modifier.height(10.dp))
                SmartTextField(address, { address = it }, "Alamat Kantor", singleLine = false, maxLines = 3)
                Spacer(modifier = Modifier.height(10.dp))
                SmartTextField(
                    marginText,
                    { marginText = it.filter(Char::isDigit) },
                    "Margin Keuntungan Default RAB (%)",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }

            SmartGradientButton(
                text = "Simpan Pengaturan",
                onClick = {
                    val m = (marginText.toLongOrNull() ?: 20L).coerceIn(0L, 100L)
                    onSaveProfile(displayName, companyName, phone, email, address, m)
                    onBack()
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
