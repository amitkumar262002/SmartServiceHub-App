package com.smartservicehub.data.util

import android.app.Activity
import android.widget.Toast
import com.razorpay.Checkout
import com.razorpay.PaymentResultListener
import org.json.JSONObject

/**
 * Helper class for Razorpay Integration.
 * Ensure you have added the Razorpay dependency in build.gradle.kts:
 * implementation("com.razorpay:checkout:1.6.33")
 */
class RazorpayHelper(private val activity: Activity) : PaymentResultListener {

    fun startPayment(amount: Double, orderId: String, email: String, contact: String) {
        val checkout = Checkout()
        checkout.setKeyID("rzp_test_YOUR_KEY_HERE") // Replace with actual key
        
        try {
            val options = JSONObject()
            options.put("name", "SmartServiceHub")
            options.put("description", "Service Booking Payment")
            options.put("image", "https://s3.amazonaws.com/rzp-mobile/images/rzp.png")
            options.put("theme.color", "#4D5BF0")
            options.put("currency", "INR")
            options.put("amount", (amount * 100).toInt()) // Amount in paise
            options.put("prefill.email", email)
            options.put("prefill.contact", contact)
            
            val retryObj = JSONObject()
            retryObj.put("enabled", true)
            retryObj.put("max_count", 4)
            options.put("retry", retryObj)

            checkout.open(activity, options)
        } catch (e: Exception) {
            Toast.makeText(activity, "Error in payment: " + e.message, Toast.LENGTH_LONG).show()
        }
    }

    override fun onPaymentSuccess(razorpayPaymentId: String?) {
        // Handle success
        Toast.makeText(activity, "Payment Successful: $razorpayPaymentId", Toast.LENGTH_SHORT).show()
    }

    override fun onPaymentError(code: Int, response: String?) {
        // Handle failure
        Toast.makeText(activity, "Payment Failed: $response", Toast.LENGTH_SHORT).show()
    }
}
