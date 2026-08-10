package com.home.app.core.ui

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.home.app.feature.documents.data.model.DocumentItem
import com.home.app.feature.electricitybill.data.model.BillMonth
import com.home.app.feature.electricitybill.data.model.ElectricityBill
import com.home.app.feature.grocery.data.model.GroceryList
import com.home.app.feature.reminders.data.model.ReminderItem
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppZipBackupManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val firestore: FirebaseFirestore,
    private val gson: Gson
) {
    private val billPhotosDir = File(context.filesDir, "bill_photos").apply { if (!exists()) mkdirs() }
    private val docPhotosDir = File(context.filesDir, "document_photos").apply { if (!exists()) mkdirs() }

    /**
     * Creates a single .zip file containing all bills, months, groceries, documents, reminders, and images.
     */
    suspend fun createFullAppZip(): Result<File> = withContext(Dispatchers.IO) {
        try {
            val monthSnapshot = firestore.collection("billMonths").get().await()
            val months = monthSnapshot.documents.map { BillMonth.fromFirestoreDoc(it) }

            val billSnapshot = firestore.collection("electricityBills").get().await()
            val bills = billSnapshot.documents.map { ElectricityBill.fromFirestoreDoc(it) }

            val grocerySnapshot = firestore.collection("groceryLists").get().await()
            val groceries = grocerySnapshot.documents.map { GroceryList.fromFirestoreDoc(it) }

            val docSnapshot = firestore.collection("documents").get().await()
            val docs = docSnapshot.documents.map { DocumentItem.fromFirestoreDoc(it) }

            val reminderSnapshot = firestore.collection("reminders").get().await()
            val reminders = reminderSnapshot.documents.map { ReminderItem.fromFirestoreDoc(it) }

            val formattedTime = SimpleDateFormat("yyyy-MM-dd_HH-mm", Locale.getDefault()).format(Date())
            val cacheDir = File(context.cacheDir, "zip_backups").apply { if (!exists()) mkdirs() }
            val zipFileName = "HomeApp_Backup_$formattedTime.zip"
            val zipFile = File(cacheDir, zipFileName)

            ZipOutputStream(FileOutputStream(zipFile)).use { zos ->
                // Write json files
                addZipEntry(zos, "bill_months.json", gson.toJson(months).toByteArray())
                addZipEntry(zos, "bills.json", gson.toJson(bills).toByteArray())
                addZipEntry(zos, "grocery_lists.json", gson.toJson(groceries).toByteArray())
                addZipEntry(zos, "documents.json", gson.toJson(docs).toByteArray())
                addZipEntry(zos, "reminders.json", gson.toJson(reminders).toByteArray())

                // Write metadata
                val metadata = mapOf(
                    "appName" to "Home App",
                    "timestamp" to System.currentTimeMillis(),
                    "billMonthsCount" to months.size,
                    "billsCount" to bills.size,
                    "groceryCount" to groceries.size,
                    "documentsCount" to docs.size,
                    "remindersCount" to reminders.size
                )
                addZipEntry(zos, "backup_metadata.json", gson.toJson(metadata).toByteArray())

                // Add bill images
                if (billPhotosDir.exists()) {
                    billPhotosDir.listFiles()?.forEach { photoFile ->
                        if (photoFile.isFile) {
                            addZipEntry(zos, "bill_photos/${photoFile.name}", photoFile.readBytes())
                        }
                    }
                }

                // Add document images
                if (docPhotosDir.exists()) {
                    docPhotosDir.listFiles()?.forEach { photoFile ->
                        if (photoFile.isFile) {
                            addZipEntry(zos, "document_photos/${photoFile.name}", photoFile.readBytes())
                        }
                    }
                }
            }

            // Also save a copy to public Downloads folder
            saveZipToPublicDownloads(zipFileName, zipFile)

            Result.success(zipFile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun addZipEntry(zos: ZipOutputStream, entryName: String, data: ByteArray) {
        val entry = ZipEntry(entryName)
        zos.putNextEntry(entry)
        zos.write(data)
        zos.closeEntry()
    }

    private fun saveZipToPublicDownloads(fileName: String, zipFile: File) {
        try {
            val resolver = context.contentResolver
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, "application/zip")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/HomeApp")
                }
            }

            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
                ?: resolver.insert(MediaStore.Files.getContentUri("external"), contentValues)

            if (uri != null) {
                resolver.openOutputStream(uri)?.use { out ->
                    zipFile.inputStream().use { input ->
                        input.copyTo(out)
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getShareIntent(zipFile: File): Intent {
        val fileUri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            zipFile
        )

        return Intent(Intent.ACTION_SEND).apply {
            type = "application/zip"
            putExtra(Intent.EXTRA_STREAM, fileUri)
            putExtra(Intent.EXTRA_SUBJECT, "Home App ZIP Backup")
            putExtra(Intent.EXTRA_TEXT, "Here is the full zip backup of Home App including all data and images.")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    /**
     * Unpacks a .zip backup file and restores all JSON data to Firestore and images to local storage.
     */
    suspend fun restoreFromZipUri(zipUri: Uri): Result<String> = withContext(Dispatchers.IO) {
        try {
            val resolver = context.contentResolver
            val inputStream = resolver.openInputStream(zipUri)
                ?: return@withContext Result.failure(Exception("Cannot open selected ZIP file"))

            var restoredMonths = 0
            var restoredBills = 0
            var restoredGroceries = 0
            var restoredDocs = 0
            var restoredReminders = 0
            var restoredImages = 0

            ZipInputStream(inputStream).use { zis ->
                var entry: ZipEntry? = zis.nextEntry
                while (entry != null) {
                    val entryName = entry.name
                    val bytes = readEntryBytes(zis)

                    when {
                        entryName == "bill_months.json" -> {
                            val listType = object : TypeToken<List<BillMonth>>() {}.type
                            val months: List<BillMonth> = gson.fromJson(String(bytes, Charsets.UTF_8), listType)
                            for (month in months) {
                                if (month.id.isNotBlank()) {
                                    firestore.collection("billMonths").document(month.id).set(month.toFirestoreMap()).await()
                                    restoredMonths++
                                }
                            }
                        }
                        entryName == "bills.json" -> {
                            val listType = object : TypeToken<List<ElectricityBill>>() {}.type
                            val bills: List<ElectricityBill> = gson.fromJson(String(bytes, Charsets.UTF_8), listType)
                            for (bill in bills) {
                                if (bill.id.isNotBlank()) {
                                    firestore.collection("electricityBills").document(bill.id).set(bill.toFirestoreMap()).await()
                                    restoredBills++
                                }
                            }
                        }
                        entryName == "grocery_lists.json" -> {
                            val listType = object : TypeToken<List<GroceryList>>() {}.type
                            val groceries: List<GroceryList> = gson.fromJson(String(bytes, Charsets.UTF_8), listType)
                            for (g in groceries) {
                                if (g.id.isNotBlank()) {
                                    firestore.collection("groceryLists").document(g.id).set(g.toFirestoreMap()).await()
                                    restoredGroceries++
                                }
                            }
                        }
                        entryName == "documents.json" -> {
                            val listType = object : TypeToken<List<DocumentItem>>() {}.type
                            val docs: List<DocumentItem> = gson.fromJson(String(bytes, Charsets.UTF_8), listType)
                            for (doc in docs) {
                                if (doc.id.isNotBlank()) {
                                    firestore.collection("documents").document(doc.id).set(doc.toFirestoreMap()).await()
                                    restoredDocs++
                                }
                            }
                        }
                        entryName == "reminders.json" -> {
                            val listType = object : TypeToken<List<ReminderItem>>() {}.type
                            val reminders: List<ReminderItem> = gson.fromJson(String(bytes, Charsets.UTF_8), listType)
                            for (rem in reminders) {
                                if (rem.id.isNotBlank()) {
                                    firestore.collection("reminders").document(rem.id).set(rem.toFirestoreMap()).await()
                                    restoredReminders++
                                }
                            }
                        }
                        entryName.startsWith("bill_photos/") -> {
                            val photoName = entryName.substringAfter("bill_photos/")
                            if (photoName.isNotBlank()) {
                                val targetFile = File(billPhotosDir, photoName)
                                targetFile.writeBytes(bytes)
                                restoredImages++
                            }
                        }
                        entryName.startsWith("document_photos/") -> {
                            val photoName = entryName.substringAfter("document_photos/")
                            if (photoName.isNotBlank()) {
                                val targetFile = File(docPhotosDir, photoName)
                                targetFile.writeBytes(bytes)
                                restoredImages++
                            }
                        }
                    }

                    zis.closeEntry()
                    entry = zis.nextEntry
                }
            }

            Result.success("Restored $restoredMonths Months, $restoredBills Bills, $restoredGroceries Grocery Lists, $restoredDocs Documents, $restoredReminders Reminders, and $restoredImages Photos from ZIP!")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun readEntryBytes(zis: ZipInputStream): ByteArray {
        val out = ByteArrayOutputStream()
        val buffer = ByteArray(4096)
        var count = zis.read(buffer)
        while (count != -1) {
            out.write(buffer, 0, count)
            count = zis.read(buffer)
        }
        return out.toByteArray()
    }
}
