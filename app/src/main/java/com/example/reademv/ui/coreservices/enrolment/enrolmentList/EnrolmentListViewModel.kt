package com.example.reademv.ui.coreservices.enrolment.enrolmentList

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import com.example.reademv.data.local.remoteConfig.enrolment.EnrolmentEntity
import com.example.reademv.data.repository.EnrolmentRepository
import kotlinx.coroutines.flow.asStateFlow
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.example.reademv.data.repository.SyncResult

@HiltViewModel
class EnrolmentListViewModel @Inject constructor(
    private val enrolmentRepository: EnrolmentRepository
) : ViewModel() {

    companion object {
        private const val TAG = "EnrolmentListViewModel"
    }

    // All enrollments from database
    private val _enrolments = MutableStateFlow<List<EnrolmentEntity>>(emptyList())
    val enrolments: StateFlow<List<EnrolmentEntity>> = _enrolments.asStateFlow()

    // Filtered enrollments based on selected status
    private val _filteredEnrolments = MutableStateFlow<List<EnrolmentEntity>>(emptyList())
    val filteredEnrolments: StateFlow<List<EnrolmentEntity>> = _filteredEnrolments.asStateFlow()

    // Loading state
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // Selected status filter
    private val _selectedStatus = MutableStateFlow("ALL")
    val selectedStatus: StateFlow<String> = _selectedStatus.asStateFlow()

    // Statistics
    private val _statistics = MutableStateFlow(EnrolmentStatistics())
    val statistics: StateFlow<EnrolmentStatistics> = _statistics.asStateFlow()

    // Sync state
    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val _syncResult = MutableStateFlow<SyncResult?>(null)
    val syncResult: StateFlow<SyncResult?> = _syncResult.asStateFlow()


    // Available status options for the segmented buttons
    val statusOptions = listOf("ALL", "PENDING", "SYNCED", "FAILED")

    init {
        Log.d(TAG, "EnrolmentListViewModel initialized")
        loadEnrolments()
    }

    private fun loadEnrolments() {
        Log.d(TAG, "loadEnrolments: Starting to load enrollments")
        viewModelScope.launch {
            try {
                _isLoading.value = true
                Log.d(TAG, "loadEnrolments: Set loading to true")
                
                Log.d(TAG, "loadEnrolments: Calling repository.getAllEnrolments()")
                enrolmentRepository.getAllEnrolments()
                    .onStart {
                        Log.d(TAG, "loadEnrolments: Flow started")
                    }
                    .catch { exception ->
                        Log.e(TAG, "loadEnrolments: Flow error", exception)
                        _isLoading.value = false
                    }
                    .collect { enrolmentList ->
                        Log.d(TAG, "loadEnrolments: Received ${enrolmentList.size} enrollments")
                        if (enrolmentList.isNotEmpty()) {
                            Log.d(TAG, "loadEnrolments: Enrollments: ${enrolmentList.map { "${it.firstName} ${it.lastName} - ${it.status}" }}")
                        } else {
                            Log.d(TAG, "loadEnrolments: No enrollments found")
                        }
                        _enrolments.value = enrolmentList
                        calculateStatistics(enrolmentList)
                        applyFilter()
                        _isLoading.value = false
                        Log.d(TAG, "loadEnrolments: Set loading to false")
                    }
            } catch (e: Exception) {
                Log.e(TAG, "loadEnrolments: Error loading enrollments", e)
                _isLoading.value = false
            }
        }
    }

    /**
     * Calculate statistics from enrollment list
     */
    private fun calculateStatistics(enrolments: List<EnrolmentEntity>) {
        val total = enrolments.size
        val pending = enrolments.count { it.status.toString().uppercase() == "PENDING" }
        val synced = enrolments.count { it.status.toString().uppercase() == "SYNCED" }
        val failed = enrolments.count { it.status.toString().uppercase() == "FAILED" }
        
        val stats = EnrolmentStatistics(
            total = total,
            pending = pending,
            synced = synced,
            failed = failed
        )
        
        Log.d(TAG, "calculateStatistics: Total=$total, Pending=$pending, Synced=$synced, Failed=$failed")
        _statistics.value = stats
    }

    /**
     * Apply the current status filter to the enrollment list
     */
    private fun applyFilter() {
        val allEnrolments = _enrolments.value
        val selectedStatus = _selectedStatus.value
        
        val filtered = if (selectedStatus == "ALL") {
            allEnrolments
        } else {
            allEnrolments.filter { 
                it.status.toString().uppercase() == selectedStatus.uppercase()
            }
        }
        
        Log.d(TAG, "applyFilter: Filtering by '$selectedStatus', showing ${filtered.size} of ${allEnrolments.size} enrollments")
        Log.d(TAG, "applyFilter: Filtered enrollments: ${filtered.map { "${it.firstName} ${it.lastName} - ${it.status}" }}")
        _filteredEnrolments.value = filtered
    }

    /**
     * Called when user selects a different status filter
     */
    fun onStatusFilterChanged(status: String) {
        Log.d(TAG, "onStatusFilterChanged: $status")
        _selectedStatus.value = status
        applyFilter()
    }

    /**
     * Delete an enrollment (placeholder for future implementation)
     */
    fun deleteEnrolment(enrolment: EnrolmentEntity) {
        Log.d(TAG, "deleteEnrolment: Deleting enrollment ${enrolment.firstName} ${enrolment.lastName}")
        viewModelScope.launch {
            try {
                // TODO: Implement delete functionality
                 enrolmentRepository.deleteEnrolment(enrolment)
                Log.d(TAG, "deleteEnrolment: Delete functionality not implemented yet")
            } catch (e: Exception) {
                Log.e(TAG, "deleteEnrolment: Error deleting enrollment", e)
                // Handle error
            }
        }
    }

    /**
     * Edit an enrollment (placeholder for future implementation)
     */
    fun editEnrolment(enrolment: EnrolmentEntity) {
        Log.d(TAG, "editEnrolment: Edit enrollment ${enrolment.firstName} ${enrolment.lastName}")
        // TODO: Navigate to edit screen or handle edit action
    }

    /**
     * Refresh the enrollment list
     */
    fun refreshEnrolments() {
        Log.d(TAG, "refreshEnrolments: Refreshing enrollment list")
        loadEnrolments()
    }

    fun manualSyncEnrolments() {
        Log.d(TAG, "manualSyncEnrolments: Starting manual sync")
        viewModelScope.launch {
            try {
                _isSyncing.value = true
                _syncResult.value = null

                val result = enrolmentRepository.manualSyncPendingEnrolments()
                _syncResult.value = result

                // Refresh the enrolment list after sync
                loadEnrolments()

                Log.d(TAG, "manualSyncEnrolments: Sync completed - $result")
            } catch (e: Exception) {
                Log.e(TAG, "manualSyncEnrolments: Error during sync", e)
                _syncResult.value = SyncResult.Error("Sync failed: ${e.message}")
            } finally {
                _isSyncing.value = false
            }
        }
    }

    /**
     * Clear sync result
     */
    fun clearSyncResult() {
        _syncResult.value = null
    }

    /**
     * Retry a specific failed enrolment
     */
    fun retryEnrolment(enrolment: EnrolmentEntity) {
        Log.d(TAG, "retryEnrolment: Retrying enrollment ${enrolment.firstName} ${enrolment.lastName}")
        viewModelScope.launch {
            try {
                _isSyncing.value = true
                _syncResult.value = null

                val result = enrolmentRepository.retrySingleEnrolment(enrolment)
                _syncResult.value = result

                // Refresh the enrolment list after retry
                loadEnrolments()

                Log.d(TAG, "retryEnrolment: Retry completed - $result")
            } catch (e: Exception) {
                Log.e(TAG, "retryEnrolment: Error during retry", e)
                _syncResult.value = SyncResult.Error("Retry failed: ${e.message}")
            } finally {
                _isSyncing.value = false
            }
        }
    }
}

/**
 * Data class to hold enrollment statistics
 */
data class EnrolmentStatistics(
    val total: Int = 0,
    val pending: Int = 0,
    val synced: Int = 0,
    val failed: Int = 0
)