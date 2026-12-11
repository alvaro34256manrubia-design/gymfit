package com.example.gymfit

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class WorkoutRepository {

    private fun collection(): CollectionReference? {
        val uid = try {
            FirebaseAuth.getInstance().currentUser?.uid
        } catch (e: Exception) {
            null
        } ?: return null

        return try {
            FirebaseFirestore.getInstance()
                .collection("users").document(uid).collection("workouts")
        } catch (e: Exception) {
            null
        }
    }

    // Equivale a getAllWorkouts(): emite la lista cada vez que cambia
    fun getAll(): Flow<List<Workout>> = callbackFlow {
        val col = collection()
        if (col == null) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }
        val registration = col.orderBy("createdAt", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if ((error != null) || (snapshot == null)) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val list = snapshot.documents.map { doc ->
                    Workout(
                        id = doc.id,
                        name = doc.getString("name") ?: "",
                        details = doc.getString("details") ?: "",
                    )
                }
                trySend(list)
            }
        awaitClose { registration.remove() }
    }

    fun insert(workout: Workout) {
        collection()?.add(
            mapOf(
                "name" to workout.name,
                "details" to workout.details,
                "createdAt" to System.currentTimeMillis(),
            ),
        )
    }

    fun update(workout: Workout) {
        collection()?.document(workout.id)
            ?.update("name", workout.name, "details", workout.details)
    }

    fun delete(workout: Workout) {
        collection()?.document(workout.id)?.delete()
    }
}
