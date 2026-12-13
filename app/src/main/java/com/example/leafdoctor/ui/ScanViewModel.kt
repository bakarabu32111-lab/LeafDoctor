package com.example.leafdoctor.ui

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.leafdoctor.data.AppDatabase
import com.example.leafdoctor.data.ScanEntity
import com.example.leafdoctor.ml.ImageUtils
import com.example.leafdoctor.ml.LeafClassifier
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class ScanViewModel(app: Application) : AndroidViewModel(app) {

    private val dao = AppDatabase.get(app).scanDao()
    private val classifier = LeafClassifier(app)

    val scans = dao.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val isAnalyzing = mutableStateOf(false)
    val error = mutableStateOf<String?>(null)
    val usingModel: Boolean get() = classifier.hasModel
    val loadError: String? get() = classifier.loadError

    fun analyze(uri: Uri, onDone: (Long) -> Unit) {
        viewModelScope.launch {
            isAnalyzing.value = true
            try {
                val id = withContext(Dispatchers.IO) {
                    val ctx = getApplication<Application>()
                    val bitmap = ImageUtils.loadBitmap(ctx, uri)
                    val prediction = classifier.classify(bitmap)
                    val path = ImageUtils.saveScan(ctx, bitmap)
                    dao.insert(
                        ScanEntity(
                            imagePath = path,
                            label = prediction.label,
                            confidence = prediction.confidence,
                            isDemo = prediction.isDemo,
                            timestamp = System.currentTimeMillis()
                        )
                    )
                }
                onDone(id)
            } catch (e: Exception) {
                error.value = "Could not analyze the photo. Please try again."
            } finally {
                isAnalyzing.value = false
            }
        }
    }

    suspend fun getScan(id: Long): ScanEntity? = dao.getById(id)

    fun delete(scan: ScanEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            File(scan.imagePath).delete()
            dao.delete(scan)
        }
    }

    fun clearAll() {
        viewModelScope.launch(Dispatchers.IO) {
            scans.value.forEach { File(it.imagePath).delete() }
            dao.clear()
        }
    }
}
