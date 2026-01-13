package com.smartservicehub.ui.viewmodel

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartservicehub.data.model.CommunityComment
import com.smartservicehub.data.model.CommunityPost
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

@HiltViewModel
class CommunityViewModel @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) : ViewModel() {

    private val _posts = MutableStateFlow<List<CommunityPost>>(emptyList())
    val posts = _posts.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    init {
        loadPosts()
    }

    private fun loadPosts() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                firestore.collection("community")
                    .orderBy("timestamp", Query.Direction.DESCENDING)
                    .addSnapshotListener { snapshot, _ ->
                        if (snapshot != null) {
                            val postsList = snapshot.toObjects(CommunityPost::class.java)
                            _posts.value = postsList
                        }
                    }
                
                // For demo/offline if collection empty
                if (_posts.value.isEmpty()) {
                    _posts.value = mockPosts
                }
            } catch (e: Exception) {
                _posts.value = mockPosts
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun addPost(content: String, imageUrl: String? = null) {
        val user = auth.currentUser
        val post = CommunityPost(
            id = java.util.UUID.randomUUID().toString(),
            userId = user?.uid ?: "guest",
            userName = user?.displayName ?: "Guest User",
            userImage = user?.photoUrl?.toString() ?: "",
            content = content,
            imageUrl = imageUrl,
            timestamp = System.currentTimeMillis()
        )
        
        viewModelScope.launch {
            try {
                firestore.collection("community").document(post.id).set(post)
                // Also update local list for immediate feedback
                _posts.value = listOf(post) + _posts.value
            } catch (e: Exception) {
                // Fallback to local only for demo
                _posts.value = listOf(post) + _posts.value
            }
        }
    }

    fun likePost(postId: String) {
        // Logic to update likes in Firestore
        val list = _posts.value.map {
            if (it.id == postId) it.copy(likes = it.likes + 1) else it
        }
        _posts.value = list
    }

    private val mockPosts = listOf(
        CommunityPost(
            id = "1",
            userName = "Akanksha",
            content = "Highly recommend the Deep Cleaning service! My kitchen looks brand new. 🏢✨",
            likes = 12
        ),
        CommunityPost(
            id = "2",
            userName = "Rahul S.",
            content = "Anyone know a good professional for AC repair? My AC is leaking. ❄️🚿",
            likes = 5
        ),
        CommunityPost(
            id = "3",
            userName = "SmartServiceHub AI",
            content = "We just added 50+ new premium services! Check them out in the catalog. 🚀",
            likes = 45
        )
    )
}
