package com.home.app.feature.electricitybill.data.model

import com.google.firebase.firestore.DocumentSnapshot

data class BillMonth(
    val id: String = "",
    val monthName: String = "",
    val dateFormatted: String = "",
    val timestamp: Long = System.currentTimeMillis()
) {
    fun toFirestoreMap(): Map<String, Any?> {
        return mapOf(
            "id" to id,
            "monthName" to monthName,
            "dateFormatted" to dateFormatted,
            "timestamp" to timestamp
        )
    }

    companion object {
        fun fromFirestoreDoc(doc: DocumentSnapshot): BillMonth {
            return BillMonth(
                id = doc.id,
                monthName = doc.getString("monthName") ?: "",
                dateFormatted = doc.getString("dateFormatted") ?: "",
                timestamp = doc.getLong("timestamp") ?: System.currentTimeMillis()
            )
        }
    }
}
