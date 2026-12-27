package com.example.medimapirelandjpc.screens.editfacility

import androidx.compose.runtime.Composable
import com.example.medimapirelandjpc.models.HealthcareFacilityModel
import com.example.medimapirelandjpc.screens.addfacility.AddFacilityScreen

// Edit an existing healthcare facility
@Composable
fun EditFacilityScreen(
    facility: HealthcareFacilityModel,
    onUpdate: (HealthcareFacilityModel) -> Unit
) {
    // Reuse the existing healthcare facility form
    AddFacilityScreen(
        existingFacility = facility,
        onSave = { updatedFacility ->
            onUpdate(updatedFacility)
        }
    )
}