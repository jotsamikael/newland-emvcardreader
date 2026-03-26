package com.example.reademv.ui.coreservices.enrolment

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.reademv.R
import com.example.reademv.ui.components.HspacerComponent
import com.example.reademv.ui.theme.primaryLight
import com.example.reademv.utils.Destinations

@Composable
fun EnrolmentPageSelectionScreen(
    navController: NavController
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        navController.popBackStack()
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.ChevronLeft,
                        contentDescription = "Search",
                        tint = Color.Gray
                    )
                }
                HspacerComponent(16)
                Text(
                    text = "Select",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )


            }
        }

        Divider(color = Color.LightGray, thickness = 1.dp)

        Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {

            Row(
                horizontalArrangement = Arrangement.Center,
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
                                Destinations.EnrolmentScreen.toString()
                            )
                        },
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(R.drawable.newenrolment),
                        contentDescription = "New Enroll",
                        modifier = Modifier
                            .height(65.dp)
                            .width(65.dp)
                    )
                    Text(
                        text = "New Enrollment",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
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
                                Destinations.EnrolmentListScreen.toString()
                            )
                        },
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(R.drawable.list),
                        contentDescription = "list",
                        modifier = Modifier
                            .height(65.dp)
                            .width(65.dp)
                    )
                    Text(
                        text = "Enrolment history",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        modifier = Modifier.padding(top = 12.dp),
                        color = Color.White
                    )

                }
            }
        }

    }

}