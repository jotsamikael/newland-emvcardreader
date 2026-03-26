package com.example.reademv.ui.coreservices.sale.cardpayment

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.reademv.R
import com.example.reademv.ui.components.VspacerComponent
import com.example.reademv.ui.components.generalComponents.GifImage
import com.example.reademv.ui.components.generalComponents.PageHeading

@Composable
fun CardPaymentScreen(cardPaymentViewModel: CardPaymentViewModel, navController: NavController){
    val cardSearchResult by cardPaymentViewModel.cardSearchResult.observeAsState("")
    val isLoading by cardPaymentViewModel.isLoading.observeAsState(false)

    // Automatically trigger the searchCard function on entering the screen

    Column(
        modifier = Modifier.fillMaxWidth().fillMaxHeight(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        VspacerComponent(32)
        PageHeading("Card Payment")
        VspacerComponent(128)

        if (isLoading) {
            GifImage(
                modifier = Modifier
                    .size(300.dp) // Set the size of the image
                    .clip(RectangleShape) // Clip the image to a circle
                    .align(Alignment.CenterHorizontally), // Center the CircularImage
                R.drawable.cardpayment
            )
            PageHeading("Insert, swipe or use contactless option")

        }else{
            Text(text = cardSearchResult, style = MaterialTheme.typography.body1)

        }
        VspacerComponent(32)


    }
}