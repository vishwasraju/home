package com.home.app.feature.documents.ui

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.home.app.feature.documents.data.model.DocumentField
import com.home.app.feature.documents.data.model.DocumentItem
import com.home.app.feature.documents.data.repository.DocumentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import javax.inject.Inject

import kotlinx.coroutines.ExperimentalCoroutinesApi

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class DocumentViewModel @Inject constructor(
    private val repository: DocumentRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    val categoryCounts: StateFlow<Map<String, Int>> = repository.getCategoryCounts()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyMap()
        )

    private val _selectedPerson = MutableStateFlow("")
    
    val personDocuments: StateFlow<List<DocumentItem>> = _selectedPerson
        .flatMapLatest { person ->
            if (person.isNotBlank()) {
                repository.getDocumentsForPerson(person)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun selectPerson(personName: String) {
        _selectedPerson.value = personName
    }

    fun getDocumentById(documentId: String): Flow<DocumentItem?> {
        return repository.getDocumentById(documentId)
    }

    fun saveDocument(
        document: DocumentItem,
        frontFile: File? = null,
        backFile: File? = null,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            val result = repository.saveDocument(document, frontFile, backFile)
            if (result.isSuccess) {
                onSuccess()
            } else {
                onError(result.exceptionOrNull()?.message ?: "Failed to save document")
            }
        }
    }

    fun deleteDocument(documentId: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val result = repository.deleteDocument(documentId)
            if (result.isSuccess) {
                onSuccess()
            }
        }
    }

    /**
     * Download or save card image (front or back) to device gallery/storage.
     */
    fun saveCardImageToGallery(
        imagePath: String?,
        cardTitle: String,
        isFront: Boolean,
        onResult: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val side = if (isFront) "Front" else "Back"
                val filename = "${cardTitle.replace(" ", "_")}_${side}_${System.currentTimeMillis()}.jpg"

                if (!imagePath.isNullOrBlank() && File(imagePath).exists()) {
                    // Copy existing image file to MediaStore Pictures/Downloads
                    val sourceFile = File(imagePath)
                    val success = saveFileToPictures(sourceFile, filename)
                    if (success) {
                        onResult(true, "Saved $side image to Pictures gallery!")
                    } else {
                        onResult(false, "Failed to save image")
                    }
                } else {
                    // Generate visual representation image and save to Pictures
                    val generatedBitmap = generateCardBitmap(cardTitle, side)
                    val success = saveBitmapToPictures(generatedBitmap, filename)
                    if (success) {
                        onResult(true, "Saved generated $side card image to Pictures!")
                    } else {
                        onResult(false, "Failed to save card image")
                    }
                }
            } catch (e: Exception) {
                onResult(false, e.message ?: "Save error")
            }
        }
    }

    private fun saveFileToPictures(sourceFile: File, filename: String): Boolean {
        return try {
            val resolver = context.contentResolver
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
                put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/Documents")
                }
            }

            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
            if (uri != null) {
                resolver.openOutputStream(uri)?.use { out ->
                    sourceFile.inputStream().use { input ->
                        input.copyTo(out)
                    }
                }
                true
            } else false
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    private fun saveBitmapToPictures(bitmap: Bitmap, filename: String): Boolean {
        return try {
            val resolver = context.contentResolver
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
                put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/Documents")
                }
            }

            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
            if (uri != null) {
                resolver.openOutputStream(uri)?.use { out ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 95, out)
                }
                true
            } else false
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    private fun generateCardBitmap(title: String, side: String): Bitmap {
        val width = 800
        val height = 500
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val bgPaint = Paint().apply {
            color = Color.parseColor("#1E293B") // Dark navy blue card
            style = Paint.Style.FILL
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        val textPaint = Paint().apply {
            color = Color.WHITE
            textSize = 36f
            isAntiAlias = true
        }
        canvas.drawText("$title ($side)", 50f, 100f, textPaint)

        val subTextPaint = Paint().apply {
            color = Color.LTGRAY
            textSize = 24f
            isAntiAlias = true
        }
        canvas.drawText("HOME Document Vault", 50f, 160f, subTextPaint)
        canvas.drawText("Verified Digital Copy", 50f, 400f, subTextPaint)

        return bitmap
    }
}
