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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.CatalogItem
import com.example.data.DefaultCatalogData
import com.example.data.UiState
import com.example.data.formatRupiah
import com.example.presentation.components.RoundedCard
import com.example.presentation.components.SmartGradientButton
import com.example.presentation.components.SmartTextField
import com.example.presentation.components.WavyBlueHeader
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
fun CatalogScreen(
    customCatalogState: UiState<List<CatalogItem>>,
    onBack: () -> Unit,
    onAddItem: (name: String, brand: String, category: String, spec: String, unit: String, price: Long) -> Unit,
    onDeleteItem: (String) -> Unit
) {
    var selectedBrand by remember { mutableStateOf("Semua") }
    var selectedCategory by remember { mutableStateOf("Semua") }
    var showAddSheet by remember { mutableStateOf(false) }

    val customItems = (customCatalogState as? UiState.Success)?.data.orEmpty()
    val allItems = remember(customItems) {
        customItems + DefaultCatalogData.referenceCatalog
    }

    val filtered = allItems.filter { item ->
        (selectedBrand == "Semua" || item.brand == selectedBrand) &&
            (selectedCategory == "Semua" || item.category == selectedCategory)
    }

    val previewCamera = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_camera_dome)
    } else null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundIce)
    ) {
        WavyBlueHeader(
            title = "Katalog Material",
            onLeadingClick = onBack,
            trailingContent = {
                IconButton(onClick = { showAddSheet = true }) {
                    Icon(Icons.Rounded.Add, contentDescription = "Tambah Material", tint = Color.White)
                }
            }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.CenterHorizontally)
        ) {
            Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DefaultCatalogData.brands.forEach { br ->
                        FilterChip(
                            selected = selectedBrand == br,
                            onClick = { selectedBrand = br },
                            label = { Text(br) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimaryBlue,
                                selectedLabelColor = Color.White,
                                containerColor = SurfaceWhite
                            )
                        )
                    }
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DefaultCatalogData.categories.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SecondaryNavy,
                                selectedLabelColor = Color.White,
                                containerColor = SurfaceWhite
                            )
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered, key = { it.id }) { item ->
                    val isCustom = !item.id.startsWith("ref_")
                    RoundedCard(contentPadding = PaddingValues(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (item.category == "Kamera") {
                                AsyncImage(
                                    model = R.drawable.img_camera_dome,
                                    contentDescription = item.name,
                                    placeholder = previewCamera,
                                    error = previewCamera,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color.White)
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(ActivePillBlue),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.Inventory2, contentDescription = null, tint = PrimaryBlue)
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${item.brand} • ${item.category}" + if (isCustom) " (Custom)" else "",
                                    style = MaterialTheme.typography.labelSmall.copy(color = PrimaryBlue, fontWeight = FontWeight.SemiBold)
                                )
                                Text(
                                    text = item.name,
                                    style = MaterialTheme.typography.titleSmall.copy(color = SecondaryNavy, fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = item.spec,
                                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${formatRupiah(item.unitPrice)} / ${item.unit}",
                                    style = TabularNumberStyle.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                                )
                            }
                            if (isCustom) {
                                IconButton(onClick = { onDeleteItem(item.id) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Hapus", tint = ErrorRed)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddSheet) {
        AddCatalogItemSheet(
            onDismiss = { showAddSheet = false },
            onSave = { name, brand, cat, spec, unit, price ->
                showAddSheet = false
                onAddItem(name, brand, cat, spec, unit, price)
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddCatalogItemSheet(
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, Long) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf("") }
    var brand by remember { mutableStateOf("Dahua") }
    var category by remember { mutableStateOf("Kamera") }
    var spec by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf("Unit") }
    var priceText by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = BottomSheetShape,
        containerColor = SurfaceWhite
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Tambah Material Custom", style = MaterialTheme.typography.headlineMedium.copy(color = SecondaryNavy, fontWeight = FontWeight.Bold))
            SmartTextField(name, { name = it }, "Nama Produk / Material")
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DefaultCatalogData.brands.drop(1).forEach { br ->
                    FilterChip(selected = brand == br, onClick = { brand = br }, label = { Text(br) })
                }
            }
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DefaultCatalogData.categories.drop(1).forEach { cat ->
                    FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
                }
            }
            SmartTextField(spec, { spec = it }, "Spesifikasi Singkat")
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SmartTextField(unit, { unit = it }, "Satuan", modifier = Modifier.weight(1f))
                SmartTextField(
                    priceText,
                    { priceText = it.filter(Char::isDigit) },
                    "Harga (Rp)",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1.4f)
                )
            }
            SmartGradientButton(
                text = "Simpan ke Katalog",
                enabled = name.isNotBlank() && (priceText.toLongOrNull() ?: 0L) > 0L,
                onClick = { onSave(name, brand, category, spec, unit, priceText.toLongOrNull() ?: 0L) },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(22.dp))
        }
    }
}
