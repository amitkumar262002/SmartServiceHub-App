package com.smartservicehub.app.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartservicehub.app.data.repository.CustomerRepository
import com.smartservicehub.shared.network.Category
import com.smartservicehub.shared.network.Service
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class HomeViewModel @Inject constructor(private val repository: CustomerRepository) : ViewModel() {

    private val _categories = MutableStateFlow<List<Category>>(emptyList())
    val categories: StateFlow<List<Category>> = _categories

    private val _featuredServices = MutableStateFlow<List<Service>>(emptyList())
    val featuredServices: StateFlow<List<Service>> = _featuredServices

    init {
        fetchData()
    }

    private fun fetchData() {
        viewModelScope.launch {
            try {
                _categories.value = repository.getCategories().data?.categories ?: emptyList()
                _featuredServices.value = repository.getServices().data?.services ?: emptyList()
            } catch (e: Exception) {
                // Handle error
            }
        }
    }
}
