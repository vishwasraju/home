package com.home.app.feature.grocery.data.model

import com.google.firebase.firestore.DocumentSnapshot
import java.util.UUID

data class GroceryItem(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "",
    val quantity: String = "",
    val isPurchased: Boolean = false
) {
    fun toFirestoreMap(): Map<String, Any?> = mapOf(
        "id" to id,
        "name" to name,
        "quantity" to quantity,
        "isPurchased" to isPurchased
    )
}

data class GroceryList(
    val id: String = "",
    val title: String = "",
    val items: List<GroceryItem> = emptyList(),
    val createdAt: Long = System.currentTimeMillis()
) {
    val purchasedCount: Int get() = items.count { it.isPurchased }
    val totalCount: Int get() = items.size

    fun toFirestoreMap(): Map<String, Any?> = mapOf(
        "id" to id,
        "title" to title,
        "items" to items.map { it.toFirestoreMap() },
        "createdAt" to createdAt
    )

    companion object {
        fun fromFirestoreDoc(doc: DocumentSnapshot): GroceryList {
            val rawList = doc.get("items") as? List<*> ?: emptyList<Any>()
            val itemList = rawList.mapNotNull { element ->
                val map = element as? Map<*, *> ?: return@mapNotNull null
                GroceryItem(
                    id = map["id"] as? String ?: UUID.randomUUID().toString(),
                    name = map["name"] as? String ?: "",
                    quantity = map["quantity"] as? String ?: "",
                    isPurchased = map["isPurchased"] as? Boolean ?: false
                )
            }
            return GroceryList(
                id = doc.id,
                title = doc.getString("title") ?: "",
                items = itemList,
                createdAt = doc.getLong("createdAt") ?: System.currentTimeMillis()
            )
        }
    }
}
