package com.example.medimapirelandjpc.repositories

import com.example.medimapirelandjpc.models.HealthcareFacilityModel as Facility
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

// One repository per signed-in user's FacilityViewModel
class FacilityRepository {
    private val auth = FirebaseAuth.getInstance()
    private val uid = requireNotNull(auth.currentUser?.uid) { "Sign in before opening facilities" }
    private val records = FirebaseFirestore.getInstance()
        .collection("users").document(uid).collection("facilities")


    private val rows = MutableStateFlow<List<Facility>>(emptyList())

    val facilities= rows.asStateFlow()
    private val issue = MutableStateFlow<String?>(null)
    val error = issue.asStateFlow()
    private var listener: ListenerRegistration? = null
    private var generation = 0

    private val session = FirebaseAuth.AuthStateListener { firebase ->
        if (firebase.currentUser?.uid == uid) {
            if (listener == null) listen()
        } else {
            stopListening()
        }
    }

    init { auth.addAuthStateListener(session) }

    private fun stopListening() {
        generation++
        listener?.remove()
        listener = null
        rows.value = emptyList()
        issue.value = null
    }

    private fun listen() {
        val token = ++generation
        listener = records.addSnapshotListener { snapshot, failure ->
            if (token != generation || auth.currentUser?.uid != uid) return@addSnapshotListener
            if (failure != null) {
                rows.value = emptyList()
                listener?.remove()
                listener = null
                report("Load", failure)
                return@addSnapshotListener
            }
            rows.value = snapshot?.documents.orEmpty().map { doc ->
                fun text(field: String) = doc.get(field) as? String ?: ""
                fun number(field: String) = doc.get(field) as? Number
                Facility(
                    id = doc.id, userId = uid, name = text("name"),
                    county = text("county"), description = text("description"),
                    facilityType = text("facilityType"), ownership = text("ownership"),
                    services = text("services"), address = text("address"),
                    phone = text("phone"), website = text("website"),
                    lat = number("lat")?.toDouble(), lng = number("lng")?.toDouble(),
                    zoom = number("zoom")?.toFloat() ?: 12f, imageUrl = text("imageUrl"),
                    isFavourite = doc.get("isFavourite") == true,
                    createdAt = number("createdAt")?.toLong() ?: 0L,
                    updatedAt = number("updatedAt")?.toLong() ?: 0L
                )
            }.sortedByDescending { it.createdAt }
        }
    }

    private fun report(action: String, e: Exception) {
        if (auth.currentUser?.uid != uid) return
        val reason = (e as? FirebaseFirestoreException)?.code?.name ?: "UNKNOWN"
        issue.value = "$action failed ($reason). Check Firebase access and try again."
    }

    private fun fields(f: Facility): Map<String, Any?> = mapOf(
        "name" to f.name, "description" to f.description, "county" to f.county,
        "facilityType" to f.facilityType, "ownership" to f.ownership,
        "services" to f.services, "address" to f.address, "phone" to f.phone,
        "website" to f.website, "lat" to f.lat, "lng" to f.lng, "zoom" to f.zoom.toDouble(),
        "imageUrl" to f.imageUrl, "updatedAt" to System.currentTimeMillis()
    )


    // Add a new healthcare facility
    fun addFacility(facility: Facility) {

        if (auth.currentUser?.uid != uid) return
        val doc = records.document()
        val data = fields(facility) + mapOf(
            "id" to doc.id, "userId" to uid, "isFavourite" to facility.isFavourite,
            "createdAt" to System.currentTimeMillis()
        )
        doc.set(data).addOnFailureListener { report("Save", it) }
    }


    // Find a facility using its unique identifier
    fun findById(id: String):Facility? = rows.value.find { it.id == id }


    // Update an existing healthcare facility
    fun updateFacility(facility: Facility) {

        if (auth.currentUser?.uid != uid || facility.userId != uid) return
        records.document(facility.id).update(fields(facility))
            .addOnFailureListener { report("Update", it) }
    }

    // Delete a healthcare facility
    fun deleteFacility(id: String) {
        if (auth.currentUser?.uid != uid) return
        records.document(id).delete().addOnFailureListener { report("Delete", it) }
    }

    // Toggle favourite status
    fun toggleFavourite(id: String) {
        if (auth.currentUser?.uid != uid) return
        val row = findById(id) ?: return
        records.document(id).update(
            "isFavourite", !row.isFavourite, "updatedAt", System.currentTimeMillis()
        ).addOnFailureListener { report("Favourite change", it) }
    }

fun dismissError() {
    issue.value = null
    if (listener == null && auth.currentUser?.uid == uid) listen()
}

fun close() {
    auth.removeAuthStateListener(session)
    stopListening()
}
}