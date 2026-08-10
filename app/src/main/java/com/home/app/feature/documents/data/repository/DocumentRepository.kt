package com.home.app.feature.documents.data.repository

import android.content.Context
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.home.app.feature.documents.data.model.CategoryNames
import com.home.app.feature.documents.data.model.DocumentField
import com.home.app.feature.documents.data.model.DocumentItem
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

interface DocumentRepository {
    fun getDocumentsForPerson(personName: String): Flow<List<DocumentItem>>
    fun getDocumentById(documentId: String): Flow<DocumentItem?>
    fun getCategoryCounts(): Flow<Map<String, Int>>
    suspend fun saveDocument(
        document: DocumentItem,
        frontFile: File? = null,
        backFile: File? = null
    ): Result<String>
    suspend fun deleteDocument(documentId: String): Result<Unit>
}

@Singleton
class DocumentRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore,
    @ApplicationContext private val context: Context
) : DocumentRepository {

    private val docsCollection = firestore.collection("documents")
    private val photosDir = File(context.filesDir, "document_photos").apply { if (!exists()) mkdirs() }

    init {
        // Seed 1 example document for demonstration if collection is empty
        seedInitialExampleDataIfNeeded()
    }

    private fun seedInitialExampleDataIfNeeded() {
        docsCollection.limit(1).get().addOnSuccessListener { snapshot ->
            if (snapshot.isEmpty) {
                val exampleId = docsCollection.document().id
                val exampleDoc = DocumentItem(
                    id = exampleId,
                    personName = CategoryNames.MANJU,
                    title = "Aadhaar Card",
                    docNumber = "4589 1234 5678",
                    frontImageUrl = null,
                    backImageUrl = null,
                    fields = listOf(
                        DocumentField("Full Name", "Manju N"),
                        DocumentField("Aadhaar Number", "4589 1234 5678"),
                        DocumentField("Date of Birth", "15/08/1992"),
                        DocumentField("Gender", "Male"),
                        DocumentField("Father Name", "Narayana Swamy"),
                        DocumentField("Address", "No. 42, 5th Cross, Rajajinagar, Bengaluru, Karnataka 560010")
                    ),
                    createdAt = System.currentTimeMillis()
                )
                docsCollection.document(exampleId).set(exampleDoc.toFirestoreMap())
            }
        }
    }

    override fun getDocumentsForPerson(personName: String): Flow<List<DocumentItem>> = callbackFlow {
        val listener = docsCollection
            .whereEqualTo("personName", personName)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val docs = snapshot.documents.map { DocumentItem.fromFirestoreDoc(it) }
                        .sortedByDescending { it.createdAt }
                    trySend(docs)
                }
            }
        awaitClose { listener.remove() }
    }.flowOn(Dispatchers.IO)

    override fun getDocumentById(documentId: String): Flow<DocumentItem?> = callbackFlow {
        val listener = docsCollection.document(documentId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null && snapshot.exists()) {
                    trySend(DocumentItem.fromFirestoreDoc(snapshot))
                } else {
                    trySend(null)
                }
            }
        awaitClose { listener.remove() }
    }.flowOn(Dispatchers.IO)

    override fun getCategoryCounts(): Flow<Map<String, Int>> = callbackFlow {
        val listener = docsCollection.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            if (snapshot != null) {
                val counts = mutableMapOf<String, Int>()
                CategoryNames.ALL_CATEGORIES.forEach { counts[it] = 0 }
                
                snapshot.documents.forEach { doc ->
                    val person = doc.getString("personName") ?: CategoryNames.OTHERS
                    counts[person] = (counts[person] ?: 0) + 1
                }
                trySend(counts)
            }
        }
        awaitClose { listener.remove() }
    }.flowOn(Dispatchers.IO)

    override suspend fun saveDocument(
        document: DocumentItem,
        frontFile: File?,
        backFile: File?
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val docRef = if (document.id.isBlank()) docsCollection.document() else docsCollection.document(document.id)
            val id = docRef.id

            var frontPath = document.frontImageUrl
            var backPath = document.backImageUrl

            if (frontFile != null && frontFile.exists()) {
                val localFront = File(photosDir, "${id}_front.jpg")
                frontFile.copyTo(localFront, overwrite = true)
                frontPath = localFront.absolutePath
            }

            if (backFile != null && backFile.exists()) {
                val localBack = File(photosDir, "${id}_back.jpg")
                backFile.copyTo(localBack, overwrite = true)
                backPath = localBack.absolutePath
            }

            val finalDoc = document.copy(
                id = id,
                frontImageUrl = frontPath,
                backImageUrl = backPath
            )

            docRef.set(finalDoc.toFirestoreMap()).await()
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteDocument(documentId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            docsCollection.document(documentId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
