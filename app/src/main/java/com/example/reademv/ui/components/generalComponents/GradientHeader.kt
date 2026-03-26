package com.example.reademv.ui.components.generalComponents

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.reademv.R

// Custom curved shape for the gradient header
class CurvedBottomShape : Shape {
    override fun createOutline(
        size: androidx.compose.ui.geometry.Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): androidx.compose.ui.graphics.Outline {
        val path = Path().apply {
            val cornerIndentationDepth = -60f // Vertical depth of the inward curve
            val cornerIndentationWidth = 60f // Horizontal width of the inward curve

            // Start from top-left
            moveTo(0f, 0f)
            // Line to top-right
            lineTo(size.width, 0f)

            // Line down right side to the start of the bottom-right inward curve
            // This point is at the top-right of the corner indentation
            lineTo(size.width, size.height - cornerIndentationDepth)

            // Bottom-right inward curve
            // The curve starts from (size.width, size.height - cornerIndentationDepth)
            // The control point is inside the corner, pulling the curve inward
            // The curve ends at (size.width - cornerIndentationWidth, size.height)
            quadraticBezierTo(
                size.width - (cornerIndentationWidth / 2f), size.height - (cornerIndentationDepth / 2f),
                size.width - cornerIndentationWidth, size.height
            )

            // Straight line across the bottom middle section
            // From the end of the bottom-right curve to the start of the bottom-left curve
            lineTo(cornerIndentationWidth, size.height)

            // Bottom-left inward curve
            // The curve starts from (cornerIndentationWidth, size.height)
            // The control point is inside the corner, pulling the curve inward
            // The curve ends at (0f, size.height - cornerIndentationDepth)
            quadraticBezierTo(
                cornerIndentationWidth / 2f, size.height - (cornerIndentationDepth / 2f),
                0f, size.height - cornerIndentationDepth
            )

            // Close the path by drawing a line up the left side to the top-left corner
            close()
        }
        return Outline.Generic(path)
    }
}
@Composable
fun GradientHeader(
    appName: String,
    gradient: Brush,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(280.dp)
            .background(gradient, shape = CurvedBottomShape())
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(60.dp))
            
            // App icon circle
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(gradient)
                    .border(4.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Image(painter = painterResource(R.drawable.bribanklogo), contentDescription= null)
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // App name
            Text(
                text = appName,
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.displayLarge
            )
        }
    }
}
