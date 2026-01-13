package com.smartservicehub.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.storage.FirebaseStorage
import com.smartservicehub.data.model.ShortVideo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.*
import javax.inject.Inject

data class UploadUiState(
    val isUploading: Boolean = false,
    val uploadProgress: Float = 0f,
    val error: String? = null,
    val isSuccess: Boolean = false
)

@HiltViewModel
class ShortsUploadViewModel @Inject constructor(
    private val storage: FirebaseStorage,
    private val database: FirebaseDatabase,
    private val auth: FirebaseAuth
) : ViewModel() {

    private val _uiState = MutableStateFlow(UploadUiState())
    val uiState: StateFlow<UploadUiState> = _uiState.asStateFlow()

    fun uploadShort(
        videoUri: Uri,
        title: String,
        description: String,
        price: Double,
        serviceId: String
    ) {
        val userId = auth.currentUser?.uid ?: return
        val userName = auth.currentUser?.displayName ?: "Provider"
        val shortId = UUID.randomUUID().toString()
        
        viewModelScope.launch {
            _uiState.update { it.copy(isUploading = true, error = null) }
            
            try {
                val videoRef = storage.reference.child("shorts_videos/$userId/$shortId.mp4")
                val uploadTask = videoRef.putFile(videoUri)
                
                uploadTask.addOnProgressListener { taskSnapshot ->
                    val progress = (100.0 * taskSnapshot.bytesTransferred / taskSnapshot.totalByteCount).toFloat()
                    _uiState.update { it.copy(uploadProgress = progress) }
                }

                uploadTask.await()
                val videoUrl = videoRef.downloadUrl.await().toString()
                
                val short = ShortVideo(
                    id = shortId,
                    videoUrl = videoUrl,
                    thumbnailUrl = "https://placeholder.com/shorts",
                    serviceId = serviceId,
                    providerId = userId,
                    providerName = userName,
                    title = title,
                    description = description
                )
                
                database.getReference("shorts").child(shortId).setValue(short).await()
                
                _uiState.update { it.copy(isUploading = false, isSuccess = true) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isUploading = false, error = e.message) }
            }
        }
    }
}
