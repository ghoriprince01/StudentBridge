package com.example.studentbridge.model

import com.google.firebase.database.IgnoreExtraProperties

@IgnoreExtraProperties
data class User(
    var uid: String = "",
    var firstName: String = "",
    var lastName: String = "",
    var email: String = "",
    var homeCountry: String = "",
    var destinationCountry: String = "",
    var university: String = "",
    var city: String = "",
    var bio: String = "",
    var profileImageUrl: String = "",
    var latitude: Double = 0.0,
    var longitude: Double = 0.0,
    var isOnline: Boolean = false,
    var fcmToken: String = "",
    var visaStatus: String = "Pending",
    var createdAt: Long = System.currentTimeMillis()
)
