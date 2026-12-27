package com.example.medimapirelandjpc.repositories

import com.example.medimapirelandjpc.models.HealthcareFacilityModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

// Repository responsible for managing healthcare facility data
class FacilityRepository {

    // Store facilities temporarily in memory
    private val _facilities =
        MutableStateFlow<List<HealthcareFacilityModel>>(emptyList())

    // Expose a read-only StateFlow
    val facilities: StateFlow<List<HealthcareFacilityModel>> =
        _facilities.asStateFlow()

    // Add a new healthcare facility
    fun addFacility(facility: HealthcareFacilityModel) {

        val currentTime = System.currentTimeMillis()

        val newFacility = facility.copy(
            id = UUID.randomUUID().toString(),
            createdAt = currentTime,
            updatedAt = currentTime
        )

        _facilities.update { it + newFacility }
    }

    // Find a facility using its unique identifier
    fun findById(id: String): HealthcareFacilityModel? {
        return _facilities.value.find { it.id == id }
    }

    // Update an existing healthcare facility
    fun updateFacility(facility: HealthcareFacilityModel) {

        _facilities.update { facilities ->
            facilities.map {
                if (it.id == facility.id) {
                    facility.copy(
                        updatedAt = System.currentTimeMillis()
                    )
                } else {
                    it
                }
            }
        }
    }

    // Delete a healthcare facility
    fun deleteFacility(id: String) {
        _facilities.update { facilities ->
            facilities.filterNot { it.id == id }
        }
    }

    // Toggle favourite status
    fun toggleFavourite(id: String) {
        _facilities.update { facilities ->
            facilities.map {
                if (it.id == id) {
                    it.copy(
                        isFavourite = !it.isFavourite,
                        updatedAt = System.currentTimeMillis()
                    )
                } else {
                    it
                }
            }
        }
    }
}