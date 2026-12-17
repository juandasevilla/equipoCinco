package com.univalle.dogapp.repository

import com.univalle.dogapp.webservice.ApiService
import com.univalle.dogapp.utils.Constants.FIELD_LAST_TURN
import com.univalle.dogapp.utils.Constants.DOC_APPOINTMENTS_COUNTER
import com.univalle.dogapp.utils.Constants.COLLECTION_COUNTERS
import com.google.firebase.FirebaseException
import com.google.firebase.firestore.FirebaseFirestore
import com.univalle.dogapp.model.Appointment
import com.univalle.dogapp.utils.Constants.COLLECTION_APPOINTMENTS
import com.univalle.dogapp.utils.Constants.FIELD_TURN
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

/** Single source of data for appointments: Firestore (and the Dog API from HU 3.0). */
class AppointmentRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val apiService: ApiService
) {

    private val appointmentsRef = firestore.collection(COLLECTION_APPOINTMENTS)
    private val counterRef = firestore.collection(COLLECTION_COUNTERS).document(DOC_APPOINTMENTS_COUNTER)

    // HU 2.0 criterion 6: appointments from Firestore, ordered by turn. Empty list if it fails.
    suspend fun getListAppointment(): List<Appointment> {
        return try {
            appointmentsRef.orderBy(FIELD_TURN).get().await()
                .toObjects(Appointment::class.java)
        } catch (e: FirebaseException) {
            emptyList()
        }
    }

    // HU 4.0 criterion 6: one appointment read from Firestore by its turn (document id). Null if it fails.
    suspend fun getAppointment(turn: Long): Appointment? {
        return try {
            appointmentsRef.document(turn.toString()).get().await()
                .toObject(Appointment::class.java)
        } catch (e: FirebaseException) {
            null
        }
    }

    // HU 4.0 criterion 4: deletes appointments/{turn}. The counter is not touched, so the turn is never reused.
    suspend fun deleteAppointment(turn: Long): Boolean {
        return try {
            appointmentsRef.document(turn.toString()).delete().await()
            true
        } catch (e: FirebaseException) {
            false
        }
    }

    // HU 5.0 criterion 8: overwrites appointments/{turn} with the edited data (same turn, same document)
    suspend fun updateAppointment(appointment: Appointment): Boolean {
        return try {
            appointmentsRef.document(appointment.turn.toString()).set(appointment).await()
            true
        } catch (e: FirebaseException) {
            false
        }
    }

    /**
     * HU 3.0 criterion 10: saves the appointment with the next turn.
     * The transaction reads the counter, adds 1, saves it and creates appointments/{turn},
     * so two appointments never get the same turn. Returns false if it could not be saved.
     */
    suspend fun saveAppointment(appointment: Appointment): Boolean {
        return try {
            firestore.runTransaction { transaction ->
                val lastTurn = transaction.get(counterRef).getLong(FIELD_LAST_TURN) ?: 0L
                val newTurn = lastTurn + 1
                transaction.set(counterRef, mapOf(FIELD_LAST_TURN to newTurn))
                transaction.set(
                    appointmentsRef.document(newTurn.toString()),
                    appointment.copy(turn = newTurn)
                )
            }.await()
            true
        } catch (e: FirebaseException) {
            false
        }
    }

    /**
     * HU 3.0 criterion 3: breed names for the AutoCompleteTextView, capitalized ("Akita").
     * Empty list if there is no connection.
     */
    suspend fun getBreeds(): List<String> {
        return try {
            apiService.getBreeds().message.keys
                .map { breed -> breed.replaceFirstChar { it.uppercase() } }
                .sorted()
        } catch (e: Exception) {
            emptyList()
        }
    }

    /**
     * HU 3.0 "Importante": URL of a random image of the chosen breed. The API expects the
     * name in lowercase ("akita"). Empty string if the breed does not exist or there is no connection.
     */
    suspend fun getBreedImage(breed: String): String {
        return try {
            apiService.getBreedImage(breed.trim().lowercase()).message
        } catch (e: Exception) {
            ""
        }
    }
}
