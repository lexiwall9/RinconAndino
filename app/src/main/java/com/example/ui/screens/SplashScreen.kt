package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onNavigateToRoles: () -> Unit) {
    var startAnimation by remember { mutableStateOf(false) }
    
    val alphaState by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(durationMillis = 1000),
        label = "AlphaSplash"
    )

    LaunchedEffect(key1 = true) {
        startAnimation = true
        delay(2200) // Show the splash screen for 2.2 seconds
        onNavigateToRoles()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkWood),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .padding(24.dp)
                .alpha(alphaState)
        ) {
            // Elegant Mountain emblem
            Box(
                modifier = Modifier
                    .size(160.dp)
                    .padding(bottom = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                // Background shadow glow
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .background(AndeanGreen.copy(alpha = 0.12f), shape = androidx.compose.foundation.shape.CircleShape)
                )
                
                // Centered rendered logo matching icon
                Image(
                    painter = painterResource(id = R.drawable.ic_launcher_foreground),
                    contentDescription = "Rincón Andino Logo",
                    modifier = Modifier.size(130.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "RINCÓN ANDINO",
                color = SoftBone,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 4.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Cocina que te abraza",
                color = AndeanGold,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 2.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(56.dp))

            // Subtitle pointing to the brand "La Tienda" requested by the user
            Text(
                text = "LA TIENDA",
                color = SoftBone.copy(alpha = 0.45f),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 4.sp,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Box(
                modifier = Modifier
                    .width(40.dp)
                    .height(2.dp)
                    .background(AndeanGold.copy(alpha = 0.3f))
            )
        }
    }
}
