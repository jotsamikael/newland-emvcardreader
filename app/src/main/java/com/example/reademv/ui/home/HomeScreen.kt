package com.example.reademv.ui.home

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
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.reademv.R
import com.example.reademv.ui.theme.primaryLight
import com.example.reademv.utils.Destinations
import com.example.shop.ui.components.homeComponents.BannerCard


@Composable
fun HomeScreen(homeViewModel: HomeViewModel = viewModel(), navController: NavController) {

    //greeting
    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
                .padding(20.dp)
                .fillMaxHeight(0.1f)

        ) {
            BannerCard()
        }

        Row(
            horizontalArrangement = Arrangement.Start,
            modifier = Modifier
                .padding(20.dp)
                .fillMaxHeight(0.4f)
                .fillMaxWidth()

        ) {
            Column(
                modifier = Modifier
                    .weight(.5f)
                    .height(150.dp)
                    .padding(start = 12.dp)
                    .background(
                        color = primaryLight,
                        shape = RoundedCornerShape(20.dp)
                    )
                    .padding(top = 16.dp)
                    .clickable {
                        navController.navigate(
                            Destinations.EnrolmentPageSelectionScreen.toString()
                        )
                    },
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(R.drawable.enroll),
                    contentDescription = "Enroll",
                    modifier = Modifier
                        .height(65.dp)
                        .width(65.dp)
                )
                Text(
                    text = "Enroll",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    modifier = Modifier.padding(top = 12.dp),
                    color = Color.White
                )

            }
            Column(
                modifier = Modifier
                    .weight(.5f)
                    .height(150.dp)
                    .padding(start = 12.dp)
                    .background(
                        color = primaryLight,
                        shape = RoundedCornerShape(20.dp)

                    )
                    .padding(top = 16.dp)
                    .clickable {
                        navController.navigate(
                            Destinations.EMVTestScreen.toString()
                        )
                    },
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(R.drawable.directmarketing),
                    contentDescription = "sales",
                    modifier = Modifier
                        .height(65.dp)
                        .width(65.dp)
                )
                Text(
                    text = "Sales",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    modifier = Modifier.padding(top = 12.dp),
                    color = Color.White
                )

            }
        }
        Row(
            horizontalArrangement = Arrangement.Start,
            modifier = Modifier
                .padding(20.dp)
                .fillMaxHeight(0.4f)
                .fillMaxWidth()

        ) {
            Column(
                modifier = Modifier
                    .weight(.5f)
                    .height(150.dp)
                    .padding(start = 12.dp)
                    .background(
                        color = primaryLight,
                        shape = RoundedCornerShape(20.dp)

                    )
                    .padding(top = 16.dp)
                    .clickable {
                        //load configs
                    },
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(R.drawable.duplicate),
                    contentDescription = "load configs",
                    modifier = Modifier
                        .height(65.dp)
                        .width(65.dp)
                )
                Text(
                    text = "Load Configs",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    modifier = Modifier.padding(top = 12.dp),
                    color = Color.White
                )

            }
            Column(
                modifier = Modifier
                    .weight(.5f)
                    .height(150.dp)
                    .padding(start = 12.dp)
                    .background(
                        color = primaryLight,
                        shape = RoundedCornerShape(20.dp)

                    )
                    .padding(top = 16.dp)
                    .clickable {
                        navController.navigate(
                            Destinations.JournalScreen.toString()
                        )
                    },
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(R.drawable.documents),
                    contentDescription = "Journal",
                    modifier = Modifier
                        .height(65.dp)
                        .width(65.dp)
                )
                Text(
                    text = "Journal",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    modifier = Modifier.padding(top = 12.dp),
                    color = Color.White
                )

            }
        }

    }
}
