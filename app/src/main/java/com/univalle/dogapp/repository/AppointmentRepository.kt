package com.univalle.dogapp.repository

import com.google.firebase.FirebaseException
import com.google.firebase.firestore.FirebaseFirestore
import com.univalle.dogapp.model.Appointment
import com.univalle.dogapp.utils.Constants.COLLECTION_APPOINTMENTS
import com.univalle.dogapp.utils.Constants.FIELD_TURN
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

/** Single source of data for appointments: Firestore (and the Dog API from HU 3.0). */
class AppointmentRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {

    private val appointmentsRef = firestore.collection(COLLECTION_APPOINTMENTS)

    // HU 2.0 criterion 6: appointments from Firestore, ordered by turn. Empty list if it fails.
    suspend fun getListAppointment(): List<Appointment> {
        return try {
            appointmentsRef.orderBy(FIELD_TURN).get().await()
                .toObjects(Appointment::class.java)
        } catch (e: FirebaseException) {
            emptyList()
        }
    }
}
