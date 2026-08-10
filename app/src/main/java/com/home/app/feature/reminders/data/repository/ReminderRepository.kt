package com.home.app.feature.reminders.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.home.app.feature.reminders.alarm.ReminderAlarmScheduler
import com.home.app.feature.reminders.data.model.ReminderItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

interface ReminderRepository {
    fun getReminders(): Flow<List<ReminderItem>>
    fun getReminderById(reminderId: String): Flow<ReminderItem?>
    suspend fun saveReminder(reminder: ReminderItem): Result<String>
    suspend fun toggleCompleted(reminderId: String, isCompleted: Boolean): Result<Unit>
    suspend fun deleteReminder(reminderId: String): Result<Unit>
}

@Singleton
class ReminderRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val alarmScheduler: ReminderAlarmScheduler
) : ReminderRepository {

    private val remindersCollection = firestore.collection("reminders")

    override fun getReminders(): Flow<List<ReminderItem>> = callbackFlow {
        val listener = remindersCollection
            .orderBy("triggerTime", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val list = snapshot.documents.map { ReminderItem.fromFirestoreDoc(it) }

                    // Sync & schedule alarm for any upcoming active reminder on this device
                    list.forEach { reminder ->
                        if (!reminder.isCompleted && reminder.triggerTime > System.currentTimeMillis()) {
                            alarmScheduler.schedule(reminder)
                        }
                    }

                    trySend(list)
                }
            }
        awaitClose { listener.remove() }
    }.flowOn(Dispatchers.IO)

    override fun getReminderById(reminderId: String): Flow<ReminderItem?> = callbackFlow {
        val listener = remindersCollection.document(reminderId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null && snapshot.exists()) {
                    trySend(ReminderItem.fromFirestoreDoc(snapshot))
                } else {
                    trySend(null)
                }
            }
        awaitClose { listener.remove() }
    }.flowOn(Dispatchers.IO)

    override suspend fun saveReminder(reminder: ReminderItem): Result<String> = withContext(Dispatchers.IO) {
        try {
            val docRef = if (reminder.id.isBlank()) remindersCollection.document() else remindersCollection.document(reminder.id)
            val id = docRef.id

            val finalItem = reminder.copy(id = id)
            docRef.set(finalItem.toFirestoreMap()).await()

            // Schedule local alarm
            if (!finalItem.isCompleted && finalItem.triggerTime > System.currentTimeMillis()) {
                alarmScheduler.schedule(finalItem)
            }

            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun toggleCompleted(reminderId: String, isCompleted: Boolean): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            remindersCollection.document(reminderId).update("isCompleted", isCompleted).await()
            if (isCompleted) {
                alarmScheduler.cancel(reminderId)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteReminder(reminderId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            alarmScheduler.cancel(reminderId)
            remindersCollection.document(reminderId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
