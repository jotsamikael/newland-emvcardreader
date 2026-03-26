package com.example.reademv.domain.model
/**
 * @author JOTSA MIKAEL
 * Enum that defines the connection status of the app
 */
enum class ConnectionStatus {
    DISCONNECTED,    // Dark badge - server down or wrong config
    CONNECTED,       // Orange badge - server up but not logged in
    AUTHENTICATED    // Green badge - server up and logged in
}
