package com.example.data

object DefaultCatalogData {
    val brands = listOf("Semua", "Dahua", "Hikvision", "HiLook", "Ezviz", "Imou", "UNV")
    val categories = listOf("Semua", "Kamera", "DVR / NVR", "Kabel", "Storage", "Power Supply", "Aksesoris", "Jasa")
    val buildingTypes = listOf("Rumah", "Ruko", "Kantor", "Gudang", "Toko", "Pabrik")
    val projectStatuses = listOf("DRAFT", "SURVEY", "QUOTATION", "ACTIVE", "COMPLETED")

    val referenceCatalog: List<CatalogItem> = listOf(
        CatalogItem(id = "ref_1", name = "Kamera Dome 2MP Full HD", brand = "Dahua", category = "Kamera", spec = "HAC-T1A21P • IR 20m • Lensa 2.8mm", unit = "Unit", unitPrice = 385000),
        CatalogItem(id = "ref_2", name = "Kamera Bullet 2MP Outdoor", brand = "Dahua", category = "Kamera", spec = "HAC-B1A21P • IP67 • Full Color Option", unit = "Unit", unitPrice = 415000),
        CatalogItem(id = "ref_3", name = "XVR 4 Channel Cooper", brand = "Dahua", category = "DVR / NVR", spec = "H.265+ • Up to 1080N • HDMI/VGA", unit = "Unit", unitPrice = 980000),
        CatalogItem(id = "ref_4", name = "XVR 8 Channel 5-in-1", brand = "Dahua", category = "DVR / NVR", spec = "SMD Plus • Dual Stream • 1 SATA", unit = "Unit", unitPrice = 1550000),
        CatalogItem(id = "ref_5", name = "Kamera ColorVu 2MP Indoor", brand = "Hikvision", category = "Kamera", spec = "DS-2CE76D0T • 24/7 Color • 2.8mm", unit = "Unit", unitPrice = 425000),
        CatalogItem(id = "ref_6", name = "DVR 8 Channel AcuSense", brand = "Hikvision", category = "DVR / NVR", spec = "iDS-7208HQHI • Smart Human Detection", unit = "Unit", unitPrice = 1850000),
        CatalogItem(id = "ref_7", name = "Kamera Turret 2MP", brand = "HiLook", category = "Kamera", spec = "THC-T120-PC • EXIR 20m", unit = "Unit", unitPrice = 345000),
        CatalogItem(id = "ref_8", name = "IP Camera H6c Pro 2K", brand = "Ezviz", category = "Kamera", spec = "Pan & Tilt • WiFi • Audio 2 Arah", unit = "Unit", unitPrice = 465000),
        CatalogItem(id = "ref_9", name = "Cruiser SE+ Outdoor 4MP", brand = "Imou", category = "Kamera", spec = "Smart Tracking • Siren • IP66", unit = "Unit", unitPrice = 695000),
        CatalogItem(id = "ref_10", name = "IP Camera Bullet 4MP PoE", brand = "UNV", category = "Kamera", spec = "IPC2124LE • Ultra 265 • Metal", unit = "Unit", unitPrice = 740000),
        CatalogItem(id = "ref_11", name = "Kabel RG59 + Power (Roll)", brand = "Dahua", category = "Kabel", spec = "100 Meter • Pure Copper Core", unit = "Roll", unitPrice = 490000),
        CatalogItem(id = "ref_12", name = "Kabel LAN Cat6 Outdoor", brand = "Hikvision", category = "Kabel", spec = "305 Meter • DS-1LN6U • Anti UV", unit = "Roll", unitPrice = 1480000),
        CatalogItem(id = "ref_13", name = "HDD SkyHawk 1TB Surveillance", brand = "UNV", category = "Storage", spec = "SATA 3.5\" • 24/7 Workload", unit = "Unit", unitPrice = 820000),
        CatalogItem(id = "ref_14", name = "HDD Purple 2TB Surveillance", brand = "Hikvision", category = "Storage", spec = "SATA 3.5\" • AllFrame AI", unit = "Unit", unitPrice = 1320000),
        CatalogItem(id = "ref_15", name = "Power Supply Box 12V 10A", brand = "Dahua", category = "Power Supply", spec = "8 Channel • Fuse Protection", unit = "Unit", unitPrice = 285000),
        CatalogItem(id = "ref_16", name = "Pipa Conduit 20mm", brand = "HiLook", category = "Aksesoris", spec = "Panjang 2.9m • High Impact PVC", unit = "Batang", unitPrice = 18000),
        CatalogItem(id = "ref_17", name = "Jasa Instalasi per Titik", brand = "Dahua", category = "Jasa", spec = "Tarik kabel, setting DVR & Online HP", unit = "Titik", unitPrice = 325000)
    )
}
