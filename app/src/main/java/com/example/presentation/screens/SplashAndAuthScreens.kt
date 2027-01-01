package com.example.presentation.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import coil.compose.AsyncImage
import com.example.R
import com.example.data.onGoogleSignInClicked
import com.example.presentation.components.RoundedCard
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.ActivePillBlue
import com.example.ui.theme.BackgroundIce
import com.example.ui.theme.CapsuleShape
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorRedSoft
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.PrimaryBlueBright
import com.example.ui.theme.PrimaryBlueDark
import com.example.ui.theme.SecondaryNavy
import com.example.ui.theme.TextSecondary

@Composable
fun SplashScreen() {
    val previewCamera = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_camera_dome)
    } else null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFF6FAFF), Color.White, Color(0xFFEBF3FE))
                )
            )
    ) {
        // Blue & Orange wave ribbon decoration matching the Splash mockup
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            val blueWave = Path().apply {
                moveTo(0f, h * 0.56f)
                cubicTo(w * 0.30f, h * 0.72f, w * 0.65f, h * 0.48f, w, h * 0.62f)
                lineTo(w, h * 0.78f)
                cubicTo(w * 0.62f, h * 0.68f, w * 0.32f, h * 0.84f, 0f, h * 0.72f)
                close()
            }
            drawPath(
                blueWave,
                brush = Brush.horizontalGradient(
                    colors = listOf(PrimaryBlueBright.copy(alpha = 0.85f), PrimaryBlue, PrimaryBlueDark)
                )
            )

            val orangeRibbon = Path().apply {
                moveTo(0f, h * 0.69f)
                cubicTo(w * 0.18f, h * 0.66f, w * 0.42f, h * 0.72f, w * 0.56f, h * 0.75f)
                cubicTo(w * 0.32f, h * 0.74f, w * 0.14f, h * 0.76f, 0f, h * 0.76f)
                close()
            }
            drawPath(orangeRibbon, color = AccentOrange)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 28.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(92.dp)
                        .shadow(16.dp, RoundedCornerShape(26.dp), spotColor = PrimaryBlue.copy(alpha = 0.35f))
                        .clip(RoundedCornerShape(26.dp))
                        .background(
                            Brush.linearGradient(listOf(PrimaryBlueBright, PrimaryBlueDark))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Security,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.25f),
                        modifier = Modifier.size(64.dp)
                    )
                    Icon(
                        imageVector = Icons.Rounded.Videocam,
                        contentDescription = "RAB CCTV Smart Logo",
                        tint = Color.White,
                        modifier = Modifier.size(38.dp)
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = SecondaryNavy, fontWeight = FontWeight.ExtraBold)) {
                            append("RAB ")
                        }
                        withStyle(SpanStyle(color = PrimaryBlue, fontWeight = FontWeight.ExtraBold)) {
                            append("CCTV")
                        }
                    },
                    fontSize = 34.sp,
                    letterSpacing = (-0.5).sp
                )
                Text(
                    text = "SMART",
                    color = AccentOrange,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Smart CCTV Estimation\n& Installation",
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = SecondaryNavy,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 20.sp
                    ),
                    textAlign = TextAlign.Center
                )
            }

            // Center dome camera image
            AsyncImage(
                model = R.drawable.img_camera_dome,
                contentDescription = "Kamera Dome CCTV",
                placeholder = previewCamera,
                error = previewCamera,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(210.dp)
                    .shadow(20.dp, CircleShape, ambientColor = SecondaryNavy.copy(alpha = 0.14f))
                    .clip(CircleShape)
                    .background(Color.White)
                    .padding(10.dp)
            )

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(
                    modifier = Modifier.size(40.dp),
                    color = PrimaryBlue,
                    trackColor = ActivePillBlue,
                    strokeWidth = 4.dp
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Memuat aplikasi...",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = SecondaryNavy,
                        fontWeight = FontWeight.Medium
                    )
                )
            }
        }
    }
}

private data class OnboardingSlide(
    val icon: ImageVector,
    val title: String,
    val description: String,
    val accentColor: Color
)

@Composable
fun OnboardingAuthScreen(
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val slides = remember {
        listOf(
            OnboardingSlide(
                icon = Icons.Rounded.Calculate,
                title = "Kalkulator Teknis Instan",
                description = "Hitung kebutuhan kabel RG59/LAN, channel DVR/NVR, kapasitas HDD, power supply, hingga jasa instalasi secara presisi.",
                accentColor = PrimaryBlue
            ),
            OnboardingSlide(
                icon = Icons.Rounded.AutoAwesome,
                title = "Denah Kamera & AI Assistant",
                description = "Atur posisi kamera dan sudut pandang langsung di denah proyek, lalu dapatkan rekomendasi teknis cerdas dari AI.",
                accentColor = AccentOrange
            ),
            OnboardingSlide(
                icon = Icons.Rounded.Description,
                title = "RAB & Export PDF Profesional",
                description = "Susun rincian biaya perangkat, material, dan jasa lengkap dengan grafik proporsi untuk dibagikan ke pelanggan.",
                accentColor = SecondaryNavy
            )
        )
    }

    val pagerState = rememberPagerState(pageCount = { slides.size })

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundIce)
    ) {
        // Curved blue top backdrop
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val header = Path().apply {
                moveTo(0f, 0f)
                lineTo(w, 0f)
                lineTo(w, h * 0.36f)
                cubicTo(w * 0.65f, h * 0.44f, w * 0.35f, h * 0.30f, 0f, h * 0.40f)
                close()
            }
            drawPath(
                header,
                brush = Brush.verticalGradient(listOf(PrimaryBlueDark, PrimaryBlue, PrimaryBlueBright))
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Brand Pill
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(CapsuleShape)
                    .background(Color.White.copy(alpha = 0.16f))
                    .border(1.dp, Color.White.copy(alpha = 0.25f), CapsuleShape)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Videocam,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "RAB CCTV SMART",
                    color = Color.White,
                    style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 0.8.sp)
                )
            }

            // Onboarding Pager Card
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxWidth()
                ) { page ->
                    val slide = slides[page]
                    RoundedCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        elevation = 14.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 18.dp, horizontal = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(76.dp)
                                    .clip(RoundedCornerShape(24.dp))
                                    .background(slide.accentColor.copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = slide.icon,
                                    contentDescription = slide.title,
                                    tint = slide.accentColor,
                                    modifier = Modifier.size(38.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(20.dp))
                            Text(
                                text = slide.title,
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    color = SecondaryNavy,
                                    fontWeight = FontWeight.Bold
                                ),
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = slide.description,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    color = TextSecondary,
                                    lineHeight = 22.sp
                                ),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Page Indicator Dots
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(slides.size) { index ->
                        val active = pagerState.currentPage == index
                        Box(
                            modifier = Modifier
                                .height(8.dp)
                                .width(if (active) 24.dp else 8.dp)
                                .clip(CapsuleShape)
                                .background(if (active) PrimaryBlue else PrimaryBlue.copy(alpha = 0.25f))
                        )
                    }
                }
            }

            // Auth Action Card
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (!errorMessage.isNullOrBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(ErrorRedSoft)
                            .padding(12.dp)
                    ) {
                        Text(
                            text = errorMessage.orEmpty(),
                            color = ErrorRed,
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Surface(
                    onClick = {
                        errorMessage = null
                        isLoading = true
                        onGoogleSignInClicked(
                            context = context,
                            credentialManager = credentialManager,
                            onAuthSuccess = {
                                isLoading = false
                                onAuthSuccess()
                            },
                            onAuthError = { msg ->
                                isLoading = false
                                errorMessage = msg
                            },
                            scope = scope,
                            onAuthCancelled = {
                                isLoading = false
                            }
                        )
                    },
                    enabled = !isLoading,
                    shape = CapsuleShape,
                    color = PrimaryBlue,
                    shadowElevation = 10.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("google_sign_in_button")
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Menghubungkan...",
                                color = Color.White,
                                style = MaterialTheme.typography.labelLarge
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Login,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Masuk dengan Google",
                                color = Color.White,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Data proyek, denah kamera AI, dan RAB Anda tersimpan aman di cloud pribadi Anda.",
                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
