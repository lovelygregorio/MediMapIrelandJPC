package com.example.medimapirelandjpc.models

// Represents a healthcare facility in MediMap Ireland
data class HealthcareFacilityModel(

    // Unique Firestore document identifier
    val id: String = "",

    // Healthcare facility information
    val name: String = "",
    val description: String = "",
    val county: String = "",
    val facilityType: String = "",
    val ownership: String = "",
    val services: String = "",

    // Contact information
    val address: String = "",
    val phone: String = "",
    val website: String = "",

    // Google Maps location
    val lat: Double? = null,
    val lng: Double? = null,
    val zoom: Float = 12f,

    // Firebase Cloud Storage image URL
    val imageUrl: String = "",

    // Firebase authenticated user identifier
    val userId: String = "",

    // Favourite facility status
    val isFavourite: Boolean = false,

    // Record creation and modification timestamps
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L
)