package com.smartservicehub.data.models

import com.google.firebase.database.PropertyName

// ========================================
// SERVICE MODELS (SCALABLE)
// ========================================

// REDUNDANT SERVICE CLASS REMOVED TO USE SHARED MODEL
// Re-adding locally to fix build errors until shared module is fully integrated
data class Service(
    @PropertyName("id") val id: String = "",
    @PropertyName("name") val name: String = "",
    @PropertyName("description") val description: String = "",
    @PropertyName("category") val category: String = "",
    @PropertyName("price") val price: Double = 0.0,
    @PropertyName("basePrice") val basePrice: Double = 0.0,
    @PropertyName("discountPrice") val discountPrice: Double = 0.0,
    @PropertyName("imageUrl") val imageUrl: String = "",
    @PropertyName("galleryImages") val galleryImages: List<String> = emptyList(),
    @PropertyName("icon") val icon: String = "",
    @PropertyName("rating") val rating: Double = 0.0,
    @PropertyName("reviews") val reviews: Int = 0,
    @PropertyName("reviewCount") val reviewCount: Int = 0,
    @PropertyName("duration") val duration: String = "",
    @PropertyName("timeRequired") val timeRequired: String = "",
    @PropertyName("providerId") val providerId: String = "",
    @PropertyName("active") val active: Boolean = true,
    @PropertyName("warranty") val warranty: String = "",
    @PropertyName("equipment") val equipment: List<String> = emptyList(),
    @PropertyName("highlights") val highlights: List<String> = emptyList(),
    @PropertyName("professionals") val professionals: List<String> = emptyList(),
    @PropertyName("inclusions") val inclusions: List<String> = emptyList()
)

data class ServicePrice(
    @PropertyName("basePrice") val basePrice: Double = 0.0,
    @PropertyName("currency") val currency: String = "₹",
    @PropertyName("pricingModel") val pricingModel: PricingModel = PricingModel.FIXED,
    @PropertyName("hourlyRate") val hourlyRate: Double = 0.0,
    @PropertyName("minimumCharge") val minimumCharge: Double = 0.0,
    @PropertyName("additionalCharges") val additionalCharges: List<AdditionalCharge> = emptyList()
)

data class AdditionalCharge(
    @PropertyName("name") val name: String = "",
    @PropertyName("price") val price: Double = 0.0,
    @PropertyName("description") val description: String = ""
)

data class DatabaseServiceCategory(
    @PropertyName("id") val id: String = "",
    @PropertyName("name") val name: String = "",
    @PropertyName("icon") val icon: String = "",
    @PropertyName("description") val description: String = "",
    @PropertyName("image") val image: String = "",
    @PropertyName("subcategories") val subcategories: List<ServiceSubcategory> = emptyList(),
    @PropertyName("isActive") val isActive: Boolean = true,
    @PropertyName("sortOrder") val sortOrder: Int = 0
)

data class ServiceSubcategory(
    @PropertyName("id") val id: String = "",
    @PropertyName("name") val name: String = "",
    @PropertyName("categoryId") val categoryId: String = "",
    @PropertyName("description") val description: String = "",
    @PropertyName("image") val image: String = "",
    @PropertyName("isActive") val isActive: Boolean = true
)

enum class PricingModel {
    @PropertyName("fixed") FIXED,
    @PropertyName("hourly") HOURLY,
    @PropertyName("quote") QUOTE
}

// ========================================
// ISSUE MODELS
// ========================================

data class OrderIssue(
    @PropertyName("id") val id: String = "",
    @PropertyName("orderId") val orderId: String = "",
    @PropertyName("type") val type: IssueType = IssueType.OTHER,
    @PropertyName("description") val description: String = "",
    @PropertyName("status") val status: IssueStatus = IssueStatus.OPEN,
    @PropertyName("reportedBy") val reportedBy: String = "",
    @PropertyName("reportedAt") val reportedAt: Long = System.currentTimeMillis(),
    @PropertyName("resolvedAt") val resolvedAt: Long? = null,
    @PropertyName("resolution") val resolution: String = ""
)

enum class IssueType {
    @PropertyName("service_quality") SERVICE_QUALITY,
    @PropertyName("payment") PAYMENT,
    @PropertyName("behavior") BEHAVIOR,
    @PropertyName("damage") DAMAGE,
    @PropertyName("late") LATE,
    @PropertyName("other") OTHER
}

enum class IssueStatus {
    @PropertyName("open") OPEN,
    @PropertyName("investigating") INVESTIGATING,
    @PropertyName("resolved") RESOLVED,
    @PropertyName("closed") CLOSED
}
