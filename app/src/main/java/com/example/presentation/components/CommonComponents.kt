package com.example.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.AccentOrangeSoft
import com.example.ui.theme.ActivePillBlue
import com.example.ui.theme.BorderSoft
import com.example.ui.theme.CapsuleShape
import com.example.ui.theme.CardShape
import com.example.ui.theme.ChartBlue
import com.example.ui.theme.ChartOrange
import com.example.ui.theme.ChartTeal
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorRedSoft
import com.example.ui.theme.InputShape
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.PrimaryBlueBright
import com.example.ui.theme.PrimaryBlueDark
import com.example.ui.theme.SecondaryNavy
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenSoft
import com.example.ui.theme.SurfaceSubtle
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TabularNumberStyle
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Signature wavy blue curved header matching the RAB CCTV SMART mockups.
 */
@Composable
fun WavyBlueHeader(
    title: String,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = Icons.AutoMirrored.Rounded.ArrowBack,
    leadingContentDescription: String = "Kembali",
    onLeadingClick: (() -> Unit)? = null,
    trailingContent: @Composable (() -> Unit)? = null,
    bottomPadding: Dp = 28.dp
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.linearGradient(
                    colors = listOf(PrimaryBlueDark, PrimaryBlue, PrimaryBlueBright)
                )
            )
    ) {
        // Decorative translucent wave shapes matching mockup artwork
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .matchParentSize()
        ) {
            val w = size.width
            val h = size.height
            val wavePath = Path().apply {
                moveTo(w * 0.35f, 0f)
                cubicTo(w * 0.55f, h * 0.65f, w * 0.78f, h * 0.15f, w, h * 0.55f)
                lineTo(w, 0f)
                close()
            }
            drawPath(wavePath, color = Color.White.copy(alpha = 0.10f))

            val lowerCurve = Path().apply {
                moveTo(0f, h * 0.88f)
                cubicTo(w * 0.25f, h * 0.65f, w * 0.68f, h * 1.15f, w, h * 0.76f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(lowerCurve, color = Color.White.copy(alpha = 0.08f))
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(top = 8.dp, bottom = bottomPadding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (leadingIcon != null && onLeadingClick != null) {
                    IconButton(onClick = onLeadingClick) {
                        Icon(
                            imageVector = leadingIcon,
                            contentDescription = leadingContentDescription,
                            tint = Color.White
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.width(12.dp))
                }

                Text(
                    text = title,
                    color = Color.White,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                if (trailingContent != null) {
                    trailingContent()
                } else {
                    Spacer(modifier = Modifier.width(12.dp))
                }
            }
        }
    }
}

@Composable
fun RoundedCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    backgroundColor: Color = SurfaceWhite,
    borderColor: Color = BorderSoft,
    elevation: Dp = 8.dp,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val cardModifier = modifier
        .shadow(
            elevation = elevation,
            shape = CardShape,
            ambientColor = SecondaryNavy.copy(alpha = 0.07f),
            spotColor = PrimaryBlue.copy(alpha = 0.09f)
        )
        .clip(CardShape)
        .background(backgroundColor)
        .border(1.dp, borderColor, CardShape)
        .then(
            if (onClick != null) {
                Modifier.clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(color = PrimaryBlue.copy(alpha = 0.12f)),
                    onClick = onClick
                )
            } else Modifier
        )
        .padding(contentPadding)

    Column(modifier = cardModifier, content = content)
}

@Composable
fun SmartGradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    useAccentOrange: Boolean = false
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = tween(120),
        label = "BtnScale"
    )
    val brush = when {
        !enabled -> Brush.horizontalGradient(listOf(Color(0xFFB8CBE2), Color(0xFF9EB5D2)))
        useAccentOrange -> Brush.horizontalGradient(listOf(Color(0xFFFFA83E), Color(0xFFF0811A)))
        else -> Brush.horizontalGradient(listOf(PrimaryBlueBright, PrimaryBlue, PrimaryBlueDark))
    }

    Box(
        modifier = modifier
            .scale(scale)
            .height(52.dp)
            .shadow(
                elevation = if (enabled) 10.dp else 0.dp,
                shape = CapsuleShape,
                ambientColor = PrimaryBlue.copy(alpha = 0.25f),
                spotColor = PrimaryBlue.copy(alpha = 0.30f)
            )
            .clip(CapsuleShape)
            .background(brush)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = ripple(color = Color.White.copy(alpha = 0.25f)),
                onClick = onClick
            )
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                color = Color.White,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (trailingIcon != null) {
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = trailingIcon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun SmartOutlineButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(52.dp),
        shape = CapsuleShape,
        color = SurfaceWhite,
        border = BorderStroke(1.2.dp, PrimaryBlue.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = text,
                color = PrimaryBlue,
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun SmartTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    leadingIcon: ImageVector? = null,
    singleLine: Boolean = true,
    maxLines: Int = if (singleLine) 1 else 4,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, style = MaterialTheme.typography.labelMedium) },
        placeholder = if (placeholder.isNotBlank()) {
            { Text(placeholder, color = TextSecondary.copy(alpha = 0.65f)) }
        } else null,
        leadingIcon = if (leadingIcon != null) {
            { Icon(leadingIcon, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(20.dp)) }
        } else null,
        singleLine = singleLine,
        maxLines = maxLines,
        keyboardOptions = keyboardOptions,
        shape = InputShape,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = PrimaryBlue,
            unfocusedBorderColor = BorderSoft,
            focusedContainerColor = SurfaceWhite,
            unfocusedContainerColor = SurfaceSubtle.copy(alpha = 0.6f),
            focusedLabelColor = PrimaryBlue,
            unfocusedLabelColor = TextSecondary
        ),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun SegmentedPillTabs(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(CapsuleShape)
            .background(SurfaceSubtle)
            .border(1.dp, BorderSoft, CapsuleShape)
            .padding(4.dp)
    ) {
        val segWidth = maxWidth / options.size.coerceAtLeast(1)
        val offsetX by animateDpAsState(
            targetValue = segWidth * selectedIndex,
            animationSpec = tween(260, easing = FastOutSlowInEasing),
            label = "SegSlide"
        )

        Box(
            modifier = Modifier
                .offset(x = offsetX)
                .width(segWidth)
                .fillMaxHeight()
                .shadow(4.dp, CapsuleShape, ambientColor = PrimaryBlue.copy(alpha = 0.18f))
                .clip(CapsuleShape)
                .background(PrimaryBlue)
        )

        Row(modifier = Modifier.fillMaxWidth().fillMaxHeight()) {
            options.forEachIndexed { index, title ->
                val selected = index == selectedIndex
                val textColor by animateColorAsState(
                    targetValue = if (selected) Color.White else TextPrimary,
                    animationSpec = tween(220),
                    label = "SegColor"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(CapsuleShape)
                        .clickable { onSelect(index) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = title,
                        color = textColor,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 13.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun DonutBreakdownChart(
    equipmentCost: Long,
    materialCost: Long,
    serviceCost: Long,
    modifier: Modifier = Modifier
) {
    val total = (equipmentCost + materialCost + serviceCost).coerceAtLeast(1L).toFloat()
    val eqPct = ((equipmentCost / total) * 100f).toInt()
    val matPct = ((materialCost / total) * 100f).toInt()
    val svcPct = (100 - eqPct - matPct).coerceAtLeast(0)

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Box(
            modifier = Modifier.size(126.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(116.dp)) {
                val strokeWidth = 24.dp.toPx()
                val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)
                val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Butt)

                val eqSweep = (equipmentCost / total) * 360f
                val matSweep = (materialCost / total) * 360f
                val svcSweep = (serviceCost / total) * 360f

                drawArc(
                    color = ChartBlue,
                    startAngle = -90f,
                    sweepAngle = eqSweep.coerceAtLeast(4f),
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = stroke
                )
                drawArc(
                    color = ChartOrange,
                    startAngle = -90f + eqSweep,
                    sweepAngle = matSweep.coerceAtLeast(4f),
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = stroke
                )
                drawArc(
                    color = ChartTeal,
                    startAngle = -90f + eqSweep + matSweep,
                    sweepAngle = svcSweep.coerceAtLeast(4f),
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = stroke
                )
            }
            Text(
                text = "RAB\n100%",
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = SecondaryNavy,
                    fontFeatureSettings = "tnum"
                )
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ChartLegendRow(color = ChartBlue, label = "Perangkat", percent = "$eqPct%")
            ChartLegendRow(color = ChartOrange, label = "Material", percent = "$matPct%")
            ChartLegendRow(color = ChartTeal, label = "Jasa", percent = "$svcPct%")
        }
    }
}

@Composable
private fun ChartLegendRow(color: Color, label: String, percent: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge.copy(color = TextPrimary),
            modifier = Modifier.weight(1f)
        )
        Text(
            text = percent,
            style = TabularNumberStyle.copy(
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = SecondaryNavy
            )
        )
    }
}

@Composable
fun StatusBadge(status: String, modifier: Modifier = Modifier) {
    val (bg, fg, label) = when (status.uppercase()) {
        "ACTIVE", "BERTUGAS" -> Triple(ActivePillBlue, PrimaryBlue, if (status == "ACTIVE") "Aktif" else "Bertugas")
        "COMPLETED", "TERSEDIA" -> Triple(SuccessGreenSoft, SuccessGreen, if (status == "COMPLETED") "Selesai" else "Tersedia")
        "QUOTATION", "GARANSI" -> Triple(AccentOrangeSoft, AccentOrange, if (status == "QUOTATION") "Quotation" else "Garansi")
        "SURVEY" -> Triple(Color(0xFFE0F2FE), Color(0xFF0284C7), "Survey")
        "ERROR" -> Triple(ErrorRedSoft, ErrorRed, "Perlu Cek")
        else -> Triple(SurfaceSubtle, TextSecondary, "Draft")
    }
    Box(
        modifier = modifier
            .clip(CapsuleShape)
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = label,
            color = fg,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold)
        )
    }
}

@Composable
fun EmptyStateView(
    icon: ImageVector,
    title: String,
    subtitle: String,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(ActivePillBlue),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = PrimaryBlue,
                modifier = Modifier.size(34.dp)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(color = SecondaryNavy),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary),
            textAlign = TextAlign.Center
        )
        if (actionText != null && onAction != null) {
            Spacer(modifier = Modifier.height(20.dp))
            SmartGradientButton(
                text = actionText,
                onClick = onAction
            )
        }
    }
}
