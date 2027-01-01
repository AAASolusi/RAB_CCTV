package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.text.NumberFormat
import java.util.Locale

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Teknisi CCTV",
    val companyName: String = "Smart Security Indonesia",
    val phone: String = "",
    val email: String = "",
    val address: String = "",
    val defaultMarginPercent: Long = 20L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CctvProject(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val clientName: String = "",
    val clientPhone: String = "",
    val location: String = "",
    val buildingType: String = "Rumah",
    val status: String = "DRAFT",
    val brand: String = "Dahua",
    val cameraCount: Long = 4L,
    val cableMeters: Long = 100L,
    val hddTerabytes: Long = 1L,
    val dvrChannel: Long = 4L,
    val powerSupplyAmpere: Long = 10L,
    val equipmentCost: Long = 4800000L,
    val materialCost: Long = 2650000L,
    val serviceCost: Long = 1300000L,
    val totalCost: Long = 8750000L,
    val coveragePercent: Long = 95L,
    val notes: String = "",
    val cameraMarkers: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CatalogItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val brand: String = "Dahua",
    val category: String = "Kamera",
    val spec: String = "",
    val unit: String = "Unit",
    val unitPrice: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TechnicianRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val role: String = "Teknisi Instalasi",
    val phone: String = "",
    val activeProjectTitle: String = "",
    val warrantyMonths: Long = 12L,
    val status: String = "TERSEDIA",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class NotificationItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val message: String = "",
    val category: String = "PROYEK",
    val unread: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class CameraMarker(
    val x: Float,      // normalized 0f..1f
    val y: Float,      // normalized 0f..1f
    val angleDeg: Float, // direction angle in degrees
    val type: String = "Dome" // "Dome", "Bullet", "PTZ"
) {
    fun encode(): String = String.format(Locale.US, "%.3f,%.3f,%.1f,%s", x, y, angleDeg, type)

    companion object {
        fun decode(raw: String): CameraMarker? {
            val parts = raw.split(",")
            if (parts.size < 3) return null
            val x = parts[0].toFloatOrNull() ?: return null
            val y = parts[1].toFloatOrNull() ?: return null
            val angle = parts[2].toFloatOrNull() ?: 45f
            val type = parts.getOrNull(3)?.ifBlank { "Dome" } ?: "Dome"
            return CameraMarker(x.coerceIn(0.06f, 0.94f), y.coerceIn(0.06f, 0.94f), angle, type)
        }

        val defaultFourCorner = listOf(
            CameraMarker(0.18f, 0.14f, 45f, "Dome"),
            CameraMarker(0.82f, 0.14f, 135f, "Dome"),
            CameraMarker(0.18f, 0.84f, 315f, "Bullet"),
            CameraMarker(0.82f, 0.84f, 225f, "Bullet")
        )
    }
}

data class RabLineItem(
    val name: String,
    val spec: String,
    val qty: Int,
    val unit: String,
    val unitPrice: Long,
    val category: String // "Perangkat", "Material", "Jasa"
) {
    val subtotal: Long get() = qty * unitPrice
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

fun formatRupiah(amount: Long): String {
    val locale = Locale("in", "ID")
    val formatted = NumberFormat.getNumberInstance(locale).format(amount)
    return "Rp $formatted"
}

fun formatRupiahCompact(amount: Long): String {
    return when {
        amount >= 1_000_000_000L -> String.format(Locale.US, "Rp %.1fM", amount / 1_000_000_000.0)
        amount >= 1_000_000L -> {
            val jt = amount / 1_000_000.0
            if (jt % 1.0 == 0.0) "Rp ${jt.toLong()}JT" else String.format(Locale.US, "Rp %.1fJT", jt)
        }
        amount >= 1_000L -> "Rp ${amount / 1_000L}RB"
        else -> "Rp $amount"
    }
}

fun recommendedDvrChannels(cameraCount: Int): Int = when {
    cameraCount <= 4 -> 4
    cameraCount <= 8 -> 8
    cameraCount <= 16 -> 16
    cameraCount <= 32 -> 32
    else -> 64
}

fun buildRabBreakdown(project: CctvProject, marginPercent: Int = 0): List<RabLineItem> {
    val cams = project.cameraCount.toInt().coerceAtLeast(1)
    val dvrCh = recommendedDvrChannels(cams)
    val cable = project.cableMeters.toInt().coerceAtLeast(cams * 20)
    val hddTb = project.hddTerabytes.toInt().coerceAtLeast(1)
    val psuAmp = project.powerSupplyAmpere.toInt().coerceAtLeast(cams * 2)

    val camPrice = when (project.brand) {
        "Hikvision" -> 425000L
        "UNV" -> 410000L
        "Ezviz" -> 465000L
        "Imou" -> 395000L
        "HiLook" -> 345000L
        else -> 385000L // Dahua
    }
    val dvrPrice = when (dvrCh) {
        4 -> 980000L
        8 -> 1550000L
        16 -> 2750000L
        32 -> 5400000L
        else -> 9800000L
    }
    val hddPrice = hddTb * 820000L
    val psuPrice = when {
        psuAmp <= 5 -> 165000L
        psuAmp <= 10 -> 285000L
        psuAmp <= 20 -> 450000L
        else -> 750000L
    }
    val multiplier = 1.0 + (marginPercent.coerceIn(0, 100) / 100.0)
    fun applyMargin(v: Long) = (v * multiplier).toLong()

    val pipeBars = (cable / 3).coerceAtLeast(4)
    val bncPairs = cams * 2
    val junctionBoxes = cams

    return listOf(
        RabLineItem("Kamera ${project.brand} 2MP", "Full HD 1080p IR 20m IP67", cams, "Unit", applyMargin(camPrice), "Perangkat"),
        RabLineItem("XVR / NVR $dvrCh Channel", "H.265+ Smart Motion ${project.brand}", 1, "Unit", applyMargin(dvrPrice), "Perangkat"),
        RabLineItem("HDD Surveillance $hddTb TB", "SATA 24/7 Continuous", 1, "Unit", applyMargin(hddPrice), "Perangkat"),
        RabLineItem("Power Supply Box ${psuAmp}A", "12V DC Stabilized", 1, "Unit", applyMargin(psuPrice), "Perangkat"),
        RabLineItem("Kabel RG59 + Power", "Coaxial Shielded Copper", cable, "Meter", applyMargin(9500L), "Material"),
        RabLineItem("Pipa Conduit 20mm", "Pelindung kabel PVC", pipeBars, "Batang", applyMargin(18000L), "Material"),
        RabLineItem("Konektor BNC & DC", "Tipe drat & jack male", bncPairs, "Pcs", applyMargin(12500L), "Material"),
        RabLineItem("Junction Box / Duradus", "Waterproof IP65", junctionBoxes, "Pcs", applyMargin(25000L), "Material"),
        RabLineItem("Jasa Instalasi & Tarik Kabel", "Pemasangan, setting & online HP", cams, "Titik", applyMargin(325000L), "Jasa")
    )
}
