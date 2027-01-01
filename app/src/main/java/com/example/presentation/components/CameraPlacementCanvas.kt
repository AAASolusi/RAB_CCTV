package com.example.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.CameraMarker
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.SecondaryNavy
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun CameraPlacementCanvas(
    markers: List<CameraMarker>,
    selectedIndex: Int,
    zoomScale: Float,
    is3dMode: Boolean,
    onSelectCamera: (Int) -> Unit,
    onMoveCamera: (Int, Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_floor_plan)
    } else null

    BoxWithConstraints(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(Color(0xFFEAF2FC))
            .border(1.dp, Color(0xFFD5E3F5), RoundedCornerShape(22.dp))
    ) {
        val density = LocalDensity.current
        val widthPx = with(density) { maxWidth.toPx() }
        val heightPx = with(density) { maxHeight.toPx() }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(
                    scaleX = zoomScale,
                    scaleY = zoomScale,
                    rotationX = if (is3dMode) 28f else 0f,
                    cameraDistance = 18f * density.density
                )
        ) {
            AsyncImage(
                model = R.drawable.img_floor_plan,
                contentDescription = "Denah Proyek CCTV",
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Draw translucent FOV cones & cable routes to central DVR
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width * 0.5f, size.height * 0.5f)
                val dashEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                val coneRadius = size.minDimension * 0.42f
                val halfSpreadRad = 32f * (PI / 180f)

                markers.forEachIndexed { idx, cam ->
                    val camPos = Offset(cam.x * size.width, cam.y * size.height)
                    val angleRad = cam.angleDeg * (PI / 180f)

                    // Cable dashed line from camera to DVR
                    drawLine(
                        color = if (idx == selectedIndex) AccentOrange.copy(alpha = 0.85f) else PrimaryBlue.copy(alpha = 0.55f),
                        start = camPos,
                        end = center,
                        strokeWidth = 3f,
                        pathEffect = dashEffect
                    )

                    // Camera Field-of-View cone
                    val p1 = Offset(
                        x = camPos.x + (cos(angleRad - halfSpreadRad) * coneRadius).toFloat(),
                        y = camPos.y + (sin(angleRad - halfSpreadRad) * coneRadius).toFloat()
                    )
                    val p2 = Offset(
                        x = camPos.x + (cos(angleRad + halfSpreadRad) * coneRadius).toFloat(),
                        y = camPos.y + (sin(angleRad + halfSpreadRad) * coneRadius).toFloat()
                    )
                    val conePath = Path().apply {
                        moveTo(camPos.x, camPos.y)
                        lineTo(p1.x, p1.y)
                        lineTo(p2.x, p2.y)
                        close()
                    }
                    val baseColor = if (idx == selectedIndex) AccentOrange else PrimaryBlue
                    drawPath(
                        path = conePath,
                        brush = Brush.radialGradient(
                            colors = listOf(
                                baseColor.copy(alpha = 0.48f),
                                baseColor.copy(alpha = 0.08f)
                            ),
                            center = camPos,
                            radius = coneRadius
                        )
                    )
                }
            }

            // Center DVR badge matching mockup
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .shadow(8.dp, RoundedCornerShape(10.dp), spotColor = PrimaryBlue.copy(alpha = 0.4f))
                    .clip(RoundedCornerShape(10.dp))
                    .background(PrimaryBlue)
                    .border(1.5.dp, Color.White, RoundedCornerShape(10.dp))
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "DVR",
                    color = Color.White,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                )
            }

            // Draggable Camera Nodes
            val badgeSizePx = with(density) { 42.dp.toPx() }
            markers.forEachIndexed { index, cam ->
                val isSelected = index == selectedIndex
                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                x = (cam.x * widthPx - badgeSizePx / 2f).roundToInt(),
                                y = (cam.y * heightPx - badgeSizePx / 2f).roundToInt()
                            )
                        }
                        .size(42.dp)
                        .shadow(8.dp, CircleShape, spotColor = SecondaryNavy.copy(alpha = 0.35f))
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(
                            width = if (isSelected) 3.dp else 2.dp,
                            color = if (isSelected) AccentOrange else PrimaryBlue,
                            shape = CircleShape
                        )
                        .clickable { onSelectCamera(index) }
                        .pointerInput(index, widthPx, heightPx) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                val newX = (cam.x + dragAmount.x / widthPx).coerceIn(0.06f, 0.94f)
                                val newY = (cam.y + dragAmount.y / heightPx).coerceIn(0.06f, 0.94f)
                                onMoveCamera(index, newX, newY)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) AccentOrange else PrimaryBlue),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Videocam,
                            contentDescription = "Kamera ${index + 1}",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}
