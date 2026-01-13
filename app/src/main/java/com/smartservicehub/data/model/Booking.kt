package com.smartservicehub.data.model

data class Booking(
    val id: String = "",
    val bookingId: String = "",
    val userId: String = "",
    val serviceId: String = "",
    val serviceName: String = "",
    val subServiceId: String = "",
    val subServiceName: String = "",
    val date: String = "",
    val time: String = "",
    val scheduledDate: Long = 0L,
    val address: Address = Address(),
    val totalPrice: Double = 0.0,
    val totalAmount: Double = 0.0,
    val discount: Double = 0.0,
    val finalPrice: Double = 0.0,
    val status: BookingStatus = BookingStatus.PENDING,
    val paymentStatus: PaymentStatus = PaymentStatus.PENDING,
    val paymentMethod: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val professionalId: String = "",
    val professionalName: String = "",
    val specialInstructions: String = "",
    val voiceInstructionUrl: String = "",
    val chatEnabled: Boolean = true,
    val trackingEnabled: Boolean = false,
    val beforeImages: List<String> = emptyList(),
    val afterImages: List<String> = emptyList(),
    val lastUpdated: Long = System.currentTimeMillis(),
    val rating: Float? = null,
    val review: String? = null,
    val reviewedAt: Long? = null,
    val cancelledAt: Long? = null,
    val cancellationReason: String? = null
)

enum class BookingStatus {
    PENDING,
    CONFIRMED,
    IN_PROGRESS,
    ACCEPTED,
    ON_THE_WAY,
    WORK_STARTED,
    COMPLETED,
    CANCELLED,
    RESCHEDULED
}

enum class PaymentStatus {
    PENDING,
    PAID,
    FAILED,
    REFUNDED
}

data class Address(
    val id: String = "",
    val label: String = "Home",
    val houseNo: String = "",
    val area: String = "",
    val fullAddress: String = "",
    val landmark: String = "",
    val city: String = "",
    val state: String = "",
    val pincode: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val type: AddressType = AddressType.HOME,
    val isDefault: Boolean = false
)

enum class AddressType {
    HOME,
    WORK,
    OTHER
}

data class PaymentMethod(
    val id: String = "",
    val type: PaymentMethodType = PaymentMethodType.CARD,
    val cardNumber: String = "",
    val cardHolderName: String = "",
    val expiryMonth: Int = 0,
    val expiryYear: Int = 0,
    val isDefault: Boolean = false,
    val upiId: String = "",
    val walletType: String = ""
)

enum class PaymentMethodType {
    CARD,
    UPI,
    WALLET,
    NET_BANKING,
    CASH
}
