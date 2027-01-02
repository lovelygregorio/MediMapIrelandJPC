package com.example.medimapirelandjpc.viewmodels

import androidx.lifecycle.ViewModel
import com.example.medimapirelandjpc.models.HealthcareFacilityModel
import com.example.medimapirelandjpc.repositories.FacilityRepository
import android.net.Uri


// Manages healthcare facility data and application state
class FacilityViewModel : ViewModel() {

    private val repository = FacilityRepository()

    // Observe all healthcare facilities
    val facilities = repository.facilities
    val error = repository.error
    fun dismissError() = repository.dismissError()

    // Add a new healthcare facility with an optional image
    fun addFacility(facility: HealthcareFacilityModel, imageUri: Uri? = null) = repository.addFacility(facility, imageUri)

    // Retrieve a facility by ID
    fun findById(id: String)= repository.findById(id)

    // Update an existing healthcare facility with an optional image
    fun updateFacility(facility: HealthcareFacilityModel, imageUri: Uri? = null) = repository.updateFacility(facility, imageUri)

    // Delete a healthcare facility
    fun deleteFacility(id: String) = repository.deleteFacility(id)

    // Toggle favourite status
    fun toggleFavourite(id: String) = repository.toggleFavourite(id)
    override fun onCleared() {
        repository.close()
        super.onCleared()
    }
}
