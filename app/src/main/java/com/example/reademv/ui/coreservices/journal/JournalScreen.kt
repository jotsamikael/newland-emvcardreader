package com.example.reademv.ui.coreservices.journal

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.reademv.ui.components.generalComponents.NoItemFound
import com.example.shop.ui.coreservices.journal.JournalViewModel

@Composable
fun JournalScreen(journalViewModel: JournalViewModel = hiltViewModel(), navController: NavController){
  NoItemFound("Not available")
}