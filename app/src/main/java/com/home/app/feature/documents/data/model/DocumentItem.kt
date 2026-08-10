package com.home.app.feature.documents.data.model

import com.google.firebase.firestore.DocumentSnapshot

data class DocumentField(
    val key: String = "",
    val value: String = ""
) {
    fun toMap(): Map<String, String> {
        return mapOf("key" to key, "value" to value)
    }

    companion object {
        fun fromMap(map: Map<String, Any?>): DocumentField {
            return DocumentField(
                key = map["key"] as? String ?: "",
                value = map["value"] as? String ?: ""
            )
        }
    }
}

data class DocumentItem(
    val id: String = "",
    val personName: String = "", // Manju, Ravi, Akash, Vishwas, Others
    val title: String = "", // e.g. Aadhaar Card, PAN Card, etc.
    val docNumber: String = "", // e.g. 1234-5678-9012
    val frontImageUrl: String? = null,
    val backImageUrl: String? = null,
    val fields: List<DocumentField> = emptyList(),
    val createdAt: Long = System.currentTimeMillis()
) {
    fun toFirestoreMap(): Map<String, Any?> {
        return mapOf(
            "id" to id,
            "personName" to personName,
            "title" to title,
            "docNumber" to docNumber,
            "frontImageUrl" to frontImageUrl,
            "backImageUrl" to backImageUrl,
            "fields" to fields.map { it.toMap() },
            "createdAt" to createdAt
        )
    }

    companion object {
        @Suppress("UNCHECKED_CAST")
        fun fromFirestoreDoc(doc: DocumentSnapshot): DocumentItem {
            val fieldsRaw = doc.get("fields") as? List<Map<String, Any?>> ?: emptyList()
            val fieldsList = fieldsRaw.map { DocumentField.fromMap(it) }

            return DocumentItem(
                id = doc.id,
                personName = doc.getString("personName") ?: "",
                title = doc.getString("title") ?: "",
                docNumber = doc.getString("docNumber") ?: "",
                frontImageUrl = doc.getString("frontImageUrl"),
                backImageUrl = doc.getString("backImageUrl"),
                fields = fieldsList,
                createdAt = doc.getLong("createdAt") ?: System.currentTimeMillis()
            )
        }
    }
}

object CategoryNames {
    const val MANJU = "Manju"
    const val RAVI = "Ravi"
    const val AKASH = "Akash"
    const val VISHWAS = "Vishwas"
    const val OTHERS = "Others"

    val ALL_CATEGORIES = listOf(MANJU, RAVI, AKASH, VISHWAS, OTHERS)
}
