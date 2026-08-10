package com.home.app.feature.reminders.data.model

import com.google.firebase.firestore.DocumentSnapshot

data class ReminderItem(
    val id: String = "",
    val title: String = "",
    val triggerTime: Long = System.currentTimeMillis() + 3600000L,
    val playSound: Boolean = true,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
) {
    fun toFirestoreMap(): Map<String, Any?> {
        return mapOf(
            "id" to id,
            "title" to title,
            "triggerTime" to triggerTime,
            "playSound" to playSound,
            "isCompleted" to isCompleted,
            "createdAt" to createdAt
        )
    }

    companion object {
        fun fromFirestoreDoc(doc: DocumentSnapshot): ReminderItem {
            return ReminderItem(
                id = doc.id,
                title = doc.getString("title") ?: "",
                triggerTime = doc.getLong("triggerTime") ?: System.currentTimeMillis(),
                playSound = doc.getBoolean("playSound") ?: true,
                isCompleted = doc.getBoolean("isCompleted") ?: false,
                createdAt = doc.getLong("createdAt") ?: System.currentTimeMillis()
            )
        }
    }
}
