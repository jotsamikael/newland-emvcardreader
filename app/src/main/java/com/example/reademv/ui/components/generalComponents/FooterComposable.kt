package com.example.reademv.ui.components.generalComponents

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Divider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Calendar

@Composable
fun FooterComposable(
    modifier: Modifier = Modifier,
    backgroundColor: Color = Color(0xFFF8F9FA),
    textColor: Color = Color(0xFF666666),
    showDivider: Boolean = true,
    dividerColor: Color = Color(0xFFE0E0E0),
    padding: androidx.compose.foundation.layout.PaddingValues = androidx.compose.foundation.layout.PaddingValues(8.dp),
    customText: String? = null
) {
    val currentYear = Calendar.getInstance().get(Calendar.YEAR)
    val footerText = customText ?: "Bribank © $currentYear"
    
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(backgroundColor)
    ) {
        if (showDivider) {
            Divider(
                color = dividerColor,
                thickness = 1.dp,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }
        
        Text(
            text = footerText,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = textColor,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(padding)
        )
    }
}
