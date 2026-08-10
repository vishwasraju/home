package com.home.app.feature.electricitybill.data.model

import com.google.firebase.firestore.DocumentSnapshot

data class ElectricityBill(
    val id: String = "",
    val monthId: String = "",
    val houseId: String = "",
    val houseName: String = "",
    val houseNumber: String = "",
    val rrNumber: String = "",
    val accId: String = "",
    val month: String = "",
    val entitlementUnits: Double = 0.0,
    val presentReading: Double = 0.0,
    val previousReading: Double = 0.0,
    val consumptionUnits: Double = 0.0,
    val netPayable: Double = 0.0,
    val dueDate: String = "",
    val billImageUrl: String = "",
    val createdAt: Long = System.currentTimeMillis()
) {
    fun toFirestoreMap(): Map<String, Any?> {
        return mapOf(
            "id" to id,
            "monthId" to monthId,
            "houseId" to houseId,
            "houseName" to houseName,
            "houseNumber" to houseNumber,
            "rrNumber" to rrNumber,
            "accId" to accId,
            "month" to month,
            "entitlementUnits" to entitlementUnits,
            "presentReading" to presentReading,
            "previousReading" to previousReading,
            "consumptionUnits" to consumptionUnits,
            "netPayable" to netPayable,
            "dueDate" to dueDate,
            "billImageUrl" to billImageUrl,
            "createdAt" to createdAt
        )
    }

    companion object {
        fun fromFirestoreDoc(doc: DocumentSnapshot): ElectricityBill {
            return ElectricityBill(
                id = doc.id,
                monthId = doc.getString("monthId") ?: "",
                houseId = doc.getString("houseId") ?: "",
                houseName = doc.getString("houseName") ?: "",
                houseNumber = doc.getString("houseNumber") ?: "",
                rrNumber = doc.getString("rrNumber") ?: "",
                accId = doc.getString("accId") ?: "",
                month = doc.getString("month") ?: "",
                entitlementUnits = doc.getDouble("entitlementUnits") ?: 0.0,
                presentReading = doc.getDouble("presentReading") ?: 0.0,
                previousReading = doc.getDouble("previousReading") ?: 0.0,
                consumptionUnits = doc.getDouble("consumptionUnits") ?: 0.0,
                netPayable = doc.getDouble("netPayable") ?: 0.0,
                dueDate = doc.getString("dueDate") ?: "",
                billImageUrl = doc.getString("billImageUrl") ?: "",
                createdAt = doc.getLong("createdAt") ?: System.currentTimeMillis()
            )
        }
    }
}
