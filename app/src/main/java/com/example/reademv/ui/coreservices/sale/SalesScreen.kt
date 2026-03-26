package com.example.reademv.ui.coreservices.sale

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.reademv.R
import com.example.reademv.ui.components.HspacerComponent
import com.example.reademv.ui.components.VspacerComponent
import com.example.reademv.ui.components.generalComponents.PageHeading
import com.example.reademv.ui.theme.primaryLight
import com.example.reademv.utils.Destinations

@Composable
fun SalesScreen(salesViewModel: SalesViewModel = hiltViewModel(), navController: NavController) {
    Column(
        modifier = Modifier.fillMaxWidth().fillMaxHeight(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        VspacerComponent(32)

        PageHeading("Select the payment method")
        VspacerComponent(64)

        Row(
            modifier = Modifier
                .height(75.dp)
                .padding(start = 12.dp)
                .fillMaxWidth(.8f)
                .background(
                    color = primaryLight,
                    shape = RoundedCornerShape(20.dp)
                )
                .padding(top = 16.dp, bottom = 16.dp)
                .clickable {
                    navController.navigate(
                        Destinations.CardPaymentScreen.toString()
                    )
                },
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(R.drawable.creditcard),
                contentDescription = "card payment",
                modifier = Modifier
                    .height(65.dp)
                    .width(65.dp)
            )
            HspacerComponent(32)
            Text(
                text = "Card Payment",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                modifier = Modifier.padding(top = 12.dp),
                color = Color.White
            )

        }
        VspacerComponent(32)
        Row(
            modifier = Modifier
                .height(75.dp)
                .padding(start = 12.dp)
                .fillMaxWidth(.8f)
                .background(
                    color = primaryLight,
                    shape = RoundedCornerShape(20.dp)
                )
                .padding(top = 16.dp, bottom = 16.dp)
                .clickable {
                    navController.navigate(
                        Destinations.QrPaymentScreen.toString()
                    )
                },
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(R.drawable.scan),
                contentDescription = "qr payment",
                modifier = Modifier
                    .height(65.dp)
                    .width(65.dp)
            )
            HspacerComponent(32)
            Text(
                text = "QR Payment",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                modifier = Modifier.padding(top = 12.dp),
                color = Color.White
            )

        }
        VspacerComponent(32)
        Row(
            modifier = Modifier
                .height(75.dp)
                .padding(start = 12.dp)
                .fillMaxWidth(.8f)
                .background(
                    color = primaryLight,
                    shape = RoundedCornerShape(20.dp)
                )
                .padding(top = 16.dp, bottom = 16.dp)
                .clickable {
                    navController.navigate(
                        Destinations.WalletPaymentScreen.toString()
                    )
                },
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(R.drawable.wallet),
                contentDescription = "wallet payment",
                modifier = Modifier
                    .height(65.dp)
                    .width(65.dp)
            )
            HspacerComponent(32)
            Text(
                text = "Wallet Payment",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                modifier = Modifier.padding(top = 12.dp),
                color = Color.White
            )

        }

    }
}