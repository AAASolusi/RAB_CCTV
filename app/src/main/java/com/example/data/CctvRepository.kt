package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class CctvRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Pengguna harus masuk dengan Google terlebih dahulu.")

    private fun handleStreamError(error: Throwable, uid: String, path: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val ex = firestoreError ?: (error as? Exception)
        if (ex != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(ex, OperationType.LIST, path)
        }
        throw error
    }

    // --- Profile ---
    fun observeProfile(): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error -> handleStreamError(error, uid, path) }
        )
    }

    suspend fun saveProfile(
        displayName: String,
        companyName: String,
        phone: String,
        email: String,
        address: String,
        defaultMarginPercent: Long
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Belum login"))
        val docRef = db.collection("users").document(uid)
        val path = docRef.path
        return try {
            val safeName = displayName.trim().ifBlank { "Teknisi CCTV" }.take(80)
            val safeCompany = companyName.trim().take(100)
            val safePhone = phone.trim().take(30)
            val safeEmail = email.trim().take(120)
            val safeAddress = address.trim().take(240)
            val safeMargin = defaultMarginPercent.coerceIn(0L, 100L)

            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "displayName" to safeName,
                        "companyName" to safeCompany,
                        "phone" to safePhone,
                        "email" to safeEmail,
                        "address" to safeAddress,
                        "defaultMarginPercent" to safeMargin,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to safeName,
                        "companyName" to safeCompany,
                        "phone" to safePhone,
                        "email" to safeEmail,
                        "address" to safeAddress,
                        "defaultMarginPercent" to safeMargin,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- Projects ---
    fun observeProjects(): Flow<List<CctvProject>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/projects"
        emitAll(
            db.collection("users").document(uid).collection("projects")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CctvProject::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error -> handleStreamError(error, uid, path) }
        )
    }

    suspend fun addProject(project: CctvProject): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Belum login"))
        val docRef = db.collection("users").document(uid).collection("projects").document()
        val path = docRef.path
        return try {
            val safeBuilding = if (project.buildingType in DefaultCatalogData.buildingTypes) project.buildingType else "Rumah"
            val safeStatus = if (project.status in DefaultCatalogData.projectStatuses) project.status else "DRAFT"
            val safeMarkers = project.cameraMarkers.take(64).filter { it.isNotBlank() }

            val payload = mapOf(
                "userId" to uid,
                "title" to project.title.trim().ifBlank { "Proyek CCTV Baru" }.take(120),
                "clientName" to project.clientName.trim().ifBlank { "Pelanggan" }.take(100),
                "clientPhone" to project.clientPhone.trim().take(30),
                "location" to project.location.trim().ifBlank { "Lokasi belum diisi" }.take(200),
                "buildingType" to safeBuilding,
                "status" to safeStatus,
                "brand" to project.brand.trim().ifBlank { "Dahua" }.take(40),
                "cameraCount" to project.cameraCount.coerceIn(1L, 256L),
                "cableMeters" to project.cableMeters.coerceIn(0L, 20000L),
                "hddTerabytes" to project.hddTerabytes.coerceIn(0L, 100L),
                "dvrChannel" to project.dvrChannel.coerceIn(4L, 256L),
                "powerSupplyAmpere" to project.powerSupplyAmpere.coerceIn(0L, 500L),
                "equipmentCost" to project.equipmentCost.coerceAtLeast(0L),
                "materialCost" to project.materialCost.coerceAtLeast(0L),
                "serviceCost" to project.serviceCost.coerceAtLeast(0L),
                "totalCost" to project.totalCost.coerceAtLeast(0L),
                "coveragePercent" to project.coveragePercent.coerceIn(0L, 100L),
                "notes" to project.notes.trim().take(1000),
                "cameraMarkers" to safeMarkers,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProject(project: CctvProject): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Belum login"))
        if (project.id.isBlank()) return Result.failure(IllegalArgumentException("ID proyek kosong"))
        val docRef = db.collection("users").document(uid).collection("projects").document(project.id)
        val path = docRef.path
        return try {
            val safeBuilding = if (project.buildingType in DefaultCatalogData.buildingTypes) project.buildingType else "Rumah"
            val safeStatus = if (project.status in DefaultCatalogData.projectStatuses) project.status else "DRAFT"
            val safeMarkers = project.cameraMarkers.take(64).filter { it.isNotBlank() }

            docRef.update(
                mapOf(
                    "title" to project.title.trim().ifBlank { "Proyek CCTV" }.take(120),
                    "clientName" to project.clientName.trim().ifBlank { "Pelanggan" }.take(100),
                    "clientPhone" to project.clientPhone.trim().take(30),
                    "location" to project.location.trim().ifBlank { "Lokasi" }.take(200),
                    "buildingType" to safeBuilding,
                    "status" to safeStatus,
                    "brand" to project.brand.trim().ifBlank { "Dahua" }.take(40),
                    "cameraCount" to project.cameraCount.coerceIn(1L, 256L),
                    "cableMeters" to project.cableMeters.coerceIn(0L, 20000L),
                    "hddTerabytes" to project.hddTerabytes.coerceIn(0L, 100L),
                    "dvrChannel" to project.dvrChannel.coerceIn(4L, 256L),
                    "powerSupplyAmpere" to project.powerSupplyAmpere.coerceIn(0L, 500L),
                    "equipmentCost" to project.equipmentCost.coerceAtLeast(0L),
                    "materialCost" to project.materialCost.coerceAtLeast(0L),
                    "serviceCost" to project.serviceCost.coerceAtLeast(0L),
                    "totalCost" to project.totalCost.coerceAtLeast(0L),
                    "coveragePercent" to project.coveragePercent.coerceIn(0L, 100L),
                    "notes" to project.notes.trim().take(1000),
                    "cameraMarkers" to safeMarkers,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteProject(projectId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Belum login"))
        val docRef = db.collection("users").document(uid).collection("projects").document(projectId)
        val path = docRef.path
        return try {
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Custom Catalog Items ---
    fun observeCatalogItems(): Flow<List<CatalogItem>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/catalog_items"
        emitAll(
            db.collection("users").document(uid).collection("catalog_items")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CatalogItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error -> handleStreamError(error, uid, path) }
        )
    }

    suspend fun addCatalogItem(item: CatalogItem): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Belum login"))
        val docRef = db.collection("users").document(uid).collection("catalog_items").document()
        val path = docRef.path
        return try {
            val validCat = if (item.category in DefaultCatalogData.categories.drop(1)) item.category else "Kamera"
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "name" to item.name.trim().ifBlank { "Material CCTV" }.take(120),
                    "brand" to item.brand.trim().ifBlank { "Dahua" }.take(40),
                    "category" to validCat,
                    "spec" to item.spec.trim().take(160),
                    "unit" to item.unit.trim().ifBlank { "Unit" }.take(24),
                    "unitPrice" to item.unitPrice.coerceIn(0L, 500_000_000L),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteCatalogItem(itemId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Belum login"))
        val docRef = db.collection("users").document(uid).collection("catalog_items").document(itemId)
        val path = docRef.path
        return try {
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Technicians & Warranties ---
    fun observeTechnicians(): Flow<List<TechnicianRecord>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/technicians"
        emitAll(
            db.collection("users").document(uid).collection("technicians")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(TechnicianRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error -> handleStreamError(error, uid, path) }
        )
    }

    suspend fun addTechnician(record: TechnicianRecord): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Belum login"))
        val docRef = db.collection("users").document(uid).collection("technicians").document()
        val path = docRef.path
        return try {
            val validStatus = if (record.status in listOf("TERSEDIA", "BERTUGAS", "GARANSI")) record.status else "TERSEDIA"
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "name" to record.name.trim().ifBlank { "Teknisi" }.take(100),
                    "role" to record.role.trim().ifBlank { "Teknisi Instalasi" }.take(60),
                    "phone" to record.phone.trim().take(30),
                    "activeProjectTitle" to record.activeProjectTitle.trim().take(120),
                    "warrantyMonths" to record.warrantyMonths.coerceIn(0L, 60L),
                    "status" to validStatus,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteTechnician(techId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Belum login"))
        val docRef = db.collection("users").document(uid).collection("technicians").document(techId)
        val path = docRef.path
        return try {
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Notifications ---
    fun observeNotifications(): Flow<List<NotificationItem>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/notifications"
        emitAll(
            db.collection("users").document(uid).collection("notifications")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(NotificationItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error -> handleStreamError(error, uid, path) }
        )
    }

    suspend fun addNotification(title: String, message: String, category: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Belum login"))
        val docRef = db.collection("users").document(uid).collection("notifications").document()
        val path = docRef.path
        return try {
            val validCat = if (category in listOf("PROYEK", "RAB", "GARANSI", "AI")) category else "PROYEK"
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "title" to title.trim().ifBlank { "Notifikasi" }.take(120),
                    "message" to message.trim().ifBlank { "Update proyek terbaru." }.take(300),
                    "category" to validCat,
                    "unread" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun markNotificationRead(notifId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Belum login"))
        val docRef = db.collection("users").document(uid).collection("notifications").document(notifId)
        val path = docRef.path
        return try {
            docRef.update(
                mapOf(
                    "unread" to false,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }
}
