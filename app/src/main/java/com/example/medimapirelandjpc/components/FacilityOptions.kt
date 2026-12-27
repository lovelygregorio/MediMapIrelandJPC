package com.example.medimapirelandjpc.models

// Predefined options for healthcare facility forms
object FacilityOptions {

    // Counties in the Republic of Ireland
    val counties = listOf(
        "Carlow",
        "Cavan",
        "Clare",
        "Cork",
        "Donegal",
        "Dublin",
        "Galway",
        "Kerry",
        "Kildare",
        "Kilkenny",
        "Laois",
        "Leitrim",
        "Limerick",
        "Longford",
        "Louth",
        "Mayo",
        "Meath",
        "Monaghan",
        "Offaly",
        "Roscommon",
        "Sligo",
        "Tipperary",
        "Waterford",
        "Westmeath",
        "Wexford",
        "Wicklow"
    )

    // Healthcare facility categories
    val facilityTypes = listOf(
        "Hospital",
        "GP Practice",
        "Primary Care Centre",
        "Urgent Care Centre",
        "Pharmacy",
        "Dental Clinic",
        "Diagnostic Centre",
        "Physiotherapy Clinic",
        "Mental Health Centre",
        "Nursing Home",
        "Rehabilitation Centre",
        "Other"
    )

    // Healthcare facility ownership
    val ownershipTypes = listOf(
        "Public",
        "Private",
        "Voluntary",
        "Other"
    )
}