package com.home.app.feature.grocery.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.home.app.feature.grocery.data.model.GroceryItem
import com.home.app.feature.grocery.data.model.GroceryList
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

interface GroceryRepository {
    fun getGroceryLists(): Flow<List<GroceryList>>
    fun getGroceryListById(id: String): Flow<GroceryList?>
    suspend fun createGroceryList(title: String, itemsText: String): Result<String>
    suspend fun toggleItemPurchased(listId: String, itemId: String): Result<Unit>
    suspend fun deleteGroceryList(listId: String): Result<Unit>
    suspend fun addItemToList(listId: String, itemName: String): Result<Unit>
    suspend fun deleteItemFromList(listId: String, itemId: String): Result<Unit>
}

@Singleton
class GroceryRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : GroceryRepository {

    private val groceryCollection = firestore.collection("groceryLists")

    override fun getGroceryLists(): Flow<List<GroceryList>> = callbackFlow {
        val listener = groceryCollection.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            if (snapshot != null) {
                val lists = snapshot.documents
                    .map { GroceryList.fromFirestoreDoc(it) }
                    .sortedByDescending { it.createdAt }
                trySend(lists)
            }
        }
        awaitClose { listener.remove() }
    }.flowOn(Dispatchers.IO)

    override fun getGroceryListById(id: String): Flow<GroceryList?> = callbackFlow {
        val listener = groceryCollection.document(id).addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            if (snapshot != null && snapshot.exists()) {
                trySend(GroceryList.fromFirestoreDoc(snapshot))
            } else {
                trySend(null)
            }
        }
        awaitClose { listener.remove() }
    }.flowOn(Dispatchers.IO)

    override suspend fun createGroceryList(title: String, itemsText: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val docRef = groceryCollection.document()
            val itemsList = itemsText
                .lines()
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .map { name ->
                    GroceryItem(
                        id = UUID.randomUUID().toString(),
                        name = name,
                        isPurchased = false
                    )
                }

            val newList = GroceryList(
                id = docRef.id,
                title = title.ifBlank { "Grocery Checklist" },
                items = itemsList,
                createdAt = System.currentTimeMillis()
            )

            docRef.set(newList.toFirestoreMap()).await()
            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun toggleItemPurchased(listId: String, itemId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val doc = groceryCollection.document(listId).get().await()
            if (doc.exists()) {
                val groceryList = GroceryList.fromFirestoreDoc(doc)
                val updatedItems = groceryList.items.map { item ->
                    if (item.id == itemId) {
                        item.copy(isPurchased = !item.isPurchased)
                    } else {
                        item
                    }
                }
                groceryCollection.document(listId).update("items", updatedItems.map { it.toFirestoreMap() }).await()
                Result.success(Unit)
            } else {
                Result.failure(Exception("List not found"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun addItemToList(listId: String, itemName: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            if (itemName.isBlank()) return@withContext Result.success(Unit)
            val doc = groceryCollection.document(listId).get().await()
            if (doc.exists()) {
                val groceryList = GroceryList.fromFirestoreDoc(doc)
                val newItem = GroceryItem(id = UUID.randomUUID().toString(), name = itemName.trim(), isPurchased = false)
                val updatedItems = groceryList.items + newItem
                groceryCollection.document(listId).update("items", updatedItems.map { it.toFirestoreMap() }).await()
                Result.success(Unit)
            } else {
                Result.failure(Exception("List not found"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteItemFromList(listId: String, itemId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val doc = groceryCollection.document(listId).get().await()
            if (doc.exists()) {
                val groceryList = GroceryList.fromFirestoreDoc(doc)
                val updatedItems = groceryList.items.filter { it.id != itemId }
                groceryCollection.document(listId).update("items", updatedItems.map { it.toFirestoreMap() }).await()
                Result.success(Unit)
            } else {
                Result.failure(Exception("List not found"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteGroceryList(listId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            groceryCollection.document(listId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
