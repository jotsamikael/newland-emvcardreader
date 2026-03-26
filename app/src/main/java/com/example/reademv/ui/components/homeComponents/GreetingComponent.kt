package com.example.shop.ui.components.homeComponents

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun GreetingComponent(){

    Column(horizontalAlignment = Alignment.Start, modifier = Modifier.fillMaxWidth(0.5f).padding(16.dp)) {
        Row() {
           Text(text = "Hi, Mikael", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
        }
        Row() {
            Text(text = "You can now create your free business card", style = MaterialTheme.typography.bodyMedium)
        }
    }

}