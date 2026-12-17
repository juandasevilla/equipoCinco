package com.univalle.dogapp.utils

object Constants {
    /** HU 0.1 criterion 4: time the splash stays on screen. */
    const val SPLASH_DURATION_MS: Long = 5000L

    // Firestore (HU 2.0 / HU 3.0)
    const val COLLECTION_APPOINTMENTS: String = "appointments"
    const val FIELD_TURN: String = "turn"

    // Navigation argument (HU 4.0): turn of the selected appointment = its Firestore document id
    const val ARG_APPOINTMENT_TURN: String = "turn"

    // Turn counter (HU 3.0): counters/appointments { lastTurn }
    const val COLLECTION_COUNTERS: String = "counters"
    const val DOC_APPOINTMENTS_COUNTER: String = "appointments"
    const val FIELD_LAST_TURN: String = "lastTurn"

    // Dog API (HU 3.0)
    const val BASE_URL: String = "https://dog.ceo/api/"
    const val END_POINT_BREEDS: String = "breeds/list/all"
    const val END_POINT_BREED_IMAGE: String = "breed/{breed}/images/random"
}
