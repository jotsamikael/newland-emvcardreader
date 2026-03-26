package com.example.reademv.utils.connectionStatus

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.reademv.domain.model.ConnectionStatus

@Composable
fun ConnectionStatusBadge(
    connectionStatus: ConnectionStatus,
    userIcon: ImageVector,
    onUserIconClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.TopEnd
    ) {
        // User icon button
        IconButton(
            onClick = onUserIconClick,
            modifier = Modifier.size(48.dp)
        ) {
            Icon(
                imageVector = userIcon,
                contentDescription = "User account",
                tint = Color.Gray
            )
        }
        
        // Connection status badge
        Box(
            modifier = Modifier
                .size(16.dp)
                .clip(CircleShape)
                .background(getBadgeColor(connectionStatus))
                .border(2.dp, Color.White, CircleShape)
                .align(Alignment.TopEnd)
        )
    }
}

private fun getBadgeColor(status: ConnectionStatus): Color {
    return when (status) {
        ConnectionStatus.DISCONNECTED -> Color(0xFF424242) // Dark gray
        ConnectionStatus.CONNECTED -> Color(0xFFFF9800)    // Orange
        ConnectionStatus.AUTHENTICATED -> Color(0xFF4CAF50) // Green
    }
}
