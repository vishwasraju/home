package com.home.app.feature.electricitybill.data.repository

import android.content.Context
import com.google.firebase.firestore.FirebaseFirestore
import com.home.app.feature.electricitybill.data.model.BillMonth
import com.home.app.feature.electricitybill.data.model.ElectricityBill
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID
import javax.inject.Inject

interface BillRepository {
    fun getBillMonths(): Flow<List<BillMonth>>
    suspend fun createBillMonth(monthName: String, dateFormatted: String): Result<BillMonth>
    fun getBillsByMonthId(monthId: String): Flow<List<ElectricityBill>>
    fun getBillsByHouseId(houseId: String): Flow<List<ElectricityBill>>
    fun getBillById(billId: String): Flow<ElectricityBill?>
    suspend fun saveBill(bill: ElectricityBill, photoFile: File): Result<String>
    suspend fun getAllBillsOnce(): List<ElectricityBill>
    suspend fun deleteBillMonth(monthId: String): Result<Unit>
}

class BillRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore,
    @ApplicationContext private val context: Context
) : BillRepository {

    private val monthsCollection = firestore.collection("billMonths")
    private val billsCollection = firestore.collection("electricityBills")
    private val photosDir = File(context.filesDir, "bill_photos").apply { if (!exists()) mkdirs() }

    override fun getBillMonths(): Flow<List<BillMonth>> = callbackFlow {
        val listener = monthsCollection
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val months = snapshot.documents
                        .map { BillMonth.fromFirestoreDoc(it) }
                        .sortedByDescending { it.timestamp }
                    trySend(months)
                }
            }
        awaitClose { listener.remove() }
    }.flowOn(Dispatchers.IO)

    override suspend fun createBillMonth(monthName: String, dateFormatted: String): Result<BillMonth> = withContext(Dispatchers.IO) {
        try {
            val docRef = monthsCollection.document()
            val month = BillMonth(
                id = docRef.id,
                monthName = monthName,
                dateFormatted = dateFormatted,
                timestamp = System.currentTimeMillis()
            )
            docRef.set(month.toFirestoreMap()).await()
            Result.success(month)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getBillsByMonthId(monthId: String): Flow<List<ElectricityBill>> = callbackFlow {
        val listener = billsCollection
            .whereEqualTo("monthId", monthId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val bills = snapshot.documents
                        .map { ElectricityBill.fromFirestoreDoc(it) }
                        .sortedBy { it.houseNumber }
                    trySend(bills)
                }
            }
        awaitClose { listener.remove() }
    }.flowOn(Dispatchers.IO)

    override fun getBillsByHouseId(houseId: String): Flow<List<ElectricityBill>> = callbackFlow {
        val listener = billsCollection
            .whereEqualTo("houseId", houseId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val bills = snapshot.documents
                        .map { ElectricityBill.fromFirestoreDoc(it) }
                        .sortedByDescending { it.createdAt }
                    trySend(bills)
                }
            }
        awaitClose { listener.remove() }
    }.flowOn(Dispatchers.IO)

    override fun getBillById(billId: String): Flow<ElectricityBill?> = callbackFlow {
        val listener = billsCollection.document(billId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null && snapshot.exists()) {
                    trySend(ElectricityBill.fromFirestoreDoc(snapshot))
                } else {
                    trySend(null)
                }
            }
        awaitClose { listener.remove() }
    }.flowOn(Dispatchers.IO)

    override suspend fun saveBill(bill: ElectricityBill, photoFile: File): Result<String> = withContext(Dispatchers.IO) {
        try {
            val docRef = if (bill.id.isNotBlank()) billsCollection.document(bill.id) else billsCollection.document()
            val id = docRef.id

            var localPath = bill.billImageUrl
            if (photoFile.exists() && photoFile.length() > 0) {
                val localFile = File(photosDir, "$id.jpg")
                photoFile.copyTo(localFile, overwrite = true)
                localPath = localFile.absolutePath
            }

            val finalBill = bill.copy(id = id, billImageUrl = localPath)
            docRef.set(finalBill.toFirestoreMap()).await()

            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getAllBillsOnce(): List<ElectricityBill> = withContext(Dispatchers.IO) {
        try {
            val snapshot = billsCollection.get().await()
            snapshot.documents.map { ElectricityBill.fromFirestoreDoc(it) }
        } catch (e: Exception) {
            emptyList()
        }
    }

    override suspend fun deleteBillMonth(monthId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            monthsCollection.document(monthId).delete().await()
            val billsSnapshot = billsCollection.whereEqualTo("monthId", monthId).get().await()
            for (doc in billsSnapshot.documents) {
                doc.reference.delete().await()
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
