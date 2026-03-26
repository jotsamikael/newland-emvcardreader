package com.example.reademv.ui.coreservices.enrolment.enrolmentList

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.reademv.data.local.enrolment.EnrolmentStatus
import com.example.reademv.data.local.remoteConfig.enrolment.EnrolmentEntity
import com.example.reademv.data.repository.SyncResult
import com.example.reademv.ui.components.HspacerComponent
import com.example.reademv.ui.components.generalComponents.NoItemFound
import com.example.reademv.ui.theme.primaryContainerLight
import com.example.reademv.ui.theme.primaryLight
import com.example.reademv.ui.theme.secondaryLight
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


@Composable
fun EnrolmentListScreen(
    enrolmentListViewModel: EnrolmentListViewModel = hiltViewModel(),
    navController: NavController
) {
    val filteredEnrolments by enrolmentListViewModel.filteredEnrolments.collectAsState()
    val isLoading by enrolmentListViewModel.isLoading.collectAsState()
    val selectedStatus by enrolmentListViewModel.selectedStatus.collectAsState()
    val statistics by enrolmentListViewModel.statistics.collectAsState()

    val isSyncing by enrolmentListViewModel.isSyncing.collectAsState()
    val syncResult by enrolmentListViewModel.syncResult.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    // Add these variables at the top, before they're used
    var selectedEnrolmentForDetail by remember { mutableStateOf<EnrolmentEntity?>(null) }
    var showDetailDialog by remember { mutableStateOf(false) }

    // Handle sync result
    LaunchedEffect(syncResult) {
        syncResult?.let { result ->
            when (result) {
                is SyncResult.Success -> {
                    val message = if (result.syncedCount > 0 || result.failedCount > 0) {
                        "Sync completed: ${result.syncedCount} synced, ${result.failedCount} failed"
                    } else {
                        result.message
                    }
                    snackbarHostState.showSnackbar(message)
                }
                is SyncResult.Error -> {
                    snackbarHostState.showSnackbar("Sync failed: ${result.message}")
                }
            }
            // Clear the result after showing snackbar
            enrolmentListViewModel.clearSyncResult()
        }
    }

    // Add logging for state changes
    LaunchedEffect(filteredEnrolments, isLoading) {
        Log.d("EnrolmentListScreen", "State changed - isLoading: $isLoading, filtered enrolments count: ${filteredEnrolments.size}")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Header with proper layout
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(16.dp)
        ) {
            // Back button on the left
            IconButton(
                onClick = {
                    navController.popBackStack()
                },
                modifier = Modifier.align(Alignment.CenterStart)
            ) {
                Icon(
                    imageVector = Icons.Default.ChevronLeft,
                    contentDescription = "Back",
                    tint = Color.Gray
                )
            }

            // Title in the center
            Text(
                text = "Enrolments",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                modifier = Modifier.align(Alignment.Center)
            )

            // Sync button on the right
            Button(
                onClick = { enrolmentListViewModel.manualSyncEnrolments() },
                enabled = !isSyncing && statistics.pending > 0,
                colors = ButtonDefaults.buttonColors(
                    containerColor = primaryLight,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .height(40.dp)
            ) {
                if (isSyncing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                    HspacerComponent(8)
                } else {
                    Icon(
                        imageVector = Icons.Default.Sync,
                        contentDescription = "Sync",
                        modifier = Modifier.size(16.dp)
                    )
                    HspacerComponent(8)
                }
                Text(
                    text = if (isSyncing) "Syncing..." else "Sync",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Divider(color = Color.LightGray, thickness = 1.dp)
        // Statistics Cards Row
        StatisticsCardsRow(statistics = statistics)


        // Status Filter using SingleChoiceSegmentedButtonRow
        StatusFilterButtons(
            onFilterChanged = { status ->
                enrolmentListViewModel.onStatusFilterChanged(status)
            }
        )

        // Content
        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("Loading...")
            }
        } else if (filteredEnrolments.isEmpty()) {
            NoItemFound(
                message = if (selectedStatus == "ALL") {
                    "No enrolments found"
                } else {
                    "No $selectedStatus enrolments found"
                }
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp)
            ) {
                items(filteredEnrolments) { enrolment ->
                    EnrolmentListItem(
                        enrolment = enrolment,
                        onDetailClick = { 
                            selectedEnrolmentForDetail = enrolment
                            showDetailDialog = true
                        },
                        onDeleteClick = { enrolmentListViewModel.deleteEnrolment(enrolment) },
                        onRetryClick = { enrolmentListViewModel.retryEnrolment(enrolment) }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }

    }
    // Detail Dialog - now the variables are defined above
    selectedEnrolmentForDetail?.let { enrolment ->
        if (showDetailDialog) {
            EnrolmentDetailDialog(
                enrolment = enrolment,
                onDismiss = {
                    showDetailDialog = false
                    selectedEnrolmentForDetail = null
                }
            )
        }
    }
    // Snackbar for sync results
    SnackbarHost(
        hostState = snackbarHostState,
        modifier = Modifier.padding(16.dp)
    )
}

@Composable
private fun StatusFilterButtons(
    onFilterChanged: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) { Row(horizontalArrangement = Arrangement.SpaceBetween) {
        Text(
            text = "Filter by Status",
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = Color.Black,
            modifier = Modifier.padding(bottom = 8.dp)
        )
    }

        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            var selectedIndex by remember { mutableIntStateOf(0) }
            val options = listOf("ALL", "PENDING", "SYNCED", "FAILED")

            SingleChoiceSegmentedButtonRow {
                options.forEachIndexed { index, label ->
                    SegmentedButton(
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = options.size
                        ),
                        colors = SegmentedButtonDefaults.colors(
                            activeContainerColor = primaryContainerLight, // Selected background color

                        ),
                        onClick = {
                            Log.d("EnrolmentListScreen", "selectedIndex: $selectedIndex, label: $label")
                            selectedIndex = index
                            onFilterChanged(label)
                        },
                        selected = index == selectedIndex
                    ) {
                        Text(label, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun EnrolmentListItem(
    enrolment: EnrolmentEntity,
    onDetailClick: () -> Unit, // Changed from onEditClick
    onDeleteClick: () -> Unit,
    onRetryClick: () -> Unit // Add retry action
) {
    val context = LocalContext.current
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { /* Navigate to detail view */ },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar with selfie image or fallback
            EnrolmentAvatar(enrolment = enrolment)

            Spacer(modifier = Modifier.width(16.dp))

            // Name, phone, and status
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "${enrolment.firstName.uppercase()} ${enrolment.lastName.uppercase()}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Text(
                    text = enrolment.phone,
                    fontSize = 14.sp,
                    color = Color.Gray
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                // Status indicator
                StatusIndicator(status = enrolment.status.toString())
            }

            // Action buttons
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Show retry button for failed enrolments that can be retried
                if (enrolment.status == EnrolmentStatus.FAILED && enrolment.canRetry) {
                    IconButton(
                        onClick = onRetryClick,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Retry Sync",
                            tint = primaryLight,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                
                // Replace Edit button with Detail button
                IconButton(
                    onClick = onDetailClick,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "View Details",
                        tint = primaryLight,
                        modifier = Modifier.size(20.dp)
                    )
                }

                IconButton(
                    onClick = onDeleteClick,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = secondaryLight,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun StatusIndicator(status: String) {
    val statusColor = when (status.uppercase()) {
        "PENDING" -> Color(0xFFFF9800) // Orange
        "SYNCED" -> Color(0xFF4CAF50)  // Green
        "FAILED" -> Color(0xFFF44336)  // Red
        else -> Color(0xFF9E9E9E)      // Gray
    }
    
    Box(
        modifier = Modifier
            .background(
                color = statusColor,
                shape = RoundedCornerShape(12.dp)
            )
            .padding(horizontal = 8.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Status dot
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(
                        color = Color.White,
                        shape = CircleShape
                    )
            )
            
            // Status text
            Text(
                text = status.uppercase(),
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White
            )
        }
    }
}

// Data class to hold status information
private data class StatusInfo(
    val backgroundColor: Color,
    val textColor: Color,
    val statusText: String,
    val icon: ImageVector
)

@Composable
fun EnrolmentAvatar(enrolment: EnrolmentEntity) {
    val context = LocalContext.current
    
    Box(
        modifier = Modifier
            .size(64.dp)
            .clip(CircleShape)
            .background(Color.LightGray),
        contentAlignment = Alignment.Center
    ) {
        if (enrolment.selfiePath.isNotBlank() && File(enrolment.selfiePath).exists()) {
            // Show selfie image
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(File(enrolment.selfiePath))
                    .crossfade(true)
                    .build(),
                contentDescription = "Selfie of ${enrolment.firstName} ${enrolment.lastName}",
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
        } else {
            // Show initials when no selfie path
            Text(
                text = "${enrolment.firstName.firstOrNull() ?: ""}${enrolment.lastName.firstOrNull() ?: ""}",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }

}

@Composable
fun EnrolmentDetailDialog(
    enrolment: EnrolmentEntity,
    onDismiss: () -> Unit
) {
    val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Enrolment Details",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Personal Information Section
                DetailSection(
                    title = "Personal Information",
                    false,
                    items = listOf(
                        "Name" to "${enrolment.firstName} ${enrolment.lastName}",
                        "Phone" to enrolment.phone,
                        "Gender" to enrolment.gender,
                        "UIN" to enrolment.uniqueIdentifierNumber,
                        "Address" to enrolment.residentialAddress,
                        "ID Type" to enrolment.governmentIdType
                    )
                )
                
                Divider(color = Color.LightGray, thickness = 1.dp)
                
                // Status Information Section
                DetailSection(
                    title = "Status Information",
                    false,
                    items = listOf(
                        "Status" to enrolment.status.toString(),
                        "Created Date" to dateFormat.format(Date(enrolment.createdAt)),
                        "Synced Date" to (enrolment.syncedAt?.let { dateFormat.format(Date(it)) } ?: "Not synced"),
                        "Can Retry" to if (enrolment.canRetry) "Yes" else "No",
                        "Retry Count" to enrolment.retryCount.toString()
                    )
                )
                
                // Failure Reason (if any)
                if (enrolment.failureReason != null && enrolment.failureReason.isNotBlank()) {
                    Divider(color = Color.LightGray, thickness = 1.dp)
                    
                    DetailSection(
                        title = "Failure Information",
                        true,
                        items = listOf(
                            "Failure Reason" to enrolment.failureReason
                        )
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@Composable
private fun DetailSection(
    title: String,
    isfailure: Boolean,
    items: List<Pair<String, String>>
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = title,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = if(isfailure){
                Color.Red
            }else{
                primaryLight
            }
        )
        
        items.forEach { (label, value) ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = label,
                    fontSize = 12.sp,
                    color = Color.Gray,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = value,
                    fontSize = 12.sp,
                    color = Color.Black,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.End
                )
            }
        }
    }
}

@Composable
fun StatisticsCardsRow(statistics: EnrolmentStatistics) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Total Enrollments Card
        EnhancedStatisticsCard(
            title = "Total",
            count = statistics.total,
            icon = Icons.Default.People,
            backgroundColor = primaryLight,
            modifier = Modifier.weight(1f)
        )

        // Pending Enrollments Card
        EnhancedStatisticsCard(
            title = "Pending",
            count = statistics.pending,
            icon = Icons.Default.Schedule,
            backgroundColor = Color(0xFFFF9800), // Orange
            modifier = Modifier.weight(1f)
        )

        // Synced Enrollments Card
        EnhancedStatisticsCard(
            title = "Synced",
            count = statistics.synced,
            icon = Icons.Default.CheckCircle,
            backgroundColor = Color(0xFF4CAF50), // Green
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun EnhancedStatisticsCard(
    title: String,
    count: Int,
    icon: ImageVector,
    backgroundColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = Color.White.copy(alpha = 0.8f),
                modifier = Modifier.size(20.dp)
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = count.toString(),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Text(
                text = title,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White.copy(alpha = 0.9f)
            )
        }
    }
}
