package com.example.reademv.ui.coreservices.emvcard.ui.pin

/**
 * Data class representing a message event for PIN entry UI updates
 */
data class MessageEvent(
    val message: String,
    val messageType: Int
)