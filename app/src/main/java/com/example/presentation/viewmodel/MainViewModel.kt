package com.example.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CameraMarker
import com.example.data.CatalogItem
import com.example.data.CctvProject
import com.example.data.CctvRepository
import com.example.data.NotificationItem
import com.example.data.TechnicianRecord
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.buildRabBreakdown
import com.example.data.recommendedDvrChannels
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(
    private val repository: CctvRepository
) : ViewModel() {

    private fun unwrapAndCatch(
        error: Throwable,
        fallbackMsg: String
    ): UiState.Error {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val root = firestoreError ?: error
        return UiState.Error(root.message ?: fallbackMsg)
    }

    val profileState: StateFlow<UiState<UserProfile?>> = repository.observeProfile()
        .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
        .catch { emit(unwrapAndCatch(it, "Gagal memuat profil")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val projectsState: StateFlow<UiState<List<CctvProject>>> = repository.observeProjects()
        .map<List<CctvProject>, UiState<List<CctvProject>>> { UiState.Success(it) }
        .catch { emit(unwrapAndCatch(it, "Gagal memuat daftar proyek")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val catalogState: StateFlow<UiState<List<CatalogItem>>> = repository.observeCatalogItems()
        .map<List<CatalogItem>, UiState<List<CatalogItem>>> { UiState.Success(it) }
        .catch { emit(unwrapAndCatch(it, "Gagal memuat katalog material")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val techniciansState: StateFlow<UiState<List<TechnicianRecord>>> = repository.observeTechnicians()
        .map<List<TechnicianRecord>, UiState<List<TechnicianRecord>>> { UiState.Success(it) }
        .catch { emit(unwrapAndCatch(it, "Gagal memuat data teknisi")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val notificationsState: StateFlow<UiState<List<NotificationItem>>> = repository.observeNotifications()
        .map<List<NotificationItem>, UiState<List<NotificationItem>>> { UiState.Success(it) }
        .catch { emit(unwrapAndCatch(it, "Gagal memuat notifikasi")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    private val _selectedProjectId = MutableStateFlow<String?>(null)
    val selectedProjectId: StateFlow<String?> = _selectedProjectId.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    fun selectProject(projectId: String?) {
        _selectedProjectId.value = projectId
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun showMessage(msg: String) {
        _toastMessage.value = msg
    }

    fun createProject(
        title: String,
        clientName: String,
        clientPhone: String,
        location: String,
        buildingType: String,
        brand: String,
        cameraCount: Int,
        cableMeters: Int,
        hddTb: Int,
        notes: String,
        onCreated: (String) -> Unit = {}
    ) {
        val margin = (profileState.value as? UiState.Success)?.data?.defaultMarginPercent?.toInt() ?: 0
        val temp = CctvProject(
            title = title,
            clientName = clientName,
            clientPhone = clientPhone,
            location = location,
            buildingType = buildingType,
            status = "ACTIVE",
            brand = brand,
            cameraCount = cameraCount.toLong().coerceIn(1L, 256L),
            cableMeters = cableMeters.toLong().coerceIn(0L, 20000L),
            hddTerabytes = hddTb.toLong().coerceIn(1L, 100L),
            dvrChannel = recommendedDvrChannels(cameraCount).toLong(),
            powerSupplyAmpere = (cameraCount * 2).coerceAtLeast(5).toLong(),
            coveragePercent = (72 + cameraCount * 6).coerceAtMost(99).toLong(),
            notes = notes,
            cameraMarkers = CameraMarker.defaultFourCorner.take(cameraCount.coerceIn(1, 8)).map { it.encode() }
        )
        val breakdown = buildRabBreakdown(temp, marginPercent = margin)
        val eqCost = breakdown.filter { it.category == "Perangkat" }.sumOf { it.subtotal }
        val matCost = breakdown.filter { it.category == "Material" }.sumOf { it.subtotal }
        val svcCost = breakdown.filter { it.category == "Jasa" }.sumOf { it.subtotal }
        val finalProject = temp.copy(
            equipmentCost = eqCost,
            materialCost = matCost,
            serviceCost = svcCost,
            totalCost = eqCost + matCost + svcCost
        )

        viewModelScope.launch {
            val result = repository.addProject(finalProject)
            result.onSuccess { id ->
                _selectedProjectId.value = id
                repository.addNotification(
                    title = "Proyek Baru Dibuat",
                    message = "$title (${cameraCount} kamera $brand) telah tersimpan dengan estimasi RAB.",
                    category = "PROYEK"
                )
                _toastMessage.value = "Proyek berhasil disimpan!"
                onCreated(id)
            }.onFailure { err ->
                _toastMessage.value = err.localizedMessage ?: "Gagal menyimpan proyek."
            }
        }
    }

    fun updateProjectFloorPlan(
        project: CctvProject,
        markers: List<CameraMarker>,
        coveragePercent: Int
    ) {
        val camCount = markers.size.coerceAtLeast(1)
        val margin = (profileState.value as? UiState.Success)?.data?.defaultMarginPercent?.toInt() ?: 0
        val updatedDraft = project.copy(
            cameraCount = camCount.toLong(),
            dvrChannel = recommendedDvrChannels(camCount).toLong(),
            cableMeters = (camCount * 25).toLong(),
            powerSupplyAmpere = (camCount * 2).coerceAtLeast(5).toLong(),
            coveragePercent = coveragePercent.toLong().coerceIn(0L, 100L),
            cameraMarkers = markers.map { it.encode() }
        )
        val breakdown = buildRabBreakdown(updatedDraft, marginPercent = margin)
        val eqCost = breakdown.filter { it.category == "Perangkat" }.sumOf { it.subtotal }
        val matCost = breakdown.filter { it.category == "Material" }.sumOf { it.subtotal }
        val svcCost = breakdown.filter { it.category == "Jasa" }.sumOf { it.subtotal }
        val finalProject = updatedDraft.copy(
            equipmentCost = eqCost,
            materialCost = matCost,
            serviceCost = svcCost,
            totalCost = eqCost + matCost + svcCost
        )

        viewModelScope.launch {
            repository.updateProject(finalProject).onSuccess {
                _toastMessage.value = "Denah & RAB diperbarui ($camCount kamera, $coveragePercent% tercover)"
            }.onFailure { err ->
                _toastMessage.value = err.localizedMessage ?: "Gagal menyimpan denah."
            }
        }
    }

    fun updateProjectStatus(project: CctvProject, newStatus: String) {
        viewModelScope.launch {
            repository.updateProject(project.copy(status = newStatus)).onSuccess {
                _toastMessage.value = "Status proyek diubah ke $newStatus"
            }.onFailure { err ->
                _toastMessage.value = err.localizedMessage ?: "Gagal mengubah status."
            }
        }
    }

    fun deleteProject(projectId: String) {
        viewModelScope.launch {
            repository.deleteProject(projectId).onSuccess {
                if (_selectedProjectId.value == projectId) _selectedProjectId.value = null
                _toastMessage.value = "Proyek dihapus."
            }.onFailure { err ->
                _toastMessage.value = err.localizedMessage ?: "Gagal menghapus proyek."
            }
        }
    }

    fun addCatalogItem(name: String, brand: String, category: String, spec: String, unit: String, price: Long) {
        viewModelScope.launch {
            repository.addCatalogItem(
                CatalogItem(name = name, brand = brand, category = category, spec = spec, unit = unit, unitPrice = price)
            ).onSuccess {
                _toastMessage.value = "Material ditambahkan ke katalog."
            }.onFailure { err ->
                _toastMessage.value = err.localizedMessage ?: "Gagal menambah material."
            }
        }
    }

    fun deleteCatalogItem(itemId: String) {
        viewModelScope.launch {
            repository.deleteCatalogItem(itemId).onSuccess {
                _toastMessage.value = "Material dihapus."
            }.onFailure { err ->
                _toastMessage.value = err.localizedMessage ?: "Gagal menghapus material."
            }
        }
    }

    fun addTechnician(name: String, role: String, phone: String, projectTitle: String, warrantyMonths: Long, status: String) {
        viewModelScope.launch {
            repository.addTechnician(
                TechnicianRecord(
                    name = name,
                    role = role,
                    phone = phone,
                    activeProjectTitle = projectTitle,
                    warrantyMonths = warrantyMonths,
                    status = status
                )
            ).onSuccess {
                _toastMessage.value = "Data teknisi & garansi disimpan."
            }.onFailure { err ->
                _toastMessage.value = err.localizedMessage ?: "Gagal menyimpan teknisi."
            }
        }
    }

    fun deleteTechnician(techId: String) {
        viewModelScope.launch {
            repository.deleteTechnician(techId).onSuccess {
                _toastMessage.value = "Data teknisi dihapus."
            }.onFailure { err ->
                _toastMessage.value = err.localizedMessage ?: "Gagal menghapus teknisi."
            }
        }
    }

    fun markNotificationRead(notifId: String) {
        viewModelScope.launch {
            repository.markNotificationRead(notifId)
        }
    }

    fun saveProfile(
        displayName: String,
        companyName: String,
        phone: String,
        email: String,
        address: String,
        marginPercent: Long
    ) {
        viewModelScope.launch {
            repository.saveProfile(displayName, companyName, phone, email, address, marginPercent)
                .onSuccess {
                    _toastMessage.value = "Profil & pengaturan quotation tersimpan."
                }.onFailure { err ->
                    _toastMessage.value = err.localizedMessage ?: "Gagal menyimpan profil."
                }
        }
    }
}
