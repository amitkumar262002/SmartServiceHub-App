package com.smartservicehub.utils

object OfflineBot {
    fun getResponse(msg: String): String {
        val lowerMsg = msg.lowercase()
        return when {
            lowerMsg.contains("book", ignoreCase = true) || 
            lowerMsg.contains("booking", ignoreCase = true) -> 
                "📅 Sure! I can help you book a service. Please navigate to the Home screen and select a service. " +
                "You can also check prices by saying 'price' or get help by saying 'help'. | " +
                "ज़रूर! मैं आपकी सेवा बुक करने में मदद कर सकता हूँ। कृपया Home screen पर जाएं।"
            
            lowerMsg.contains("price", ignoreCase = true) || 
            lowerMsg.contains("cost", ignoreCase = true) || 
            lowerMsg.contains("pricing", ignoreCase = true) -> 
                "💰 Our services start from ₹299:\n" +
                "• Home Cleaning: ₹299-699\n" +
                "• Salon at Home: ₹499-999\n" +
                "• Home Repair: ₹399-799\n" +
                "• Car Spa: ₹799-1499\n\n" +
                "Prices vary based on service type and property size. | " +
                "हमारी सेवाएं ₹299 से शुरू होती हैं।"
            
            lowerMsg.contains("help", ignoreCase = true) || 
            lowerMsg.contains("support", ignoreCase = true) -> 
                "🧑 I'm here to help! You can:\n" +
                "• Book services from Home screen\n" +
                "• View bookings in Bookings tab\n" +
                "• Check prices by saying 'price'\n" +
                "• Contact support: support@smartservicehub.com\n\n" +
                "How can I assist you? | " +
                "मैं यहाँ मदद के लिए हूँ! आप सेवाएं बुक कर सकते हैं, बुकिंग देख सकते हैं।"
            
            lowerMsg.contains("hi", ignoreCase = true) || 
            lowerMsg.contains("hello", ignoreCase = true) || 
            lowerMsg.contains("namaste", ignoreCase = true) || 
            lowerMsg.contains("hey", ignoreCase = true) -> 
                "🤖 Hi! I'm your Smart Service Assistant. " +
                "I can help you book services, check prices, or answer questions. " +
                "How can I assist you? | " +
                "नमस्ते! मैं आपका Smart Service Assistant हूँ। मैं कैसे मदद कर सकता हूँ?"
            
            lowerMsg.contains("thank", ignoreCase = true) || 
            lowerMsg.contains("dhanyavad", ignoreCase = true) -> 
                "🙏 You're welcome! Happy to help. Is there anything else I can assist with? | " +
                "आपका स्वागत है! क्या मैं और कुछ मदद कर सकता हूँ?"
            
            lowerMsg.contains("service", ignoreCase = true) -> 
                "🏠 We offer various services:\n" +
                "• Home Cleaning\n" +
                "• Home Repair\n" +
                "• Salon at Home\n" +
                "• Painting\n" +
                "• Massage\n" +
                "• Appliance Repair\n" +
                "• Car Spa\n" +
                "• And more!\n\n" +
                "Say 'book' to book a service or 'price' for pricing. | " +
                "हम कई सेवाएं प्रदान करते हैं। 'book' कहें सेवा बुक करने के लिए।"
            
            else -> 
                "🤖 I understand you're asking about: \"$msg\"\n\n" +
                "I'm here to help! You can:\n" +
                "• Say 'book' to book a service\n" +
                "• Say 'price' to see pricing\n" +
                "• Say 'help' for support\n" +
                "• Say 'service' to see all services\n\n" +
                "How can I assist you? | " +
                "मैं यहाँ मदद के लिए हूँ! 'book', 'price', या 'help' कहें।"
        }
    }
}

