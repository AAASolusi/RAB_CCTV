package com.example.presentation.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AaaSolusiGateClient
import com.example.data.GateActionResult
import com.example.data.GateConfig
import com.example.data.GateUpdateInfo
import com.example.data.onGoogleSignInClicked
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private data class GateThemePalette(
    val bgTop: Color,
    val bgBottom: Color,
    val cardBg: Color,
    val boxBg: Color,
    val border: Color,
    val textPrimary: Color,
    val textMuted: Color,
    val accent: Color,
    val btnStart: Color,
    val btnEnd: Color,
    val errorText: Color,
    val errorBg: Color,
    val errorBorder: Color,
    val warnText: Color,
    val warnBg: Color,
    val warnBorder: Color,
    val successText: Color,
    val successBg: Color,
    val successBorder: Color,
    val cardRadius: Dp,
    val boxRadius: Dp,
    val btnRadius: Dp,
    val secRadius: Dp,
    val chipRadius: Dp,
    val isGlass: Boolean,
    val isLight: Boolean
)

private fun resolveGatePalette(cfg: GateConfig, forceAccent: Boolean = false): GateThemePalette {
    val preset = cfg.themePreset.uppercase()
    val light = preset == "LIGHT_CLEAN"
    val crimson = preset == "CRIMSON_PRO"
    val emerald = preset == "EMERALD"
    val glass = cfg.isGlass

    val bgTop = when {
        light -> Color(0xFFDBEAFE)
        crimson -> Color(0xFF4C111B)
        emerald -> Color(0xFF064E3B)
        else -> Color(0xFF12284A)
    }
    val bgBottom = when {
        light -> Color(0xFFF1F5F9)
        crimson -> Color(0xFF0E0A12)
        emerald -> Color(0xFF080F0E)
        else -> Color(0xFF070C16)
    }
    val cardBg = if (glass) {
        when {
            light -> Color(0xD9FFFFFF)
            crimson -> Color(0xBF141118)
            emerald -> Color(0xBF0E1716)
            else -> Color(0xBF111827)
        }
    } else {
        when {
            light -> Color.White
            crimson -> Color(0xFF141118)
            emerald -> Color(0xFF0E1716)
            else -> Color(0xFF111827)
        }
    }
    val boxBg = if (glass) {
        when {
            light -> Color(0xCCF1F5F9)
            crimson -> Color(0xB21E1722)
            emerald -> Color(0xB2142422)
            else -> Color(0xB20B1120)
        }
    } else {
        when {
            light -> Color(0xFFF1F5F9)
            crimson -> Color(0xFF1E1722)
            emerald -> Color(0xFF142422)
            else -> Color(0xFF0B1120)
        }
    }
    val border = if (glass) {
        if (light) Color(0xE6FFFFFF) else Color(0x33FFFFFF)
    } else {
        when {
            light -> Color(0xFFCBD5E1)
            crimson -> Color(0xFF3E2430)
            emerald -> Color(0xFF21423C)
            else -> Color(0xFF24344D)
        }
    }
    val textPrimary = if (light) Color(0xFF0F172A) else Color(0xFFF1F5F9)
    val textMuted = if (light) Color(0xFF64748B) else Color(0xFF94A3B8)
    val accent = when {
        light -> Color(0xFF0284C7)
        crimson -> Color(0xFFFB7185)
        emerald -> Color(0xFF34D399)
        else -> Color(0xFF22D3EE)
    }
    val btnStart = when {
        forceAccent || crimson -> Color(0xFFDC2626)
        emerald -> Color(0xFF059669)
        else -> Color(0xFF2563EB)
    }
    val btnEnd = when {
        forceAccent || crimson -> Color(0xFFF43F5E)
        emerald -> Color(0xFF10B981)
        light -> Color(0xFF0284C7)
        else -> Color(0xFF0EA5E9)
    }

    return GateThemePalette(
        bgTop = bgTop,
        bgBottom = bgBottom,
        cardBg = cardBg,
        boxBg = boxBg,
        border = border,
        textPrimary = textPrimary,
        textMuted = textMuted,
        accent = accent,
        btnStart = btnStart,
        btnEnd = btnEnd,
        errorText = if (light) Color(0xFFE11D48) else Color(0xFFFB7185),
        errorBg = Color(0x28F43F5E),
        errorBorder = Color(0x88F43F5E),
        warnText = if (light) Color(0xFFB45309) else Color(0xFFF59E0B),
        warnBg = Color(0x28F59E0B),
        warnBorder = Color(0x88F59E0B),
        successText = if (light) Color(0xFF047857) else Color(0xFF34D399),
        successBg = Color(0x2810B981),
        successBorder = Color(0xFF10B981),
        cardRadius = if (glass) 30.dp else 24.dp,
        boxRadius = if (glass) 22.dp else 14.dp,
        btnRadius = if (glass) 26.dp else 14.dp,
        secRadius = if (glass) 24.dp else 12.dp,
        chipRadius = if (glass) 20.dp else 12.dp,
        isGlass = glass,
        isLight = light
    )
}

@Composable
private fun GateLogoBox(
    logoUrl: String,
    palette: GateThemePalette
) {
    val validUrl = remember(logoUrl) {
        if (AaaSolusiGateClient.isValidHttpsUrl(logoUrl)) logoUrl.trim() else null
    }
    Box(
        modifier = Modifier
            .size(76.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(palette.boxBg)
            .border(1.dp, palette.border, RoundedCornerShape(20.dp))
            .padding(10.dp),
        contentAlignment = Alignment.Center
    ) {
        if (validUrl != null) {
            AsyncImage(
                model = validUrl,
                contentDescription = "Logo Aplikasi",
                placeholder = painterResource(R.drawable.img_launcher_art),
                error = painterResource(R.drawable.img_launcher_art),
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(14.dp))
            )
        } else {
            Image(
                painter = painterResource(R.drawable.img_launcher_art),
                contentDescription = "Logo RAB CCTV Smart",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(14.dp))
            )
        }
    }
}

@Composable
private fun GateBadgePill(
    text: String,
    color: Color,
    palette: GateThemePalette
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(palette.boxBg)
            .border(1.dp, color, RoundedCornerShape(20.dp))
            .padding(horizontal = 14.dp, vertical = 5.dp)
    ) {
        Text(
            text = text,
            color = color,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.6.sp
        )
    }
}

@Composable
fun GateLoadingOverlay(
    message: String,
    config: GateConfig = AaaSolusiGateClient.getLastConfig()
) {
    val palette = remember(config) { resolveGatePalette(config) }
    val scale = remember { Animatable(0.84f) }
    LaunchedEffect(Unit) {
        scale.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMediumLow)
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(palette.bgTop, palette.bgBottom)))
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .scale(scale.value)
                .widthIn(min = 240.dp, max = 320.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(palette.cardBg)
                .border(1.dp, palette.border, RoundedCornerShape(24.dp))
                .padding(horizontal = 28.dp, vertical = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircularProgressIndicator(
                color = palette.accent,
                strokeWidth = 3.5.dp,
                modifier = Modifier.size(42.dp)
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = message,
                color = palette.textPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Mohon tunggu sebentar...",
                color = palette.textMuted,
                fontSize = 11.5.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun GateUpdateScreen(
    config: GateConfig,
    update: GateUpdateInfo,
    currentVersionCode: Int,
    isForce: Boolean,
    onSkipOptional: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val palette = remember(config, isForce) { resolveGatePalette(config, forceAccent = isForce) }
    val badgeColor = if (isForce) Color(0xFFF43F5E) else palette.accent

    val cardScale = remember { Animatable(0.86f) }
    val shakeX = remember { Animatable(0f) }
    var isOpeningLink by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        cardScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow)
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(palette.bgTop, palette.bgBottom)))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 32.dp)
                .widthIn(max = 480.dp)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            GateLogoBox(config.logoUrl, palette)
            Spacer(modifier = Modifier.height(14.dp))
            GateBadgePill(
                text = if (isForce) "UPDATE WAJIB" else "UPDATE TERSEDIA",
                color = badgeColor,
                palette = palette
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = update.title,
                color = palette.textPrimary,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Version comparison chips
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(palette.chipRadius))
                        .background(palette.cardBg)
                        .border(1.dp, palette.border, RoundedCornerShape(palette.chipRadius))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Versi ${update.versionName}",
                        color = palette.textPrimary,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(palette.chipRadius))
                        .background(palette.boxBg)
                        .border(1.dp, palette.accent, RoundedCornerShape(palette.chipRadius))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Build $currentVersionCode → ${update.versionCode}",
                        color = palette.accent,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Update card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset { IntOffset(shakeX.value.roundToInt(), 0) }
                    .scale(cardScale.value)
                    .then(
                        if (palette.isGlass) {
                            Modifier.shadow(12.dp, RoundedCornerShape(palette.cardRadius))
                        } else Modifier
                    )
                    .clip(RoundedCornerShape(palette.cardRadius))
                    .background(palette.cardBg)
                    .border(
                        width = 1.dp,
                        color = if (isForce) palette.errorBorder else palette.border,
                        shape = RoundedCornerShape(palette.cardRadius)
                    )
                    .padding(20.dp)
            ) {
                if (isForce) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(palette.boxRadius))
                            .background(palette.errorBg)
                            .border(1.dp, palette.errorBorder, RoundedCornerShape(palette.boxRadius))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = palette.errorText,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Versi ini wajib diperbarui untuk terus menggunakan aplikasi.",
                            color = palette.errorText,
                            fontSize = 12.sp,
                            lineHeight = 17.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                Text(
                    text = "Yang Baru di Versi Ini",
                    color = palette.accent,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(palette.boxRadius))
                        .background(palette.boxBg)
                        .border(1.dp, palette.border, RoundedCornerShape(palette.boxRadius))
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = update.changelog,
                        color = palette.textPrimary,
                        fontSize = 13.sp,
                        lineHeight = 20.sp
                    )
                }

                AnimatedVisibility(visible = isOpeningLink) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            color = palette.accent,
                            strokeWidth = 2.5.dp,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Membuka tautan unduhan...",
                            color = palette.accent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Primary download button
                Surface(
                    onClick = {
                        val dl = update.downloadUrl
                        if (!AaaSolusiGateClient.isValidHttpsUrl(dl)) {
                            scope.launch { triggerShake(shakeX) }
                            Toast.makeText(
                                context,
                                "Link download tidak valid (harus HTTPS)",
                                Toast.LENGTH_SHORT
                            ).show()
                            return@Surface
                        }
                        isOpeningLink = true
                        scope.launch {
                            delay(320L)
                            isOpeningLink = false
                            try {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(dl)))
                            } catch (_: Exception) {
                                Toast.makeText(context, "Gagal membuka browser", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    enabled = !isOpeningLink,
                    shape = RoundedCornerShape(palette.btnRadius),
                    color = Color.Transparent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("gate_download_update_button")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.horizontalGradient(listOf(palette.btnStart, palette.btnEnd))),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Download,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isOpeningLink) "Membuka unduhan..." else "Unduh Update Sekarang",
                                color = Color.White,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                if (!isForce) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        onClick = onSkipOptional,
                        shape = RoundedCornerShape(palette.secRadius),
                        color = palette.boxBg,
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("gate_skip_update_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "Nanti Saja",
                                color = palette.textPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = config.footerText.ifBlank { "Dilindungi Sistem Lisensi • Pembaruan Resmi" },
                color = palette.textMuted,
                fontSize = 11.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

private enum class BannerTone { ERROR, WARNING, SUCCESS }

@Composable
fun GateLoginScreen(
    config: GateConfig,
    initialError: String?,
    isMaintenance: Boolean,
    isGoogleSignedIn: Boolean,
    onGateUnlocked: () -> Unit,
    onGoogleAuthSuccess: () -> Unit,
    onCheckUpdate: () -> Unit
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    val palette = remember(config) { resolveGatePalette(config) }
    val hwid = remember(context) { AaaSolusiGateClient.getHwid(context) }

    // 0 = Masuk, 1 = Daftar Akun
    var authTab by remember { mutableIntStateOf(0) }
    var licenseKey by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }

    var isBusy by remember { mutableStateOf(false) }
    var isGoogleBusy by remember { mutableStateOf(false) }
    var loadingLabel by remember { mutableStateOf("Memverifikasi...") }
    var isSuccessState by remember { mutableStateOf(false) }

    var bannerText by remember(initialError) { mutableStateOf(initialError) }
    var bannerTone by remember(initialError, isMaintenance) {
        mutableStateOf(if (isMaintenance) BannerTone.WARNING else BannerTone.ERROR)
    }

    val cardScale = remember { Animatable(0.86f) }
    val shakeX = remember { Animatable(0f) }
    val hwidScale = remember { Animatable(1f) }
    val buttonScale = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        cardScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow)
        )
        if (!initialError.isNullOrBlank() && !isMaintenance) {
            triggerShake(shakeX)
        }
    }

    fun showBanner(text: String, tone: BannerTone, shake: Boolean = false) {
        bannerText = text
        bannerTone = tone
        if (shake) {
            scope.launch { triggerShake(shakeX) }
        }
    }

    fun submitGateForm() {
        if (isMaintenance || isBusy || isGoogleBusy || isSuccessState) return
        focusManager.clearFocus()

        if (config.isEmailMode) {
            val em = email.trim().lowercase()
            if (!AaaSolusiGateClient.isValidGmail(em)) {
                showBanner("Gunakan alamat Gmail aktif (@gmail.com).", BannerTone.ERROR, shake = true)
                return
            }
            if (password.length < 6) {
                showBanner("Password minimal 6 karakter.", BannerTone.ERROR, shake = true)
                return
            }
            if (authTab == 1 && password != confirmPassword) {
                showBanner("Konfirmasi password tidak sama.", BannerTone.ERROR, shake = true)
                return
            }
            isBusy = true
            loadingLabel = if (authTab == 1) "Mendaftarkan akun..." else "Memverifikasi akun..."
            scope.launch {
                val res = if (authTab == 1) {
                    AaaSolusiGateClient.registerWithEmail(context, em, password, confirmPassword)
                } else {
                    AaaSolusiGateClient.loginWithEmail(context, em, password)
                }
                isBusy = false
                when (res) {
                    is GateActionResult.Success -> {
                        isSuccessState = true
                        showBanner(res.message, BannerTone.SUCCESS)
                        buttonScale.animateTo(1.04f, tween(120))
                        buttonScale.animateTo(1f, spring(dampingRatio = 0.5f))
                        delay(700L)
                        onGateUnlocked()
                    }
                    is GateActionResult.Pending -> {
                        showBanner(res.message, BannerTone.WARNING, shake = false)
                    }
                    is GateActionResult.Error -> {
                        showBanner(res.message, BannerTone.ERROR, shake = true)
                    }
                }
            }
        } else {
            val key = licenseKey.trim()
            if (key.isEmpty()) {
                showBanner("License key wajib diisi.", BannerTone.ERROR, shake = true)
                return
            }
            isBusy = true
            loadingLabel = "Memverifikasi lisensi..."
            scope.launch {
                val res = AaaSolusiGateClient.loginWithLicense(context, key)
                isBusy = false
                when (res) {
                    is GateActionResult.Success -> {
                        isSuccessState = true
                        showBanner(res.message, BannerTone.SUCCESS)
                        buttonScale.animateTo(1.04f, tween(120))
                        buttonScale.animateTo(1f, spring(dampingRatio = 0.5f))
                        delay(700L)
                        onGateUnlocked()
                    }
                    is GateActionResult.Pending -> {
                        showBanner(res.message, BannerTone.WARNING)
                    }
                    is GateActionResult.Error -> {
                        showBanner(res.message, BannerTone.ERROR, shake = true)
                    }
                }
            }
        }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = palette.boxBg,
        unfocusedContainerColor = palette.boxBg,
        disabledContainerColor = palette.boxBg.copy(alpha = 0.6f),
        focusedBorderColor = palette.accent,
        unfocusedBorderColor = if (!bannerText.isNullOrBlank() && bannerTone == BannerTone.ERROR && !config.isEmailMode) {
            Color(0xFFF43F5E)
        } else {
            palette.border
        },
        focusedTextColor = palette.textPrimary,
        unfocusedTextColor = palette.textPrimary,
        disabledTextColor = palette.textMuted,
        cursorColor = palette.accent,
        focusedPlaceholderColor = palette.textMuted,
        unfocusedPlaceholderColor = palette.textMuted,
        focusedLeadingIconColor = palette.accent,
        unfocusedLeadingIconColor = palette.textMuted,
        focusedTrailingIconColor = palette.accent,
        unfocusedTrailingIconColor = palette.textMuted
    )

    val badgeColor = if (isMaintenance) Color(0xFFF43F5E) else palette.accent

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(palette.bgTop, palette.bgBottom)))
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 28.dp)
                .widthIn(max = 480.dp)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Auto Logo
            GateLogoBox(config.logoUrl, palette)
            Spacer(modifier = Modifier.height(14.dp))

            // Badge Pill
            GateBadgePill(
                text = if (isMaintenance) "MAINTENANCE" else config.badgeText,
                color = badgeColor,
                palette = palette
            )
            Spacer(modifier = Modifier.height(10.dp))

            // Title & Subtitle
            Text(
                text = config.dialogTitle,
                color = palette.textPrimary,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            if (config.dialogSubtitle.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = config.dialogSubtitle,
                    color = palette.textMuted,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    textAlign = TextAlign.Center
                )
            }

            // Price Chips
            val prices = remember(config.priceMonthly, config.priceLifetime) {
                listOf(config.priceMonthly, config.priceLifetime).filter { it.isNotBlank() }
            }
            if (prices.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    prices.forEach { label ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(palette.chipRadius))
                                .background(palette.boxBg)
                                .border(1.dp, palette.accent, RoundedCornerShape(palette.chipRadius))
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = label,
                                color = palette.accent,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Main Login Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset { IntOffset(shakeX.value.roundToInt(), 0) }
                    .scale(cardScale.value)
                    .then(
                        if (palette.isGlass) {
                            Modifier.shadow(12.dp, RoundedCornerShape(palette.cardRadius))
                        } else Modifier
                    )
                    .clip(RoundedCornerShape(palette.cardRadius))
                    .background(palette.cardBg)
                    .border(1.dp, palette.border, RoundedCornerShape(palette.cardRadius))
                    .padding(20.dp)
            ) {
                // Status Banner (Error / Warning / Success)
                AnimatedVisibility(
                    visible = !bannerText.isNullOrBlank(),
                    enter = fadeIn(tween(220)) + scaleIn(initialScale = 0.9f) + expandVertically(),
                    exit = fadeOut(tween(180)) + shrinkVertically()
                ) {
                    val (bg, stroke, fg) = when (bannerTone) {
                        BannerTone.ERROR -> Triple(palette.errorBg, palette.errorBorder, palette.errorText)
                        BannerTone.WARNING -> Triple(palette.warnBg, palette.warnBorder, palette.warnText)
                        BannerTone.SUCCESS -> Triple(palette.successBg, palette.successBorder, palette.successText)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                            .clip(RoundedCornerShape(palette.boxRadius))
                            .background(bg)
                            .border(1.dp, stroke, RoundedCornerShape(palette.boxRadius))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = when (bannerTone) {
                                BannerTone.SUCCESS -> Icons.Rounded.CheckCircle
                                BannerTone.WARNING -> Icons.Rounded.WarningAmber
                                BannerTone.ERROR -> Icons.Rounded.WarningAmber
                            },
                            contentDescription = null,
                            tint = fg,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = bannerText.orEmpty(),
                            color = fg,
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Dual-Mode Inputs
                if (config.isEmailMode) {
                    // Segmented tab row: Masuk / Daftar Akun
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(palette.chipRadius))
                            .background(palette.boxBg)
                            .border(1.dp, palette.border, RoundedCornerShape(palette.chipRadius))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        GateTabButton(
                            label = "Masuk",
                            selected = authTab == 0,
                            palette = palette,
                            onClick = {
                                if (!isBusy) authTab = 0
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("gate_tab_login")
                        )
                        GateTabButton(
                            label = "Daftar Akun",
                            selected = authTab == 1,
                            palette = palette,
                            onClick = {
                                if (!isBusy) authTab = 1
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("gate_tab_register")
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        enabled = !isMaintenance && !isBusy && !isSuccessState,
                        singleLine = true,
                        placeholder = { Text("nama@gmail.com") },
                        leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
                        shape = RoundedCornerShape(palette.boxRadius),
                        colors = fieldColors,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("gate_email_input")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        enabled = !isMaintenance && !isBusy && !isSuccessState,
                        singleLine = true,
                        placeholder = { Text("Password (min. 6 karakter)") },
                        leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = if (passwordVisible) "Sembunyikan password" else "Lihat password"
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        shape = RoundedCornerShape(palette.boxRadius),
                        colors = fieldColors,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = if (authTab == 1) ImeAction.Next else ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { if (authTab == 0) submitGateForm() }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("gate_password_input")
                    )

                    AnimatedVisibility(visible = authTab == 1) {
                        Column {
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedTextField(
                                value = confirmPassword,
                                onValueChange = { confirmPassword = it },
                                enabled = !isMaintenance && !isBusy && !isSuccessState,
                                singleLine = true,
                                placeholder = { Text("Ulangi password baru") },
                                leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                                trailingIcon = {
                                    IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                                        Icon(
                                            imageVector = if (confirmPasswordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                            contentDescription = if (confirmPasswordVisible) "Sembunyikan konfirmasi password" else "Lihat konfirmasi password"
                                        )
                                    }
                                },
                                visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                shape = RoundedCornerShape(palette.boxRadius),
                                colors = fieldColors,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Password,
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(onDone = { submitGateForm() }),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("gate_confirm_password_input")
                            )
                        }
                    }
                } else {
                    OutlinedTextField(
                        value = licenseKey,
                        onValueChange = { licenseKey = it },
                        enabled = !isMaintenance && !isBusy && !isSuccessState,
                        singleLine = true,
                        placeholder = { Text("Masukkan License Key...") },
                        leadingIcon = { Icon(Icons.Rounded.Key, contentDescription = null) },
                        shape = RoundedCornerShape(palette.boxRadius),
                        colors = fieldColors,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { submitGateForm() }),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("gate_license_input")
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // HWID Box
                if (config.showHwid) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .scale(hwidScale.value)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(palette.boxRadius))
                            .background(palette.boxBg)
                            .border(1.dp, palette.border, RoundedCornerShape(palette.boxRadius))
                            .clickable {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cm.setPrimaryClip(ClipData.newPlainText("HWID", hwid))
                                Toast.makeText(context, "HWID disalin", Toast.LENGTH_SHORT).show()
                                scope.launch {
                                    hwidScale.animateTo(0.95f, tween(80))
                                    hwidScale.animateTo(1f, spring(dampingRatio = 0.55f))
                                }
                            }
                            .padding(horizontal = 12.dp, vertical = 12.dp)
                            .testTag("gate_hwid_box"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Fingerprint,
                            contentDescription = null,
                            tint = palette.accent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "HWID: $hwid  •  Ketuk salin",
                            color = palette.accent,
                            fontSize = 11.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = "Salin HWID",
                            tint = palette.accent,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                // Inline Loading Indicator Row
                AnimatedVisibility(visible = isBusy || isGoogleBusy) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            color = palette.accent,
                            strokeWidth = 2.5.dp,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isGoogleBusy) "Menghubungkan akun Google..." else loadingLabel,
                            color = palette.accent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Primary Gradient Login / Register Button
                val btnBrush = if (isSuccessState) {
                    Brush.horizontalGradient(listOf(Color(0xFF059669), Color(0xFF10B981)))
                } else {
                    Brush.horizontalGradient(listOf(palette.btnStart, palette.btnEnd))
                }
                val btnLabel = when {
                    isSuccessState -> "✓ Berhasil"
                    isBusy -> "Memeriksa..."
                    config.isEmailMode && authTab == 1 -> "Daftar Akun"
                    else -> config.loginButtonText
                }

                Surface(
                    onClick = { submitGateForm() },
                    enabled = !isMaintenance && !isBusy && !isGoogleBusy && !isSuccessState,
                    shape = RoundedCornerShape(palette.btnRadius),
                    color = Color.Transparent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .scale(buttonScale.value)
                        .testTag("gate_submit_button")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(btnBrush),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = btnLabel,
                            color = Color.White,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Secondary Row: Beli Key + Cek Update
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val hasValidAdminUrl = config.showGetKey &&
                        AaaSolusiGateClient.isValidHttpsUrl(config.adminUrl)
                    if (hasValidAdminUrl) {
                        Surface(
                            onClick = {
                                try {
                                    context.startActivity(
                                        Intent(Intent.ACTION_VIEW, Uri.parse(config.adminUrl))
                                    )
                                } catch (_: Exception) {
                                    Toast.makeText(
                                        context,
                                        "Gagal membuka tautan admin",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            },
                            shape = RoundedCornerShape(palette.secRadius),
                            color = palette.boxBg,
                            border = BorderStroke(1.dp, palette.border),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("gate_buy_key_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ShoppingBag,
                                    contentDescription = null,
                                    tint = palette.textPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = config.getKeyButtonText,
                                    color = palette.textPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Surface(
                        onClick = onCheckUpdate,
                        enabled = !isBusy && !isGoogleBusy,
                        shape = RoundedCornerShape(palette.secRadius),
                        color = palette.boxBg,
                        border = BorderStroke(1.dp, palette.accent),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("gate_check_update_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                tint = palette.accent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Cek Update",
                                color = palette.accent,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                    }
                }

                // Divider + Google Sign-In shortcut for Cloud Firestore sync
                if (!isGoogleSignedIn && !isMaintenance) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HorizontalDivider(
                            color = palette.border,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "atau",
                            color = palette.textMuted,
                            fontSize = 11.5.sp,
                            modifier = Modifier.padding(horizontal = 10.dp)
                        )
                        HorizontalDivider(
                            color = palette.border,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        onClick = {
                            if (isBusy || isGoogleBusy) return@Surface
                            isGoogleBusy = true
                            onGoogleSignInClicked(
                                context = context,
                                credentialManager = credentialManager,
                                onAuthSuccess = {
                                    isGoogleBusy = false
                                    showBanner(
                                        "Akun Google terhubung untuk sinkronisasi cloud.",
                                        BannerTone.SUCCESS
                                    )
                                    onGoogleAuthSuccess()
                                },
                                onAuthError = { msg ->
                                    isGoogleBusy = false
                                    showBanner(msg, BannerTone.ERROR, shake = true)
                                },
                                scope = scope,
                                onAuthCancelled = {
                                    isGoogleBusy = false
                                }
                            )
                        },
                        enabled = !isBusy && !isGoogleBusy && !isSuccessState,
                        shape = RoundedCornerShape(palette.secRadius),
                        color = palette.cardBg,
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("gate_google_sign_in_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Login,
                                contentDescription = null,
                                tint = palette.accent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Hubungkan Akun Google (Cloud)",
                                color = palette.textPrimary,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Footer
            Text(
                text = config.footerText,
                color = palette.textMuted,
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
        }
    }
}

@Composable
private fun GateTabButton(
    label: String,
    selected: Boolean,
    palette: GateThemePalette,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(palette.chipRadius),
        color = if (selected) palette.accent else Color.Transparent,
        modifier = modifier.height(48.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                color = if (selected) Color.White else palette.textMuted,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

private suspend fun triggerShake(shakeX: Animatable<Float, *>) {
    shakeX.snapTo(0f)
    shakeX.animateTo(
        targetValue = 0f,
        animationSpec = keyframes {
            durationMillis = 420
            -18f at 60
            18f at 120
            -12f at 190
            12f at 260
            -6f at 330
            6f at 380
            0f at 420
        }
    )
}
