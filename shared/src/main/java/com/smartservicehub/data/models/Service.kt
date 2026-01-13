package com.smartservicehub.data.models

import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName

@IgnoreExtraProperties
data class Service(
    @get:PropertyName("id") @set:PropertyName("id") var id: String = "",
    @get:PropertyName("name") @set:PropertyName("name") var name: String = "",
    @get:PropertyName("icon") @set:PropertyName("icon") var icon: String = "",
    @get:PropertyName("description") @set:PropertyName("description") var description: String = "",
    @get:PropertyName("basePrice") @set:PropertyName("basePrice") var basePrice: Double = 0.0,
    @get:PropertyName("discountPrice") @set:PropertyName("discountPrice") var discountPrice: Double = 0.0,
    @get:PropertyName("rating") @set:PropertyName("rating") var rating: Double = 0.0,
    @get:PropertyName("reviewCount") @set:PropertyName("reviewCount") var reviewCount: Int = 0,
    @get:PropertyName("category") @set:PropertyName("category") var category: String = "",
    @get:PropertyName("active") @set:PropertyName("active") var active: Boolean = true,
    @get:PropertyName("imageUrl") @set:PropertyName("imageUrl") var imageUrl: String = "",
    @get:PropertyName("galleryImages") @set:PropertyName("galleryImages") var galleryImages: List<String> = emptyList(),
    @get:PropertyName("inclusions") @set:PropertyName("inclusions") var inclusions: List<String> = emptyList(),
    @get:PropertyName("exclusions") @set:PropertyName("exclusions") var exclusions: List<String> = emptyList(),
    @get:PropertyName("faqs") @set:PropertyName("faqs") var faqs: List<FAQ> = emptyList(),
    @get:PropertyName("packages") @set:PropertyName("packages") var packages: List<ServicePackage> = emptyList(),
    @get:PropertyName("warranty") @set:PropertyName("warranty") var warranty: String = "",
    @get:PropertyName("equipment") @set:PropertyName("equipment") var equipment: String = "",
    @get:PropertyName("timeRequired") @set:PropertyName("timeRequired") var timeRequired: String = "",
    @get:PropertyName("highlights") @set:PropertyName("highlights") var highlights: List<String> = emptyList(),
    @get:PropertyName("professionals") @set:PropertyName("professionals") var professionals: Int = 1,
    @get:PropertyName("providerId") @set:PropertyName("providerId") var providerId: String = "",
    @get:PropertyName("providerName") @set:PropertyName("providerName") var providerName: String = "",
    @get:PropertyName("isApproved") @set:PropertyName("isApproved") var isApproved: Boolean = false,
    @get:PropertyName("isFeatured") @set:PropertyName("isFeatured") var isFeatured: Boolean = false,
    @get:PropertyName("createdAt") @set:PropertyName("createdAt") var createdAt: Long = System.currentTimeMillis()
)

data class ServicePackage(
    val id: String = "",
    val name: String = "",
    val price: Double = 0.0,
    val description: String = "",
    val items: List<String> = emptyList()
)

data class FAQ(
    val question: String = "",
    val answer: String = ""
)

data class SubService(
    val id: String = "",
    val serviceId: String = "",
    val name: String = "",
    val description: String = "",
    val price: Double = 0.0,
    val duration: String = "",
    val active: Boolean = true
)
