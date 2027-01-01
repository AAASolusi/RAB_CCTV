package com.example.data

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.security.MessageDigest
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val GATE_BASE_URL = "https://gen-lang-client-0396131904-default-rtdb.firebaseio.com"
private const val GATE_PREF = "aaasolusi_gate_pref"
private const val KEY_SAVED_LICENSE = "saved_license_key"
private const val KEY_SAVED_EMAIL = "saved_email_user"
private const val KEY_SAVED_EMAIL_HASH = "saved_email_hash"
private const val ERR_NETWORK = "__NETWORK_ERROR__"
private const val NET_ERR_FLAG = "__aaa_net_err__"

data class GateConfig(
    val themePreset: String = "LIGHT_CLEAN",
    val uiStyle: String = "FLOATING_GLASS",
    val logoUrl: String = "",
    val badgeText: String = "TERKUNCI",
    val dialogTitle: String = "Aktivasi Aplikasi",
    val dialogSubtitle: String = "Masukkan akun atau lisensi untuk membuka RAB CCTV Smart",
    val priceMonthly: String = "",
    val priceLifetime: String = "",
    val loginMethod: String = "LICENSE_KEY",
    val loginButtonText: String = "Masuk",
    val showHwid: Boolean = true,
    val showGetKey: Boolean = true,
    val getKeyButtonText: String = "Beli Key",
    val adminUrl: String = "",
    val footerText: String = "Dilindungi Sistem Lisensi • RAB CCTV Smart",
    val licenseEnabled: Boolean = true
) {
    val isEmailMode: Boolean
        get() = loginMethod.equals("EMAIL_PASSWORD", ignoreCase = true)

    val isGlass: Boolean
        get() = uiStyle.equals("FLOATING_GLASS", ignoreCase = true)

    companion object {
        fun fromJson(json: JSONObject?): GateConfig {
            if (json == null || json.length() == 0) return GateConfig()
            return GateConfig(
                themePreset = json.optString("themePreset", "OBSIDIAN_CYAN").ifBlank { "OBSIDIAN_CYAN" },
                uiStyle = json.optString("uiStyle", "CLASSIC").ifBlank { "CLASSIC" },
                logoUrl = json.optString("logoUrl", "").trim(),
                badgeText = json.optString("badgeText", "TERKUNCI").ifBlank { "TERKUNCI" },
                dialogTitle = json.optString("dialogTitle", "Aktivasi Aplikasi").ifBlank { "Aktivasi Aplikasi" },
                dialogSubtitle = json.optString("dialogSubtitle", "").trim(),
                priceMonthly = json.optString("priceMonthly", "").trim(),
                priceLifetime = json.optString("priceLifetime", "").trim(),
                loginMethod = json.optString("loginMethod", "LICENSE_KEY").ifBlank { "LICENSE_KEY" },
                loginButtonText = json.optString("loginButtonText", "Masuk").ifBlank { "Masuk" },
                showHwid = json.optBoolean("showHwid", true),
                showGetKey = json.optBoolean("showGetKey", true),
                getKeyButtonText = json.optString("getKeyButtonText", "Beli Key").ifBlank { "Beli Key" },
                adminUrl = json.optString("adminUrl", "").trim(),
                footerText = json.optString("footerText", "Dilindungi Sistem Lisensi").ifBlank { "Dilindungi Sistem Lisensi" },
                licenseEnabled = json.optBoolean("licenseEnabled", true)
            )
        }
    }
}

data class GateUpdateInfo(
    val maintenanceEnabled: Boolean = false,
    val maintenanceMessage: String = "Server sedang perbaikan.",
    val isEnabled: Boolean = false,
    val isForceUpdate: Boolean = false,
    val versionCode: Int = 0,
    val minVersionCode: Int = 1,
    val versionName: String = "Terbaru",
    val title: String = "Update Tersedia",
    val changelog: String = "• Peningkatan performa & stabilitas aplikasi\n• Perbaikan bug dan keamanan terbaru",
    val downloadUrl: String = ""
) {
    companion object {
        private const val DEFAULT_CHANGELOG =
            "• Peningkatan performa & stabilitas aplikasi\n• Perbaikan bug dan keamanan terbaru"

        fun fromJson(json: JSONObject?): GateUpdateInfo {
            if (json == null || json.length() == 0) return GateUpdateInfo()
            val rawLog = json.optString("changelog", "").trim()
            return GateUpdateInfo(
                maintenanceEnabled = json.optBoolean("maintenanceEnabled", false),
                maintenanceMessage = json.optString("maintenanceMessage", "Server sedang perbaikan.")
                    .ifBlank { "Server sedang perbaikan." },
                isEnabled = json.optBoolean("isEnabled", json.optBoolean("enabled", false)),
                isForceUpdate = json.optBoolean("isForceUpdate", false),
                versionCode = json.optInt("versionCode", json.optInt("build", 0)),
                minVersionCode = json.optInt("minVersionCode", 1),
                versionName = json.optString("versionName", "Terbaru").trim().ifBlank { "Terbaru" },
                title = json.optString("title", "Update Tersedia").ifBlank { "Update Tersedia" },
                changelog = rawLog.ifBlank { DEFAULT_CHANGELOG },
                downloadUrl = json.optString("downloadUrl", json.optString("apkUrl", "")).trim()
            )
        }
    }
}

sealed interface GateStage {
    data class Loading(val message: String, val config: GateConfig = GateConfig()) : GateStage
    data class Update(
        val config: GateConfig,
        val update: GateUpdateInfo,
        val currentVersionCode: Int,
        val isForce: Boolean
    ) : GateStage

    data class Login(
        val config: GateConfig,
        val update: GateUpdateInfo,
        val errorMessage: String? = null,
        val isMaintenance: Boolean = false
    ) : GateStage

    data class Unlocked(
        val config: GateConfig,
        val update: GateUpdateInfo
    ) : GateStage
}

sealed interface GateActionResult {
    data class Success(val message: String) : GateActionResult
    data class Pending(val message: String) : GateActionResult
    data class Error(val message: String) : GateActionResult
}

object AaaSolusiGateClient {
    const val WATCHDOG_INTERVAL_MS = 30_000L
    const val MIN_RESUME_CHECK_MS = 15_000L

    @Volatile
    private var lastConfig: GateConfig = GateConfig()

    fun getLastConfig(): GateConfig = lastConfig

    fun isValidHttpsUrl(rawUrl: String): Boolean {
        val trimmed = rawUrl.trim()
        if (!trimmed.startsWith("https://", ignoreCase = true)) return false
        return try {
            val uri = URL(trimmed)
            uri.protocol.equals("https", ignoreCase = true) && !uri.host.isNullOrBlank()
        } catch (_: Exception) {
            false
        }
    }

    fun isValidGmail(email: String): Boolean {
        val clean = email.trim().lowercase(Locale.US)
        if (!clean.endsWith("@gmail.com")) return false
        val local = clean.removeSuffix("@gmail.com")
        return local.length in 3..64 &&
            !local.startsWith(".") &&
            !local.endsWith(".") &&
            !local.contains("..") &&
            local.all { it.isLetterOrDigit() || it == '.' || it == '_' || it == '+' }
    }

    fun getHwid(context: Context): String {
        val raw = Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
        return raw?.takeIf { it.isNotBlank() } ?: "UNKNOWN"
    }

    @Suppress("DEPRECATION")
    fun getVersionCode(context: Context): Int {
        return try {
            val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(
                    context.packageName,
                    PackageManager.PackageInfoFlags.of(0)
                )
            } else {
                context.packageManager.getPackageInfo(context.packageName, 0)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                info.longVersionCode.toInt()
            } else {
                info.versionCode
            }
        } catch (_: Exception) {
            1
        }
    }

    fun clearSavedSession(context: Context) {
        context.getSharedPreferences(GATE_PREF, Context.MODE_PRIVATE)
            .edit()
            .remove(KEY_SAVED_LICENSE)
            .remove(KEY_SAVED_EMAIL)
            .remove(KEY_SAVED_EMAIL_HASH)
            .apply()
    }

    fun hasSavedGateSession(context: Context): Boolean {
        val prefs = context.getSharedPreferences(GATE_PREF, Context.MODE_PRIVATE)
        val hasLicense = !prefs.getString(KEY_SAVED_LICENSE, "").isNullOrBlank()
        val hasEmail = !prefs.getString(KEY_SAVED_EMAIL, "").isNullOrBlank() &&
            !prefs.getString(KEY_SAVED_EMAIL_HASH, "").isNullOrBlank()
        return hasLicense || hasEmail
    }

    suspend fun evaluateGateState(
        context: Context,
        skipOptionalUpdate: Boolean = false
    ): GateStage = withContext(Dispatchers.IO) {
        val cfgJson = fetchJson("$GATE_BASE_URL/config.json")
        val updJson = fetchJson("$GATE_BASE_URL/app_update.json")

        val cfg = if (cfgJson != null) GateConfig.fromJson(cfgJson) else lastConfig
        val upd = GateUpdateInfo.fromJson(updJson)
        lastConfig = cfg

        if (upd.maintenanceEnabled) {
            return@withContext GateStage.Login(
                config = cfg,
                update = upd,
                errorMessage = upd.maintenanceMessage,
                isMaintenance = true
            )
        }

        val myCode = getVersionCode(context)
        val isUpdateAvailable = upd.isEnabled && upd.versionCode > myCode
        val isForce = isUpdateAvailable && (upd.isForceUpdate || myCode < upd.minVersionCode)

        if (isForce || (isUpdateAvailable && !skipOptionalUpdate)) {
            return@withContext GateStage.Update(
                config = cfg,
                update = upd,
                currentVersionCode = myCode,
                isForce = isForce
            )
        }

        checkSessionInternal(context, cfg, upd)
    }

    suspend fun checkSessionOnly(
        context: Context,
        cfg: GateConfig,
        upd: GateUpdateInfo
    ): GateStage = withContext(Dispatchers.IO) {
        checkSessionInternal(context, cfg, upd)
    }

    private suspend fun checkSessionInternal(
        context: Context,
        cfg: GateConfig,
        upd: GateUpdateInfo
    ): GateStage {
        if (!cfg.licenseEnabled) {
            return GateStage.Unlocked(cfg, upd)
        }

        val sp = context.getSharedPreferences(GATE_PREF, Context.MODE_PRIVATE)
        val hwid = getHwid(context)

        if (cfg.isEmailMode) {
            val savedEmail = sp.getString(KEY_SAVED_EMAIL, "").orEmpty()
            val savedHash = sp.getString(KEY_SAVED_EMAIL_HASH, "").orEmpty()
            if (savedEmail.isBlank() || savedHash.isBlank()) {
                return GateStage.Login(cfg, upd, errorMessage = null, isMaintenance = false)
            }
            val err = validateEmailUserInternal(savedEmail, null, savedHash, hwid).error
            return if (err == null || err == ERR_NETWORK) {
                GateStage.Unlocked(cfg, upd)
            } else {
                sp.edit().remove(KEY_SAVED_EMAIL).remove(KEY_SAVED_EMAIL_HASH).apply()
                GateStage.Login(cfg, upd, errorMessage = err, isMaintenance = false)
            }
        } else {
            val savedKey = sp.getString(KEY_SAVED_LICENSE, "").orEmpty()
            if (savedKey.isBlank()) {
                return GateStage.Login(cfg, upd, errorMessage = null, isMaintenance = false)
            }
            val err = validateLicenseInternal(savedKey, hwid)
            return if (err == null || err == ERR_NETWORK) {
                GateStage.Unlocked(cfg, upd)
            } else {
                sp.edit().remove(KEY_SAVED_LICENSE).apply()
                GateStage.Login(cfg, upd, errorMessage = err, isMaintenance = false)
            }
        }
    }

    suspend fun loginWithLicense(
        context: Context,
        rawKey: String
    ): GateActionResult = withContext(Dispatchers.IO) {
        val key = rawKey.trim()
        if (key.isEmpty()) {
            return@withContext GateActionResult.Error("License key wajib diisi.")
        }
        val hwid = getHwid(context)
        val err = validateLicenseInternal(key, hwid)
        if (err == null) {
            context.getSharedPreferences(GATE_PREF, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_SAVED_LICENSE, key)
                .apply()
            GateActionResult.Success("✓ Lisensi aktif! Membuka aplikasi...")
        } else {
            val msg = if (err == ERR_NETWORK) {
                "Koneksi internet bermasalah. Coba beberapa saat lagi."
            } else {
                err
            }
            GateActionResult.Error(msg)
        }
    }

    suspend fun loginWithEmail(
        context: Context,
        rawEmail: String,
        password: String
    ): GateActionResult = withContext(Dispatchers.IO) {
        val cleanEmail = rawEmail.trim().lowercase(Locale.US)
        if (!isValidGmail(cleanEmail)) {
            return@withContext GateActionResult.Error("Gunakan alamat Gmail aktif (@gmail.com).")
        }
        if (password.length < 6) {
            return@withContext GateActionResult.Error("Password minimal 6 karakter.")
        }
        val hwid = getHwid(context)
        val result = validateEmailUserInternal(cleanEmail, password, null, hwid)
        if (result.error == null && result.storedHash.isNotEmpty()) {
            context.getSharedPreferences(GATE_PREF, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_SAVED_EMAIL, cleanEmail)
                .putString(KEY_SAVED_EMAIL_HASH, result.storedHash)
                .apply()
            GateActionResult.Success("✓ Akun aktif! Membuka aplikasi...")
        } else {
            val errMsg = when (result.error) {
                ERR_NETWORK -> "Koneksi internet bermasalah. Coba beberapa saat lagi."
                null -> "Gagal login."
                else -> result.error
            }
            if (errMsg.lowercase(Locale.US).contains("menunggu persetujuan")) {
                GateActionResult.Pending(errMsg)
            } else {
                GateActionResult.Error(errMsg)
            }
        }
    }

    suspend fun registerWithEmail(
        context: Context,
        rawEmail: String,
        password: String,
        confirmPassword: String
    ): GateActionResult = withContext(Dispatchers.IO) {
        val cleanEmail = rawEmail.trim().lowercase(Locale.US)
        if (!isValidGmail(cleanEmail)) {
            return@withContext GateActionResult.Error("Wajib menggunakan alamat Gmail aktif (@gmail.com).")
        }
        if (password.length < 6) {
            return@withContext GateActionResult.Error("Password minimal 6 karakter.")
        }
        if (password != confirmPassword) {
            return@withContext GateActionResult.Error("Konfirmasi password tidak sama.")
        }

        val hwid = getHwid(context)
        try {
            val userId = emailToUserId(cleanEmail)
            val existing = fetchJsonStrict("$GATE_BASE_URL/email_users/$userId.json")
            if (existing != null && existing.optBoolean(NET_ERR_FLAG, false)) {
                return@withContext GateActionResult.Error(
                    "Gagal terhubung ke server. Periksa koneksi internet Anda."
                )
            }
            if (existing != null) {
                return@withContext GateActionResult.Error(
                    "Gmail ini sudah terdaftar. Silakan masuk atau tunggu approval admin."
                )
            }

            val salt = generateSaltHex()
            val hash = sha256Hex("$salt:$password")
            val payload = JSONObject().apply {
                put("userId", userId)
                put("email", cleanEmail)
                put("passwordSalt", salt)
                put("passwordHash", hash)
                put("status", "PENDING")
                put("expiryDate", "")
                put("expiryTimestamp", 0L)
                put("boundDevice", hwid)
                put("hwid", hwid)
                put("deviceModel", "${Build.MANUFACTURER} ${Build.MODEL}")
                put("createdAt", SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.US).format(Date()))
                put("note", "")
                put("isBanned", false)
                put("active", false)
            }
            val ok = putJson("$GATE_BASE_URL/email_users/$userId.json", payload)
            if (ok) {
                GateActionResult.Pending(
                    "Akun berhasil dibuat! Menunggu admin menyetujui & menentukan masa aktif."
                )
            } else {
                GateActionResult.Error("Gagal mendaftarkan akun.")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            GateActionResult.Error("Gagal mendaftarkan akun.")
        }
    }

    private data class EmailValidationOutcome(
        val error: String?,
        val storedHash: String = ""
    )

    private suspend fun validateEmailUserInternal(
        email: String,
        plainPassword: String?,
        savedHash: String?,
        hwid: String
    ): EmailValidationOutcome {
        return try {
            val cleanEmail = email.trim().lowercase(Locale.US)
            if (!isValidGmail(cleanEmail)) {
                return EmailValidationOutcome("Gunakan alamat Gmail aktif (@gmail.com).")
            }
            val userId = emailToUserId(cleanEmail)
            val data = fetchJsonStrict("$GATE_BASE_URL/email_users/$userId.json")
                ?: return EmailValidationOutcome("Akun Gmail belum terdaftar. Silakan pilih tab Daftar.")
            if (data.optBoolean(NET_ERR_FLAG, false)) {
                return EmailValidationOutcome(ERR_NETWORK)
            }

            val salt = data.optString("passwordSalt", "")
            val storedHash = data.optString("passwordHash", "")
            if (storedHash.isEmpty()) {
                return EmailValidationOutcome("Data kredensial akun tidak valid.")
            }
            val credentialValid = if (plainPassword != null) {
                MessageDigest.isEqual(
                    sha256Hex("$salt:$plainPassword").toByteArray(Charsets.UTF_8),
                    storedHash.toByteArray(Charsets.UTF_8)
                )
            } else {
                !savedHash.isNullOrEmpty() && MessageDigest.isEqual(
                    storedHash.toByteArray(Charsets.UTF_8),
                    savedHash.toByteArray(Charsets.UTF_8)
                )
            }
            if (!credentialValid) {
                return EmailValidationOutcome("Password salah. Silakan periksa kembali.")
            }

            val st = data.optString("status", "PENDING").uppercase(Locale.US)
            if (data.optBoolean("isBanned", false) || st == "BANNED" || st == "SUSPENDED") {
                return EmailValidationOutcome("Akun ini sedang diblokir oleh admin.")
            }
            if (st == "REJECTED") {
                return EmailValidationOutcome("Pendaftaran akun ditolak oleh admin.")
            }
            val expStr = data.optString("expiryDate", "").trim()
            if (st == "PENDING" || expStr.isEmpty()) {
                return EmailValidationOutcome("Akun masih menunggu persetujuan & masa aktif dari admin.")
            }
            val expErr = checkExpiryError(expStr, data.optLong("expiryTimestamp", 0L), isLicense = false)
            if (expErr != null) {
                return EmailValidationOutcome(expErr)
            }

            val bound = data.optString("boundDevice", data.optString("hwid", "")).trim()
            if (bound.isNotEmpty() && bound != "No Device Bound" && !bound.equals(hwid, ignoreCase = true)) {
                return EmailValidationOutcome("Akun sudah terikat di perangkat lain. Minta admin reset HWID.")
            }
            if (bound.isEmpty() || bound == "No Device Bound") {
                val patch = JSONObject().apply {
                    put("boundDevice", hwid)
                    put("hwid", hwid)
                    put("deviceModel", "${Build.MANUFACTURER} ${Build.MODEL}")
                    put("lastLogin", SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.US).format(Date()))
                }
                patchJson("$GATE_BASE_URL/email_users/$userId.json", patch)
            }
            EmailValidationOutcome(null, storedHash)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            EmailValidationOutcome("Gagal memvalidasi akun email.")
        }
    }

    private suspend fun validateLicenseInternal(key: String, hwid: String): String? {
        return try {
            val encoded = URLEncoder.encode(key.trim(), "UTF-8")
            val data = fetchJsonStrict("$GATE_BASE_URL/keys/$encoded.json")
                ?: return "License key tidak ditemukan atau telah dihapus."
            if (data.optBoolean(NET_ERR_FLAG, false)) return ERR_NETWORK

            val st = data.optString("status", "")
            if (
                data.optBoolean("isBanned", false) ||
                st.equals("BANNED", ignoreCase = true) ||
                st.equals("SUSPENDED", ignoreCase = true)
            ) {
                return "Lisensi sedang diblokir sementara oleh admin."
            }

            val expStr = data.optString("expiryDate", data.optString("expiry", "")).trim()
            val expErr = checkExpiryError(expStr, data.optLong("expiryTimestamp", 0L), isLicense = true)
            if (expErr != null) return expErr

            val bound = data.optString("boundDevice", data.optString("hwid", "")).trim()
            if (bound.isNotEmpty() && bound != "No Device Bound" && !bound.equals(hwid, ignoreCase = true)) {
                return "Key sudah terikat di perangkat lain. Minta admin reset HWID."
            }
            if (bound.isEmpty() || bound == "No Device Bound") {
                val patch = JSONObject().apply {
                    put("boundDevice", hwid)
                    put("hwid", hwid)
                    put("deviceModel", "${Build.MANUFACTURER} ${Build.MODEL}")
                    put("lastLogin", SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.US).format(Date()))
                }
                patchJson("$GATE_BASE_URL/keys/$encoded.json", patch)
            }
            null
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            "Gagal memvalidasi lisensi."
        }
    }

    private fun checkExpiryError(expStr: String, expMs: Long, isLicense: Boolean): String? {
        if (expStr.equals("LIFETIME", ignoreCase = true)) return null
        val now = System.currentTimeMillis()
        val label = if (isLicense) "lisensi" else "akun"
        if (expStr.matches(Regex("\\d{2}/\\d{2}/\\d{4}"))) {
            val end = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.US)
                .parse("$expStr 23:59:59")
            if (end != null && now > end.time) {
                return "Masa aktif $label sudah berakhir ($expStr)."
            }
        } else if (expMs > 0L && now > expMs) {
            return "Masa aktif $label sudah berakhir."
        }
        return null
    }

    private fun sha256Hex(input: String): String {
        return try {
            val bytes = MessageDigest.getInstance("SHA-256")
                .digest(input.toByteArray(Charsets.UTF_8))
            buildString(bytes.size * 2) {
                for (b in bytes) {
                    val h = Integer.toHexString(b.toInt() and 0xFF)
                    if (h.length == 1) append('0')
                    append(h)
                }
            }
        } catch (_: Exception) {
            ""
        }
    }

    private fun emailToUserId(email: String): String {
        val full = sha256Hex(email.trim().lowercase(Locale.US))
        return if (full.length > 24) full.substring(0, 24) else full
    }

    private fun generateSaltHex(): String {
        val salt = ByteArray(16)
        SecureRandom().nextBytes(salt)
        return buildString(salt.size * 2) {
            for (b in salt) {
                val h = Integer.toHexString(b.toInt() and 0xFF)
                if (h.length == 1) append('0')
                append(h)
            }
        }
    }

    private suspend fun fetchJson(urlStr: String): JSONObject? {
        val res = fetchJsonStrict(urlStr)
        return if (res != null && res.optBoolean(NET_ERR_FLAG, false)) null else res
    }

    private suspend fun fetchJsonStrict(urlStr: String): JSONObject? {
        repeat(2) { attempt ->
            var conn: HttpURLConnection? = null
            try {
                conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 10_000
                    readTimeout = 10_000
                    requestMethod = "GET"
                }
                val code = conn.responseCode
                if (code in 200..299) {
                    val text = BufferedReader(InputStreamReader(conn.inputStream)).use { br ->
                        br.readText()
                    }.trim()
                    return if (text.isNotEmpty() && text != "null") JSONObject(text) else null
                }
                if (code == 404) return null
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                if (attempt == 0) delay(450L)
            } finally {
                conn?.disconnect()
            }
        }
        return JSONObject().put(NET_ERR_FLAG, true)
    }

    private fun patchJson(urlStr: String, body: JSONObject) {
        var conn: HttpURLConnection? = null
        try {
            conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                requestMethod = "PATCH"
                connectTimeout = 10_000
                readTimeout = 10_000
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
            }
            conn.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            conn.responseCode
        } catch (_: Exception) {
            // Non-fatal metadata update
        } finally {
            conn?.disconnect()
        }
    }

    private fun putJson(urlStr: String, body: JSONObject): Boolean {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                requestMethod = "PUT"
                connectTimeout = 10_000
                readTimeout = 10_000
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
            }
            conn.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            conn.responseCode in 200..299
        } catch (_: Exception) {
            false
        } finally {
            conn?.disconnect()
        }
    }
}
