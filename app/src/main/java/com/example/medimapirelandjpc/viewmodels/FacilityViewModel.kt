package com.example.medimapirelandjpc.viewmodels

import androidx.lifecycle.ViewModel
import com.example.medimapirelandjpc.models.HealthcareFacilityModel
import com.example.medimapirelandjpc.repositories.FacilityRepository
import kotlinx.coroutines.flow.StateFlow

// Manages healthcare facility data and application state
class FacilityViewModel : ViewModel() {

    private val repository = FacilityRepository()

    // Observe all healthcare facilities
    val facilities: StateFlow<List<HealthcareFacilityModel>> =
        repository.facilities

    // Add a new healthcare facility
    fun addFacility(facility: HealthcareFacilityModel) {
        repository.addFacility(facility)
    }

    // Retrieve a facility by ID
    fun findById(id: String): HealthcareFacilityModel? {
        return repository.findById(id)
    }

    // Update an existing healthcare facility
    fun updateFacility(facility: HealthcareFacilityModel) {
        repository.updateFacility(facility)
    }

    // Delete a healthcare facility
    fun deleteFacility(id: String) {
        repository.deleteFacility(id)
    }

    // Toggle favourite status
    fun toggleFavourite(id: String) {
        repository.toggleFavourite(id)
    }
}