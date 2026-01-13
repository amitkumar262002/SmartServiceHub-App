package com.smartservicehub.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartservicehub.data.models.ShortVideo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ShortsUiState(
    val videos: List<ShortVideo> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ShortsViewModel @Inject constructor(
    private val shortsRepository: com.smartservicehub.data.repository.ShortsRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(ShortsUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadVideos()
    }

    private fun loadVideos() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            
            var apiError: String? = null
            
            try {
                // Prioritize API Call
                val result = shortsRepository.getInstagramReels()
                
                if (result.isSuccess) {
                    val apiVideos = result.getOrNull()
                    if (!apiVideos.isNullOrEmpty()) {
                         _uiState.update { it.copy(videos = apiVideos, isLoading = false) }
                         return@launch
                    }
                } else {
                    apiError = result.exceptionOrNull()?.message
                }
            } catch (e: Exception) {
                // Log exception if needed
                e.printStackTrace()
                apiError = e.message
            }

            // Fallback to mock data ONLY if API fails or returns empty
            val mockVideos = listOf(
                ShortVideo(
                    "1",
                    "https://assets.mixkit.co/videos/preview/mixkit-cleaning-the-floor-with-a-mop-41132-large.mp4",
                    "cleaning_pros",
                    "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=100",
                    "Professional deep cleaning in action! Shine your home now. #Cleaning #SmartServiceHub",
                    "Original Audio - Cleaning Pros",
                    12500,
                    856,
                    2100
                ),
                ShortVideo(
                    "2",
                    "https://assets.mixkit.co/videos/preview/mixkit-man-repairing-an-air-conditioner-41135-large.mp4",
                    "repair_experts",
                    "https://images.unsplash.com/photo-1544005313-94ddf0286df2?w=100",
                    "Fast AC Repair service. 100% satisfaction guaranteed. ❄️ #ACRepair #Cooling",
                    "Chill Vibe Beats - Repair Squad",
                    8900,
                    432,
                    1500
                ),
                ShortVideo(
                    "3",
                    "https://assets.mixkit.co/videos/preview/mixkit-woman-doing-makeup-at-home-41128-large.mp4",
                    "beauty_hub",
                    "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=100",
                    "Get ready with our top beauty experts. Salon at home! 💄 #Beauty #Salon",
                    "Trending Beauty Audio - Glam Hub",
                    45200,
                    1200,
                    10800
                ),
               ShortVideo(
                    "4",
                    "https://assets.mixkit.co/videos/preview/mixkit-young-woman-working-with-her-laptop-in-her-kitchen-41138-large.mp4",
                    "smart_home_biz",
                    "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=100",
                    "Working from home? Get our desk setup service today! 💻 #HomeOffice #WorkFromHome",
                    "Lo-Fi Study Beats - Smart Hub",
                    5600,
                    210,
                    800
                )
            )
            
            _uiState.update { 
                it.copy(
                    videos = mockVideos,
                    isLoading = false,
                    // Show the specific error message so the user knows WHY it failed (e.g. UnknownHostException)
                    error = if (apiError != null) "API Error: $apiError" else null 
                ) 
            }
        }
    }

    fun toggleLike(videoId: String) {
        _uiState.update { state ->
            state.copy(
                videos = state.videos.map { 
                    if (it.id == videoId) it.copy(isLiked = !it.isLiked, likes = if(!it.isLiked) it.likes + 1 else it.likes - 1) 
                    else it 
                }
            )
        }
    }

    fun toggleSave(videoId: String) {
        _uiState.update { state ->
            state.copy(
                videos = state.videos.map { 
                    if (it.id == videoId) it.copy(isSaved = !it.isSaved) 
                    else it 
                }
            )
        }
    }

    fun toggleFollow(username: String) {
        _uiState.update { state ->
            state.copy(
                videos = state.videos.map { 
                    if (it.username == username) it.copy(isFollowing = !it.isFollowing) 
                    else it 
                }
            )
        }
    }
}
